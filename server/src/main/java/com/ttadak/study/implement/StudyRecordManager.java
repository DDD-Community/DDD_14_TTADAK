package com.ttadak.study.implement;

import com.ttadak.section.domain.Sentence;
import com.ttadak.shared.entity.EntityStatus;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import com.ttadak.study.domain.Activity;
import com.ttadak.study.domain.SentenceCellCount;
import com.ttadak.study.domain.SentenceRecords;
import com.ttadak.study.domain.StudyRecord;
import com.ttadak.study.infrastructure.SentenceRecordRepository;
import com.ttadak.study.infrastructure.StudyRecordRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@RequiredArgsConstructor
@Component
public class StudyRecordManager {

    private static final int MAX_START_ATTEMPTS = 2;

    private final StudyRecordRepository studyRecordRepository;
    private final SentenceRecordRepository sentenceRecordRepository;
    private final StudyRecordStarter studyRecordStarter;
    private final SentenceRecordWriter sentenceRecordWriter;
    private final SentenceRecordWriteLimiter sentenceRecordWriteLimiter;

    /**
     * 진행 중인 판이 있으면 이어 하고, 없으면 새 판을 시작한다(R-STUDY-3). 겹친 열기에서 진행 중인 판의 유니크 제약에 걸린 요청은 먼저 저장된 판을 다시 읽어 이어 한다.
     * 다시 읽어도 없으면(먼저 만든 판이 그 사이에 끝났으면) 시작을 한 번 더 한다(ADR-0014). 다시 읽기가 새 트랜잭션이 되도록 트랜잭션을 열지 않는다.
     */
    public StudyRecord open(Long memberId, Long sectionId, Activity activity, LocalDateTime now) {
        Optional<StudyRecord> inProgress = findInProgress(memberId, sectionId, activity);
        if (inProgress.isPresent()) {
            return inProgress.get();
        }

        for (int attempt = 1; attempt <= MAX_START_ATTEMPTS; attempt++) {
            try {
                return studyRecordStarter.start(memberId, sectionId, activity, now);
            } catch (DataIntegrityViolationException ex) {
                if (!violatesInProgressConstraint(ex)) {
                    throw ex;
                }
                Optional<StudyRecord> startedByOther = findInProgress(memberId, sectionId, activity);
                if (startedByOther.isPresent()) {
                    return startedByOther.get();
                }
            }
        }
        throw new CustomException(ErrorCode.DEFAULT_CONFLICT);
    }

    /** 회차의 문장을 문장 id와 순번으로 바꿔 판에 칸 수를 남긴다. 남긴 순간 모든 문장이 씀이면 판이 끝난다. */
    @Transactional
    public void recordCellCounts(
        StudyRecord studyRecord,
        List<SubmittedCellCount> submittedCellCounts,
        List<Sentence> sentences,
        SentenceRecords sentenceRecords,
        LocalDateTime now
    ) {
        Map<Long, Integer> seqBySentenceId = sentences.stream()
            .collect(Collectors.toMap(Sentence::getId, Sentence::getSeq));

        List<SentenceCellCount> sentenceCellCounts = submittedCellCounts.stream()
            .map(SubmittedCellCount::toSentenceCellCount)
            .toList();

        studyRecord.recordCellCounts(sentenceCellCounts, seqBySentenceId, sentenceRecords, now);
        studyRecordRepository.save(studyRecord);
    }

    /** 연 문장의 순번을 판의 이어 하기 위치로 남긴다. */
    @Transactional
    public void openSentence(StudyRecord studyRecord, int seq, int sentenceCount) {
        studyRecord.openSentence(seq, sentenceCount);
        studyRecordRepository.save(studyRecord);
    }

    /**
     * 판에 문장 기록을 남긴다. 동시에 처리하는 요청의 자리가 없거나, 같은 판의 앞 요청을 기다리다 상한을 넘기면 기록을 남기지 않고 거절한다(ADR-0015). 롤백된 트랜잭션의
     * 예외를 잡도록 트랜잭션을 열지 않는다.
     */
    public WrittenSentenceRecord writeSentence(
        Long memberId,
        Long studyRecordId,
        NewSentence newSentence,
        LocalDateTime now
    ) {
        if (!sentenceRecordWriteLimiter.tryAcquire(memberId)) {
            throw new CustomException(ErrorCode.STUDY_RECORD_BUSY);
        }

        try {
            return sentenceRecordWriter.write(memberId, studyRecordId, newSentence, now);
        } catch (PessimisticLockingFailureException ex) {
            throw new CustomException(ErrorCode.STUDY_RECORD_BUSY);
        } finally {
            sentenceRecordWriteLimiter.release(memberId);
        }
    }

    /** 회차의 학습 기록과 그 학습 기록의 문장 기록을 삭제 상태로 바꾼다. */
    @Transactional
    public void delete(List<Long> sectionIds, LocalDateTime deletedAt) {
        sentenceRecordRepository.softDeleteByStudyRecordSectionIdInAndStatus(
            sectionIds,
            EntityStatus.ACTIVE,
            deletedAt
        );
        studyRecordRepository.softDeleteBySectionIdInAndStatus(sectionIds, EntityStatus.ACTIVE, deletedAt);

        log.info("[StudyRecordManager] 학습 기록 삭제 - sectionCount={}", sectionIds.size());
    }

    /** 회차의 학습 기록과 그 학습 기록의 문장 기록의 행을 DB에서 지운다. */
    @Transactional
    public void purge(List<Long> sectionIds) {
        sentenceRecordRepository.deleteByStudyRecordSectionIdIn(sectionIds);
        studyRecordRepository.deleteBySectionIdIn(sectionIds);

        log.info("[StudyRecordManager] 학습 기록 정리 - sectionCount={}", sectionIds.size());
    }

    private static boolean violatesInProgressConstraint(DataIntegrityViolationException ex) {
        for (Throwable cause = ex; cause != null; cause = cause.getCause()) {
            if (cause instanceof ConstraintViolationException violation) {
                return StudyRecord.IN_PROGRESS_CONSTRAINT.equalsIgnoreCase(violation.getConstraintName());
            }
        }
        return false;
    }

    private Optional<StudyRecord> findInProgress(Long memberId, Long sectionId, Activity activity) {
        return studyRecordRepository.findByMemberIdAndSectionIdAndActivityAndInProgressTrueAndStatus(
            memberId,
            sectionId,
            activity,
            EntityStatus.ACTIVE
        );
    }

}
