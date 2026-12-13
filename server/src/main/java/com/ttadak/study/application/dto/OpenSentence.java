package com.ttadak.study.application.dto;

import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record OpenSentence(
    Long studyRecordId,
    int seq
) {

    public static OpenSentence of(Long studyRecordId, int seq) {
        return OpenSentence.builder()
            .studyRecordId(studyRecordId)
            .seq(seq)
            .build();
    }

}
