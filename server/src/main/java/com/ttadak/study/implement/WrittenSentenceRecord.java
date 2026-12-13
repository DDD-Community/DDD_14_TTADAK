package com.ttadak.study.implement;

import com.ttadak.study.domain.SentenceRecords;
import com.ttadak.study.domain.StudyRecord;

/** 문장 기록을 남긴 뒤의 판과 그 판의 문장 기록. 새 기록을 남겼으면 written이 true이고, 이미 기록이 있어 버렸으면 false다. */
public record WrittenSentenceRecord(
    StudyRecord studyRecord,
    SentenceRecords sentenceRecords,
    boolean written
) {

}
