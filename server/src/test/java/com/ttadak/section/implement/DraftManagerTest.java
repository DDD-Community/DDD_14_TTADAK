package com.ttadak.section.implement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.awaitility.Awaitility.await;

import com.ttadak.material.domain.DraftSection;
import com.ttadak.material.domain.FailureReason;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.MaterialContent;
import com.ttadak.material.domain.ProcessingStatus;
import com.ttadak.material.fixture.MaterialContentFixture;
import com.ttadak.material.fixture.MaterialFixture;
import com.ttadak.material.implement.MaterialManager;
import com.ttadak.material.infrastructure.MaterialContentRepository;
import com.ttadak.material.infrastructure.MaterialRepository;
import com.ttadak.section.domain.Draft;
import com.ttadak.section.domain.ResplitStartedEvent;
import com.ttadak.section.domain.SplitMethod;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.transaction.support.TransactionTemplate;

@RequiredArgsConstructor
@IntegrationTest
@RecordApplicationEvents
class DraftManagerTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 8, 12, 0, 0);
    private static final long MEMBER_ID = 1L;
    private static final List<DraftSection> DRAFT = List.of(
        new DraftSection("선사 시대", List.of("뗀석기"), "구석기 시대 사람들은 뗀석기를 쓰며...")
    );

    private final DraftManager draftManager;
    private final MaterialManager materialManager;
    private final MaterialRepository materialRepository;
    private final MaterialContentRepository materialContentRepository;
    private final JdbcTemplate jdbcTemplate;
    private final TransactionTemplate transactionTemplate;

    @Covers({"84:AC-1", "286:AC-4"})
    @ParameterizedTest(name = "{0}이면 {1}")
    @CsvSource({
        "AUTO, SPLITTING",
        "NONE, REFINING"
    })
    void 회원이_초안이_있는_자료를_다시_나누면_나누기_방식에_맞는_처리_상태가_되고_자료와_나누기_방식과_요청한_시각을_담은_다시_나누기_이벤트가_나간다(
        SplitMethod splitMethod,
        ProcessingStatus expectedStatus,
        ApplicationEvents events
    ) {
        Material material = materialRepository.save(
            MaterialFixture.material()
                .memberId(MEMBER_ID)
                .processingStatus(ProcessingStatus.DRAFT)
                .create()
        );

        LocalDateTime before = LocalDateTime.now();

        Material resplit = draftManager.startResplit(MEMBER_ID, material.getId(), splitMethod);

        LocalDateTime after = LocalDateTime.now();
        assertThat(resplit.getProcessingStatus()).isEqualTo(expectedStatus);
        assertThat(events.stream(ResplitStartedEvent.class)).singleElement().satisfies(event -> {
            assertThat(event.materialId()).isEqualTo(material.getId());
            assertThat(event.splitMethod()).isEqualTo(splitMethod);
            assertThat(event.requestedAt()).isBetween(before, after);
        });
    }

    @Covers("84:AC-3")
    @Test
    void 다른_회원의_자료는_다시_나누지_못하고_다시_나누기_이벤트가_나가지_않는다(ApplicationEvents events) {
        Material material = materialRepository.save(
            MaterialFixture.material()
                .memberId(2L)
                .processingStatus(ProcessingStatus.DRAFT)
                .create()
        );

        assertThatThrownBy(() -> draftManager.startResplit(MEMBER_ID, material.getId(), SplitMethod.AUTO))
            .isInstanceOf(CustomException.class)
            .extracting(ex -> ((CustomException) ex).getErrorCode())
            .isEqualTo(ErrorCode.DEFAULT_NOT_FOUND);
        assertThat(events.stream(ResplitStartedEvent.class)).isEmpty();
    }

    @Covers("84:AC-2")
    @Test
    void 다시_나눌_수_없는_자료를_다시_나누면_거절되고_다시_나누기_이벤트가_나가지_않는다(ApplicationEvents events) {
        Material material = materialRepository.save(
            MaterialFixture.material()
                .memberId(MEMBER_ID)
                .processingStatus(ProcessingStatus.SPLITTING)
                .create()
        );

        assertThatThrownBy(() -> draftManager.startResplit(MEMBER_ID, material.getId(), SplitMethod.AUTO))
            .isInstanceOf(CustomException.class)
            .extracting(ex -> ((CustomException) ex).getErrorCode())
            .isEqualTo(ErrorCode.MATERIAL_NOT_SPLITTABLE);
        assertThat(events.stream(ResplitStartedEvent.class)).isEmpty();
    }

    @Covers({"86:AC-1", "R-MAT-6", "R-MAT-7"})
    @Test
    void 회원이_다시_나누기가_실패한_초안의_자료를_확정하면_CONFIRMED가_되고_실패_이유가_없고_초안은_그대로다() {
        Material material = materialRepository.save(
            MaterialFixture.material()
                .memberId(MEMBER_ID)
                .processingStatus(ProcessingStatus.DRAFT)
                .failureReason(FailureReason.SPLIT_FAILED)
                .create()
        );
        materialContentRepository.save(
            MaterialContentFixture.materialContent()
                .materialId(material.getId())
                .draft(DRAFT)
                .create()
        );

        draftManager.confirm(MEMBER_ID, material.getId());

        assertThat(materialRepository.findById(material.getId())).get().satisfies(confirmed -> {
            assertThat(confirmed.getProcessingStatus()).isEqualTo(ProcessingStatus.CONFIRMED);
            assertThat(confirmed.getFailureReason()).isNull();
        });
        assertThat(materialContentRepository.findAll()).singleElement()
            .extracting(MaterialContent::getDraft)
            .isEqualTo(DRAFT);
    }

    @Covers("86:AC-12")
    @Test
    void 다른_회원의_자료는_확정하지_못하고_처리_상태가_그대로다() {
        Material material = materialRepository.save(
            MaterialFixture.material()
                .memberId(2L)
                .processingStatus(ProcessingStatus.DRAFT)
                .create()
        );

        assertThatThrownBy(() -> draftManager.confirm(MEMBER_ID, material.getId()))
            .isInstanceOf(CustomException.class)
            .extracting(ex -> ((CustomException) ex).getErrorCode())
            .isEqualTo(ErrorCode.DEFAULT_NOT_FOUND);
        assertThat(materialRepository.findById(material.getId())).get()
            .extracting(Material::getProcessingStatus)
            .isEqualTo(ProcessingStatus.DRAFT);
    }

    @Covers({"84:AC-6", "R-SECTION-7"})
    @Test
    void 앞의_초안이_있는_자료의_회차_나누기가_실패하면_초안이_그대로이고_DRAFT와_SPLIT_FAILED가_된다() {
        Long materialId = splittingMaterialWithDraftUpdatedAt(NOW, DRAFT);

        draftManager.fail(materialId, LocalDateTime.now());

        assertThat(materialRepository.findById(materialId)).get().satisfies(material -> {
            assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.DRAFT);
            assertThat(material.getFailureReason()).isEqualTo(FailureReason.SPLIT_FAILED);
        });
        assertThat(materialContentRepository.findAll()).singleElement()
            .extracting(MaterialContent::getDraft)
            .isEqualTo(DRAFT);
    }

    @Covers({"82:AC-14", "R-MAT-6"})
    @ParameterizedTest(name = "SPLITTING이 된 지 {0}초")
    @ValueSource(ints = {299, 300})
    void SPLITTING이_된_지_5분이_지나지_않았으면_그대로_SPLITTING이다(int elapsedSeconds) {
        Long materialId = splittingMaterialUpdatedAt(NOW.minusSeconds(elapsedSeconds));

        draftManager.failStuckSplits(NOW);

        assertThat(materialRepository.findById(materialId)).get()
            .extracting(Material::getProcessingStatus)
            .isEqualTo(ProcessingStatus.SPLITTING);
    }

    @Covers({"82:AC-14", "R-MAT-6", "R-MAT-7"})
    @Test
    void SPLITTING이_된_지_5분_1초가_지나면_FAILED와_SPLIT_FAILED가_된다() {
        Long materialId = splittingMaterialUpdatedAt(NOW.minusSeconds(301));

        draftManager.failStuckSplits(NOW);

        assertThat(materialRepository.findById(materialId)).get().satisfies(material -> {
            assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
            assertThat(material.getFailureReason()).isEqualTo(FailureReason.SPLIT_FAILED);
        });
    }

    @Covers({"84:AC-13", "R-MAT-6"})
    @ParameterizedTest(name = "SPLITTING이 된 지 {0}초")
    @ValueSource(ints = {299, 300})
    void 앞의_초안이_있는_자료는_SPLITTING이_된_지_5분이_지나지_않았으면_그대로_SPLITTING이다(int elapsedSeconds) {
        Long materialId = splittingMaterialWithDraftUpdatedAt(NOW.minusSeconds(elapsedSeconds), DRAFT);

        draftManager.failStuckSplits(NOW);

        assertThat(materialRepository.findById(materialId)).get()
            .extracting(Material::getProcessingStatus)
            .isEqualTo(ProcessingStatus.SPLITTING);
    }

    @Covers({"84:AC-13", "R-SECTION-7", "R-MAT-6", "R-MAT-7"})
    @Test
    void 앞의_초안이_있는_자료는_SPLITTING이_된_지_5분_1초가_지나면_초안이_그대로이고_DRAFT와_SPLIT_FAILED가_된다() {
        Long materialId = splittingMaterialWithDraftUpdatedAt(NOW.minusSeconds(301), DRAFT);

        draftManager.failStuckSplits(NOW);

        assertThat(materialRepository.findById(materialId)).get().satisfies(material -> {
            assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.DRAFT);
            assertThat(material.getFailureReason()).isEqualTo(FailureReason.SPLIT_FAILED);
        });
        assertThat(materialContentRepository.findAll()).singleElement()
            .extracting(MaterialContent::getDraft)
            .isEqualTo(DRAFT);
    }

    @Covers({"84:AC-13", "R-MAT-6"})
    @Test
    void 앞의_초안이_있는_자료는_REFINING이_된_지_5분이면_그대로_REFINING이다() {
        Long materialId = refiningMaterialWithDraftUpdatedAt(NOW.minusSeconds(300), DRAFT);

        draftManager.failStuckSplits(NOW);

        assertThat(materialRepository.findById(materialId)).get()
            .extracting(Material::getProcessingStatus)
            .isEqualTo(ProcessingStatus.REFINING);
    }

    @Covers({"84:AC-13", "R-SECTION-7", "R-MAT-6", "R-MAT-7"})
    @Test
    void 앞의_초안이_있는_자료는_REFINING이_된_지_5분_1초가_지나면_초안이_그대로이고_DRAFT와_SPLIT_FAILED가_된다() {
        Long materialId = refiningMaterialWithDraftUpdatedAt(NOW.minusSeconds(301), DRAFT);

        draftManager.failStuckSplits(NOW);

        assertThat(materialRepository.findById(materialId)).get().satisfies(material -> {
            assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.DRAFT);
            assertThat(material.getFailureReason()).isEqualTo(FailureReason.SPLIT_FAILED);
        });
        assertThat(materialContentRepository.findAll()).singleElement()
            .extracting(MaterialContent::getDraft)
            .isEqualTo(DRAFT);
    }

    @Covers("82:AC-14")
    @Test
    void SPLITTING이_아닌_자료는_바뀐_지_5분이_넘어도_그대로다() {
        Long materialId = splittingMaterialUpdatedAt(NOW.minusMinutes(10));
        jdbcTemplate.update("UPDATE material SET processing_status = 'EXTRACTING' WHERE id = ?", materialId);

        draftManager.failStuckSplits(NOW);

        assertThat(materialRepository.findById(materialId)).get()
            .extracting(Material::getProcessingStatus)
            .isEqualTo(ProcessingStatus.EXTRACTING);
    }

    @Covers("82:AC-14")
    @Test
    void 지워진_자료는_SPLITTING이_된_지_5분이_넘어도_그대로다() {
        Long materialId = splittingMaterialUpdatedAt(NOW.minusMinutes(10));
        jdbcTemplate.update("UPDATE material SET status = 'DELETED' WHERE id = ?", materialId);

        draftManager.failStuckSplits(NOW);

        assertThat(materialRepository.findById(materialId)).get()
            .extracting(Material::getProcessingStatus)
            .isEqualTo(ProcessingStatus.SPLITTING);
    }

    @Covers("174:AC-5")
    @Test
    void 회차를_나누는_중에_지운_자료의_회차_나누기가_성공으로_끝나면_결과를_버리고_초안과_처리_상태가_그대로다() {
        Long materialId = splittingMaterialWithDraftUpdatedAt(NOW, DRAFT);
        materialManager.delete(MEMBER_ID, materialId, NOW);
        Draft newDraft = Draft.unsplit("한국사 핵심정리", "신석기 시대 사람들은 간석기를 쓰며...");

        draftManager.complete(materialId, newDraft, LocalDateTime.now());

        assertThat(materialRepository.findById(materialId)).get().satisfies(material -> {
            assertThat(material.isDeleted()).isTrue();
            assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.SPLITTING);
        });
        assertThat(materialContentRepository.findAll()).singleElement().satisfies(content -> {
            assertThat(content.isDeleted()).isTrue();
            assertThat(content.getDraft()).isEqualTo(DRAFT);
        });
    }

    @Covers("174:AC-5")
    @Test
    void 회차를_나누는_중에_지운_자료의_회차_나누기가_실패로_끝나면_결과를_버리고_처리_상태와_실패_이유가_그대로다() {
        Long materialId = splittingMaterialWithDraftUpdatedAt(NOW, DRAFT);
        materialManager.delete(MEMBER_ID, materialId, NOW);

        draftManager.fail(materialId, LocalDateTime.now());

        assertThat(materialRepository.findById(materialId)).get().satisfies(material -> {
            assertThat(material.isDeleted()).isTrue();
            assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.SPLITTING);
            assertThat(material.getFailureReason()).isNull();
        });
        assertThat(materialContentRepository.findAll()).singleElement().satisfies(content -> {
            assertThat(content.isDeleted()).isTrue();
            assertThat(content.getDraft()).isEqualTo(DRAFT);
        });
    }

    @Covers({"286:AC-4", "R-MAT-6"})
    @Test
    void 요청한_지_5분_안에_끝난_회차_나누기의_결과는_저장하고_DRAFT가_된다() {
        Long materialId = splittingMaterialWithDraftUpdatedAt(NOW, DRAFT);
        Draft newDraft = Draft.unsplit("한국사 핵심정리", "신석기 시대 사람들은 간석기를 쓰며...");

        draftManager.complete(materialId, newDraft, LocalDateTime.now().minusMinutes(4));

        assertThat(materialRepository.findById(materialId)).get()
            .extracting(Material::getProcessingStatus)
            .isEqualTo(ProcessingStatus.DRAFT);
        assertThat(materialContentRepository.findAll()).singleElement()
            .extracting(MaterialContent::getDraft)
            .isNotEqualTo(DRAFT);
    }

    @Covers({"286:AC-1", "286:AC-3"})
    @Test
    void 요청한_지_5분을_넘긴_앞의_나누기가_성공으로_끝나면_처리_상태는_나누는_중이고_초안이_그대로다() {
        Long materialId = splittingMaterialWithDraftUpdatedAt(NOW, DRAFT);
        Draft lateDraft = Draft.unsplit("한국사 핵심정리", "신석기 시대 사람들은 간석기를 쓰며...");

        draftManager.complete(materialId, lateDraft, LocalDateTime.now().minusMinutes(6));

        assertThat(materialRepository.findById(materialId)).get()
            .extracting(Material::getProcessingStatus)
            .isEqualTo(ProcessingStatus.SPLITTING);
        assertThat(materialContentRepository.findAll()).singleElement()
            .extracting(MaterialContent::getDraft)
            .isEqualTo(DRAFT);
    }

    @Covers({"286:AC-2", "286:AC-3"})
    @Test
    void 요청한_지_5분을_넘긴_앞의_나누기가_실패로_끝나면_처리_상태는_나누는_중이고_실패_이유가_없다() {
        Long materialId = splittingMaterialWithDraftUpdatedAt(NOW, DRAFT);

        draftManager.fail(materialId, LocalDateTime.now().minusMinutes(6));

        assertThat(materialRepository.findById(materialId)).get().satisfies(material -> {
            assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.SPLITTING);
            assertThat(material.getFailureReason()).isNull();
        });
    }

    @Covers("R-MAT-6")
    @Test
    void 회차_나누기의_결과를_저장하는_중에_멈춘_회차_나누기를_정리해도_저장한_결과의_처리_상태가_그대로다() throws Exception {
        LocalDateTime requestedAt = LocalDateTime.now().minusMinutes(4);
        Long materialId = splittingMaterialUpdatedAt(requestedAt);
        Draft draft = Draft.unsplit("한국사 핵심정리", "신석기 시대 사람들은 간석기를 쓰며...");
        var saved = new CountDownLatch(1);
        var commit = new CountDownLatch(1);

        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            Future<?> completion = executor.submit(() -> transactionTemplate.executeWithoutResult(status -> {
                draftManager.complete(materialId, draft, requestedAt);
                saved.countDown();
                awaitQuietly(commit);
            }));
            Future<?> cleanup;
            try {
                assertThat(saved.await(5, TimeUnit.SECONDS)).isTrue();
                cleanup = executor.submit(() -> draftManager.failStuckSplits(requestedAt.plusSeconds(301)));
                await().atMost(Duration.ofSeconds(5)).until(this::isWaitingForLock);
            } finally {
                commit.countDown();
            }
            completion.get(5, TimeUnit.SECONDS);
            cleanup.get(5, TimeUnit.SECONDS);
        }

        assertThat(materialRepository.findById(materialId)).get().satisfies(material -> {
            assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.DRAFT);
            assertThat(material.getFailureReason()).isNull();
        });
    }

    private boolean isWaitingForLock() {
        Integer waitingCount = jdbcTemplate.queryForObject(
            "SELECT count(*) FROM pg_stat_activity WHERE datname = current_database() AND wait_event_type = 'Lock'",
            Integer.class
        );

        return waitingCount > 0;
    }

    private static void awaitQuietly(CountDownLatch latch) {
        try {
            latch.await(10, TimeUnit.SECONDS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    private Long splittingMaterialUpdatedAt(LocalDateTime updatedAt) {
        return splittingMaterialWithDraftUpdatedAt(updatedAt, null);
    }

    private Long splittingMaterialWithDraftUpdatedAt(LocalDateTime updatedAt, List<DraftSection> draft) {
        return materialWithDraftUpdatedAt(ProcessingStatus.SPLITTING, updatedAt, draft);
    }

    private Long refiningMaterialWithDraftUpdatedAt(LocalDateTime updatedAt, List<DraftSection> draft) {
        return materialWithDraftUpdatedAt(ProcessingStatus.REFINING, updatedAt, draft);
    }

    private Long materialWithDraftUpdatedAt(
        ProcessingStatus processingStatus,
        LocalDateTime updatedAt,
        List<DraftSection> draft
    ) {
        Material material = materialRepository.save(MaterialFixture.material().create());
        materialContentRepository.save(
            MaterialContentFixture.materialContent()
                .materialId(material.getId())
                .draft(draft)
                .create()
        );
        jdbcTemplate.update(
            "UPDATE material SET processing_status = ?, updated_at = ? WHERE id = ?",
            processingStatus.name(),
            updatedAt,
            material.getId()
        );

        return material.getId();
    }

}
