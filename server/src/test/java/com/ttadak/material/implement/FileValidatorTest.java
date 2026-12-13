package com.ttadak.material.implement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.shared.Covers;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class FileValidatorTest {

    private static final long MB = 1024L * 1024;

    private final FileValidator fileValidator = new FileValidator();

    @Covers("53:AC-7")
    @Test
    void 확장자가_txt인_파일은_받는다() {
        var files = List.of(file("1주차.txt", 100));

        assertThatNoException().isThrownBy(() -> fileValidator.validateFiles(files));
    }

    @Covers("54:AC-1")
    @Test
    void 확장자가_md나_markdown인_파일은_받는다() {
        var files = List.of(file("노트.md", 100));

        assertThatNoException().isThrownBy(() -> fileValidator.validateFiles(files));
    }

    @Covers("54:AC-3")
    @Test
    void txt_파일과_md_파일을_함께_받는다() {
        var files = List.of(file("1주차.txt", 100), file("2주차.md", 100));

        assertThatNoException().isThrownBy(() -> fileValidator.validateFiles(files));
    }

    @Covers("55:AC-1")
    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"노트.docx", "노트.DOCX"})
    void 확장자가_docx인_파일은_대소문자와_관계없이_받는다(String fileName) {
        var files = List.of(file(fileName, 100));

        assertThatNoException().isThrownBy(() -> fileValidator.validateFiles(files));
    }

    @Covers("55:AC-11")
    @Test
    void txt_md_docx_파일을_함께_받는다() {
        var files = List.of(file("1주차.txt", 100), file("2주차.md", 100), file("3주차.docx", 100));

        assertThatNoException().isThrownBy(() -> fileValidator.validateFiles(files));
    }

    @Covers("56:AC-1")
    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"노트.pdf", "노트.PDF"})
    void 확장자가_pdf인_파일은_대소문자와_관계없이_받는다(String fileName) {
        var files = List.of(file(fileName, 100));

        assertThatNoException().isThrownBy(() -> fileValidator.validateFiles(files));
    }

    @Covers("56:AC-14")
    @Test
    void txt_md_pdf_파일을_함께_받는다() {
        var files = List.of(file("1주차.txt", 100), file("2주차.md", 100), file("3주차.pdf", 100));

        assertThatNoException().isThrownBy(() -> fileValidator.validateFiles(files));
    }

    @Covers({"53:AC-7", "54:AC-7", "55:AC-15", "56:AC-16"})
    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"노트.doc", "노트.hwp", "노트.pptx", "노트"})
    void 받는_형식이_아니거나_형식을_모르는_파일이_있으면_거절된다(String fileName) {
        var files = List.of(file("1주차.md", 100), file(fileName, 100));

        assertRejected(files, ErrorCode.MATERIAL_INVALID_FILE_TYPE);
    }

    @Covers("53:AC-8")
    @Test
    void 파일_하나가_정확히_20MB이면_받는다() {
        var files = List.of(file("1주차.txt", 20 * MB));

        assertThatNoException().isThrownBy(() -> fileValidator.validateFiles(files));
    }

    @Covers("53:AC-8")
    @Test
    void 파일_하나가_20MB를_넘으면_거절된다() {
        var files = List.of(file("1주차.txt", 20 * MB + 1));

        assertRejected(files, ErrorCode.MATERIAL_FILE_TOO_LARGE);
    }

    @Covers("53:AC-8")
    @Test
    void 파일의_합계가_정확히_20MB이면_받는다() {
        var files = List.of(file("1주차.txt", 10 * MB), file("2주차.txt", 10 * MB));

        assertThatNoException().isThrownBy(() -> fileValidator.validateFiles(files));
    }

    @Covers("53:AC-8")
    @Test
    void 파일의_합계가_20MB를_넘으면_거절된다() {
        var files = List.of(file("1주차.txt", 10 * MB), file("2주차.txt", 10 * MB + 1));

        assertRejected(files, ErrorCode.MATERIAL_FILE_TOO_LARGE);
    }

    @Covers("53:AC-9")
    @Test
    void 파일이_10개이면_받는다() {
        var files = files(10);

        assertThatNoException().isThrownBy(() -> fileValidator.validateFiles(files));
    }

    @Covers("53:AC-9")
    @Test
    void 파일이_11개이면_거절된다() {
        var files = files(11);

        assertRejected(files, ErrorCode.MATERIAL_TOO_MANY_FILES);
    }

    private void assertRejected(List<MaterialFile> files, ErrorCode expected) {
        assertThatThrownBy(() -> fileValidator.validateFiles(files))
            .isInstanceOf(CustomException.class)
            .satisfies(ex -> assertThat(((CustomException) ex).getErrorCode()).isEqualTo(expected));
    }

    private List<MaterialFile> files(int count) {
        return IntStream.rangeClosed(1, count)
            .mapToObj(seq -> file(seq + "주차.txt", 100))
            .toList();
    }

    /** 검사는 크기만 보므로 바이트는 크기만큼 만들지 않는다. */
    private MaterialFile file(String fileName, long size) {
        return new MaterialFile(fileName, new byte[]{'a'}, size);
    }

}
