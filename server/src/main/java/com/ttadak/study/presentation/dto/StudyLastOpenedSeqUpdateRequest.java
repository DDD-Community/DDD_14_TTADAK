package com.ttadak.study.presentation.dto;

import com.ttadak.study.application.dto.OpenSentence;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record StudyLastOpenedSeqUpdateRequest(
    @Schema(description = "연 문장의 순번. 1 이상, 회차의 문장 수 이하다", example = "3")
    @NotNull(message = "이어 하기 위치는 비어 있을 수 없습니다.")
    Integer lastOpenedSeq
) {

    public OpenSentence toOpenSentence(Long studyRecordId) {
        return OpenSentence.of(studyRecordId, lastOpenedSeq);
    }

}
