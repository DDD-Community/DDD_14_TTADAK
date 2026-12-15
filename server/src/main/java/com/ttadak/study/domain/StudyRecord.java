package com.ttadak.study.domain;

import static java.util.Objects.requireNonNull;

import com.ttadak.shared.entity.BaseEntity;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** 학습 기록(판). 겹친 요청이 앞서 읽은 값으로 다른 칼럼을 덮지 않도록 바꾼 칼럼만 UPDATE한다. */
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "study_record", uniqueConstraints = {
    @UniqueConstraint(name = StudyRecord.IN_PROGRESS_CONSTRAINT, columnNames = {"member_id", "section_id", "activity",
        "in_progress"})
})
@DynamicUpdate
@Entity
public class StudyRecord extends BaseEntity {

    /** 진행 중인 판을 회원, 회차, 단계마다 하나로 지키는 유니크 제약의 이름(ADR-0014). */
    public static final String IN_PROGRESS_CONSTRAINT = "uk_study_record_in_progress";

    @Column(nullable = false)
    private Long memberId;

    @Column(nullable = false)
    private Long sectionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Activity activity;

    /** 판에 남긴 문장마다의 칸 수. 브라우저가 남기기 전에는 없다. */
    @JdbcTypeCode(SqlTypes.JSON)
    private List<CellCount> cellCounts;

    @Column(nullable = false)
    private int lastOpenedSeq;

    @Column(nullable = false)
    private int peekCount;

    @Column(nullable = false)
    private LocalDateTime startedAt;

    private LocalDateTime completedAt;

    private LocalDateTime abandonedAt;

    /** 진행 중인 판이면 TRUE이고, 끝낸 판이면 없다. 진행 중인 판을 회원, 회차, 단계마다 하나로 지키는 제약에 쓴다(ADR-0014). */
    private Boolean inProgress;

    /** 1사이클에는 따라 쓰기의 판만 시작한다(R-STUDY-8). */
    public static StudyRecord start(Long memberId, Long sectionId, Activity activity, LocalDateTime now) {
        requireNonNull(activity, "activity");
        if (activity != Activity.TYPING) {
            throw CustomException.validation(ErrorCode.STUDY_ACTIVITY_NOT_AVAILABLE, "activity");
        }

        StudyRecord studyRecord = new StudyRecord();

        studyRecord.memberId = requireNonNull(memberId, "memberId");
        studyRecord.sectionId = requireNonNull(sectionId, "sectionId");
        studyRecord.activity = activity;
        studyRecord.startedAt = requireNonNull(now, "now");
        studyRecord.lastOpenedSeq = 0;
        studyRecord.peekCount = 0;
        studyRecord.inProgress = Boolean.TRUE;

        return studyRecord;
    }

    /**
     * 칸 수를 처음 남긴다. 끝낸 판은 거절하고(R-STUDY-5), 이미 칸 수를 남긴 판은 새 값을 검사하지 않고 버린다(R-STUDY-9). 남긴 순간 모든 문장이 씀이면 판을
     * 끝낸다(R-STUDY-6).
     */
    public void recordCellCounts(
        List<SentenceCellCount> submitted,
        Map<Long, Integer> seqBySentenceId,
        SentenceRecords sentenceRecords,
        LocalDateTime now
    ) {
        if (!isInProgress()) {
            throw new CustomException(ErrorCode.STUDY_RECORD_NOT_IN_PROGRESS);
        }
        if (cellCounts != null) {
            return;
        }

        CellCounts recorded = CellCounts.of(submitted, seqBySentenceId);

        cellCounts = recorded.values();
        if (recorded.isAllWritten(sentenceRecords.sentenceIds())) {
            complete(now);
        }
    }

    /**
     * 판에 문장 하나를 쓴 기록을 만든다. 기록의 칸 수는 판에 남긴 그 문장의 칸 수다. 이미 기록이 있는 문장이면 새 기록을 버리고 빈 값을 준다(R-STUDY-2). 끝낸 판의 새 문장은
     * 거절한다(R-STUDY-5). 이 기록으로 모든 문장이 씀이면 판을 끝낸다(R-STUDY-6).
     */
    public Optional<SentenceRecord> writeSentence(
        Long sentenceId,
        int firstCorrectCount,
        int durationSec,
        LocalDateTime completedAt,
        SentenceRecords sentenceRecords,
        LocalDateTime now
    ) {
        if (sentenceRecords.contains(sentenceId)) {
            return Optional.empty();
        }
        if (!isInProgress()) {
            throw new CustomException(ErrorCode.STUDY_RECORD_NOT_IN_PROGRESS);
        }
        if (cellCounts == null) {
            throw new CustomException(ErrorCode.STUDY_CELL_COUNTS_NOT_RECORDED);
        }

        CellCounts recorded = new CellCounts(cellCounts);
        int cellCount = recorded.cellCountOf(sentenceId);
        if (firstCorrectCount > cellCount) {
            throw CustomException.validation("firstCorrectCount", "처음에 맞은 칸 수는 문장의 칸 수보다 클 수 없습니다.");
        }
        SentenceRecordDetail detail = SentenceRecordDetail.builder()
            .cellCount(cellCount)
            .firstCorrectCount(firstCorrectCount)
            .build();

        SentenceRecord written = SentenceRecord.write(getId(), sentenceId, durationSec, detail, completedAt);
        if (recorded.isAllWritten(sentenceRecords.with(written).sentenceIds())) {
            complete(now);
        }

        return Optional.of(written);
    }

    /** 연 문장의 순번을 이어 하기 위치로 남긴다. 끝낸 판은 거절하고(R-STUDY-5), 위치는 1부터 회차의 문장 수까지다. */
    public void openSentence(int seq, int sentenceCount) {
        if (!isInProgress()) {
            throw new CustomException(ErrorCode.STUDY_RECORD_NOT_IN_PROGRESS);
        }
        if (seq < 1 || seq > sentenceCount) {
            throw CustomException.validation("lastOpenedSeq", "이어 하기 위치는 1부터 회차의 문장 수까지입니다.");
        }

        lastOpenedSeq = seq;
    }

    public boolean isInProgress() {
        return inProgress != null;
    }

    /** 모든 문장을 써서 끝낸 판인지. */
    public boolean isCompleted() {
        return completedAt != null;
    }

    /** 칸 수를 남긴 판의 진행 값. */
    public StudyProgress progress(SentenceRecords sentenceRecords) {
        CellCounts recorded = new CellCounts(cellCounts);
        Set<Long> recordedSentenceIds = sentenceRecords.sentenceIds();

        return new StudyProgress(
            recorded.progressPercent(recordedSentenceIds),
            recorded.remainingSentenceCount(recordedSentenceIds),
            sentenceRecords.accuracyPercent(),
            recorded.resumeSeq(recordedSentenceIds, lastOpenedSeq)
        );
    }

    /** 끝낸 판의 모든 문장의 칸 수 합. 끝내지 않은 판이면 null이다. */
    public Integer writtenCharCount() {
        if (isInProgress()) {
            return null;
        }

        return new CellCounts(cellCounts).totalCellCount();
    }

    private void complete(LocalDateTime now) {
        completedAt = requireNonNull(now, "now");
        inProgress = null;
    }

}
