package com.ttadak.section.application.dto;

import com.ttadak.material.domain.Material;
import com.ttadak.section.domain.Section;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record ConfirmedMaterial(
    Material material,
    List<Section> sections
) {

    public static ConfirmedMaterial of(Material material, List<Section> sections) {
        return ConfirmedMaterial.builder()
            .material(material)
            .sections(sections)
            .build();
    }

}
