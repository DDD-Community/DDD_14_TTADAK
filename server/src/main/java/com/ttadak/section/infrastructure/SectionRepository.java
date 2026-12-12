package com.ttadak.section.infrastructure;

import com.ttadak.section.domain.Section;
import com.ttadak.section.domain.SectionSummary;
import com.ttadak.shared.entity.EntityStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SectionRepository extends JpaRepository<Section, Long> {

    Optional<Section> findByIdAndStatus(Long id, EntityStatus status);

    List<Section> findAllByMaterialIdAndStatus(Long materialId, EntityStatus status);

    List<SectionSummary> findAllByMaterialIdAndStatusOrderBySectionOrder(Long materialId, EntityStatus status);

}
