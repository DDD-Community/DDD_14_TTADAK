package com.ttadak.study.infrastructure;

import com.ttadak.shared.entity.EntityStatus;
import com.ttadak.study.domain.Activity;
import com.ttadak.study.domain.StudyRecord;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudyRecordRepository extends JpaRepository<StudyRecord, Long> {

    Optional<StudyRecord> findByIdAndMemberIdAndStatus(Long id, Long memberId, EntityStatus status);

    /** 지금 트랜잭션에서만 행의 잠금을 기다리는 시간의 상한을 건다(ADR-0015). */
    @Query(value = "SELECT set_config('lock_timeout', :timeout, true)", nativeQuery = true)
    String setLocalLockTimeout(@Param("timeout") String timeout);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<StudyRecord> findWithLockByIdAndMemberIdAndStatus(Long id, Long memberId, EntityStatus status);

    Optional<StudyRecord> findByMemberIdAndSectionIdAndActivityAndInProgressTrueAndStatus(
        Long memberId,
        Long sectionId,
        Activity activity,
        EntityStatus status
    );

    List<StudyRecord> findBySectionIdInAndActivityAndStatus(
        Collection<Long> sectionIds,
        Activity activity,
        EntityStatus status
    );

    @Query("""
        SELECT DISTINCT s.materialId
        FROM StudyRecord r, Section s
        WHERE r.sectionId = s.id
          AND s.materialId IN :materialIds
          AND r.status = :status
          AND s.status = :status
        """)
    List<Long> findMaterialIdsByMaterialIdInAndStatus(Collection<Long> materialIds, EntityStatus status);

    @Modifying
    @Query("""
        update StudyRecord sr
        set sr.status = com.ttadak.shared.entity.EntityStatus.DELETED,
            sr.deletedAt = :deletedAt,
            sr.updatedAt = :deletedAt
        where sr.sectionId in :sectionIds
            and sr.status = :status
        """)
    int softDeleteBySectionIdInAndStatus(Collection<Long> sectionIds, EntityStatus status, LocalDateTime deletedAt);

    /** 회차의 학습 기록 행을 DB에서 지운다. 삭제 상태인지 보지 않는다. */
    @Modifying
    @Query("delete from StudyRecord sr where sr.sectionId in :sectionIds")
    int deleteBySectionIdIn(Collection<Long> sectionIds);

}
