package com.ttadak.section.presentation.dto;

import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.ProcessingStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record SectionResplitResponse(
    @Schema(description = "자료 id", example = "12")
    Long materialId,

    @Schema(description = "처리 상태. 다시 나누기를 시작한 직후는 AUTO이면 SPLITTING, NONE이면 REFINING이다", example = "SPLITTING")
    ProcessingStatus status
) {

    public static SectionResplitResponse from(Material material) {
        return SectionResplitResponse.builder()
            .materialId(material.getId())
            .status(material.getProcessingStatus())
            .build();
    }

}
