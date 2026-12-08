package com.ttadak.material.fixture;

import com.ttadak.material.domain.FileFormat;
import com.ttadak.material.domain.InputType;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.SourceFile;
import java.util.List;

public final class MaterialFixture {

    private Long memberId = 1L;
    private String title = "한국사 핵심정리";
    private InputType inputType = InputType.FILE;
    private List<SourceFile> sourceFiles = List.of(new SourceFile(1, "한국사_핵심정리.pdf", FileFormat.PDF, 68));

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

    public MaterialFixture inputType(InputType inputType) {
        this.inputType = inputType;
        return this;
    }

    public MaterialFixture sourceFiles(List<SourceFile> sourceFiles) {
        this.sourceFiles = sourceFiles;
        return this;
    }

    public Material create() {
        return Material.upload(memberId, title, inputType, sourceFiles);
    }

}
