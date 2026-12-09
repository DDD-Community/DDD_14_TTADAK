package com.ttadak.material.domain;

import static java.util.Objects.requireNonNull;

import com.ttadak.shared.entity.BaseEntity;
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
        Material material = new Material();

        material.memberId = requireNonNull(memberId, "memberId");
        material.title = requireNonNull(title, "title");
        material.inputType = requireNonNull(inputType, "inputType");
        material.sourceFiles = List.copyOf(requireNonNull(sourceFiles, "sourceFiles"));
        material.processingStatus = ProcessingStatus.EXTRACTING;
        material.characterCount = 0;

        return material;
    }

    public void completeSplitting(MaterialContent materialContent, List<DraftSection> draft) {
        requireNonNull(materialContent, "materialContent");

        materialContent.changeDraft(draft);
        this.processingStatus = ProcessingStatus.DRAFT;
        this.failureReason = null;
    }

    public void failSplitting() {
        this.processingStatus = ProcessingStatus.FAILED;
        this.failureReason = FailureReason.SPLIT_FAILED;
    }

}
