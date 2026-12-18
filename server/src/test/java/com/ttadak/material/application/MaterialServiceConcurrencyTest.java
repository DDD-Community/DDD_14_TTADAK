package com.ttadak.material.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.material.domain.DraftSection;
import com.ttadak.material.domain.FileText;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.ProcessingStatus;
import com.ttadak.material.fixture.MaterialContentFixture;
import com.ttadak.material.fixture.MaterialFixture;
import com.ttadak.material.infrastructure.MaterialContentRepository;
import com.ttadak.material.infrastructure.MaterialRepository;
import com.ttadak.section.application.SectionService;
import com.ttadak.section.application.dto.ConfirmDraft;
import com.ttadak.section.application.dto.ConfirmDraft.ConfirmSection;
import com.ttadak.section.domain.Section;
import com.ttadak.section.domain.Sentence;
import com.ttadak.section.domain.SplitMethod;
import com.ttadak.section.implement.SplitSection;
import com.ttadak.section.infrastructure.SectionRepository;
import com.ttadak.section.infrastructure.SentenceRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.FakeSectionSplitter;
import com.ttadak.shared.FakeSectionsConfirmedListener;
import com.ttadak.shared.FakeSectionsDeletedListener;
import com.ttadak.shared.IntegrationTest;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.time.LocalDateTime;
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

@RequiredArgsConstructor
@IntegrationTest
class MaterialServiceConcurrencyTest {

    private static final Long MEMBER_ID = 1L;
    private static final String FIRST_TEXT = "구석기 시대에는 뗀석기를 썼다.";
    private static final String SECOND_TEXT = "신석기 시대에는 간석기를 썼다.";

    private final MaterialService materialService;
    private final SectionService sectionService;
    private final MaterialRepository materialRepository;
    private final MaterialContentRepository materialContentRepository;
    private final SectionRepository sectionRepository;
    private final SentenceRepository sentenceRepository;
    private final FakeSectionSplitter sectionSplitter;
    private final FakeSectionsConfirmedListener sectionsConfirmedListener;
    private final FakeSectionsDeletedListener sectionsDeletedListener;

    @BeforeEach
    void clearFakes() {
        sectionSplitter.clear();
        sectionsConfirmedListener.clear();
        sectionsDeletedListener.clear();
    }

    @Covers("174:AC-8")
    @Test
    void 같은_자료의_확정과_삭제가_동시에_오면_삭제는_성공하고_자료는_삭제_상태이고_삭제_상태가_아닌_회차와_문장이_남지_않는다() throws InterruptedException {
        Long materialId = materialWithContent(ProcessingStatus.DRAFT);
        ConfirmDraft confirmDraft = ConfirmDraft.of(
            materialId,
            List.of(
                ConfirmSection.of("구석기 시대", List.of("뗀석기"), FIRST_TEXT + "가".repeat(600)),
                ConfirmSection.of("신석기 시대", List.of("간석기"), SECOND_TEXT + "나".repeat(600))
            )
        );
        var start = new CountDownLatch(1);
        var done = new CountDownLatch(2);
        Queue<ErrorCode> confirmFailures = new ConcurrentLinkedQueue<>();
        Queue<Throwable> unexpected = new ConcurrentLinkedQueue<>();

        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            executor.submit(() -> {
                try {
                    start.await();
                    sectionService.confirm(MEMBER_ID, confirmDraft);
                } catch (CustomException ex) {
                    confirmFailures.add(ex.getErrorCode());
                } catch (Throwable ex) {
                    unexpected.add(ex);
                } finally {
                    done.countDown();
                }
            });
            executor.submit(() -> {
                try {
                    start.await();
                    materialService.delete(MEMBER_ID, materialId);
                } catch (Throwable ex) {
                    unexpected.add(ex);
                } finally {
                    done.countDown();
                }
            });
            start.countDown();
            assertThat(done.await(10, TimeUnit.SECONDS)).isTrue();
        }

        assertThat(unexpected).isEmpty();
        assertThat(confirmFailures).allMatch(errorCode -> errorCode == ErrorCode.DEFAULT_NOT_FOUND);
        assertThat(materialRepository.findById(materialId).orElseThrow().isDeleted()).isTrue();
        assertThat(sectionRepository.findAll()).allMatch(Section::isDeleted);
        assertThat(sentenceRepository.findAll()).allMatch(Sentence::isDeleted);
    }

    @Covers("174:AC-9")
    @Test
    void 같은_자료의_삭제와_회차_나누기의_결과_저장이_동시에_오면_둘_다_오류가_없고_자료와_자료_본문은_삭제_상태다() throws InterruptedException {
        Long materialId = materialWithContent(ProcessingStatus.SPLITTING);
        sectionSplitter.willAnswer(
            List.of(
                new SplitSection("구석기 시대", List.of("뗀석기"), FIRST_TEXT),
                new SplitSection("신석기 시대", List.of("간석기"), SECOND_TEXT)
            )
        );
        var start = new CountDownLatch(1);
        var done = new CountDownLatch(2);
        Queue<Throwable> unexpected = new ConcurrentLinkedQueue<>();

        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            executor.submit(() -> {
                try {
                    start.await();
                    sectionService.splitDraft(materialId, SplitMethod.AUTO, LocalDateTime.now());
                } catch (Throwable ex) {
                    unexpected.add(ex);
                } finally {
                    done.countDown();
                }
            });
            executor.submit(() -> {
                try {
                    start.await();
                    materialService.delete(MEMBER_ID, materialId);
                } catch (Throwable ex) {
                    unexpected.add(ex);
                } finally {
                    done.countDown();
                }
            });
            start.countDown();
            assertThat(done.await(10, TimeUnit.SECONDS)).isTrue();
        }

        assertThat(unexpected).isEmpty();
        assertThat(materialRepository.findById(materialId).orElseThrow().isDeleted()).isTrue();
        assertThat(materialContentRepository.findAll()).singleElement()
            .matches(materialContent -> materialContent.isDeleted());
    }

    private Long materialWithContent(ProcessingStatus processingStatus) {
        Material material = materialRepository.save(
            MaterialFixture.material()
                .memberId(MEMBER_ID)
                .processingStatus(processingStatus)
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
