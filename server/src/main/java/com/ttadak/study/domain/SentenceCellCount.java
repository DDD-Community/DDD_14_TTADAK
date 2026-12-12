package com.ttadak.study.domain;

import static java.util.Objects.requireNonNull;

/** 브라우저가 보낸 문장 하나의 칸 수. 판에 남길 때 검사한다. 이미 칸 수를 남긴 판에 온 값은 검사하지 않고 버린다(R-STUDY-9). */
public record SentenceCellCount(
    Long sentenceId,
    int cellCount
) {

    public SentenceCellCount {
        requireNonNull(sentenceId, "sentenceId");
    }

}
