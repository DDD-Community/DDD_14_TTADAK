package com.ttadak.section.application.dto;

import com.ttadak.material.domain.Material;
import com.ttadak.section.domain.Draft;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record MaterialDraft(
    String materialTitle,
    Draft draft
) {

    public static MaterialDraft of(Material material, Draft draft) {
        return MaterialDraft.builder()
            .materialTitle(material.getTitle())
            .draft(draft)
            .build();
    }

}
