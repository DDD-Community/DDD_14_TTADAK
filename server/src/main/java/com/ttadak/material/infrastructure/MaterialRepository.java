package com.ttadak.material.infrastructure;

import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.ProcessingStatus;
import com.ttadak.shared.entity.EntityStatus;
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
import org.springframework.transaction.annotation.Transactional;

public interface MaterialRepository extends JpaRepository<Material, Long> {

    Optional<Material> findByIdAndStatus(Long id, EntityStatus status);

    Optional<Material> findByIdAndMemberIdAndStatus(Long id, Long memberId, EntityStatus status);

    /** 같은 자료의 확정, 다시 나누기, 이름 바꾸기를 차례로 처리하려고 그 행을 잠가 읽는다. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Material> findWithLockByIdAndMemberIdAndStatus(Long id, Long memberId, EntityStatus status);

    /** 지금 트랜잭션에서만 행의 잠금을 기다리는 시간의 상한을 건다(ADR-0015). */
    @Query(value = "SELECT set_config('lock_timeout', :timeout, true)", nativeQuery = true)
    String setLocalLockTimeout(@Param("timeout") String timeout);

    /**
     * 삭제되지 않은 자료의 최근 학습 시각을 R-MAT-13대로 바꾼다. 비교와 쓰기를 한 문장으로 해, 자료 행을 잠그지 않아도 겹친 갱신이 늦은 시각을 덮지 않는다(ADR-0015).
     */
    @Transactional
    @Modifying(clearAutomatically = true)
    @Query("""
        UPDATE Material material
        SET material.lastStudiedAt = :now,
            material.updatedAt = :now
        WHERE material.id = :id
          AND material.status = com.ttadak.shared.entity.EntityStatus.ACTIVE
          AND (material.lastStudiedAt IS NULL OR material.lastStudiedAt < :now)
        """)
    int updateLastStudiedAtIfEarlierAndActive(@Param("id") Long id, @Param("now") LocalDateTime now);

    List<Material> findAllByProcessingStatusAndCreatedAtBeforeAndStatus(
        ProcessingStatus processingStatus,
        LocalDateTime createdAt,
        EntityStatus status
    );

    List<Material> findAllByProcessingStatusInAndUpdatedAtBeforeAndStatus(
        Collection<ProcessingStatus> processingStatuses,
        LocalDateTime updatedAt,
        EntityStatus status
    );

}
