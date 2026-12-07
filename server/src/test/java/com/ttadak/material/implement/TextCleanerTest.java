package com.ttadak.material.implement;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.shared.Covers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TextCleanerTest {

    private final TextCleaner textCleaner = new TextCleaner();

    @Covers("53:AC-8")
    @Test
    void 풀어_쓴_자모는_합친_글자가_된다() {
        String decomposed = "각"; // ㄱ + ㅏ + ㄱ (NFD의 "각")

        String result = textCleaner.clean(decomposed);

        assertThat(result).isEqualTo("각");
    }

    @Covers("53:AC-8")
    @Test
    void 동그라미_숫자는_바꾸지_않는다() {
        String result = textCleaner.clean("① 첫째");

        assertThat(result).isEqualTo("① 첫째");
    }

    @Covers("53:AC-8")
    @ParameterizedTest
    @ValueSource(strings = {"첫 줄\r\n둘째 줄", "첫 줄\r둘째 줄"})
    void 줄바꿈은_LF로_통일된다(String text) {
        String result = textCleaner.clean(text);

        assertThat(result).isEqualTo("첫 줄\n둘째 줄");
    }

    @Covers("53:AC-8")
    @ParameterizedTest
    @ValueSource(strings = {"광합성\t명반응", "광합성 명반응", "광합성　명반응"})
    void 탭과_줄_바꿈_없는_공백과_전각_공백은_공백이_된다(String text) {
        String result = textCleaner.clean(text);

        assertThat(result).isEqualTo("광합성 명반응");
    }

    @Covers("53:AC-8")
    @Test
    void 전각_영문과_숫자는_반각이_된다() {
        String result = textCleaner.clean("ＡＴＰ　３개와 ｎａｄｐｈ");

        assertThat(result).isEqualTo("ATP 3개와 nadph");
    }

    @Covers("53:AC-8")
    @ParameterizedTest
    @ValueSource(strings = {"광합​성", "광합‍성", "광합﻿성", "광합­성", "광합\u0007성", "광합\u007F성"})
    void 제로폭_문자와_BOM과_소프트_하이픈과_제어_문자는_지워진다(String text) {
        String result = textCleaner.clean(text);

        assertThat(result).isEqualTo("광합성");
    }

    @Covers("53:AC-8")
    @Test
    void 줄마다_앞뒤_공백은_지워진다() {
        String result = textCleaner.clean("  첫 줄  \n\t둘째 줄 ");

        assertThat(result).isEqualTo("첫 줄\n둘째 줄");
    }

    @Covers("53:AC-8")
    @Test
    void 이어진_공백은_하나가_된다() {
        String result = textCleaner.clean("빛   에너지를　 이용해");

        assertThat(result).isEqualTo("빛 에너지를 이용해");
    }

    @Covers("53:AC-8")
    @Test
    void 닫는_부호_앞의_공백은_지워진다() {
        String result = textCleaner.clean("ATP를 만든다 . 물 , 산소 ! 왜 ? (명반응 ) 「광합성 」");

        assertThat(result).isEqualTo("ATP를 만든다. 물, 산소! 왜? (명반응) 「광합성」");
    }

    @Covers("53:AC-8")
    @Test
    void 여는_부호_뒤의_공백은_지워진다() {
        String result = textCleaner.clean("광합성( 명반응) 「 엽록체」 “ 빛”");

        assertThat(result).isEqualTo("광합성(명반응) 「엽록체」 “빛”");
    }

}
