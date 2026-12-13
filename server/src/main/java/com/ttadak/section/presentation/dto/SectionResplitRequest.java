package com.ttadak.section.presentation.dto;

import com.ttadak.section.application.dto.ResplitDraft;
import com.ttadak.section.domain.SplitMethod;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record SectionResplitRequest(
    @Schema(description = "나누기 방식. AUTO는 AI가 회차를 나누고, NONE은 AI가 경계를 정하지 않고 자료 전체를 1회차로 만든다", example = "AUTO")
    @NotNull(message = "나누기 방식은 비어 있을 수 없습니다.")
    SplitMethod splitMethod
) {

    public ResplitDraft toResplitDraft(Long materialId) {
        return ResplitDraft.of(materialId, splitMethod);
    }

}
