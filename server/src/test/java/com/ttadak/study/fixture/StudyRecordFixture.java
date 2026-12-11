package com.ttadak.study.fixture;

import com.ttadak.study.domain.Activity;
import com.ttadak.study.domain.StudyRecord;
import java.time.LocalDateTime;

public final class StudyRecordFixture {

    private Long memberId = 1L;
    private Long sectionId = 1L;
    private Activity activity = Activity.TRACE;
    private LocalDateTime now = LocalDateTime.of(2026, 12, 8, 9, 0);

    private StudyRecordFixture() {
    }

    public static StudyRecordFixture studyRecord() {
        return new StudyRecordFixture();
    }

    public StudyRecordFixture sectionId(Long sectionId) {
        this.sectionId = sectionId;
        return this;
    }

    public StudyRecordFixture activity(Activity activity) {
        this.activity = activity;
        return this;
    }

    public StudyRecord create() {
        return StudyRecord.start(memberId, sectionId, activity, now);
    }

}
