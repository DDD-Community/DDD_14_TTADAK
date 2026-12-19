package com.ttadak.material.implement;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.shared.Covers;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FileNameSorterTest {

    @Covers({"53:AC-3", "290:AC-3"})
    @Test
    void 이름의_숫자는_수의_크기로_비교한다() {
        var files = List.of(file("10주차 유전.txt"), file("2주차 세포.txt"), file("1주차 개론.txt"));

        var result = FileNameSorter.sort(files);

        assertThat(result).extracting(MaterialFile::fileName)
            .containsExactly("1주차 개론.txt", "2주차 세포.txt", "10주차 유전.txt");
    }

    @Covers("53:AC-3")
    @Test
    void 숫자가_같으면_뒤의_글자로_비교한다() {
        var files = List.of(file("1장 나.txt"), file("1장 가.txt"));

        var result = FileNameSorter.sort(files);

        assertThat(result).extracting(MaterialFile::fileName)
            .containsExactly("1장 가.txt", "1장 나.txt");
    }

    @Covers("53:AC-3")
    @Test
    void 숫자가_없는_이름은_글자_순서로_비교한다() {
        var files = List.of(file("세포.txt"), file("개론.txt"));

        var result = FileNameSorter.sort(files);

        assertThat(result).extracting(MaterialFile::fileName)
            .containsExactly("개론.txt", "세포.txt");
    }

    @Covers("290:AC-1")
    @Test
    void 한글_이름은_영문_이름보다_앞이다() {
        var files = List.of(file("intro.txt"), file("부록.txt"));

        var result = FileNameSorter.sort(files);

        assertThat(result).extracting(MaterialFile::fileName)
            .containsExactly("부록.txt", "intro.txt");
    }

    @Covers("290:AC-2")
    @Test
    void 영문_이름은_대소문자를_가리지_않고_비교한다() {
        var files = List.of(file("b.txt"), file("A.txt"), file("C.txt"));

        var result = FileNameSorter.sort(files);

        assertThat(result).extracting(MaterialFile::fileName)
            .containsExactly("A.txt", "b.txt", "C.txt");
    }

    @Covers("290:AC-4")
    @Test
    void 전각_숫자로_시작하는_이름도_수의_크기로_비교한다() {
        var files = List.of(file("２주차.txt"), file("１주차.txt"));

        var result = FileNameSorter.sort(files);

        assertThat(result).extracting(MaterialFile::fileName)
            .containsExactly("１주차.txt", "２주차.txt");
    }

    @Covers("290:AC-5")
    @Test
    void 전각_숫자와_반각_숫자는_같은_수로_비교한다() {
        var files = List.of(file("10주차.txt"), file("２주차.txt"), file("1주차.txt"));

        var result = FileNameSorter.sort(files);

        assertThat(result).extracting(MaterialFile::fileName)
            .containsExactly("1주차.txt", "２주차.txt", "10주차.txt");
    }

    @Covers("290:AC-6")
    @ParameterizedTest
    @CsvSource({"a.txt, A.txt", "A.txt, a.txt"})
    void 앞뒤를_가리지_않는_이름은_올린_순서를_지킨다(String first, String second) {
        var files = List.of(file(first), file(second));

        var result = FileNameSorter.sort(files);

        assertThat(result).extracting(MaterialFile::fileName)
            .containsExactly(first, second);
    }

    private MaterialFile file(String fileName) {
        return new MaterialFile(fileName, new byte[]{'a'}, 1);
    }

}
