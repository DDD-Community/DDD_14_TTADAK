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
import org.springframework.data.jpa.repository.Query;

public interface MaterialRepository extends JpaRepository<Material, Long>, MaterialQueryDslRepository {

    Optional<Material> findByIdAndStatus(Long id, EntityStatus status);

    Optional<Material> findByIdAndMemberIdAndStatus(Long id, Long memberId, EntityStatus status);

    /** 같은 자료의 확정, 다시 나누기, 삭제, 이름 바꾸기를 차례로 처리하려고 그 행을 잠가 읽는다. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Material> findWithLockByIdAndMemberIdAndStatus(Long id, Long memberId, EntityStatus status);

    /** 회차 나누기의 결과 저장을 같은 자료의 삭제와 차례로 처리하려고 그 행을 잠가 읽는다. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Material> findWithLockByIdAndStatus(Long id, EntityStatus status);

    /** 지운 시각이 기준 시각과 같거나 이른 삭제 상태의 자료 id를 읽는다. */
    @Query("select m.id from Material m where m.status = :status and m.deletedAt <= :deletedAt")
    List<Long> findIdsByStatusAndDeletedAtLessThanEqual(EntityStatus status, LocalDateTime deletedAt);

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
