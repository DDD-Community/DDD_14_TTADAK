package com.ttadak.section.implement;

import com.ttadak.material.implement.MaterialReader;
import com.ttadak.section.domain.Section;
import com.ttadak.section.domain.SectionSummary;
import com.ttadak.section.domain.Sections;
import com.ttadak.section.infrastructure.SectionRepository;
import com.ttadak.shared.entity.EntityStatus;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class SectionReader {

    private final SectionRepository sectionRepository;
    private final MaterialReader materialReader;

    /** 회원의 삭제되지 않은 자료에 있는 삭제되지 않은 회차를 찾는다. */
    public Section find(Long memberId, Long sectionId) {
        Section section = sectionRepository.findByIdAndStatus(sectionId, EntityStatus.ACTIVE)
            .orElseThrow(() -> new CustomException(ErrorCode.DEFAULT_NOT_FOUND));
        materialReader.find(memberId, section.getMaterialId());

        return section;
    }

    public Sections findAll(Long materialId) {
        List<SectionSummary> sections = sectionRepository.findAllByMaterialIdAndStatusOrderBySectionOrder(
            materialId,
            EntityStatus.ACTIVE
        );

        return new Sections(sections);
    }

}
