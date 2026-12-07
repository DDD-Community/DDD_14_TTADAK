package com.ttadak.material.implement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.material.domain.FailureReason;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.ProcessingStatus;
import com.ttadak.material.domain.SourceFile;
import com.ttadak.material.infrastructure.MaterialRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@RequiredArgsConstructor
@IntegrationTest
class MaterialManagerTest {

    private static final long MEMBER_ID = 1L;

    private final MaterialManager materialManager;
    private final MaterialRepository materialRepository;
    private final PlatformTransactionManager transactionManager;

    @Covers("53:AC-2")
    @Test
    void 파일_여러_개를_올리면_파일_이름의_자연_정렬_순서로_원본_파일이_저장된다() {
        var files = List.of(file("10주차.txt", 30), file("2주차.txt", 20), file("1주차.txt", 10));

        Material material = materialManager.upload(MEMBER_ID, "생물", files);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getSourceFiles()).containsExactly(
            new SourceFile(1, "1주차.txt", "TXT", 10),
            new SourceFile(2, "2주차.txt", "TXT", 20),
            new SourceFile(3, "10주차.txt", "TXT", 30)
        );
    }

    @Covers("53:AC-1")
    @Test
    void 자료를_올리면_올린_회원의_자료가_EXTRACTING_상태로_저장된다() {
        Material material = materialManager.upload(MEMBER_ID, "생물", List.of(file("1주차.txt", 10)));

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getMemberId()).isEqualTo(MEMBER_ID);
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.EXTRACTING);
    }

    @Test
    void 이름을_주고_자료를_올리면_준_이름이_자료_이름이다() {
        Material material = materialManager.upload(MEMBER_ID, "생물 정리", List.of(file("1주차.txt", 10)));

        assertThat(material.getName().value()).isEqualTo("생물 정리");
    }

    @Covers("53:AC-16")
    @Test
    void 이름_없이_자료를_올리면_정렬한_첫_파일의_이름으로_자료_이름을_만든다() {
        var files = List.of(file("10주차.txt", 30), file("2주차.txt", 20));

        Material material = materialManager.upload(MEMBER_ID, null, files);

        assertThat(material.getName().value()).isEqualTo("2주차 외 1개");
    }

    @Covers("53:AC-1")
    @Test
    void 분량_안의_글로_뽑기를_마치면_SPLITTING_상태와_글자_수가_저장된다() {
        Material material = materialManager.upload(MEMBER_ID, "생물", List.of(file("1주차.txt", 10)));

        materialManager.completeExtraction(material.getId(), 1_000);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.SPLITTING);
        assertThat(saved.getCharacterCount()).isEqualTo(1_000);
    }

    @Covers("53:AC-17")
    @Test
    void 분량_밖의_글로_뽑기를_마치면_FAILED_상태와_사유가_저장된다() {
        Material material = materialManager.upload(MEMBER_ID, "생물", List.of(file("1주차.txt", 10)));

        materialManager.completeExtraction(material.getId(), 29);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(saved.getFailureReason()).isEqualTo(FailureReason.TOO_SHORT);
    }

    @Covers("53:AC-18")
    @Test
    void 뽑기가_실패하면_FAILED_상태와_사유가_저장된다() {
        Material material = materialManager.upload(MEMBER_ID, "생물", List.of(file("1주차.txt", 10)));

        materialManager.fail(material.getId(), FailureReason.EXTRACTION_FAILED);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(saved.getFailureReason()).isEqualTo(FailureReason.EXTRACTION_FAILED);
    }

    @Test
    void 내_자료를_찾으면_자료가_돌아온다() {
        Material material = materialManager.upload(MEMBER_ID, "생물", List.of(file("1주차.txt", 10)));

        Material found = materialManager.find(material.getId(), MEMBER_ID);

        assertThat(found.getId()).isEqualTo(material.getId());
    }

    @Test
    void 다른_회원의_자료를_찾으면_거절된다() {
        Material material = materialManager.upload(MEMBER_ID, "생물", List.of(file("1주차.txt", 10)));

        assertThatThrownBy(() -> materialManager.find(material.getId(), 2L))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.DEFAULT_NOT_FOUND);
    }

    @Test
    void 삭제한_자료를_찾으면_거절된다() {
        Material material = materialManager.upload(MEMBER_ID, "생물", List.of(file("1주차.txt", 10)));
        material.delete(LocalDateTime.now());
        materialRepository.save(material);

        assertThatThrownBy(() -> materialManager.find(material.getId(), MEMBER_ID))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.DEFAULT_NOT_FOUND);
    }

    @Covers("53:AC-23")
    @ParameterizedTest(name = "올린 지 {0}초 → {1}")
    @CsvSource({
        "179, EXTRACTING",
        "180, EXTRACTING",
        "181, FAILED"
    })
    void 올린_지_3분이_지난_뽑는_중인_자료만_뽑기_실패로_정리된다(long secondsAfterUpload, ProcessingStatus expected) {
        Material material = materialManager.upload(MEMBER_ID, "생물", List.of(file("1주차.txt", 10)));
        LocalDateTime uploadedAt = materialRepository.findById(material.getId()).orElseThrow().getCreatedAt();

        materialManager.failStuckExtractions(uploadedAt.plusSeconds(secondsAfterUpload));

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(expected);
    }

    @Covers("53:AC-23")
    @Test
    void 멈춘_뽑기로_정리된_자료는_EXTRACTION_FAILED_사유가_남는다() {
        Material material = materialManager.upload(MEMBER_ID, "생물", List.of(file("1주차.txt", 10)));
        LocalDateTime uploadedAt = materialRepository.findById(material.getId()).orElseThrow().getCreatedAt();

        materialManager.failStuckExtractions(uploadedAt.plusMinutes(10));

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getFailureReason()).isEqualTo(FailureReason.EXTRACTION_FAILED);
    }

    @Covers({"53:AC-25", "R-MAT-6"})
    @Test
    void 뽑기를_마치는_사이에_멈춘_뽑기_정리가_먼저_커밋하면_뽑기_마침은_거절되고_뽑기_실패가_남는다() {
        Material material = materialManager.upload(MEMBER_ID, "생물", List.of(file("1주차.txt", 10)));
        LocalDateTime uploadedAt = materialRepository.findById(material.getId()).orElseThrow().getCreatedAt();

        assertThatThrownBy(() -> new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            materialManager.completeExtraction(material.getId(), 1_234);
            commitInOtherThread(() -> materialManager.failStuckExtractions(uploadedAt.plusMinutes(10)));
        })).isInstanceOf(ObjectOptimisticLockingFailureException.class);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(saved.getFailureReason()).isEqualTo(FailureReason.EXTRACTION_FAILED);
        assertThat(saved.getCharacterCount()).isZero();
    }

    @Covers({"53:AC-25", "R-MAT-6"})
    @Test
    void 멈춘_뽑기를_정리하는_사이에_뽑기_마침이_먼저_커밋하면_정리는_거절되고_뽑기_마침이_남는다() {
        Material material = materialManager.upload(MEMBER_ID, "생물", List.of(file("1주차.txt", 10)));
        LocalDateTime uploadedAt = materialRepository.findById(material.getId()).orElseThrow().getCreatedAt();

        assertThatThrownBy(() -> new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            materialManager.failStuckExtractions(uploadedAt.plusMinutes(10));
            commitInOtherThread(() -> materialManager.completeExtraction(material.getId(), 1_234));
        })).isInstanceOf(ObjectOptimisticLockingFailureException.class);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.SPLITTING);
        assertThat(saved.getFailureReason()).isNull();
        assertThat(saved.getCharacterCount()).isEqualTo(1_234);
    }

    /** 바깥 트랜잭션이 커밋하기 전에, 다른 스레드의 트랜잭션이 같은 자료를 고쳐 먼저 커밋하게 한다. */
    private void commitInOtherThread(Runnable work) {
        try (ExecutorService otherThread = Executors.newSingleThreadExecutor()) {
            otherThread.submit(work).get();
        } catch (InterruptedException | ExecutionException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private MaterialFile file(String fileName, long size) {
        return new MaterialFile(fileName, new byte[(int) size], size);
    }

}
