package com.ttadak.section.listener;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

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
import com.ttadak.section.application.SectionService;
import com.ttadak.section.domain.ResplitStartedEvent;
import com.ttadak.section.domain.SplitMethod;
import com.ttadak.section.implement.DraftManager;
import com.ttadak.section.implement.SplitSection;
import com.ttadak.shared.AsyncIntegrationTest;
import com.ttadak.shared.Covers;
import com.ttadak.shared.FakeSectionSplitter;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@RequiredArgsConstructor
@AsyncIntegrationTest
class ResplitStartedListenerTest {

    private static final long MEMBER_ID = 1L;
    private static final String FIRST_TEXT = "구석기 시대에는 뗀석기를 썼다.";
    private static final String SECOND_TEXT = "신석기 시대에는 간석기를 썼다.";
    private static final List<DraftSection> PREVIOUS_DRAFT = List.of(
        new DraftSection("구석기 시대", List.of("뗀석기"), FIRST_TEXT),
        new DraftSection("신석기 시대", List.of("간석기"), SECOND_TEXT)
    );

    private final DraftManager draftManager;
    private final MaterialRepository materialRepository;
    private final MaterialContentRepository materialContentRepository;
    private final FakeSectionSplitter sectionSplitter;

    @BeforeEach
    void clearSectionSplitter() {
        sectionSplitter.clear();
    }

    @Covers("84:AC-4")
    @Test
    void 다시_나누기를_시작한_트랜잭션이_커밋되면_요청한_나누기_방식으로_나눠_초안이_바뀌고_DRAFT가_된다() {
        String sourceText = FIRST_TEXT + "\n\n" + SECOND_TEXT;
        Long materialId = draftMaterial(null, PREVIOUS_DRAFT);
        sectionSplitter.willAnswerRefine(new SplitSection("선사 시대", List.of("뗀석기"), sourceText));

        draftManager.startResplit(MEMBER_ID, materialId, SplitMethod.NONE);

        await().atMost(Duration.ofSeconds(5))
            .untilAsserted(
                () -> assertThat(materialContentRepository.findAll()).singleElement()
                    .extracting(MaterialContent::getDraft)
                    .isEqualTo(List.of(new DraftSection("선사 시대", List.of("뗀석기"), sourceText)))
            );
        assertThat(materialRepository.findById(materialId)).get()
            .extracting(Material::getProcessingStatus)
            .isEqualTo(ProcessingStatus.DRAFT);
        assertThat(sectionSplitter.transactionActives()).containsExactly(false);
    }

    @Covers("84:AC-1")
    @Test
    void 나누지_않고_다시_나누기를_요청한_직후에는_REFINING이고_실패_이유가_없고_초안이_그대로다() {
        String sourceText = FIRST_TEXT + "\n\n" + SECOND_TEXT;
        Long materialId = draftMaterial(FailureReason.SPLIT_FAILED, PREVIOUS_DRAFT);
        CountDownLatch release = new CountDownLatch(1);
        sectionSplitter.willAnswerRefineAfter(release, new SplitSection("선사 시대", List.of("뗀석기"), sourceText));

        draftManager.startResplit(MEMBER_ID, materialId, SplitMethod.NONE);

        await().atMost(Duration.ofSeconds(5))
            .untilAsserted(() -> assertThat(sectionSplitter.requests()).hasSize(1));
        assertThat(materialRepository.findById(materialId)).get().satisfies(material -> {
            assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.REFINING);
            assertThat(material.getFailureReason()).isNull();
        });
        assertThat(materialContentRepository.findAll()).singleElement()
            .extracting(MaterialContent::getDraft)
            .isEqualTo(PREVIOUS_DRAFT);
        release.countDown();
        await().atMost(Duration.ofSeconds(5))
            .untilAsserted(
                () -> assertThat(materialRepository.findById(materialId)).get()
                    .extracting(Material::getProcessingStatus)
                    .isEqualTo(ProcessingStatus.DRAFT)
            );
    }

    @Covers("286:AC-5")
    @Test
    void 이벤트가_담은_요청한_시각으로_회차_나누기를_시작한다() {
        SectionService sectionService = mock(SectionService.class);
        LocalDateTime requestedAt = LocalDateTime.of(2026, 12, 18, 12, 0, 0);

        new ResplitStartedListener(sectionService)
            .splitDraft(new ResplitStartedEvent(1L, SplitMethod.NONE, requestedAt));

        verify(sectionService).splitDraft(1L, SplitMethod.NONE, requestedAt);
    }

    private Long draftMaterial(FailureReason failureReason, List<DraftSection> draft) {
        Material material = materialRepository.save(
            MaterialFixture.material()
                .memberId(MEMBER_ID)
                .processingStatus(ProcessingStatus.DRAFT)
                .failureReason(failureReason)
                .create()
        );
        materialContentRepository.save(
            MaterialContentFixture.materialContent()
                .materialId(material.getId())
                .content(List.of(new FileText(1, FIRST_TEXT), new FileText(2, SECOND_TEXT)))
                .draft(draft)
                .create()
        );

        return material.getId();
    }

}
