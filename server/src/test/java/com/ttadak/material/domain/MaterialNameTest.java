package com.ttadak.material.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.shared.Covers;
import com.ttadak.shared.error.CustomException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class MaterialNameTest {

    @Covers("R-MAT-1")
    @Test
    void 이름이_1자이면_만들어진다() {
        var name = new MaterialName("가");

        assertThat(name.value()).isEqualTo("가");
    }

    @Covers("R-MAT-1")
    @Test
    void 이름이_30자이면_만들어진다() {
        var name = new MaterialName("가".repeat(30));

        assertThat(name.value()).hasSize(30);
    }

    @Covers("R-MAT-1")
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "  "})
    void 이름이_비어_있으면_거절된다(String value) {
        assertThatThrownBy(() -> new MaterialName(value))
            .isInstanceOf(CustomException.class);
    }

    @Covers("R-MAT-1")
    @Test
    void 이름이_31자이면_거절된다() {
        assertThatThrownBy(() -> new MaterialName("가".repeat(31)))
            .isInstanceOf(CustomException.class);
    }

    @Covers("53:AC-16")
    @Test
    void 파일이_1개이면_확장자를_뺀_파일_이름이_자료_이름이다() {
        var name = MaterialName.fromFileNames(List.of("광합성 정리.txt"));

        assertThat(name.value()).isEqualTo("광합성 정리");
    }

    @Covers("53:AC-16")
    @ParameterizedTest
    @ValueSource(strings = {".txt", "   .txt"})
    void 확장자를_빼면_이름이_비는_파일은_파일_이름_전체가_자료_이름이다(String fileName) {
        var name = MaterialName.fromFileNames(List.of(fileName));

        assertThat(name.value()).isEqualTo(fileName);
    }

    @Covers("53:AC-16")
    @Test
    void 파일이_여러_개이면_첫_파일_이름_외_n개가_자료_이름이다() {
        var name = MaterialName.fromFileNames(List.of("1주차.txt", "2주차.txt", "3주차.txt"));

        assertThat(name.value()).isEqualTo("1주차 외 2개");
    }

    @Covers("53:AC-16")
    @Test
    void 만든_이름이_30자이면_그대로다() {
        var name = MaterialName.fromFileNames(List.of("가".repeat(30) + ".txt"));

        assertThat(name.value()).isEqualTo("가".repeat(30));
    }

    @Covers("53:AC-16")
    @Test
    void 만든_이름이_31자이면_30자에서_자른다() {
        var name = MaterialName.fromFileNames(List.of("가".repeat(31) + ".txt"));

        assertThat(name.value()).isEqualTo("가".repeat(30));
    }

}
