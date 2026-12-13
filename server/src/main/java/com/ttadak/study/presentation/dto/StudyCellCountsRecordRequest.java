package com.ttadak.study.presentation.dto;

import com.ttadak.study.application.dto.RecordCellCounts;
import com.ttadak.study.application.dto.RecordCellCounts.CellCountInput;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record StudyCellCountsRecordRequest(
    @Schema(description = "회차의 문장마다 하나. 빠진 문장, 같은 문장 둘, 이 회차가 아닌 문장이 있으면 거절한다. 이미 칸 수를 남긴 판이면 검사하지 않고 버린다")
    @NotNull(message = "칸 수 목록은 비어 있을 수 없습니다.")
    @Valid
    List<@NotNull(message = "칸 수는 비어 있을 수 없습니다.") CellCountRequest> cellCounts
) {

    public RecordCellCounts toRecordCellCounts(Long studyRecordId) {
        List<CellCountInput> cellCountInputs = cellCounts.stream()
            .map(cellCount -> CellCountInput.of(cellCount.sentenceId(), cellCount.cellCount()))
            .toList();

        return RecordCellCounts.of(studyRecordId, cellCountInputs);
    }

    public record CellCountRequest(
        @Schema(description = "문장 id", example = "9002")
        @NotNull(message = "문장 id는 비어 있을 수 없습니다.")
        Long sentenceId,

        @Schema(description = "문장의 칠 글의 글자 수. 0 이상이다. 칠 글이 없는 문장은 0이다", example = "25")
        @NotNull(message = "칸 수는 비어 있을 수 없습니다.")
        Integer cellCount
    ) {

    }

}
