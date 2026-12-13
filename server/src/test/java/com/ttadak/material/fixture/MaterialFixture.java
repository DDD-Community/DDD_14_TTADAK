package com.ttadak.material.fixture;

import com.ttadak.material.domain.FailureReason;
import com.ttadak.material.domain.FileFormat;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.ProcessingStatus;
import com.ttadak.material.domain.SourceFile;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.test.util.ReflectionTestUtils;

public final class MaterialFixture {

    private Long memberId = 1L;
    private String title = "한국사 핵심정리";
    private List<SourceFile> sourceFiles = List.of(new SourceFile(1, "한국사_핵심정리.pdf", FileFormat.PDF));
    private ProcessingStatus processingStatus = ProcessingStatus.EXTRACTING;
    private FailureReason failureReason;
    private int characterCount;
    private LocalDateTime lastStudiedAt;

    private MaterialFixture() {
    }

    public static MaterialFixture material() {
        return new MaterialFixture();
    }

    public MaterialFixture memberId(Long memberId) {
        this.memberId = memberId;
        return this;
    }

    public MaterialFixture title(String title) {
        this.title = title;
        return this;
    }

    public MaterialFixture sourceFiles(List<SourceFile> sourceFiles) {
        this.sourceFiles = sourceFiles;
        return this;
    }

    public MaterialFixture processingStatus(ProcessingStatus processingStatus) {
        this.processingStatus = processingStatus;
        return this;
    }

    public MaterialFixture failureReason(FailureReason failureReason) {
        this.failureReason = failureReason;
        return this;
    }

    public MaterialFixture characterCount(int characterCount) {
        this.characterCount = characterCount;
        return this;
    }

    public MaterialFixture lastStudiedAt(LocalDateTime lastStudiedAt) {
        this.lastStudiedAt = lastStudiedAt;
        return this;
    }

    public Material create() {
        Material material = Material.upload(memberId, title, sourceFiles);
        ReflectionTestUtils.setField(material, "processingStatus", processingStatus);
        ReflectionTestUtils.setField(material, "failureReason", failureReason);
        ReflectionTestUtils.setField(material, "characterCount", characterCount);
        ReflectionTestUtils.setField(material, "lastStudiedAt", lastStudiedAt);

        return material;
    }

}
