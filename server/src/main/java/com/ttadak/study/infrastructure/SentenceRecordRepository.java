package com.ttadak.study.infrastructure;

import com.ttadak.shared.entity.EntityStatus;
import com.ttadak.study.domain.Activity;
import com.ttadak.study.domain.SentenceRecord;
import java.time.LocalDateTime;
import java.util.Collection;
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

    /** 회차의 학습 기록에 딸린 문장 기록을 삭제 상태로 바꾼다. 문장 기록이 많아 엔티티로 읽지 않는다. */
    @Modifying
    @Query("""
        update SentenceRecord sr
        set sr.status = com.ttadak.shared.entity.EntityStatus.DELETED,
            sr.deletedAt = :deletedAt,
            sr.updatedAt = :deletedAt
        where sr.studyRecordId in (
                select studyRecord.id
                from StudyRecord studyRecord
                where studyRecord.sectionId in :sectionIds
            )
            and sr.status = :status
        """)
    int softDeleteByStudyRecordSectionIdInAndStatus(
        Collection<Long> sectionIds,
        EntityStatus status,
        LocalDateTime deletedAt
    );

    /** 회차의 학습 기록에 딸린 문장 기록 행을 DB에서 지운다. 삭제 상태인지 보지 않고, 문장 기록이 많아 엔티티로 읽지 않는다. */
    @Modifying
    @Query("""
        delete from SentenceRecord sr
        where sr.studyRecordId in (
            select studyRecord.id
            from StudyRecord studyRecord
            where studyRecord.sectionId in :sectionIds
        )
        """)
    int deleteByStudyRecordSectionIdIn(Collection<Long> sectionIds);

}
