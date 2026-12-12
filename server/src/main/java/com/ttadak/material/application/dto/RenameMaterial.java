package com.ttadak.material.application.dto;

import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record RenameMaterial(
    Long materialId,
    String title
) {

    public static RenameMaterial of(Long materialId, String title) {
        return RenameMaterial.builder()
            .materialId(materialId)
            .title(title)
            .build();
    }

}
