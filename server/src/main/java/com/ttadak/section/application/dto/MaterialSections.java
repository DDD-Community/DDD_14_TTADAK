package com.ttadak.section.application.dto;

import com.ttadak.material.domain.Material;
import com.ttadak.section.domain.Sections;
import com.ttadak.section.domain.TypingSectionIds;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record MaterialSections(
    String materialTitle,
    Sections sections,
    TypingSectionIds typingSectionIds
) {

    public static MaterialSections of(Material material, Sections sections, TypingSectionIds typingSectionIds) {
        return MaterialSections.builder()
            .materialTitle(material.getTitle())
            .sections(sections)
            .typingSectionIds(typingSectionIds)
            .build();
    }

}
