package com.ttadak.material.implement;

import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.shared.Covers;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class FileValidatorTest {

    private static final long MB = 1024L * 1024;

    private final FileValidator fileValidator = new FileValidator();

    // --- AC-3: 형식 ---

    @Covers("53:AC-3")
    @Test
    void txt_파일을_올리면_통과한다() {
        var files = List.of(file("test.txt", 100));

        assertThatNoException().isThrownBy(() -> fileValidator.validateFiles(files));
    }

    @Covers("53:AC-3")
    @Test
    void txt가_아닌_파일을_올리면_거절된다() {
        var files = List.of(file("test.pdf", 100));

        assertThatThrownBy(() -> fileValidator.validateFiles(files))
            .isInstanceOf(CustomException.class)
            .satisfies(ex -> assertErrorCode(ex, ErrorCode.MATERIAL_INVALID_FILE_TYPE));
    }

    @Covers("53:AC-3")
    @Test
    void 확장자가_없는_파일을_올리면_거절된다() {
        var files = List.of(file("readme", 100));

        assertThatThrownBy(() -> fileValidator.validateFiles(files))
            .isInstanceOf(CustomException.class)
            .satisfies(ex -> assertErrorCode(ex, ErrorCode.MATERIAL_INVALID_FILE_TYPE));
    }

    @Covers("53:AC-3")
    @Test
    void 대문자_TXT_확장자는_통과한다() {
        var files = List.of(file("test.TXT", 100));

        assertThatNoException().isThrownBy(() -> fileValidator.validateFiles(files));
    }

    // --- AC-4: 용량 ---

    @Covers("53:AC-4")
    @Test
    void 파일_크기가_20MB이면_통과한다() {
        var files = List.of(file("test.txt", 20 * MB));

        assertThatNoException().isThrownBy(() -> fileValidator.validateFiles(files));
    }

    @Covers("53:AC-4")
    @Test
    void 파일_크기가_20MB를_넘으면_거절된다() {
        var files = List.of(file("test.txt", 20 * MB + 1));

        assertThatThrownBy(() -> fileValidator.validateFiles(files))
            .isInstanceOf(CustomException.class)
            .satisfies(ex -> assertErrorCode(ex, ErrorCode.MATERIAL_FILE_TOO_LARGE));
    }

    @Covers("53:AC-4")
    @Test
    void 파일_합계가_20MB를_넘으면_거절된다() {
        var files = List.of(
            file("a.txt", 11 * MB),
            file("b.txt", 10 * MB)
        );

        assertThatThrownBy(() -> fileValidator.validateFiles(files))
            .isInstanceOf(CustomException.class)
            .satisfies(ex -> assertErrorCode(ex, ErrorCode.MATERIAL_FILE_TOO_LARGE));
    }

    // --- AC-5: 개수 ---

    @Covers("53:AC-5")
    @Test
    void 파일_10개를_올리면_통과한다() {
        List<MaterialFile> files = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            files.add(file("file" + i + ".txt", 100));
        }

        assertThatNoException().isThrownBy(() -> fileValidator.validateFiles(files));
    }

    @Covers("53:AC-5")
    @Test
    void 파일_11개를_올리면_거절된다() {
        List<MaterialFile> files = new ArrayList<>();
        for (int i = 1; i <= 11; i++) {
            files.add(file("file" + i + ".txt", 100));
        }

        assertThatThrownBy(() -> fileValidator.validateFiles(files))
            .isInstanceOf(CustomException.class)
            .satisfies(ex -> assertErrorCode(ex, ErrorCode.MATERIAL_TOO_MANY_FILES));
    }

    // --- 도우미 ---

    private MaterialFile file(String name, long size) {
        byte[] content = new byte[(int) Math.min(size, 1024)];
        java.util.Arrays.fill(content, (byte) 0x41);
        return new MaterialFile(name, content, size);
    }

    private void assertErrorCode(Throwable ex, ErrorCode expected) {
        assertThatThrownBy(() -> {
            throw ex;
        })
            .extracting(e -> ((CustomException) e).getErrorCode())
            .isEqualTo(expected);
    }

}
