package com.ttadak.material.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.shared.Covers;
import com.ttadak.shared.error.CustomException;
import java.util.List;
import org.junit.jupiter.api.Test;

class MaterialTest {

    @Covers("R-MAT-2")
    @Test
    void 파일_1개로_자료를_올리면_EXTRACTING_상태로_만들어진다() {
        List<SourceFile> sourceFiles = List.of(SourceFile.of(1, "test.txt", FileFormat.TXT, 100));

        Material material = Material.upload(1L, new MaterialName("테스트"), sourceFiles);

        assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.EXTRACTING);
        assertThat(material.getMemberId()).isEqualTo(1L);
        assertThat(material.getName().value()).isEqualTo("테스트");
        assertThat(material.getInputType()).isEqualTo(InputType.FILE);
        assertThat(material.getSourceFiles()).hasSize(1);
    }

    @Covers("R-MAT-2")
    @Test
    void 파일_10개로_자료를_올리면_만들어진다() {
        List<SourceFile> sourceFiles = new java.util.ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            sourceFiles.add(SourceFile.of(i, "file" + i + ".txt", FileFormat.TXT, 100));
        }

        Material material = Material.upload(1L, new MaterialName("테스트"), sourceFiles);

        assertThat(material.getSourceFiles()).hasSize(10);
    }

    @Covers("R-MAT-2")
    @Test
    void 파일이_없으면_거절된다() {
        assertThatThrownBy(() -> Material.upload(1L, new MaterialName("테스트"), List.of()))
            .isInstanceOf(CustomException.class);
    }

    @Covers("R-MAT-2")
    @Test
    void 파일이_11개이면_거절된다() {
        List<SourceFile> sourceFiles = new java.util.ArrayList<>();
        for (int i = 1; i <= 11; i++) {
            sourceFiles.add(SourceFile.of(i, "file" + i + ".txt", FileFormat.TXT, 100));
        }

        assertThatThrownBy(() -> Material.upload(1L, new MaterialName("테스트"), sourceFiles))
            .isInstanceOf(CustomException.class);
    }

    @Covers("R-MAT-3")
    @Test
    void 추출을_완료하면_글자_수가_저장되고_SPLITTING이_된다() {
        Material material = createExtractingMaterial();

        material.completeExtraction(30);

        assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.SPLITTING);
        assertThat(material.getCharacterCount()).isEqualTo(30);
    }

    @Covers({"R-MAT-3", "53:AC-17"})
    @Test
    void 글자_수가_29자이면_너무_짧아_실패한다() {
        Material material = createExtractingMaterial();

        material.completeExtraction(29);

        assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(material.getFailureReason()).isEqualTo(FailureReason.TOO_SHORT);
        assertThat(material.getCharacterCount()).isZero();
    }

    @Covers("R-MAT-3")
    @Test
    void 글자_수가_30자이면_완료된다() {
        Material material = createExtractingMaterial();

        material.completeExtraction(30);

        assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.SPLITTING);
    }

    @Covers("R-MAT-3")
    @Test
    void 글자_수가_100000자이면_완료된다() {
        Material material = createExtractingMaterial();

        material.completeExtraction(100_000);

        assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.SPLITTING);
    }

    @Covers({"R-MAT-3", "53:AC-17"})
    @Test
    void 글자_수가_100001자이면_너무_길어_실패한다() {
        Material material = createExtractingMaterial();

        material.completeExtraction(100_001);

        assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(material.getFailureReason()).isEqualTo(FailureReason.TOO_LONG);
        assertThat(material.getCharacterCount()).isZero();
    }

    @Covers("53:AC-18")
    @Test
    void 추출을_실패하면_FAILED가_되고_사유가_남는다() {
        Material material = createExtractingMaterial();

        material.fail(FailureReason.ENCODING_FAILED);

        assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(material.getFailureReason()).isEqualTo(FailureReason.ENCODING_FAILED);
    }

    @Covers({"53:AC-24", "R-MAT-6"})
    @Test
    void 실패한_자료의_뽑기가_늦게_끝나도_상태와_사유가_바뀌지_않는다() {
        Material material = createExtractingMaterial();
        material.fail(FailureReason.EXTRACTION_FAILED);

        material.completeExtraction(1_234);

        assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(material.getFailureReason()).isEqualTo(FailureReason.EXTRACTION_FAILED);
        assertThat(material.getCharacterCount()).isZero();
    }

    @Covers("R-MAT-6")
    @Test
    void 뽑기를_마친_자료는_뽑기_실패로_바뀌지_않는다() {
        Material material = createExtractingMaterial();
        material.completeExtraction(1_234);

        material.fail(FailureReason.EXTRACTION_FAILED);

        assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.SPLITTING);
        assertThat(material.getFailureReason()).isNull();
    }

    @Covers("R-MAT-1")
    @Test
    void 이름을_바꿀_수_있다() {
        Material material = createExtractingMaterial();

        material.rename(new MaterialName("새 이름"));

        assertThat(material.getName().value()).isEqualTo("새 이름");
    }

    private Material createExtractingMaterial() {
        List<SourceFile> sourceFiles = List.of(SourceFile.of(1, "test.txt", FileFormat.TXT, 100));
        return Material.upload(1L, new MaterialName("테스트"), sourceFiles);
    }

}
