package com.ttadak.section.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.material.application.MaterialService;
import com.ttadak.material.application.dto.RenameMaterial;
import com.ttadak.material.domain.DraftSection;
import com.ttadak.material.domain.FileText;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.ProcessingStatus;
import com.ttadak.material.fixture.MaterialContentFixture;
import com.ttadak.material.fixture.MaterialFixture;
import com.ttadak.material.infrastructure.MaterialContentRepository;
import com.ttadak.material.infrastructure.MaterialRepository;
import com.ttadak.section.application.dto.ConfirmDraft;
import com.ttadak.section.application.dto.ConfirmDraft.ConfirmSection;
import com.ttadak.section.application.dto.ResplitDraft;
import com.ttadak.section.domain.Section;
import com.ttadak.section.domain.SplitMethod;
import com.ttadak.section.implement.SplitSection;
import com.ttadak.section.infrastructure.SectionRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.FakeSectionSplitter;
import com.ttadak.shared.FakeSectionsConfirmedListener;
import com.ttadak.shared.IntegrationTest;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

@RequiredArgsConstructor
@IntegrationTest
class SectionServiceConcurrencyTest {

    private static final int REQUEST_COUNT = 5;
    private static final int RACE_ROUND_COUNT = 20;
    private static final Long MEMBER_ID = 1L;
    private static final String FIRST_TEXT = "구석기 시대에는 뗀석기를 썼다.";
    private static final String SECOND_TEXT = "신석기 시대에는 간석기를 썼다.";

    private final SectionService sectionService;
    private final MaterialService materialService;
    private final MaterialRepository materialRepository;
    private final MaterialContentRepository materialContentRepository;
    private final SectionRepository sectionRepository;
    private final FakeSectionSplitter sectionSplitter;
    private final FakeSectionsConfirmedListener sectionsConfirmedListener;

    @BeforeEach
    void clearFakes() {
        sectionSplitter.clear();
        sectionsConfirmedListener.clear();
    }

    @Covers({"86:AC-14", "R-SECTION-1"})
    @Test
    void 같은_자료를_동시에_확정하면_하나만_성공하고_나머지는_거절되고_회차는_한_벌만_저장된다() throws InterruptedException {
        Long materialId = draftMaterial();
        ConfirmDraft confirmDraft = confirmDraft(materialId);
        var start = new CountDownLatch(1);
        var done = new CountDownLatch(REQUEST_COUNT);
        Queue<Long> succeeded = new ConcurrentLinkedQueue<>();
        Queue<ErrorCode> failures = new ConcurrentLinkedQueue<>();
        Queue<Throwable> unexpected = new ConcurrentLinkedQueue<>();

        try (ExecutorService executor = Executors.newFixedThreadPool(REQUEST_COUNT)) {
            for (int i = 0; i < REQUEST_COUNT; i++) {
                executor.submit(() -> {
                    try {
                        start.await();
                        sectionService.confirm(MEMBER_ID, confirmDraft);
                        succeeded.add(materialId);
                    } catch (CustomException ex) {
                        failures.add(ex.getErrorCode());
                    } catch (Throwable ex) {
                        unexpected.add(ex);
                    } finally {
                        done.countDown();
                    }
                });
            }
            start.countDown();
            assertThat(done.await(10, TimeUnit.SECONDS)).isTrue();
        }

        assertThat(unexpected).isEmpty();
        assertThat(succeeded).hasSize(1);
        assertThat(failures).hasSize(REQUEST_COUNT - 1).containsOnly(ErrorCode.MATERIAL_NOT_DRAFT);
        assertThat(sectionRepository.findAll(Sort.by("sectionOrder")))
            .extracting(Section::getSectionOrder)
            .containsExactly(1, 2);
    }

    @Covers({"86:AC-15", "R-MAT-6"})
    @Test
    void 같은_자료의_확정과_다시_나누기가_동시에_오면_먼저_처리된_요청만_성공한다() throws InterruptedException {
        Long materialId = draftMaterial();
        ConfirmDraft confirmDraft = confirmDraft(materialId);
        ResplitDraft resplitDraft = ResplitDraft.of(materialId, SplitMethod.NONE);
        var release = new CountDownLatch(1);
        sectionSplitter.willAnswerRefineAfter(
            release,
            new SplitSection("선사 시대", List.of("뗀석기"), FIRST_TEXT + "\n\n" + SECOND_TEXT)
        );
        var start = new CountDownLatch(1);
        var confirmDone = new CountDownLatch(1);
        var resplitDone = new CountDownLatch(1);
        Queue<String> succeeded = new ConcurrentLinkedQueue<>();
        Queue<ErrorCode> confirmFailures = new ConcurrentLinkedQueue<>();
        Queue<ErrorCode> resplitFailures = new ConcurrentLinkedQueue<>();
        Queue<Throwable> unexpected = new ConcurrentLinkedQueue<>();

        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            executor.submit(() -> {
                try {
                    start.await();
                    sectionService.confirm(MEMBER_ID, confirmDraft);
                    succeeded.add("confirm");
                } catch (CustomException ex) {
                    confirmFailures.add(ex.getErrorCode());
                } catch (Throwable ex) {
                    unexpected.add(ex);
                } finally {
                    confirmDone.countDown();
                }
            });
            // 다시 나누기는 커밋한 뒤에 같은 스레드에서 초안을 만들다가, fake AI가 응답을 붙잡아 REFINING에 머문다.
            executor.submit(() -> {
                try {
                    start.await();
                    sectionService.resplit(MEMBER_ID, resplitDraft);
                    succeeded.add("resplit");
                } catch (CustomException ex) {
                    resplitFailures.add(ex.getErrorCode());
                } catch (Throwable ex) {
                    unexpected.add(ex);
                } finally {
                    resplitDone.countDown();
                }
            });
            start.countDown();

            try {
                assertThat(confirmDone.await(10, TimeUnit.SECONDS)).isTrue();

                if (confirmFailures.isEmpty()) {
                    assertThat(resplitDone.await(10, TimeUnit.SECONDS)).isTrue();
                    assertThat(resplitFailures).containsExactly(ErrorCode.MATERIAL_NOT_SPLITTABLE);
                    assertThat(processingStatusOf(materialId)).isEqualTo(ProcessingStatus.CONFIRMED);
                    assertThat(sectionRepository.findAll(Sort.by("sectionOrder")))
                        .extracting(Section::getSectionOrder)
                        .containsExactly(1, 2);
                    assertThat(sectionSplitter.requests()).isEmpty();
                } else {
                    assertThat(confirmFailures).containsExactly(ErrorCode.MATERIAL_NOT_DRAFT);
                    assertThat(processingStatusOf(materialId)).isEqualTo(ProcessingStatus.REFINING);
                    assertThat(sectionRepository.findAll()).isEmpty();
                }
            } finally {
                release.countDown();
            }
            assertThat(resplitDone.await(10, TimeUnit.SECONDS)).isTrue();
        }

        assertThat(unexpected).isEmpty();
        assertThat(succeeded).hasSize(1);
    }

    @Covers({"173:AC-7", "R-MAT-6"})
    @Test
    void 같은_자료의_이름_바꾸기와_확정이_동시에_오면_둘_다_성공하고_확정한_자료의_이름이_바뀐다() throws InterruptedException {
        for (int round = 0; round < RACE_ROUND_COUNT; round++) {
            Long materialId = draftMaterial();
            ConfirmDraft confirmDraft = confirmDraft(materialId);
            RenameMaterial renameMaterial = RenameMaterial.of(materialId, "한국사 총정리");
            var start = new CountDownLatch(1);
            var done = new CountDownLatch(2);
            Queue<Throwable> failures = new ConcurrentLinkedQueue<>();

            try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
                executor.submit(() -> {
                    try {
                        start.await();
                        materialService.rename(MEMBER_ID, renameMaterial);
                    } catch (Throwable ex) {
                        failures.add(ex);
                    } finally {
                        done.countDown();
                    }
                });
                executor.submit(() -> {
                    try {
                        start.await();
                        sectionService.confirm(MEMBER_ID, confirmDraft);
                    } catch (Throwable ex) {
                        failures.add(ex);
                    } finally {
                        done.countDown();
                    }
                });
                start.countDown();
                assertThat(done.await(10, TimeUnit.SECONDS)).isTrue();
            }

            assertThat(failures).isEmpty();
            Material saved = materialRepository.findById(materialId).orElseThrow();
            assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.CONFIRMED);
            assertThat(saved.getTitle()).isEqualTo("한국사 총정리");
        }
    }

    private ProcessingStatus processingStatusOf(Long materialId) {
        return materialRepository.findById(materialId)
            .orElseThrow()
            .getProcessingStatus();
    }

    private ConfirmDraft confirmDraft(Long materialId) {
        return ConfirmDraft.of(
            materialId,
            List.of(
                ConfirmSection.of("구석기 시대", List.of("뗀석기"), FIRST_TEXT + "가".repeat(600)),
                ConfirmSection.of("신석기 시대", List.of("간석기"), SECOND_TEXT + "나".repeat(600))
            )
        );
    }

    private Long draftMaterial() {
        Material material = materialRepository.save(
            MaterialFixture.material()
                .memberId(MEMBER_ID)
                .processingStatus(ProcessingStatus.DRAFT)
                .create()
        );
        materialContentRepository.save(
            MaterialContentFixture.materialContent()
                .materialId(material.getId())
                .content(List.of(new FileText(1, FIRST_TEXT), new FileText(2, SECOND_TEXT)))
                .draft(List.of(new DraftSection("선사 시대", List.of("뗀석기"), FIRST_TEXT + "\n\n" + SECOND_TEXT)))
                .create()
        );

        return material.getId();
    }

}
