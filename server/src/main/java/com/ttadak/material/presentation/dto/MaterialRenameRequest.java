package com.ttadak.material.presentation.dto;

import com.ttadak.material.application.dto.RenameMaterial;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record MaterialRenameRequest(
    @Schema(description = "새 자료 이름. 앞뒤 공백을 지운 뒤 1~30자", example = "한국사 핵심정리")
    @NotNull(message = "자료 이름은 필수입니다.")
    String title
) {

    public RenameMaterial toRenameMaterial(Long materialId) {
        return RenameMaterial.of(materialId, title);
    }

}
