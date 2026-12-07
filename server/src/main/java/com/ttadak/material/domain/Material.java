package com.ttadak.material.domain;

import static java.util.Objects.requireNonNull;

import com.ttadak.shared.entity.BaseEntity;
import com.ttadak.shared.error.CustomException;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "material")
public class Material extends BaseEntity {

    private static final int MAX_FILES = 10;
    private static final int MIN_CHARACTER_COUNT = 30;
    private static final int MAX_CHARACTER_COUNT = 100_000;

    /** 올린 뒤 이 시간이 지나도 뽑는 중이면 멈춘 뽑기다 (LOG-208 실패, 전체 3분). */
    public static final Duration EXTRACTION_TIME_LIMIT = Duration.ofMinutes(3);

    @Column(nullable = false)
    private Long memberId;

    @Embedded
    private MaterialName name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private InputType inputType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ProcessingStatus processingStatus;

    @Column(length = 10)
    private String splitMethod;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<SourceFile> sourceFiles;

    @Column(name = "char_count", nullable = false)
    private int characterCount;

    /** 멈춘 뽑기 정리와 뽑기 마침이 같은 자료를 함께 고치면, 나중에 커밋하는 쪽을 거절한다 (R-MAT-6). */
    @Version
    @Column(nullable = false)
    private Long version;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private FailureReason failureReason;

    private LocalDateTime lastStudiedAt;

    public static Material upload(Long memberId, MaterialName name, List<SourceFile> sourceFiles) {
        requireNonNull(memberId, "memberId");
        requireNonNull(name, "name");
        requireNonNull(sourceFiles, "sourceFiles");
        validateFileCount(sourceFiles.size());

        Material material = new Material();
        material.memberId = memberId;
        material.name = name;
        material.inputType = InputType.FILE;
        material.characterCount = 0;
        material.processingStatus = ProcessingStatus.EXTRACTING;
        material.sourceFiles = new ArrayList<>(sourceFiles);
        return material;
    }

    /**
     * 뽑기를 마친다. 글자 수가 분량 밖이면 실패로 남긴다 (R-MAT-3). 뽑는 중이 아닌 자료(멈춘 뽑기로 정리된 자료 등)는 바꾸지 않는다 (R-MAT-6).
     */
    public void completeExtraction(int characterCount) {
        if (!isExtracting()) {
            return;
        }
        if (characterCount < MIN_CHARACTER_COUNT) {
            fail(FailureReason.TOO_SHORT);
            return;
        }
        if (characterCount > MAX_CHARACTER_COUNT) {
            fail(FailureReason.TOO_LONG);
            return;
        }
        this.characterCount = characterCount;
        this.processingStatus = ProcessingStatus.SPLITTING;
    }

    /** 뽑기에 실패한다. 뽑는 중이 아닌 자료는 바꾸지 않는다 (R-MAT-6). */
    public void fail(FailureReason failureReason) {
        requireNonNull(failureReason, "failureReason");
        if (!isExtracting()) {
            return;
        }
        this.failureReason = failureReason;
        this.processingStatus = ProcessingStatus.FAILED;
    }

    private boolean isExtracting() {
        return processingStatus == ProcessingStatus.EXTRACTING;
    }

    public void rename(MaterialName name) {
        this.name = requireNonNull(name, "name");
    }

    private static void validateFileCount(int count) {
        if (count < 1) {
            throw CustomException.validation("files", "파일은 1개 이상이어야 합니다.");
        }
        if (count > MAX_FILES) {
            throw CustomException.validation("files", "파일은 %d개 이하여야 합니다.".formatted(MAX_FILES));
        }
    }

}
