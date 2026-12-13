package com.ttadak.study.domain;

import static java.util.Objects.requireNonNull;

import com.ttadak.shared.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "sentence_record", uniqueConstraints = {
    @UniqueConstraint(name = "uk_sentence_record_study_record_sentence", columnNames = {"study_record_id",
        "sentence_id"})
})
@Entity
public class SentenceRecord extends BaseEntity {

    @Column(nullable = false)
    private Long studyRecordId;

    @Column(nullable = false)
    private Long sentenceId;

    @Column(nullable = false)
    private int durationSec;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private SentenceRecordDetail detail;

    @Column(nullable = false)
    private LocalDateTime completedAt;

    public static SentenceRecord write(
        Long studyRecordId,
        Long sentenceId,
        int durationSec,
        SentenceRecordDetail detail,
        LocalDateTime completedAt
    ) {
        SentenceRecord sentenceRecord = new SentenceRecord();

        sentenceRecord.studyRecordId = requireNonNull(studyRecordId, "studyRecordId");
        sentenceRecord.sentenceId = requireNonNull(sentenceId, "sentenceId");
        sentenceRecord.durationSec = durationSec;
        sentenceRecord.detail = requireNonNull(detail, "detail");
        sentenceRecord.completedAt = requireNonNull(completedAt, "completedAt");

        return sentenceRecord;
    }

}
