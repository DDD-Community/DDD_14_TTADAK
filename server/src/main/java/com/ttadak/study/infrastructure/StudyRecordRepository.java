package com.ttadak.study.infrastructure;

import com.ttadak.shared.entity.EntityStatus;
import com.ttadak.study.domain.Activity;
import com.ttadak.study.domain.StudyRecord;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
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

}
