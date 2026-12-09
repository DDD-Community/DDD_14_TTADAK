package com.ttadak.material.presentation.dto;

import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.ProcessingStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record MaterialUploadResponse(
    @Schema(description = "자료 id", example = "12")
    Long materialId,

    @Schema(description = "처리 상태. 업로드 직후는 EXTRACTING이다", example = "EXTRACTING")
    ProcessingStatus status
) {

    public static MaterialUploadResponse from(Material material) {
        return MaterialUploadResponse.builder()
            .materialId(material.getId())
            .status(material.getProcessingStatus())
            .build();
    }

}
