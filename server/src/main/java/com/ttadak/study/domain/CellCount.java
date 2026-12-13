package com.ttadak.study.domain;

import static java.util.Objects.requireNonNull;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.ttadak.shared.error.CustomException;

/** 판에 남긴 문장 하나의 칸 수. 칸 수는 0 이상이고, 0인 문장은 칠 글이 없다(LOG-703). */
@JsonPropertyOrder({"sentenceId", "seq", "cellCount"})
public record CellCount(
    Long sentenceId,
    int seq,
    int cellCount
) {

    public CellCount {
        requireNonNull(sentenceId, "sentenceId");
        if (cellCount < 0) {
            throw CustomException.validation("cellCounts", "칸 수는 0 이상이어야 합니다.");
        }
    }

}
