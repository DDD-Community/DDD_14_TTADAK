package com.ttadak.material.presentation.dto;

import com.ttadak.material.domain.InputType;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.ProcessingStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record MaterialUploadResponse(
    @Schema(description = "자료 id", example = "1")
    Long materialId,

    @Schema(description = "자료 이름", example = "토익 기출 문제")
    String title,

    @Schema(description = "입력 방식", example = "FILE")
    InputType inputType,

    @Schema(description = "처리 상태. 올린 직후는 EXTRACTING이다", example = "EXTRACTING")
    ProcessingStatus status,

    @Schema(description = "올린 시각 (KST)", example = "2026-12-07T10:30:00")
    LocalDateTime createdAt
) {

    public static MaterialUploadResponse from(Material material) {
        return MaterialUploadResponse.builder()
            .materialId(material.getId())
            .title(material.getName().value())
            .inputType(material.getInputType())
            .status(material.getProcessingStatus())
            .createdAt(material.getCreatedAt())
            .build();
    }

}
