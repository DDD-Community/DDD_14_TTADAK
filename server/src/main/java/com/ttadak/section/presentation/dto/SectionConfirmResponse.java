package com.ttadak.section.presentation.dto;

import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.ProcessingStatus;
import com.ttadak.section.application.dto.ConfirmedMaterial;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record SectionConfirmResponse(
    @Schema(description = "자료 id", example = "12")
    Long materialId,

    @Schema(description = "처리 상태. 확정한 직후는 CONFIRMED다", example = "CONFIRMED")
    ProcessingStatus status,

    @Schema(description = "저장한 회차 수", example = "3")
    int sectionCount
) {

    public static SectionConfirmResponse from(ConfirmedMaterial confirmedMaterial) {
        Material material = confirmedMaterial.material();

        return SectionConfirmResponse.builder()
            .materialId(material.getId())
            .status(material.getProcessingStatus())
            .sectionCount(confirmedMaterial.sections().size())
            .build();
    }

}
