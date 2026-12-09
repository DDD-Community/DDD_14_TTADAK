package com.ttadak.material.implement;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.shared.Covers;
import java.util.List;
import org.junit.jupiter.api.Test;

class FileNameSorterTest {

    @Covers("53:AC-3")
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

    private MaterialFile file(String fileName) {
        return new MaterialFile(fileName, new byte[]{'a'}, 1);
    }

}
