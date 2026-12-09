package com.ttadak.material.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.shared.Covers;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class FileFormatTest {

    @Covers("53:AC-7")
    @ParameterizedTest(name = "{0} → {1}")
    @CsvSource({
        "1주차.txt, TXT",
        "1주차.TXT, TXT",
        "생물.정리.md, MD"
    })
    void 파일_이름의_마지막_확장자로_대소문자와_관계없이_형식을_정한다(String fileName, FileFormat expected) {
        assertThat(FileFormat.fromFileName(fileName)).contains(expected);
    }

    @Covers("53:AC-7")
    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"사진.png", "1주차", "1주차."})
    void 확장자가_없거나_모르는_확장자면_형식이_없다(String fileName) {
        assertThat(FileFormat.fromFileName(fileName)).isEmpty();
    }

}
