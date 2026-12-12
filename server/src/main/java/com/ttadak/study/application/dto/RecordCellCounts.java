package com.ttadak.study.application.dto;

import com.ttadak.study.implement.SubmittedCellCount;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record RecordCellCounts(
    Long studyRecordId,
    List<CellCountInput> cellCounts
) {

    public static RecordCellCounts of(Long studyRecordId, List<CellCountInput> cellCounts) {
        return RecordCellCounts.builder()
            .studyRecordId(studyRecordId)
            .cellCounts(List.copyOf(cellCounts))
            .build();
    }

    public List<SubmittedCellCount> toSubmittedCellCounts() {
        return cellCounts.stream()
            .map(CellCountInput::toSubmittedCellCount)
            .toList();
    }

    @Builder(access = AccessLevel.PRIVATE)
    public record CellCountInput(
        Long sentenceId,
        int cellCount
    ) {

        public static CellCountInput of(Long sentenceId, int cellCount) {
            return CellCountInput.builder()
                .sentenceId(sentenceId)
                .cellCount(cellCount)
                .build();
        }

        public SubmittedCellCount toSubmittedCellCount() {
            return new SubmittedCellCount(sentenceId, cellCount);
        }

    }

}
