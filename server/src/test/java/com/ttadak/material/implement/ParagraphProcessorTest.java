package com.ttadak.material.implement;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.material.domain.Paragraph;
import com.ttadak.shared.Covers;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ParagraphProcessorTest {

    private final ParagraphProcessor paragraphProcessor = new ParagraphProcessor();

    @Covers("53:AC-9")
    @Test
    void 줄_하나가_문단_하나다() {
        String text = "광합성 정리\n명반응은 빛이 필요하다.\n암반응은 빛이 필요 없다.";

        var result = paragraphProcessor.process(text);

        assertThat(result).containsExactly(
            Paragraph.body("광합성 정리"),
            Paragraph.body("명반응은 빛이 필요하다."),
            Paragraph.body("암반응은 빛이 필요 없다.")
        );
    }

    @Covers("53:AC-10")
    @Test
    void 일정한_폭에서_줄을_바꾼_글도_줄을_잇지_않는다() {
        String text = "명반응은 틸라코이드 막에서 일어나며 빛\n에너지를 이용해 ATP와 NADPH를 만\n든다.";

        var result = paragraphProcessor.process(text);

        assertThat(result).containsExactly(
            Paragraph.body("명반응은 틸라코이드 막에서 일어나며 빛"),
            Paragraph.body("에너지를 이용해 ATP와 NADPH를 만"),
            Paragraph.body("든다.")
        );
    }

    @Covers("53:AC-13")
    @Test
    void 한글_영문_숫자_한자가_없는_문단은_지워진다() {
        String text = "광합성\n-----\n※\nATP\n1\n光";

        var result = paragraphProcessor.process(text);

        assertThat(result).extracting(Paragraph::text).containsExactly("광합성", "ATP", "1", "光");
    }

    @Covers("53:AC-11")
    @ParameterizedTest
    @ValueSource(strings = {"- 물이 분해된다.", "• 물이 분해된다.", "○ 물이 분해된다.", "* 물이 분해된다."})
    void 글머리_기호로_시작하면_기호를_지운_목록이다(String text) {
        var result = paragraphProcessor.process(text);

        assertThat(result).containsExactly(Paragraph.list("물이 분해된다."));
    }

    @Covers("53:AC-11")
    @ParameterizedTest
    @ValueSource(strings = {"1. 물이 분해된다.", "1) 물이 분해된다.", "(1) 물이 분해된다.", "① 물이 분해된다.", "가. 물이 분해된다.",
        "가) 물이 분해된다."})
    void 번호로_시작하면_번호를_남긴_목록이다(String text) {
        var result = paragraphProcessor.process(text);

        assertThat(result).containsExactly(Paragraph.list(text));
    }

    @Covers("53:AC-11")
    @ParameterizedTest
    @ValueSource(strings = {"-5도에서 언다.", "1.5배가 된다.", "가나다 순서다."})
    void 기호나_번호_뒤에_공백이_없으면_목록이_아니다(String text) {
        var result = paragraphProcessor.process(text);

        assertThat(result).containsExactly(Paragraph.body(text));
    }

    // 10자 문장 136개를 공백으로 이으면 1,495자다.
    private static final String SENTENCES_1495 = String.join(" ", Collections.nCopies(136, "가".repeat(9) + "."));

    @Covers("53:AC-12")
    @Test
    void 문단이_1500자이면_나누지_않는다() {
        String text = SENTENCES_1495 + " 나나나나";

        var result = paragraphProcessor.process(text);

        assertThat(result).extracting(Paragraph::text).containsExactly(text);
    }

    @Covers("53:AC-12")
    @Test
    void 문단이_1500자를_넘으면_문장_끝에서_비슷한_길이로_나눈다() {
        String text = SENTENCES_1495 + " 나나나나나";

        var result = paragraphProcessor.process(text);

        assertThat(result).hasSize(2);
        String first = result.get(0).text();
        String second = result.get(1).text();
        assertThat(first).endsWith(".");
        assertThat(first + " " + second).isEqualTo(text);
        assertThat(Math.abs(first.length() - second.length())).isLessThanOrEqualTo(11);
    }

}
