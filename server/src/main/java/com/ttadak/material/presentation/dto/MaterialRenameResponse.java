package com.ttadak.material.presentation.dto;

import com.ttadak.material.domain.Material;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record MaterialRenameResponse(
    @Schema(description = "자료 id", example = "12")
    Long materialId,

    @Schema(description = "바뀐 자료 이름. 앞뒤 공백을 지운 값이다", example = "한국사 핵심정리")
    String title
) {

    public static MaterialRenameResponse from(Material material) {
        return MaterialRenameResponse.builder()
            .materialId(material.getId())
            .title(material.getTitle())
            .build();
    }

}
