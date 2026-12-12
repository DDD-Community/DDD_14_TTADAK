package com.ttadak.study.infrastructure;

import com.ttadak.shared.entity.EntityStatus;
import com.ttadak.study.domain.Activity;
import com.ttadak.study.domain.SentenceRecord;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface SentenceRecordRepository extends JpaRepository<SentenceRecord, Long> {

    List<SentenceRecord> findAllByStudyRecordIdAndStatus(Long studyRecordId, EntityStatus status);

    /** 같은 회원, 회차, 단계에서 주어진 판을 뺀 다른 판의 삭제되지 않은 문장 기록을 삭제 상태로 바꾼다. */
    @Transactional
    @Modifying(clearAutomatically = true)
    @Query("""
        UPDATE SentenceRecord sentenceRecord
        SET sentenceRecord.status = com.ttadak.shared.entity.EntityStatus.DELETED,
            sentenceRecord.deletedAt = :now,
            sentenceRecord.updatedAt = :now
        WHERE sentenceRecord.status = com.ttadak.shared.entity.EntityStatus.ACTIVE
          AND sentenceRecord.studyRecordId IN (
            SELECT studyRecord.id
            FROM StudyRecord studyRecord
            WHERE studyRecord.memberId = :memberId
              AND studyRecord.sectionId = :sectionId
              AND studyRecord.activity = :activity
              AND studyRecord.id <> :studyRecordId
          )
        """)
    int deleteAllOfOtherStudyRecords(
        @Param("memberId") Long memberId,
        @Param("sectionId") Long sectionId,
        @Param("activity") Activity activity,
        @Param("studyRecordId") Long studyRecordId,
        @Param("now") LocalDateTime now
    );

}
