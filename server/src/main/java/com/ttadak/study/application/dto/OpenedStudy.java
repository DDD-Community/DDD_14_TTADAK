package com.ttadak.study.application.dto;

import com.ttadak.section.domain.Section;
import com.ttadak.section.domain.Sentence;
import com.ttadak.study.domain.SentenceRecords;
import com.ttadak.study.domain.StudyRecord;
import java.util.List;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Builder;

/** 연 판과 그 회차의 문장. 문장 기록이 있는 문장의 id를 함께 둔다. */
@Builder(access = AccessLevel.PRIVATE)
public record OpenedStudy(
    StudyRecord studyRecord,
    Section section,
    List<Sentence> sentences,
    Set<Long> writtenSentenceIds
) {

    public static OpenedStudy of(
        StudyRecord studyRecord,
        Section section,
        List<Sentence> sentences,
        SentenceRecords sentenceRecords
    ) {
        return OpenedStudy.builder()
            .studyRecord(studyRecord)
            .section(section)
            .sentences(sentences)
            .writtenSentenceIds(sentenceRecords.sentenceIds())
            .build();
    }

}
