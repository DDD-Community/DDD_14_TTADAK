package com.ttadak.study.implement;

import static java.util.Objects.requireNonNull;

import java.time.LocalDateTime;

/** 브라우저가 보낸 문장 하나를 마친 결과. 칸 수는 판에 남긴 값을 쓰므로 없다. */
public record NewSentence(
    Long sentenceId,
    int firstCorrectCount,
    int durationSec,
    LocalDateTime completedAt
) {

    public NewSentence {
        requireNonNull(sentenceId, "sentenceId");
        requireNonNull(completedAt, "completedAt");
    }

}
