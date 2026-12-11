package com.ttadak.material.application.dto;

import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record NewPastedMaterial(
    String title,
    String text
) {

    public static NewPastedMaterial of(String title, String text) {
        return NewPastedMaterial.builder()
            .title(title)
            .text(text)
            .build();
    }

}
