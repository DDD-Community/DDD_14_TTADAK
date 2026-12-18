package com.ttadak.section.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import com.ttadak.material.domain.DraftSection;
import com.ttadak.material.domain.FailureReason;
import com.ttadak.material.domain.FileText;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.MaterialContent;
import com.ttadak.material.domain.ProcessingStatus;
import com.ttadak.material.fixture.MaterialContentFixture;
import com.ttadak.material.fixture.MaterialFixture;
import com.ttadak.material.implement.MaterialManager;
import com.ttadak.material.infrastructure.MaterialContentRepository;
import com.ttadak.material.infrastructure.MaterialRepository;
import com.ttadak.section.application.dto.ConfirmDraft;
import com.ttadak.section.application.dto.ConfirmDraft.ConfirmSection;
import com.ttadak.section.application.dto.ConfirmedMaterial;
import com.ttadak.section.application.dto.MaterialDraft;
import com.ttadak.section.application.dto.MaterialSections;
import com.ttadak.section.domain.Section;
import com.ttadak.section.domain.SectionSummary;
import com.ttadak.section.domain.Sentence;
import com.ttadak.section.domain.SplitMethod;
import com.ttadak.section.domain.StepStatus;
import com.ttadak.section.domain.TypingSectionIds;
import com.ttadak.section.implement.SplitSection;
import com.ttadak.section.infrastructure.SectionRepository;
import com.ttadak.section.infrastructure.SentenceRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.FakeSectionSplitter;
import com.ttadak.shared.FakeSectionsConfirmedListener;
import com.ttadak.shared.IntegrationTest;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import com.ttadak.study.fixture.StudyRecordFixture;
import com.ttadak.study.infrastructure.StudyRecordRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.jdbc.core.JdbcTemplate;

@RequiredArgsConstructor
@IntegrationTest
class SectionServiceTest {

    /** 회차 하나가 600자보다 짧으면 이웃한 회차와 합쳐지므로, 회차 하나의 글을 600자보다 길게 둔다. */
    private static final String FIRST_TEXT = "구석기 시대에는 뗀석기를 썼다. ".repeat(40).strip();
    private static final String SECOND_TEXT = "신석기 시대에는 간석기를 썼다. ".repeat(40).strip();
    private static final String THIRD_TEXT = "청동기 시대에는 청동기를 썼다.";
    private static final List<DraftSection> PREVIOUS_DRAFT = List.of(
        new DraftSection("선사 시대", List.of("뗀석기"), FIRST_TEXT + "\n\n" + SECOND_TEXT)
    );
    private static final Long MEMBER_ID = 1L;
    private static final LocalDateTime DELETED_AT = LocalDateTime.of(2026, 12, 11, 10, 0);

    private final SectionService sectionService;
    private final MaterialManager materialManager;
    private final MaterialRepository materialRepository;
    private final MaterialContentRepository materialContentRepository;
    private final SectionRepository sectionRepository;
    private final SentenceRepository sentenceRepository;
    private final FakeSectionSplitter sectionSplitter;
    private final FakeSectionsConfirmedListener sectionsConfirmedListener;
    private final JdbcTemplate jdbcTemplate;
    private final StudyRecordRepository studyRecordRepository;

    @BeforeEach
    void clearFakes() {
        sectionSplitter.clear();
        sectionsConfirmedListener.clear();
    }

    @Covers({"82:AC-11", "R-MAT-6", "R-MAT-7"})
    @Test
    void 회차_나누기가_결과_검사를_통과하면_자료_본문에_나눈_순서대로_초안이_저장되고_DRAFT가_된다() {
        Long materialId = splittingMaterial();
        sectionSplitter.willAnswer(
            List.of(
                new SplitSection("구석기 시대", List.of("뗀석기"), FIRST_TEXT),
                new SplitSection("신석기 시대", List.of("간석기"), SECOND_TEXT)
            )
        );

        sectionService.splitDraft(materialId, SplitMethod.AUTO, LocalDateTime.now());

        assertThat(materialContentRepository.findAll()).singleElement()
            .extracting(MaterialContent::getDraft)
            .isEqualTo(
                List.of(
                    new DraftSection("구석기 시대", List.of("뗀석기"), FIRST_TEXT),
                    new DraftSection("신석기 시대", List.of("간석기"), SECOND_TEXT)
                )
            );
        assertThat(materialRepository.findById(materialId)).get().satisfies(material -> {
            assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.DRAFT);
            assertThat(material.getFailureReason()).isNull();
        });
    }

    @Covers({"82:AC-12", "R-MAT-6", "R-MAT-7"})
    @Test
    void AI의_요청이_두_번_실패하면_FAILED와_SPLIT_FAILED가_되고_초안이_없다() {
        Long materialId = splittingMaterial();
        sectionSplitter.willFail();
        sectionSplitter.willFail();

        sectionService.splitDraft(materialId, SplitMethod.AUTO, LocalDateTime.now());

        assertThat(materialContentRepository.findAll()).singleElement()
            .extracting(MaterialContent::getDraft)
            .isNull();
        assertThat(materialRepository.findById(materialId)).get().satisfies(material -> {
            assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
            assertThat(material.getFailureReason()).isEqualTo(FailureReason.SPLIT_FAILED);
        });
    }

    @Covers("82:AC-13")
    @Test
    void 회차_나누기가_AI의_응답을_기다리는_동안_트랜잭션이_열려_있지_않다() {
        Long materialId = splittingMaterial();
        sectionSplitter.willAnswer(
            List.of(
                new SplitSection("선사 시대", List.of("뗀석기"), FIRST_TEXT + "\n\n" + SECOND_TEXT)
            )
        );

        sectionService.splitDraft(materialId, SplitMethod.AUTO, LocalDateTime.now());

        assertThat(sectionSplitter.transactionActives()).containsExactly(false);
    }

    @Covers({"84:AC-5", "R-SECTION-7"})
    @Test
    void 앞의_초안이_있는_자료를_AI로_다시_나눠_결과_검사를_통과하면_새_초안으로_바뀌고_DRAFT가_된다() {
        Long materialId = splittingMaterialWithDraft(PREVIOUS_DRAFT);
        sectionSplitter.willAnswer(
            List.of(
                new SplitSection("구석기 시대", List.of("뗀석기"), FIRST_TEXT),
                new SplitSection("신석기 시대", List.of("간석기"), SECOND_TEXT)
            )
        );

        sectionService.splitDraft(materialId, SplitMethod.AUTO, LocalDateTime.now());

        assertThat(materialContentRepository.findAll()).singleElement()
            .extracting(MaterialContent::getDraft)
            .isEqualTo(
                List.of(
                    new DraftSection("구석기 시대", List.of("뗀석기"), FIRST_TEXT),
                    new DraftSection("신석기 시대", List.of("간석기"), SECOND_TEXT)
                )
            );
        assertThat(materialRepository.findById(materialId)).get().satisfies(material -> {
            assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.DRAFT);
            assertThat(material.getFailureReason()).isNull();
        });
    }

    @Covers({"84:AC-6", "R-SECTION-7"})
    @Test
    void 앞의_초안이_있는_자료를_AI로_다시_나누다_요청이_두_번_실패하면_앞의_초안이_그대로이고_DRAFT와_SPLIT_FAILED가_된다() {
        Long materialId = splittingMaterialWithDraft(PREVIOUS_DRAFT);
        sectionSplitter.willFail();
        sectionSplitter.willFail();

        sectionService.splitDraft(materialId, SplitMethod.AUTO, LocalDateTime.now());

        assertThat(materialContentRepository.findAll()).singleElement()
            .extracting(MaterialContent::getDraft)
            .isEqualTo(PREVIOUS_DRAFT);
        assertThat(materialRepository.findById(materialId)).get().satisfies(material -> {
            assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.DRAFT);
            assertThat(material.getFailureReason()).isEqualTo(FailureReason.SPLIT_FAILED);
        });
    }

    @Covers("84:AC-8")
    @Test
    void 정제하는_중인_자료를_나누지_않고_만들면_AI가_정제한_회차_하나가_초안이_되고_DRAFT가_된다() {
        Long materialId = refiningMaterialWithDraft(PREVIOUS_DRAFT);
        String sourceText = FIRST_TEXT + "\n\n" + SECOND_TEXT;
        sectionSplitter.willAnswerRefine(
            new SplitSection("선사 시대", List.of("뗀석기"), sourceText)
        );

        sectionService.splitDraft(materialId, SplitMethod.NONE, LocalDateTime.now());

        assertThat(materialContentRepository.findAll()).singleElement()
            .extracting(MaterialContent::getDraft)
            .isEqualTo(
                List.of(
                    new DraftSection("선사 시대", List.of("뗀석기"), sourceText)
                )
            );
        assertThat(materialRepository.findById(materialId)).get().satisfies(material -> {
            assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.DRAFT);
            assertThat(material.getFailureReason()).isNull();
        });
    }

    @Covers("174:AC-4")
    @Test
    void 지운_자료의_회차_나누기를_시작하면_AI에_요청하지_않고_끝낸다() {
        Long materialId = splittingMaterial();
        materialManager.delete(MEMBER_ID, materialId, DELETED_AT);

        sectionService.splitDraft(materialId, SplitMethod.AUTO, LocalDateTime.now());

        assertThat(sectionSplitter.requests()).isEmpty();
    }

    @Covers("286:AC-5")
    @ParameterizedTest
    @EnumSource(SplitMethod.class)
    void 시작하게_된_때에_요청한_지_5분을_넘긴_회차_나누기는_AI에_요청하지_않는다(SplitMethod splitMethod) {
        Long materialId = splittingMaterial();

        sectionService.splitDraft(materialId, splitMethod, LocalDateTime.now().minusMinutes(6));

        assertThat(sectionSplitter.requests()).isEmpty();
        assertThat(materialRepository.findById(materialId)).get()
            .extracting(Material::getProcessingStatus)
            .isEqualTo(ProcessingStatus.SPLITTING);
    }

    @Covers("174:AC-5")
    @Test
    void 정제하는_중에_자료를_지우면_뒤에_끝난_정제의_결과를_버리고_처리_상태와_초안이_그대로다() throws InterruptedException {
        Long materialId = refiningMaterialWithDraft(PREVIOUS_DRAFT);
        var requested = new CountDownLatch(1);
        var release = new CountDownLatch(1);
        sectionSplitter.willAnswerRefineAfter(
            requested,
            release,
            new SplitSection("선사 시대", List.of("뗀석기"), FIRST_TEXT + "\n\n" + SECOND_TEXT)
        );

        try (ExecutorService executor = Executors.newSingleThreadExecutor()) {
            Future<?> splitting = executor
                .submit(() -> sectionService.splitDraft(materialId, SplitMethod.NONE, LocalDateTime.now()));
            try {
                assertThat(requested.await(5, TimeUnit.SECONDS)).isTrue();
                materialManager.delete(MEMBER_ID, materialId, DELETED_AT);
            } finally {
                release.countDown();
            }

            assertThat(splitting).succeedsWithin(10, TimeUnit.SECONDS);
        }

        assertThat(materialRepository.findById(materialId)).get().satisfies(material -> {
            assertThat(material.isDeleted()).isTrue();
            assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.REFINING);
        });
        assertThat(materialContentRepository.findAll()).singleElement().satisfies(content -> {
            assertThat(content.isDeleted()).isTrue();
            assertThat(content.getDraft()).isEqualTo(PREVIOUS_DRAFT);
        });
    }

    @Covers("85:AC-1")
    @Test
    void DRAFT인_자기_자료의_초안을_조회하면_자료_이름과_초안을_돌려준다() {
        Material material = materialRepository.save(
            MaterialFixture.material()
                .memberId(MEMBER_ID)
                .title("한국사 요약")
                .processingStatus(ProcessingStatus.DRAFT)
                .create()
        );
        saveDraft(material.getId());

        MaterialDraft materialDraft = sectionService.findDraft(MEMBER_ID, material.getId());

        assertThat(materialDraft.materialTitle()).isEqualTo("한국사 요약");
        assertThat(materialDraft.draft().sections()).containsExactly(
            new com.ttadak.section.domain.DraftSection("구석기 시대", List.of("뗀석기"), FIRST_TEXT),
            new com.ttadak.section.domain.DraftSection("신석기 시대", List.of("간석기"), SECOND_TEXT)
        );
    }

    @Covers("85:AC-1")
    @Test
    void 다시_나누기가_실패한_DRAFT인_자기_자료의_초안을_조회하면_앞의_초안을_돌려준다() {
        Material material = materialRepository.save(
            MaterialFixture.material()
                .memberId(MEMBER_ID)
                .processingStatus(ProcessingStatus.DRAFT)
                .failureReason(FailureReason.SPLIT_FAILED)
                .create()
        );
        saveDraft(material.getId());

        MaterialDraft materialDraft = sectionService.findDraft(MEMBER_ID, material.getId());

        assertThat(materialDraft.draft().sections()).containsExactly(
            new com.ttadak.section.domain.DraftSection("구석기 시대", List.of("뗀석기"), FIRST_TEXT),
            new com.ttadak.section.domain.DraftSection("신석기 시대", List.of("간석기"), SECOND_TEXT)
        );
    }

    @Covers("85:AC-2")
    @Test
    void FAILED인_자기_자료의_초안을_조회하면_초안이_아직_없다며_거절된다() {
        Material material = materialRepository.save(
            MaterialFixture.material()
                .memberId(MEMBER_ID)
                .processingStatus(ProcessingStatus.FAILED)
                .failureReason(FailureReason.SPLIT_FAILED)
                .create()
        );
        materialContentRepository.save(
            MaterialContentFixture.materialContent()
                .materialId(material.getId())
                .create()
        );

        assertThatThrownBy(() -> sectionService.findDraft(MEMBER_ID, material.getId()))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.MATERIAL_DRAFT_NOT_READY);
    }

    @Covers({"86:AC-1", "R-MAT-6", "R-SECTION-1"})
    @Test
    void 회원이_초안인_자기_자료에_조정한_목록을_확정하면_자료가_CONFIRMED가_되고_회차가_저장되고_자료와_회차를_돌려준다() {
        Long materialId = draftMaterial();
        ConfirmDraft confirmDraft = ConfirmDraft.of(
            materialId,
            List.of(
                ConfirmSection.of("구석기 시대", List.of("뗀석기"), FIRST_TEXT + "가".repeat(600)),
                ConfirmSection.of("신석기 시대", List.of("간석기"), SECOND_TEXT + "나".repeat(600))
            )
        );

        ConfirmedMaterial confirmedMaterial = sectionService.confirm(MEMBER_ID, confirmDraft);

        assertThat(confirmedMaterial.material().getId()).isEqualTo(materialId);
        assertThat(confirmedMaterial.material().getProcessingStatus()).isEqualTo(ProcessingStatus.CONFIRMED);
        assertThat(confirmedMaterial.sections())
            .extracting(Section::getSectionOrder, Section::getTitle)
            .containsExactly(tuple(1, "구석기 시대"), tuple(2, "신석기 시대"));
        assertThat(materialRepository.findById(materialId)).get()
            .extracting(Material::getProcessingStatus)
            .isEqualTo(ProcessingStatus.CONFIRMED);
        assertThat(sectionRepository.findAll(Sort.by("sectionOrder")))
            .extracting(Section::getMaterialId, Section::getSectionOrder, Section::getTitle)
            .containsExactly(tuple(materialId, 1, "구석기 시대"), tuple(materialId, 2, "신석기 시대"));
    }

    @Covers("289:AC-5")
    @Test
    void NUL_문자가_있는_목록을_확정하면_NUL_문자를_뺀_회차와_문장이_저장된다() {
        Long materialId = draftMaterial();
        ConfirmDraft confirmDraft = ConfirmDraft.of(
            materialId,
            List.of(
                ConfirmSection.of("구석기\0 시대", List.of("뗀\0석기"), "뗀석기를\0 썼다.")
            )
        );

        sectionService.confirm(MEMBER_ID, confirmDraft);

        assertThat(sectionRepository.findAll()).singleElement().satisfies(section -> {
            assertThat(section.getTitle()).isEqualTo("구석기 시대");
            assertThat(section.getKeywords()).containsExactly("뗀석기");
        });
        assertThat(sentenceRepository.findAll())
            .extracting(Sentence::getText)
            .containsExactly("뗀석기를 썼다.");
    }

    @Covers("86:AC-10")
    @Test
    void 규칙을_어긴_목록을_확정하면_회차가_저장되지_않고_자료의_처리_상태와_실패_이유가_그대로다() {
        Long materialId = draftMaterial(FailureReason.SPLIT_FAILED);
        ConfirmDraft confirmDraft = ConfirmDraft.of(
            materialId,
            List.of(
                ConfirmSection.of("구석기 시대", List.of("가"), "가".repeat(600)),
                ConfirmSection.of("가".repeat(31), List.of("나"), "나".repeat(600))
            )
        );

        assertThatThrownBy(() -> sectionService.confirm(MEMBER_ID, confirmDraft))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.DEFAULT_VALIDATION_FAILED);
        assertThat(sectionRepository.findAll()).isEmpty();
        assertThat(materialRepository.findById(materialId)).get().satisfies(material -> {
            assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.DRAFT);
            assertThat(material.getFailureReason()).isEqualTo(FailureReason.SPLIT_FAILED);
        });
    }

    @Covers("86:AC-13")
    @Test
    void 확정_이벤트를_받는_쪽이_실패하면_회차가_저장되지_않고_자료는_DRAFT_그대로다() {
        Long materialId = draftMaterial(null);
        ConfirmDraft confirmDraft = ConfirmDraft.of(
            materialId,
            List.of(
                ConfirmSection.of("구석기 시대", List.of("뗀석기"), FIRST_TEXT)
            )
        );
        sectionsConfirmedListener.willFailOnce();

        assertThatThrownBy(() -> sectionService.confirm(MEMBER_ID, confirmDraft))
            .isInstanceOf(IllegalStateException.class);
        assertThat(sectionRepository.findAll()).isEmpty();
        assertThat(materialRepository.findById(materialId)).get()
            .extracting(Material::getProcessingStatus)
            .isEqualTo(ProcessingStatus.DRAFT);
    }

    @Covers("93:AC-1")
    @Test
    void 확정한_자기_자료의_회차_목록을_조회하면_자료_이름과_순서대로의_회차를_돌려준다() {
        Material material = materialRepository.save(
            MaterialFixture.material()
                .memberId(MEMBER_ID)
                .title("한국사 요약")
                .processingStatus(ProcessingStatus.CONFIRMED)
                .create()
        );
        sectionRepository.saveAll(
            List.of(
                Section.confirm(material.getId(), 2, adjustedSection("신석기 시대", SECOND_TEXT)),
                Section.confirm(material.getId(), 1, adjustedSection("구석기 시대", FIRST_TEXT))
            )
        );

        MaterialSections materialSections = sectionService.findSections(MEMBER_ID, material.getId());

        assertThat(materialSections.materialTitle()).isEqualTo("한국사 요약");
        assertThat(materialSections.sections().sections())
            .extracting(SectionSummary::sectionOrder, SectionSummary::title)
            .containsExactly(tuple(1, "구석기 시대"), tuple(2, "신석기 시대"));
    }

    @Covers("166:AC-6")
    @Test
    void 연_적_없는_회차와_진행_중인_회차와_완료한_회차가_있는_자료의_회차_목록을_조회하면_회차마다_자기의_따라_쓰기_상태를_돌려준다() {
        Material material = materialRepository.save(
            MaterialFixture.material()
                .memberId(MEMBER_ID)
                .processingStatus(ProcessingStatus.CONFIRMED)
                .create()
        );
        List<Section> sections = sectionRepository.saveAll(
            List.of(
                Section.confirm(material.getId(), 1, adjustedSection("구석기 시대", FIRST_TEXT)),
                Section.confirm(material.getId(), 2, adjustedSection("신석기 시대", SECOND_TEXT)),
                Section.confirm(material.getId(), 3, adjustedSection("청동기 시대", FIRST_TEXT))
            )
        );
        Long notStartedId = sections.get(0).getId();
        Long inProgressId = sections.get(1).getId();
        Long completedId = sections.get(2).getId();
        studyRecordRepository.saveAll(
            List.of(
                StudyRecordFixture.studyRecord()
                    .memberId(MEMBER_ID)
                    .sectionId(inProgressId)
                    .create(),
                StudyRecordFixture.studyRecord()
                    .memberId(MEMBER_ID)
                    .sectionId(completedId)
                    .completedAt(LocalDateTime.of(2026, 12, 12, 10, 0))
                    .create()
            )
        );

        MaterialSections materialSections = sectionService.findSections(MEMBER_ID, material.getId());

        TypingSectionIds typingSectionIds = materialSections.typingSectionIds();
        assertThat(typingSectionIds.stepsOf(notStartedId).getFirst().status()).isEqualTo(StepStatus.NOT_STARTED);
        assertThat(typingSectionIds.stepsOf(inProgressId).getFirst().status()).isEqualTo(StepStatus.IN_PROGRESS);
        assertThat(typingSectionIds.stepsOf(completedId).getFirst().status()).isEqualTo(StepStatus.COMPLETED);
    }

    @Covers("93:AC-2")
    @Test
    void 확정하지_않은_자기_자료의_회차_목록을_조회하면_아직_확정하지_않았다며_거절된다() {
        Long materialId = draftMaterial();

        assertThatThrownBy(() -> sectionService.findSections(MEMBER_ID, materialId))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.MATERIAL_NOT_CONFIRMED);
    }

    @Covers({"149:AC-1", "R-SECTION-13"})
    @Test
    void 회원이_회차_셋의_목록을_확정하면_회차마다_문장이_저장된다() {
        Long materialId = draftMaterial();
        ConfirmDraft confirmDraft = ConfirmDraft.of(
            materialId,
            List.of(
                ConfirmSection.of("구석기 시대", List.of("뗀석기"), FIRST_TEXT),
                ConfirmSection.of("신석기 시대", List.of("간석기"), SECOND_TEXT),
                ConfirmSection.of("청동기 시대", List.of("청동기"), (THIRD_TEXT + " ").repeat(40))
            )
        );

        ConfirmedMaterial confirmedMaterial = sectionService.confirm(MEMBER_ID, confirmDraft);

        List<Long> sectionIds = confirmedMaterial.sections()
            .stream()
            .map(Section::getId)
            .toList();
        assertThat(sentenceRepository.findAll())
            .extracting(Sentence::getSectionId)
            .containsOnlyElementsOf(sectionIds)
            .containsAll(sectionIds);
    }

    @Covers("149:AC-14")
    @Test
    void 문장을_저장하지_못하면_확정이_실패하고_회차와_문장이_저장되지_않고_자료는_DRAFT_그대로다() {
        Long materialId = draftMaterial();
        ConfirmDraft confirmDraft = ConfirmDraft.of(
            materialId,
            List.of(
                ConfirmSection.of("긴 줄", List.of("가"), "가".repeat(1501))
            )
        );

        assertThatThrownBy(() -> sectionService.confirm(MEMBER_ID, confirmDraft))
            .isInstanceOf(DataIntegrityViolationException.class);
        assertThat(sectionRepository.findAll()).isEmpty();
        assertThat(sentenceRepository.findAll()).isEmpty();
        assertThat(materialRepository.findById(materialId)).get()
            .extracting(Material::getProcessingStatus)
            .isEqualTo(ProcessingStatus.DRAFT);
    }

    private static com.ttadak.section.domain.DraftSection adjustedSection(String title, String content) {
        return com.ttadak.section.domain.DraftSection.adjusted(title, List.of("석기"), content);
    }

    private Long draftMaterial() {
        return draftMaterial(null);
    }

    private Long draftMaterial(FailureReason failureReason) {
        Material material = materialRepository.save(
            MaterialFixture.material()
                .memberId(MEMBER_ID)
                .processingStatus(ProcessingStatus.DRAFT)
                .failureReason(failureReason)
                .create()
        );
        saveDraft(material.getId());

        return material.getId();
    }

    private void saveDraft(Long materialId) {
        materialContentRepository.save(
            MaterialContentFixture.materialContent()
                .materialId(materialId)
                .content(List.of(new FileText(1, FIRST_TEXT), new FileText(2, SECOND_TEXT)))
                .draft(
                    List.of(
                        new DraftSection("구석기 시대", List.of("뗀석기"), FIRST_TEXT),
                        new DraftSection("신석기 시대", List.of("간석기"), SECOND_TEXT)
                    )
                )
                .create()
        );
    }

    private Long splittingMaterial() {
        return splittingMaterialWithDraft(null);
    }

    private Long splittingMaterialWithDraft(List<DraftSection> draft) {
        return materialWithDraft(ProcessingStatus.SPLITTING, draft);
    }

    private Long refiningMaterialWithDraft(List<DraftSection> draft) {
        return materialWithDraft(ProcessingStatus.REFINING, draft);
    }

    private Long materialWithDraft(ProcessingStatus processingStatus, List<DraftSection> draft) {
        Material material = materialRepository.save(MaterialFixture.material().create());
        materialContentRepository.save(
            MaterialContentFixture.materialContent()
                .materialId(material.getId())
                .content(List.of(new FileText(1, FIRST_TEXT), new FileText(2, SECOND_TEXT)))
                .draft(draft)
                .create()
        );
        jdbcTemplate.update(
            "UPDATE material SET processing_status = ? WHERE id = ?",
            processingStatus.name(),
            material.getId()
        );

        return material.getId();
    }

}
