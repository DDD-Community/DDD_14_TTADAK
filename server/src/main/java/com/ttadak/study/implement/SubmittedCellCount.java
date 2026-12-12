package com.ttadak.study.implement;

import com.ttadak.study.domain.SentenceCellCount;

/** 브라우저가 보낸 문장 하나의 칸 수. 검사하기 전의 값이다. */
public record SubmittedCellCount(
    Long sentenceId,
    int cellCount
) {

    public SentenceCellCount toSentenceCellCount() {
        return new SentenceCellCount(sentenceId, cellCount);
    }

}
