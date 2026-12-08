package com.ttadak.material.domain;

import static java.util.Objects.requireNonNull;

import com.ttadak.shared.entity.BaseEntity;
import com.ttadak.shared.error.CustomException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
public class Material extends BaseEntity {

    private static final int MAX_TITLE_LENGTH = 30;
    private static final int MAX_FILE_COUNT = 10;

    @Column(nullable = false)
    private Long memberId;

    @Column(nullable = false, length = 30)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private InputType inputType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ProcessingStatus processingStatus;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private FailureReason failureReason;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "file_infos", nullable = false)
    private List<SourceFile> sourceFiles;

    @Column(name = "char_count", nullable = false)
    private int characterCount;

    private LocalDateTime lastStudiedAt;

    public static Material upload(Long memberId, String title, InputType inputType, List<SourceFile> sourceFiles) {
        validateTitle(title);
        validateSourceFiles(inputType, sourceFiles);

        Material material = new Material();

        material.memberId = requireNonNull(memberId, "memberId");
        material.title = requireNonNull(title, "title");
        material.inputType = requireNonNull(inputType, "inputType");
        material.sourceFiles = List.copyOf(requireNonNull(sourceFiles, "sourceFiles"));
        material.processingStatus = ProcessingStatus.EXTRACTING;
        material.characterCount = 0;

        return material;
    }

    /** 자료의 이름은 1자 이상 30자 이하다 (R-MAT-1). */
    private static void validateTitle(String title) {
        if (title == null || title.isEmpty() || title.length() > MAX_TITLE_LENGTH) {
            throw CustomException.validation("title", "자료 이름은 1자 이상 30자 이하여야 합니다.");
        }
    }

    /** 파일로 올린 자료의 원본 파일은 1개 이상 10개 이하다 (R-MAT-2). */
    private static void validateSourceFiles(InputType inputType, List<SourceFile> sourceFiles) {
        if (inputType != InputType.FILE) {
            return;
        }
        if (sourceFiles == null || sourceFiles.isEmpty() || sourceFiles.size() > MAX_FILE_COUNT) {
            throw CustomException.validation("files", "파일은 1개 이상 10개 이하여야 합니다.");
        }
    }

}
