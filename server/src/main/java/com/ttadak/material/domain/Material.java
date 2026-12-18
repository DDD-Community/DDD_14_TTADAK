package com.ttadak.material.domain;

import static java.util.Objects.requireNonNull;

import com.ttadak.shared.entity.BaseEntity;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import com.ttadak.shared.text.NulCharacters;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
public class Material extends BaseEntity {

    public static final Duration SPLIT_TIMEOUT = Duration.ofMinutes(5);
    private static final int MAX_TITLE_LENGTH = 30;
    private static final int MAX_FILE_COUNT = 10;
    private static final int MIN_CHARACTER_COUNT = 30;
    private static final int MAX_CHARACTER_COUNT = 100_000;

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

    /** 올린 파일로 FILE 자료를 글을 뽑는 중으로 만든다 (R-MAT-2). */
    public static Material upload(Long memberId, String title, List<SourceFile> sourceFiles) {
        String cleanedTitle = cleanTitle(title);
        validateSourceFiles(sourceFiles);

        Material material = new Material();

        material.memberId = requireNonNull(memberId, "memberId");
        material.title = cleanedTitle;
        material.inputType = InputType.FILE;
        material.sourceFiles = List.copyOf(requireNonNull(sourceFiles, "sourceFiles"));
        material.processingStatus = ProcessingStatus.EXTRACTING;
        material.characterCount = 0;

        return material;
    }

    /**
     * 붙여넣은 글로 원본 파일이 없는 TEXT 자료를 글을 뽑는 중으로 만든다 (R-MAT-2). 붙여넣은 글의 분량이 30자 이상 100,000자 이하가 아니면 자료를 만들지
     * 않는다 (R-MAT-3).
     */
    public static Material paste(Long memberId, String title, FileText content) {
        String cleanedTitle = cleanTitle(title);
        requireNonNull(content, "content");
        validateTextLength(content.countCharacters());

        Material material = new Material();

        material.memberId = requireNonNull(memberId, "memberId");
        material.title = cleanedTitle;
        material.inputType = InputType.TEXT;
        material.sourceFiles = List.of();
        material.processingStatus = ProcessingStatus.EXTRACTING;
        material.characterCount = 0;

        return material;
    }

    /** 요청한 지 5분을 넘긴 회차 나누기의 결과는 쓰지 않는다. */
    public static boolean isSplitExpired(LocalDateTime requestedAt, LocalDateTime now) {
        return now.isAfter(requestedAt.plus(SPLIT_TIMEOUT));
    }

    /** 글을 뽑거나 회차를 나누는 중인 자료는 이름을 바꾸지 못한다 (R-MAT-11). */
    public void rename(String title) {
        if (isProcessing()) {
            throw new CustomException(ErrorCode.MATERIAL_PROCESSING);
        }

        this.title = cleanTitle(title);
    }

    /** 회차를 나누거나 정제하는 중이 아니면 아무것도 바꾸지 않는다. 정리가 실패로 바꾼 뒤에 끝난 초안 만들기의 결과는 버린다. */
    public void completeSplitting(MaterialContent materialContent, List<DraftSection> draft) {
        if (!isMakingDraft()) {
            return;
        }
        requireNonNull(materialContent, "materialContent");

        materialContent.changeDraft(draft);
        this.processingStatus = ProcessingStatus.DRAFT;
        this.failureReason = null;
    }

    /** 앞의 초안이 있으면 초안을 그대로 두고 DRAFT가 된다 (R-SECTION-7). 회차를 나누거나 정제하는 중이 아니면 아무것도 바꾸지 않는다. */
    public void failSplitting(MaterialContent materialContent) {
        if (!isMakingDraft()) {
            return;
        }
        requireNonNull(materialContent, "materialContent");

        this.processingStatus = materialContent.hasDraft() ? ProcessingStatus.DRAFT : ProcessingStatus.FAILED;
        this.failureReason = FailureReason.SPLIT_FAILED;
    }

    /** 초안이 있거나 회차 나누기가 실패한 자료만 다시 나눈다 (R-MAT-10). */
    public void resplit() {
        startMakingDraft(ProcessingStatus.SPLITTING);
    }

    /** 나누기 방식이 NONE인 다시 나누기다. 조건은 다시 나누기와 같다 (R-MAT-10). */
    public void refine() {
        startMakingDraft(ProcessingStatus.REFINING);
    }

    /** 초안인 자료만 확정한다. 초안은 남는다 (R-MAT-6). */
    public void confirm() {
        if (!isDraft()) {
            throw new CustomException(ErrorCode.MATERIAL_NOT_DRAFT);
        }
        this.processingStatus = ProcessingStatus.CONFIRMED;
        this.failureReason = null;
    }

    /**
     * 원문의 분량이 30자 이상 100,000자 이하이면 글자 수를 갖고 회차를 나누는 중이 되며 자료 본문을 돌려준다 (R-MAT-3). 분량 밖이면 실패한다. 글을 뽑는 중이
     * 아니면 아무것도 바꾸지 않는다 (R-MAT-6).
     */
    public Optional<MaterialContent> completeExtraction(List<FileText> content) {
        if (processingStatus != ProcessingStatus.EXTRACTING) {
            return Optional.empty();
        }

        int count = countCharacters(content);
        if (failIfLengthOutOfRange(count)) {
            return Optional.empty();
        }

        MaterialContent materialContent = MaterialContent.extract(getId(), content);
        this.characterCount = count;
        this.processingStatus = ProcessingStatus.SPLITTING;

        return Optional.of(materialContent);
    }

    /** 글을 뽑는 중이 아니면 아무것도 바꾸지 않는다 (R-MAT-6). */
    public void failExtraction(FailureReason failureReason) {
        if (processingStatus != ProcessingStatus.EXTRACTING) {
            return;
        }

        fail(failureReason);
    }

    /** 파일 하나를 가리키는 실패면 그 순번의 원본 파일만 글 뽑기 실패로 표시한다 (R-MAT-9). 글을 뽑는 중이 아니면 아무것도 바꾸지 않는다 (R-MAT-6). */
    public void failExtractionOnFile(FailureReason failureReason, int failedFileSeq) {
        if (processingStatus != ProcessingStatus.EXTRACTING) {
            return;
        }

        List<SourceFile> markedSourceFiles = sourceFiles.stream()
            .map(sourceFile -> sourceFile.seq() == failedFileSeq ? sourceFile.markFailed() : sourceFile)
            .toList();
        fail(failureReason);
        this.sourceFiles = markedSourceFiles;
    }

    /** 실패한 자료에서 글 뽑기 실패로 표시한 원본 파일의 이름. 실패하지 않았거나 표시한 원본 파일이 없으면 {@code null}이다. */
    public String failedFileName() {
        if (processingStatus != ProcessingStatus.FAILED) {
            return null;
        }
        return sourceFiles.stream()
            .filter(SourceFile::failed)
            .map(SourceFile::name)
            .findFirst()
            .orElse(null);
    }

    public Boolean isSplitSucceeded() {
        return switch (processingStatus) {
            case EXTRACTING, SPLITTING, REFINING -> null;
            case DRAFT, CONFIRMED -> failureReason == null;
            case FAILED -> false;
        };
    }

    public boolean isDraft() {
        return processingStatus == ProcessingStatus.DRAFT;
    }

    public boolean isConfirmed() {
        return processingStatus == ProcessingStatus.CONFIRMED;
    }

    public FailureReason failureReasonIfFailed() {
        if (processingStatus == ProcessingStatus.FAILED) {
            return failureReason;
        }
        return null;
    }

    private void startMakingDraft(ProcessingStatus makingStatus) {
        if (!isSplittable()) {
            throw new CustomException(ErrorCode.MATERIAL_NOT_SPLITTABLE);
        }
        this.processingStatus = makingStatus;
        this.failureReason = null;
    }

    private boolean isSplittable() {
        if (processingStatus == ProcessingStatus.DRAFT) {
            return true;
        }
        return processingStatus == ProcessingStatus.FAILED && failureReason == FailureReason.SPLIT_FAILED;
    }

    private boolean isProcessing() {
        return processingStatus == ProcessingStatus.EXTRACTING || isMakingDraft();
    }

    private boolean isMakingDraft() {
        return processingStatus == ProcessingStatus.SPLITTING || processingStatus == ProcessingStatus.REFINING;
    }

    private void fail(FailureReason failureReason) {
        this.failureReason = requireNonNull(failureReason, "failureReason");
        this.processingStatus = ProcessingStatus.FAILED;
    }

    /** 원문의 분량이 30자보다 적거나 100,000자보다 많으면 실패하고 참을 돌려준다 (R-MAT-3). */
    private boolean failIfLengthOutOfRange(int count) {
        if (isTooShort(count)) {
            fail(FailureReason.TOO_SHORT);
            return true;
        }
        if (isTooLong(count)) {
            fail(FailureReason.TOO_LONG);
            return true;
        }
        return false;
    }

    /** NUL 문자와 앞뒤 공백을 지운 자료의 이름을 돌려준다. 지운 뒤의 이름은 1자 이상 30자 이하다 (R-MAT-1, R-MAT-14). */
    private static String cleanTitle(String title) {
        String cleanedTitle = title == null ? "" : NulCharacters.remove(title).strip();
        if (cleanedTitle.isEmpty() || cleanedTitle.length() > MAX_TITLE_LENGTH) {
            throw CustomException.validation("title", "자료 이름은 1자 이상 30자 이하여야 합니다.");
        }
        return cleanedTitle;
    }

    private static void validateTextLength(int characterCount) {
        if (isTooShort(characterCount)) {
            throw new CustomException(ErrorCode.MATERIAL_TEXT_TOO_SHORT);
        }
        if (isTooLong(characterCount)) {
            throw new CustomException(ErrorCode.MATERIAL_TEXT_TOO_LONG);
        }
    }

    private static int countCharacters(List<FileText> content) {
        return content.stream().mapToInt(FileText::countCharacters).sum();
    }

    private static boolean isTooShort(int characterCount) {
        return characterCount < MIN_CHARACTER_COUNT;
    }

    private static boolean isTooLong(int characterCount) {
        return characterCount > MAX_CHARACTER_COUNT;
    }

    /** 파일로 올린 자료의 원본 파일은 1개 이상 10개 이하다 (R-MAT-2). */
    private static void validateSourceFiles(List<SourceFile> sourceFiles) {
        if (sourceFiles == null || sourceFiles.isEmpty() || sourceFiles.size() > MAX_FILE_COUNT) {
            throw CustomException.validation("files", "파일은 1개 이상 10개 이하여야 합니다.");
        }
    }

}
