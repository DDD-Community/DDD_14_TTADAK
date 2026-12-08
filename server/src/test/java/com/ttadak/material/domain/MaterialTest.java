package com.ttadak.material.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.material.fixture.MaterialFixture;
import com.ttadak.shared.Covers;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import com.ttadak.shared.error.FieldViolation;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class MaterialTest {

    @Covers({"R-MAT-1", "53:AC-4"})
    @ParameterizedTest(name = "{0}자")
    @ValueSource(ints = {1, 30})
    void 이름이_1자_이상_30자_이하이면_자료가_올라간다(int length) {
        String title = "가".repeat(length);

        Material material = MaterialFixture.material()
            .title(title)
            .create();

        assertThat(material.getTitle()).isEqualTo(title);
    }

    @Covers({"R-MAT-1", "53:AC-4"})
    @ParameterizedTest(name = "{0}자")
    @ValueSource(ints = {0, 31})
    void 이름이_비었거나_30자를_넘으면_자료를_올리지_못한다(int length) {
        MaterialFixture fixture = MaterialFixture.material()
            .title("가".repeat(length));

        assertThatThrownBy(fixture::create)
            .isInstanceOf(CustomException.class)
            .satisfies(ex -> {
                CustomException exception = (CustomException) ex;
                assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_VALIDATION_FAILED);
                assertThat(exception.getErrors()).containsExactly(
                    new FieldViolation("title", "자료 이름은 1자 이상 30자 이하여야 합니다.")
                );
            });
    }

    @Covers({"R-MAT-2", "53:AC-6"})
    @ParameterizedTest(name = "파일 {0}개")
    @ValueSource(ints = {1, 10})
    void 파일로_올린_자료의_원본_파일이_1개_이상_10개_이하이면_자료가_올라간다(int count) {
        Material material = MaterialFixture.material()
            .inputType(InputType.FILE)
            .sourceFiles(sourceFiles(count))
            .create();

        assertThat(material.getSourceFiles()).hasSize(count);
    }

    @Covers({"R-MAT-2", "53:AC-6"})
    @ParameterizedTest(name = "파일 {0}개")
    @ValueSource(ints = {0, 11})
    void 파일로_올린_자료의_원본_파일이_없거나_10개를_넘으면_자료를_올리지_못한다(int count) {
        MaterialFixture fixture = MaterialFixture.material()
            .inputType(InputType.FILE)
            .sourceFiles(sourceFiles(count));

        assertThatThrownBy(fixture::create)
            .isInstanceOf(CustomException.class)
            .satisfies(ex -> {
                CustomException exception = (CustomException) ex;
                assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_VALIDATION_FAILED);
                assertThat(exception.getErrors()).containsExactly(
                    new FieldViolation("files", "파일은 1개 이상 10개 이하여야 합니다.")
                );
            });
    }

    private List<SourceFile> sourceFiles(int count) {
        return IntStream.rangeClosed(1, count)
            .mapToObj(seq -> new SourceFile(seq, seq + "주차.txt", FileFormat.TXT, null))
            .toList();
    }

}
