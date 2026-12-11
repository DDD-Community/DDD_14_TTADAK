package com.ttadak.section.infrastructure;

import com.ttadak.section.domain.Section;
import com.ttadak.section.domain.SectionSummary;
import com.ttadak.shared.entity.EntityStatus;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SectionRepository extends JpaRepository<Section, Long> {

    List<Section> findAllByMaterialIdAndStatus(Long materialId, EntityStatus status);

    List<SectionSummary> findAllByMaterialIdAndStatusOrderBySectionOrder(Long materialId, EntityStatus status);

    @Query("""
        SELECT new com.ttadak.section.infrastructure.MaterialSectionTotal(s.materialId, COUNT(s), SUM(s.characterCount))
        FROM Section s
        WHERE s.materialId IN :materialIds AND s.status = :status
        GROUP BY s.materialId
        """)
    List<MaterialSectionTotal> findTotalsByMaterialIdInAndStatus(Collection<Long> materialIds, EntityStatus status);

}
