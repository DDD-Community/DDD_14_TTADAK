package com.ttadak.study.presentation.dto;

import com.ttadak.study.application.dto.NewSentenceRecord;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.LocalDateTime;

public record StudySentenceRecordWriteRequest(
    @Schema(description = "마친 문장의 id", example = "9003")
    @NotNull(message = "문장 id는 비어 있을 수 없습니다.")
    Long sentenceId,

    @Schema(description = "처음에 맞은 칸 수. 판에 남긴 이 문장의 칸 수 이하다", example = "15")
    @NotNull(message = "처음에 맞은 칸 수는 비어 있을 수 없습니다.")
    @PositiveOrZero(message = "처음에 맞은 칸 수는 0 이상이어야 합니다.")
    Integer firstCorrectCount,

    @Schema(description = "쓴 시간(초). 첫 키부터 일치까지이고, 키 사이 30초가 넘는 간격은 뺀다", example = "12")
    @NotNull(message = "쓴 시간은 비어 있을 수 없습니다.")
    @PositiveOrZero(message = "쓴 시간은 0 이상이어야 합니다.")
    Integer durationSec,

    @Schema(description = "문장을 마친 시각. 다시 보낼 때도 처음 마친 시각이다", example = "2026-12-11T21:30:05")
    @NotNull(message = "문장을 마친 시각은 비어 있을 수 없습니다.")
    LocalDateTime completedAt
) {

    public NewSentenceRecord toNewSentenceRecord(Long studyRecordId) {
        return NewSentenceRecord.of(studyRecordId, sentenceId, firstCorrectCount, durationSec, completedAt);
    }

}
