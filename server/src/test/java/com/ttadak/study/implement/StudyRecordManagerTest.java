package com.ttadak.study.implement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.section.domain.Sentence;
import com.ttadak.section.fixture.SentenceFixture;
import com.ttadak.section.infrastructure.SentenceRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import com.ttadak.shared.entity.EntityStatus;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import com.ttadak.study.domain.Activity;
import com.ttadak.study.domain.CellCount;
import com.ttadak.study.domain.SentenceCellCount;
import com.ttadak.study.domain.SentenceRecord;
import com.ttadak.study.domain.SentenceRecordDetail;
import com.ttadak.study.domain.SentenceRecords;
import com.ttadak.study.domain.StudyRecord;
import com.ttadak.study.fixture.SentenceRecordFixture;
import com.ttadak.study.fixture.StudyRecordFixture;
import com.ttadak.study.infrastructure.SentenceRecordRepository;
import com.ttadak.study.infrastructure.StudyRecordRepository;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@RequiredArgsConstructor
@IntegrationTest
class StudyRecordManagerTest {

    private static final Long MEMBER_ID = 1L;
    private static final Long OTHER_MEMBER_ID = 2L;
    private static final Long SECTION_ID = 10L;
    private static final Long OTHER_SECTION_ID = 20L;
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 12, 10, 0);
    private static final LocalDateTime DELETED_AT = LocalDateTime.of(2026, 12, 11, 10, 0);

    private final StudyRecordManager studyRecordManager;
    private final StudyRecordRepository studyRecordRepository;
    private final SentenceRecordRepository sentenceRecordRepository;
    private final SentenceRepository sentenceRepository;
    private final PlatformTransactionManager transactionManager;
    private final SentenceRecordWriteLimiter sentenceRecordWriteLimiter;

    @Covers({"163:AC-1", "R-STUDY-3"})
    @Test
    void 진행_중인_판이_없으면_새_판을_시작한다() {
        StudyRecord opened = studyRecordManager.open(MEMBER_ID, SECTION_ID, Activity.TYPING, NOW);

        StudyRecord saved = studyRecordRepository.findById(opened.getId()).orElseThrow();
        assertThat(saved.getMemberId()).isEqualTo(MEMBER_ID);
        assertThat(saved.getSectionId()).isEqualTo(SECTION_ID);
        assertThat(saved.isInProgress()).isTrue();
        assertThat(saved.getStartedAt()).isEqualTo(NOW);
    }

    @Covers({"163:AC-2", "R-STUDY-3"})
    @Test
    void 진행_중인_판이_있으면_새_판을_만들지_않고_그_판을_이어_한다() {
        StudyRecord inProgress = studyRecordRepository.save(
            StudyRecordFixture.studyRecord()
                .memberId(MEMBER_ID)
                .sectionId(SECTION_ID)
                .create()
        );

        StudyRecord opened = studyRecordManager.open(MEMBER_ID, SECTION_ID, Activity.TYPING, NOW);

        assertThat(opened.getId()).isEqualTo(inProgress.getId());
        assertThat(studyRecordRepository.count()).isEqualTo(1);
    }

    @Covers({"163:AC-3", "R-STUDY-3", "R-STUDY-4"})
    @Test
    void 끝낸_판만_있으면_새_판을_시작하고_앞_판의_문장_기록은_지우고_학습_기록은_남긴다() {
        StudyRecord completed = studyRecordRepository.save(
            completed(
                StudyRecordFixture.studyRecord()
                    .memberId(MEMBER_ID)
                    .sectionId(SECTION_ID)
                    .create()
            )
        );
        SentenceRecord previousRecord = sentenceRecordRepository.save(
            SentenceRecordFixture.sentenceRecord()
                .studyRecordId(completed.getId())
                .sentenceId(11L)
                .create()
        );

        StudyRecord opened = studyRecordManager.open(MEMBER_ID, SECTION_ID, Activity.TYPING, NOW);

        assertThat(opened.getId()).isNotEqualTo(completed.getId());
        assertThat(studyRecordRepository.findById(completed.getId()).orElseThrow().isDeleted()).isFalse();
        SentenceRecord deleted = sentenceRecordRepository.findById(previousRecord.getId()).orElseThrow();
        assertThat(deleted.getStatus()).isEqualTo(EntityStatus.DELETED);
        assertThat(deleted.getDeletedAt()).isEqualTo(NOW);
    }

    @Covers("R-STUDY-4")
    @Test
    void 새_판을_시작해도_다른_회차의_판의_문장_기록은_지우지_않는다() {
        StudyRecord otherSection = studyRecordRepository.save(
            completed(
                StudyRecordFixture.studyRecord()
                    .memberId(MEMBER_ID)
                    .sectionId(OTHER_SECTION_ID)
                    .create()
            )
        );
        SentenceRecord otherSectionRecord = sentenceRecordRepository.save(
            SentenceRecordFixture.sentenceRecord()
                .studyRecordId(otherSection.getId())
                .sentenceId(21L)
                .create()
        );

        studyRecordManager.open(MEMBER_ID, SECTION_ID, Activity.TYPING, NOW);

        assertThat(sentenceRecordRepository.findById(otherSectionRecord.getId()).orElseThrow().isDeleted()).isFalse();
    }

    @Covers("163:AC-7")
    @Test
    void 남긴_칸_수가_DB에_남는다() {
        StudyRecord studyRecord = studyRecordRepository.save(
            StudyRecordFixture.studyRecord()
                .sectionId(SECTION_ID)
                .create()
        );
        List<Sentence> sentences = List.of(sentence(1), sentence(2));

        studyRecordManager.recordCellCounts(
            studyRecord,
            List.of(
                new SubmittedCellCount(sentences.get(0).getId(), 0),
                new SubmittedCellCount(sentences.get(1).getId(), 25)
            ),
            sentences,
            new SentenceRecords(List.of()),
            NOW
        );

        StudyRecord saved = studyRecordRepository.findById(studyRecord.getId()).orElseThrow();
        assertThat(saved.getCellCounts()).containsExactly(
            new CellCount(sentences.get(0).getId(), 1, 0),
            new CellCount(sentences.get(1).getId(), 2, 25)
        );
        assertThat(saved.isInProgress()).isTrue();
    }

    @Covers({"163:AC-10", "R-STUDY-6"})
    @Test
    void 칸_수를_남긴_순간_모두_씀이면_끝낸_판이_DB에_남는다() {
        StudyRecord studyRecord = studyRecordRepository.save(
            StudyRecordFixture.studyRecord()
                .sectionId(SECTION_ID)
                .create()
        );
        List<Sentence> sentences = List.of(sentence(1));

        studyRecordManager.recordCellCounts(
            studyRecord,
            List.of(new SubmittedCellCount(sentences.get(0).getId(), 0)),
            sentences,
            new SentenceRecords(List.of()),
            NOW
        );

        StudyRecord saved = studyRecordRepository.findById(studyRecord.getId()).orElseThrow();
        assertThat(saved.isInProgress()).isFalse();
        assertThat(saved.getCompletedAt()).isEqualTo(NOW);
    }

    @Covers("164:AC-1")
    @Test
    void 새_문장을_쓰면_판의_칸_수로_문장_기록이_DB에_남는다() {
        StudyRecord studyRecord = studyRecordRepository.save(cellCountsRecorded());
        LocalDateTime completedAt = LocalDateTime.of(2026, 12, 12, 9, 30, 5);

        WrittenSentenceRecord written = studyRecordManager.writeSentence(
            MEMBER_ID,
            studyRecord.getId(),
            new NewSentence(12L, 23, 12, completedAt),
            NOW
        );

        assertThat(written.written()).isTrue();
        SentenceRecord saved = sentenceRecordRepository.findAll().getFirst();
        assertThat(saved.getStudyRecordId()).isEqualTo(studyRecord.getId());
        assertThat(saved.getSentenceId()).isEqualTo(12L);
        assertThat(saved.getDetail().cellCount()).isEqualTo(25);
        assertThat(saved.getDetail().firstCorrectCount()).isEqualTo(23);
        assertThat(saved.getDurationSec()).isEqualTo(12);
        assertThat(saved.getCompletedAt()).isEqualTo(completedAt);
        assertThat(written.sentenceRecords().sentenceIds()).containsExactly(12L);
    }

    @Covers({"164:AC-2", "R-STUDY-6"})
    @Test
    void 마지막_안_씀_문장을_쓰면_끝낸_판이_DB에_남는다() {
        StudyRecord studyRecord = studyRecordRepository.save(cellCountsRecorded());
        sentenceRecordRepository.save(
            SentenceRecordFixture.sentenceRecord()
                .studyRecordId(studyRecord.getId())
                .sentenceId(12L)
                .create()
        );

        studyRecordManager.writeSentence(MEMBER_ID, studyRecord.getId(), new NewSentence(13L, 17, 10, NOW), NOW);

        StudyRecord saved = studyRecordRepository.findById(studyRecord.getId()).orElseThrow();
        assertThat(saved.isInProgress()).isFalse();
        assertThat(saved.getCompletedAt()).isEqualTo(NOW);
    }

    @Covers({"164:AC-3", "R-STUDY-2"})
    @Test
    void 이미_쓴_문장을_다시_쓰면_기록이_늘지_않고_처음_기록이_남는다() {
        StudyRecord studyRecord = studyRecordRepository.save(cellCountsRecorded());
        SentenceRecord first = sentenceRecordRepository.save(
            SentenceRecordFixture.sentenceRecord()
                .studyRecordId(studyRecord.getId())
                .sentenceId(12L)
                .detail(
                    SentenceRecordDetail.builder()
                        .cellCount(25)
                        .firstCorrectCount(20)
                        .build()
                )
                .create()
        );

        WrittenSentenceRecord written = studyRecordManager.writeSentence(
            MEMBER_ID,
            studyRecord.getId(),
            new NewSentence(12L, 25, 99, NOW),
            NOW
        );

        assertThat(written.written()).isFalse();
        assertThat(sentenceRecordRepository.findAll()).singleElement()
            .satisfies(saved -> {
                assertThat(saved.getId()).isEqualTo(first.getId());
                assertThat(saved.getDetail().firstCorrectCount()).isEqualTo(20);
            });
    }

    @Covers("164:AC-14")
    @Test
    void 같은_판을_다른_요청이_3초_넘게_잡고_있으면_기록을_남기지_않고_거절된다() throws Exception {
        StudyRecord studyRecord = studyRecordRepository.save(cellCountsRecorded());
        CountDownLatch locked = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        ExecutorService executor = Executors.newSingleThreadExecutor();
        CompletableFuture<Void> holder = CompletableFuture.runAsync(
            () -> new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
                studyRecordRepository.findWithLockByIdAndMemberIdAndStatus(
                    studyRecord.getId(),
                    MEMBER_ID,
                    EntityStatus.ACTIVE
                );
                locked.countDown();
                awaitQuietly(release);
            }),
            executor
        );
        locked.await(5, TimeUnit.SECONDS);
        long startedNanos = System.nanoTime();

        try {
            assertThatThrownBy(
                () -> studyRecordManager.writeSentence(
                    MEMBER_ID,
                    studyRecord.getId(),
                    new NewSentence(12L, 23, 12, NOW),
                    NOW
                )
            )
                .isInstanceOfSatisfying(
                    CustomException.class,
                    ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.STUDY_RECORD_BUSY)
                );
            assertThat(Duration.ofNanos(System.nanoTime() - startedNanos))
                .isGreaterThanOrEqualTo(Duration.ofSeconds(3));
        } finally {
            release.countDown();
            holder.get(5, TimeUnit.SECONDS);
            executor.shutdown();
        }
        assertThat(sentenceRecordRepository.count()).isZero();
    }

    @Covers("164:AC-17")
    @Test
    void 그_회원의_요청_3개가_처리_중이면_기다리지_않고_기록을_남기지_않고_거절된다() {
        StudyRecord studyRecord = studyRecordRepository.save(cellCountsRecorded());
        sentenceRecordWriteLimiter.tryAcquire(MEMBER_ID);
        sentenceRecordWriteLimiter.tryAcquire(MEMBER_ID);
        sentenceRecordWriteLimiter.tryAcquire(MEMBER_ID);
        long startedNanos = System.nanoTime();

        try {
            assertThatThrownBy(
                () -> studyRecordManager.writeSentence(
                    MEMBER_ID,
                    studyRecord.getId(),
                    new NewSentence(12L, 23, 12, NOW),
                    NOW
                )
            )
                .isInstanceOfSatisfying(
                    CustomException.class,
                    ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.STUDY_RECORD_BUSY)
                );
            assertThat(Duration.ofNanos(System.nanoTime() - startedNanos)).isLessThan(Duration.ofSeconds(1));
        } finally {
            sentenceRecordWriteLimiter.release(MEMBER_ID);
            sentenceRecordWriteLimiter.release(MEMBER_ID);
            sentenceRecordWriteLimiter.release(MEMBER_ID);
        }
        assertThat(sentenceRecordRepository.count()).isZero();
    }

    @Covers("164:AC-18")
    @Test
    void 서버의_요청_5개가_처리_중이면_기다리지_않고_기록을_남기지_않고_거절된다() {
        StudyRecord studyRecord = studyRecordRepository.save(cellCountsRecorded());
        List<Long> otherMemberIds = List.of(101L, 102L, 103L, 104L, 105L);
        otherMemberIds.forEach(sentenceRecordWriteLimiter::tryAcquire);
        long startedNanos = System.nanoTime();

        try {
            assertThatThrownBy(
                () -> studyRecordManager.writeSentence(
                    MEMBER_ID,
                    studyRecord.getId(),
                    new NewSentence(12L, 23, 12, NOW),
                    NOW
                )
            )
                .isInstanceOfSatisfying(
                    CustomException.class,
                    ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.STUDY_RECORD_BUSY)
                );
            assertThat(Duration.ofNanos(System.nanoTime() - startedNanos)).isLessThan(Duration.ofSeconds(1));
        } finally {
            otherMemberIds.forEach(sentenceRecordWriteLimiter::release);
        }
        assertThat(sentenceRecordRepository.count()).isZero();
    }

    @Covers("164:AC-17")
    @Test
    void 마치거나_거절된_요청은_자리를_돌려줘_그_뒤의_기록이_남는다() {
        StudyRecord studyRecord = studyRecordRepository.save(cellCountsRecorded());
        studyRecordManager.writeSentence(MEMBER_ID, studyRecord.getId(), new NewSentence(12L, 23, 12, NOW), NOW);
        writeSentenceIgnoringRejection(studyRecord.getId(), 99L);
        writeSentenceIgnoringRejection(studyRecord.getId(), 99L);

        WrittenSentenceRecord written = studyRecordManager.writeSentence(
            MEMBER_ID,
            studyRecord.getId(),
            new NewSentence(13L, 17, 10, NOW),
            NOW
        );

        assertThat(written.written()).isTrue();
        assertThat(sentenceRecordRepository.count()).isEqualTo(2);
    }

    @Covers("165:AC-1")
    @Test
    void 남긴_이어_하기_위치가_DB에_남는다() {
        StudyRecord studyRecord = studyRecordRepository.save(cellCountsRecorded());

        studyRecordManager.openSentence(studyRecord, 3, 3);

        StudyRecord saved = studyRecordRepository.findById(studyRecord.getId()).orElseThrow();
        assertThat(saved.getLastOpenedSeq()).isEqualTo(3);
    }

    @Covers("165:AC-6")
    @Test
    void 위치를_남기는_사이에_다른_요청이_판을_끝내도_판은_끝난_상태로_남는다() throws Exception {
        StudyRecord studyRecord = studyRecordRepository.save(cellCountsRecorded());
        sentenceRecordRepository.save(
            SentenceRecordFixture.sentenceRecord()
                .studyRecordId(studyRecord.getId())
                .sentenceId(12L)
                .create()
        );
        CountDownLatch read = new CountDownLatch(1);
        CountDownLatch completed = new CountDownLatch(1);
        ExecutorService executor = Executors.newSingleThreadExecutor();
        CompletableFuture<Void> opener = CompletableFuture.runAsync(
            () -> new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
                StudyRecord inProgress = studyRecordRepository.findById(studyRecord.getId()).orElseThrow();
                read.countDown();
                awaitQuietly(completed);
                studyRecordManager.openSentence(inProgress, 2, 3);
            }),
            executor
        );

        try {
            read.await(5, TimeUnit.SECONDS);
            studyRecordManager.writeSentence(MEMBER_ID, studyRecord.getId(), new NewSentence(13L, 17, 10, NOW), NOW);
        } finally {
            completed.countDown();
            opener.get(5, TimeUnit.SECONDS);
            executor.shutdown();
        }

        StudyRecord saved = studyRecordRepository.findById(studyRecord.getId()).orElseThrow();
        assertThat(saved.isInProgress()).isFalse();
        assertThat(saved.getCompletedAt()).isEqualTo(NOW);
        assertThat(saved.getCellCounts()).containsExactly(
            new CellCount(11L, 1, 0),
            new CellCount(12L, 2, 25),
            new CellCount(13L, 3, 17)
        );
    }

    @Test
    void 위치를_남기는_사이에_다른_요청이_칸_수를_남겨도_칸_수가_남는다() throws Exception {
        StudyRecord studyRecord = studyRecordRepository.save(
            StudyRecordFixture.studyRecord()
                .memberId(MEMBER_ID)
                .sectionId(SECTION_ID)
                .create()
        );
        List<Sentence> sentences = List.of(sentence(1), sentence(2));
        CountDownLatch read = new CountDownLatch(1);
        CountDownLatch recorded = new CountDownLatch(1);
        ExecutorService executor = Executors.newSingleThreadExecutor();
        CompletableFuture<Void> opener = CompletableFuture.runAsync(
            () -> new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
                StudyRecord noCellCounts = studyRecordRepository.findById(studyRecord.getId()).orElseThrow();
                read.countDown();
                awaitQuietly(recorded);
                studyRecordManager.openSentence(noCellCounts, 2, 2);
            }),
            executor
        );

        try {
            read.await(5, TimeUnit.SECONDS);
            studyRecordManager.recordCellCounts(
                studyRecordRepository.findById(studyRecord.getId()).orElseThrow(),
                List.of(
                    new SubmittedCellCount(sentences.get(0).getId(), 5),
                    new SubmittedCellCount(sentences.get(1).getId(), 25)
                ),
                sentences,
                new SentenceRecords(List.of()),
                NOW
            );
        } finally {
            recorded.countDown();
            opener.get(5, TimeUnit.SECONDS);
            executor.shutdown();
        }

        StudyRecord saved = studyRecordRepository.findById(studyRecord.getId()).orElseThrow();
        assertThat(saved.getCellCounts()).containsExactly(
            new CellCount(sentences.get(0).getId(), 1, 5),
            new CellCount(sentences.get(1).getId(), 2, 25)
        );
        assertThat(saved.getLastOpenedSeq()).isEqualTo(2);
    }

    @Covers("174:AC-1")
    @Test
    void 회차의_학습_기록을_지우면_그_회차의_학습_기록과_문장_기록이_넘긴_시각으로_삭제_상태가_된다() {
        StudyRecord mine = studyRecordRepository.save(
            StudyRecordFixture.studyRecord()
                .memberId(MEMBER_ID)
                .sectionId(SECTION_ID)
                .create()
        );
        StudyRecord others = studyRecordRepository.save(
            StudyRecordFixture.studyRecord()
                .memberId(OTHER_MEMBER_ID)
                .sectionId(SECTION_ID)
                .create()
        );
        sentenceRecordRepository.save(
            SentenceRecordFixture.sentenceRecord()
                .studyRecordId(mine.getId())
                .sentenceId(1L)
                .create()
        );
        sentenceRecordRepository.save(
            SentenceRecordFixture.sentenceRecord()
                .studyRecordId(others.getId())
                .sentenceId(1L)
                .create()
        );

        studyRecordManager.delete(List.of(SECTION_ID), DELETED_AT);

        assertThat(studyRecordRepository.findAll()).hasSize(2).allSatisfy(studyRecord -> {
            assertThat(studyRecord.isDeleted()).isTrue();
            assertThat(studyRecord.getDeletedAt()).isEqualTo(DELETED_AT);
        });
        assertThat(sentenceRecordRepository.findAll()).hasSize(2).allSatisfy(sentenceRecord -> {
            assertThat(sentenceRecord.isDeleted()).isTrue();
            assertThat(sentenceRecord.getDeletedAt()).isEqualTo(DELETED_AT);
        });
    }

    @Covers("174:AC-2")
    @Test
    void 회차의_학습_기록을_지워도_다른_회차의_학습_기록과_문장_기록은_삭제_상태가_아니다() {
        Long otherSectionId = 2L;
        StudyRecord studyRecord = studyRecordRepository.save(
            StudyRecordFixture.studyRecord()
                .sectionId(SECTION_ID)
                .create()
        );
        StudyRecord otherStudyRecord = studyRecordRepository.save(
            StudyRecordFixture.studyRecord()
                .sectionId(otherSectionId)
                .create()
        );
        sentenceRecordRepository.save(
            SentenceRecordFixture.sentenceRecord()
                .studyRecordId(studyRecord.getId())
                .create()
        );
        SentenceRecord otherSentenceRecord = sentenceRecordRepository.save(
            SentenceRecordFixture.sentenceRecord()
                .studyRecordId(otherStudyRecord.getId())
                .create()
        );

        studyRecordManager.delete(List.of(SECTION_ID), DELETED_AT);

        assertThat(studyRecordRepository.findById(otherStudyRecord.getId()).orElseThrow().isDeleted()).isFalse();
        assertThat(sentenceRecordRepository.findById(otherSentenceRecord.getId()).orElseThrow().isDeleted()).isFalse();
    }

    @Covers("184:AC-1")
    @Test
    void 회차의_학습_기록을_정리하면_그_회차의_학습_기록과_문장_기록의_행이_없다() {
        StudyRecord mine = deletedStudyRecord(MEMBER_ID, SECTION_ID);
        StudyRecord others = deletedStudyRecord(OTHER_MEMBER_ID, SECTION_ID);
        sentenceRecordRepository.save(
            SentenceRecordFixture.sentenceRecord()
                .studyRecordId(mine.getId())
                .create()
        );
        sentenceRecordRepository.save(
            SentenceRecordFixture.sentenceRecord()
                .studyRecordId(others.getId())
                .create()
        );

        studyRecordManager.purge(List.of(SECTION_ID));

        assertThat(studyRecordRepository.findAll()).isEmpty();
        assertThat(sentenceRecordRepository.findAll()).isEmpty();
    }

    @Covers("184:AC-4")
    @Test
    void 회차의_학습_기록을_정리해도_다른_회차의_학습_기록과_문장_기록의_행은_그대로다() {
        Long otherSectionId = 2L;
        StudyRecord studyRecord = deletedStudyRecord(MEMBER_ID, SECTION_ID);
        StudyRecord otherStudyRecord = studyRecordRepository.save(
            StudyRecordFixture.studyRecord()
                .sectionId(otherSectionId)
                .create()
        );
        sentenceRecordRepository.save(
            SentenceRecordFixture.sentenceRecord()
                .studyRecordId(studyRecord.getId())
                .create()
        );
        SentenceRecord otherSentenceRecord = sentenceRecordRepository.save(
            SentenceRecordFixture.sentenceRecord()
                .studyRecordId(otherStudyRecord.getId())
                .create()
        );

        studyRecordManager.purge(List.of(SECTION_ID));

        assertThat(studyRecordRepository.findAll()).extracting(StudyRecord::getId)
            .containsExactly(otherStudyRecord.getId());
        assertThat(sentenceRecordRepository.findAll()).extracting(SentenceRecord::getId)
            .containsExactly(otherSentenceRecord.getId());
    }

    /** 판의 칸 수에 없는 문장이라 거절되는 기록을 보낸다. */
    private void writeSentenceIgnoringRejection(Long studyRecordId, Long sentenceId) {
        assertThatThrownBy(
            () -> studyRecordManager.writeSentence(
                MEMBER_ID,
                studyRecordId,
                new NewSentence(sentenceId, 0, 1, NOW),
                NOW
            )
        )
            .isInstanceOfSatisfying(
                CustomException.class,
                ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_NOT_FOUND)
            );
    }

    /** 문장 11, 12, 13의 칸 수가 0, 25, 17로 남은 회원의 진행 중인 판. */
    private static StudyRecord cellCountsRecorded() {
        StudyRecord studyRecord = StudyRecordFixture.studyRecord()
            .memberId(MEMBER_ID)
            .sectionId(SECTION_ID)
            .create();
        studyRecord.recordCellCounts(
            List.of(new SentenceCellCount(11L, 0), new SentenceCellCount(12L, 25), new SentenceCellCount(13L, 17)),
            Map.of(11L, 1, 12L, 2, 13L, 3),
            new SentenceRecords(List.of()),
            NOW.minusMinutes(10)
        );

        return studyRecord;
    }

    private static void awaitQuietly(CountDownLatch latch) {
        try {
            latch.await(10, TimeUnit.SECONDS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    private Sentence sentence(int seq) {
        return sentenceRepository.save(
            SentenceFixture.sentence()
                .sectionId(SECTION_ID)
                .seq(seq)
                .create()
        );
    }

    /** 문장 하나의 칸 수가 0인 회차라 칸 수를 남긴 순간 판이 끝난다. */
    private static StudyRecord completed(StudyRecord studyRecord) {
        studyRecord.recordCellCounts(
            List.of(new SentenceCellCount(11L, 0)),
            Map.of(11L, 1),
            new SentenceRecords(List.of()),
            NOW.minusDays(1)
        );

        return studyRecord;
    }

    private StudyRecord deletedStudyRecord(Long memberId, Long sectionId) {
        StudyRecord studyRecord = StudyRecordFixture.studyRecord()
            .memberId(memberId)
            .sectionId(sectionId)
            .create();
        studyRecord.delete(DELETED_AT);

        return studyRecordRepository.save(studyRecord);
    }

}
