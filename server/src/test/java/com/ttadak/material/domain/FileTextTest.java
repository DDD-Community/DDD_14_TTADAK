package com.ttadak.material.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.shared.Covers;
import org.junit.jupiter.api.Test;

class FileTextTest {

    @Covers("53:AC-15")
    @Test
    void 글자_수는_공백을_세고_줄바꿈은_세지_않는다() {
        FileText fileText = new FileText(1, "가 나\n다\r\n라");

        assertThat(fileText.countCharacters()).isEqualTo(5);
    }

    @Covers("53:AC-15")
    @Test
    void 글자_수는_코드_포인트_하나를_한_글자로_센다() {
        FileText fileText = new FileText(1, "가😀");

        assertThat(fileText.countCharacters()).isEqualTo(2);
    }

}
