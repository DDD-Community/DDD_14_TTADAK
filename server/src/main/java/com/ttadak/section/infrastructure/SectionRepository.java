package com.ttadak.section.infrastructure;

import com.ttadak.section.domain.Section;
import com.ttadak.section.domain.SectionSummary;
import com.ttadak.shared.entity.EntityStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SectionRepository extends JpaRepository<Section, Long> {

    List<SectionSummary> findAllByMaterialIdAndStatusOrderBySectionOrder(Long materialId, EntityStatus status);

}
