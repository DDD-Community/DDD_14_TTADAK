package com.ttadak.material.infrastructure;

import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.ProcessingStatus;
import com.ttadak.shared.entity.EntityStatus;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface MaterialRepository extends JpaRepository<Material, Long> {

    Optional<Material> findByIdAndStatus(Long id, EntityStatus status);

    Optional<Material> findByIdAndMemberIdAndStatus(Long id, Long memberId, EntityStatus status);

    List<Material> findAllByProcessingStatusAndCreatedAtBeforeAndStatus(
        ProcessingStatus processingStatus,
        LocalDateTime createdAt,
        EntityStatus status
    );

    @Query("""
        SELECT m FROM Material m
        WHERE m.processingStatus = :processingStatus
          AND m.updatedAt < :updatedBefore
          AND m.status = :status
          AND NOT EXISTS (
            SELECT 1 FROM MaterialContent c
            WHERE c.materialId = m.id AND c.draft IS NOT NULL
          )
        """)
    List<Material> findAllWithoutDraftUpdatedBeforeAndStatus(
        ProcessingStatus processingStatus,
        LocalDateTime updatedBefore,
        EntityStatus status
    );

}
