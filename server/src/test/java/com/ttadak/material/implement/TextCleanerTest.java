package com.ttadak.material.implement;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TextCleanerTest {

    @ParameterizedTest
    @ValueSource(strings = {"   ", "\t\t", "\n\r\n", " \t\n\u3000 "})
    void 공백뿐인_글은_빈_글이_된다(String text) {
        var result = TextCleaner.clean(text);

        assertThat(result).isEmpty();
    }

    @Test
    void 공백뿐이_아닌_글은_앞뒤_공백과_겹친_공백이_그대로_남는다() {
        String text = "  광합성은   식물이\n\n 빛을 쓴다.  ";

        var result = TextCleaner.clean(text);

        assertThat(result).isEqualTo(text);
    }

    @Test
    void 줄_바꿈_없는_공백만_있는_글은_그대로_남는다() {
        String text = "\u00A0\u00A0 ";

        var result = TextCleaner.clean(text);

        assertThat(result).isEqualTo(text);
    }

}
