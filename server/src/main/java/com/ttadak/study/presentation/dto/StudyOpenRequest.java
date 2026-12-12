package com.ttadak.study.presentation.dto;

import com.ttadak.study.application.dto.OpenStudy;
import com.ttadak.study.domain.Activity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record StudyOpenRequest(
    @Schema(description = "단계. TYPING: 따라 쓰기, BLANKS: 빈칸, RECALL: 백지. 1사이클에는 TYPING만 연다", example = "TYPING")
    @NotNull(message = "단계는 비어 있을 수 없습니다.")
    Activity activity
) {

    public OpenStudy toOpenStudy(Long sectionId) {
        return OpenStudy.of(sectionId, activity);
    }

}
