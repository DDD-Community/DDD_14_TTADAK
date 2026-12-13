package com.ttadak.study.application.dto;

import com.ttadak.study.implement.NewSentence;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record NewSentenceRecord(
    Long studyRecordId,
    Long sentenceId,
    int firstCorrectCount,
    int durationSec,
    LocalDateTime completedAt
) {

    public static NewSentenceRecord of(
        Long studyRecordId,
        Long sentenceId,
        int firstCorrectCount,
        int durationSec,
        LocalDateTime completedAt
    ) {
        return NewSentenceRecord.builder()
            .studyRecordId(studyRecordId)
            .sentenceId(sentenceId)
            .firstCorrectCount(firstCorrectCount)
            .durationSec(durationSec)
            .completedAt(completedAt)
            .build();
    }

    public NewSentence toNewSentence() {
        return new NewSentence(sentenceId, firstCorrectCount, durationSec, completedAt);
    }

}
