package com.ttadak.study.application.dto;

import com.ttadak.study.domain.SentenceRecords;
import com.ttadak.study.domain.StudyProgress;
import com.ttadak.study.domain.StudyRecord;
import lombok.AccessLevel;
import lombok.Builder;

/** 판이 끝났는지, 끝났으면 쓴 글자 수, 그리고 진행 값. */
@Builder(access = AccessLevel.PRIVATE)
public record StudyResult(
    boolean completed,
    Integer writtenCharCount,
    StudyProgress progress
) {

    public static StudyResult of(StudyRecord studyRecord, SentenceRecords sentenceRecords) {
        return StudyResult.builder()
            .completed(!studyRecord.isInProgress())
            .writtenCharCount(studyRecord.writtenCharCount())
            .progress(studyRecord.progress(sentenceRecords))
            .build();
    }

}
