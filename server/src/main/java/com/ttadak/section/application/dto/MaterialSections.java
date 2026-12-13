package com.ttadak.section.application.dto;

import com.ttadak.material.domain.Material;
import com.ttadak.section.domain.Sections;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record MaterialSections(
    String materialTitle,
    Sections sections
) {

    public static MaterialSections of(Material material, Sections sections) {
        return MaterialSections.builder()
            .materialTitle(material.getTitle())
            .sections(sections)
            .build();
    }

}
