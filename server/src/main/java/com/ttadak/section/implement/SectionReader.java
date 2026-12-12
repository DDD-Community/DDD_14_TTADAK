package com.ttadak.section.implement;

import com.ttadak.section.domain.SectionSummary;
import com.ttadak.section.domain.Sections;
import com.ttadak.section.infrastructure.SectionRepository;
import com.ttadak.shared.entity.EntityStatus;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class SectionReader {

    private final SectionRepository sectionRepository;

    public Sections findAll(Long materialId) {
        List<SectionSummary> sections = sectionRepository.findAllByMaterialIdAndStatusOrderBySectionOrder(
            materialId,
            EntityStatus.ACTIVE
        );

        return new Sections(sections);
    }

}
