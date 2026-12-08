package com.ttadak.section.infrastructure;

import com.ttadak.section.domain.Section;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SectionRepository extends JpaRepository<Section, Long> {

}
