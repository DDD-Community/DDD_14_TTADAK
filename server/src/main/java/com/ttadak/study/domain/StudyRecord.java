package com.ttadak.study.domain;

import static java.util.Objects.requireNonNull;

import com.ttadak.shared.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
public class StudyRecord extends BaseEntity {

    @Column(nullable = false)
    private Long memberId;

    @Column(nullable = false)
    private Long sectionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Activity activity;

    @Column(nullable = false)
    private int lastOpenedSeq;

    @Column(nullable = false)
    private int peekCount;

    @Column(nullable = false)
    private LocalDateTime startedAt;

    private LocalDateTime completedAt;

    private LocalDateTime abandonedAt;

    public static StudyRecord start(Long memberId, Long sectionId, Activity activity, LocalDateTime now) {
        StudyRecord studyRecord = new StudyRecord();

        studyRecord.memberId = requireNonNull(memberId, "memberId");
        studyRecord.sectionId = requireNonNull(sectionId, "sectionId");
        studyRecord.activity = requireNonNull(activity, "activity");
        studyRecord.startedAt = requireNonNull(now, "now");
        studyRecord.lastOpenedSeq = 0;
        studyRecord.peekCount = 0;

        return studyRecord;
    }

}
