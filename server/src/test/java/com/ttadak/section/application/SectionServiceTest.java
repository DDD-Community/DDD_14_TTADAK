package com.ttadak.section.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.material.domain.DraftSection;
import com.ttadak.material.domain.FailureReason;
import com.ttadak.material.domain.FileText;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.MaterialContent;
import com.ttadak.material.domain.ProcessingStatus;
import com.ttadak.material.fixture.MaterialContentFixture;
import com.ttadak.material.fixture.MaterialFixture;
import com.ttadak.material.infrastructure.MaterialContentRepository;
import com.ttadak.material.infrastructure.MaterialRepository;
import com.ttadak.section.application.dto.MaterialDraft;
import com.ttadak.section.implement.SplitSection;
import com.ttadak.shared.Covers;
import com.ttadak.shared.FakeSectionSplitter;
import com.ttadak.shared.IntegrationTest;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

@RequiredArgsConstructor
@IntegrationTest
class SectionServiceTest {

    private static final String FIRST_TEXT = "구석기 시대에는 뗀석기를 썼다.";
    private static final String SECOND_TEXT = "신석기 시대에는 간석기를 썼다.";
    private static final Long MEMBER_ID = 1L;

    private final SectionService sectionService;
    private final MaterialRepository materialRepository;
    private final MaterialContentRepository materialContentRepository;
    private final FakeSectionSplitter sectionSplitter;
    private final JdbcTemplate jdbcTemplate;

    @BeforeEach
    void clearSectionSplitter() {
        sectionSplitter.clear();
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

        sectionService.splitDraft(materialId);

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

        sectionService.splitDraft(materialId);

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

        sectionService.splitDraft(materialId);

        assertThat(sectionSplitter.transactionActives()).containsExactly(false);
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
        Material material = materialRepository.save(MaterialFixture.material().create());
        materialContentRepository.save(
            MaterialContentFixture.materialContent()
                .materialId(material.getId())
                .content(List.of(new FileText(1, FIRST_TEXT), new FileText(2, SECOND_TEXT)))
                .create()
        );
        jdbcTemplate.update("UPDATE material SET processing_status = 'SPLITTING' WHERE id = ?", material.getId());

        return material.getId();
    }

}
