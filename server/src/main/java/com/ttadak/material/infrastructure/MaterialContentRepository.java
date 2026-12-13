package com.ttadak.material.infrastructure;

import com.ttadak.material.domain.MaterialContent;
import com.ttadak.shared.entity.EntityStatus;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface MaterialContentRepository extends JpaRepository<MaterialContent, Long> {

    Optional<MaterialContent> findByMaterialIdAndStatus(Long materialId, EntityStatus status);

    @Query("""
        SELECT new com.ttadak.material.infrastructure.DraftSectionCount(
            c.materialId,
            cast(function('jsonb_array_length', c.draft) as integer)
        )
        FROM MaterialContent c
        WHERE c.materialId IN :materialIds AND c.status = :status
        """)
    List<DraftSectionCount> findDraftSectionCountsByMaterialIdInAndStatus(
        Collection<Long> materialIds,
        EntityStatus status
    );

}
