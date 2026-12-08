package com.ttadak.study.fixture;

import com.ttadak.study.domain.SentenceRecord;
import com.ttadak.study.domain.SentenceRecordDetail;
import java.time.LocalDateTime;

public final class SentenceRecordFixture {

    private Long studyRecordId = 1L;
    private Long sentenceId = 1L;
    private int durationSec = 40;
    private SentenceRecordDetail detail = SentenceRecordDetail.builder()
        .cellCount(31)
        .firstCorrectCount(29)
        .build();
    private LocalDateTime now = LocalDateTime.of(2026, 12, 8, 9, 1);

    private SentenceRecordFixture() {
    }

    public static SentenceRecordFixture sentenceRecord() {
        return new SentenceRecordFixture();
    }

    public SentenceRecordFixture studyRecordId(Long studyRecordId) {
        this.studyRecordId = studyRecordId;
        return this;
    }

    public SentenceRecordFixture sentenceId(Long sentenceId) {
        this.sentenceId = sentenceId;
        return this;
    }

    public SentenceRecordFixture detail(SentenceRecordDetail detail) {
        this.detail = detail;
        return this;
    }

    public SentenceRecord create() {
        return SentenceRecord.write(studyRecordId, sentenceId, durationSec, detail, now);
    }

}
