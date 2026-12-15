package com.ttadak.study.fixture;

import com.ttadak.study.domain.Activity;
import com.ttadak.study.domain.StudyRecord;
import java.time.LocalDateTime;
import org.springframework.test.util.ReflectionTestUtils;

public final class StudyRecordFixture {

    private Long id;
    private Long memberId = 1L;
    private Long sectionId = 1L;
    private Activity activity = Activity.TYPING;
    private LocalDateTime now = LocalDateTime.of(2026, 12, 12, 9, 0);
    private LocalDateTime completedAt;

    private StudyRecordFixture() {
    }

    public static StudyRecordFixture studyRecord() {
        return new StudyRecordFixture();
    }

    public StudyRecordFixture id(Long id) {
        this.id = id;
        return this;
    }

    public StudyRecordFixture memberId(Long memberId) {
        this.memberId = memberId;
        return this;
    }

    public StudyRecordFixture sectionId(Long sectionId) {
        this.sectionId = sectionId;
        return this;
    }

    public StudyRecordFixture activity(Activity activity) {
        this.activity = activity;
        return this;
    }

    public StudyRecordFixture completedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
        return this;
    }

    public StudyRecord create() {
        StudyRecord studyRecord = StudyRecord.start(memberId, sectionId, activity, now);
        ReflectionTestUtils.setField(studyRecord, "id", id);
        // 완료 시각이 있으면 끝낸 판이다.
        if (completedAt != null) {
            ReflectionTestUtils.setField(studyRecord, "completedAt", completedAt);
            ReflectionTestUtils.setField(studyRecord, "inProgress", null);
        }

        return studyRecord;
    }

}
