package com.ttadak.material.implement;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.material.domain.Paragraph;
import com.ttadak.shared.Covers;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class HeadingDetectorTest {

    private final HeadingDetector headingDetector = new HeadingDetector();

    private static final Paragraph BODY = Paragraph.body("광합성은 빛 에너지를 화학 에너지로 바꾸는 과정이다.");

    @Covers("53:AC-14")
    @ParameterizedTest
    @CsvSource({
        "제1장 세포, 1", "1장 세포, 1", "1주차 세포, 1", "1강 세포, 1", "Chapter 1 Cell, 1", "Unit 1 Cell, 1", "Ⅰ. 세포, 1",
        "제1절 세포막, 2", "1절 세포막, 2", "1. 세포막, 2",
        "1.1 인지질, 3", "1-1 인지질, 3", "1) 인지질, 3", "(1) 인지질, 3", "가. 인지질, 3", "가) 인지질, 3"
    })
    void 번호_꼴로_시작하는_짧은_한_줄_문단은_그_단계의_제목이다(String text, int level) {
        var paragraphs = List.of(Paragraph.body(text), BODY);

        var result = headingDetector.detect(paragraphs);

        assertThat(result).containsExactly(Paragraph.heading(level, text), BODY);
    }

    @Covers("53:AC-14")
    @Test
    void 번호_꼴_문단이_30자이면_제목이다() {
        String text = "1장 " + "가".repeat(27);
        var paragraphs = List.of(Paragraph.body(text), BODY);

        var result = headingDetector.detect(paragraphs);

        assertThat(result.getFirst()).isEqualTo(Paragraph.heading(1, text));
    }

    @Covers("53:AC-14")
    @Test
    void 번호_꼴_문단이_31자이면_제목이_아니다() {
        String text = "1장 " + "가".repeat(28);
        var paragraphs = List.of(Paragraph.body(text), BODY);

        var result = headingDetector.detect(paragraphs);

        assertThat(result.getFirst()).isEqualTo(Paragraph.body(text));
    }

    @Covers("53:AC-14")
    @ParameterizedTest
    @ValueSource(strings = {"1장 세포를 본다.", "1장 세포란?", "1장 세포다!"})
    void 번호_꼴_문단이_끝_부호로_끝나면_제목이_아니다(String text) {
        var paragraphs = List.of(Paragraph.body(text), BODY);

        var result = headingDetector.detect(paragraphs);

        assertThat(result.getFirst()).isEqualTo(Paragraph.body(text));
    }

    @Covers("53:AC-14")
    @Test
    void 동그라미_숫자로_시작하면_제목이_아니다() {
        var list = Paragraph.list("① 세포막");
        var paragraphs = List.of(list, BODY);

        var result = headingDetector.detect(paragraphs);

        assertThat(result.getFirst()).isEqualTo(list);
    }

    @Covers("53:AC-14")
    @Test
    void 바로_뒤_문단이_같은_꼴이면_제목이_아니다() {
        var first = Paragraph.list("1. 물이 분해된다");
        var second = Paragraph.list("2. 산소가 나온다");
        var paragraphs = List.of(first, second, BODY);

        var result = headingDetector.detect(paragraphs);

        assertThat(result).containsExactly(first, second, BODY);
    }

    @Covers("53:AC-14")
    @Test
    void 다른_꼴의_번호_문단이_이어지면_각각_제목이다() {
        var paragraphs = List.of(Paragraph.body("1장 세포"), Paragraph.list("1. 세포막"), BODY);

        var result = headingDetector.detect(paragraphs);

        assertThat(result).containsExactly(Paragraph.heading(1, "1장 세포"), Paragraph.heading(2, "1. 세포막"), BODY);
    }

    private static final Paragraph BODY_41 = Paragraph.body("가".repeat(40) + ".");

    @Covers("53:AC-15")
    @Test
    void 제목이_없는_파일에서_20자_문단_다음이_41자_본문이면_3단계_제목이다() {
        String title = "나".repeat(20);
        var paragraphs = List.of(Paragraph.body(title), BODY_41);

        var result = headingDetector.detect(paragraphs);

        assertThat(result).containsExactly(Paragraph.heading(3, title), BODY_41);
    }

    @Covers("53:AC-15")
    @Test
    void 제목이_없는_파일에서_21자_문단은_약한_제목이_아니다() {
        var title = Paragraph.body("나".repeat(21));
        var paragraphs = List.of(title, BODY_41);

        var result = headingDetector.detect(paragraphs);

        assertThat(result).containsExactly(title, BODY_41);
    }

    @Covers("53:AC-15")
    @Test
    void 다음_본문이_40자이면_약한_제목이_아니다() {
        var title = Paragraph.body("광합성");
        var body40 = Paragraph.body("가".repeat(39) + ".");
        var paragraphs = List.of(title, body40);

        var result = headingDetector.detect(paragraphs);

        assertThat(result).containsExactly(title, body40);
    }

    @Covers("53:AC-15")
    @Test
    void 끝_부호로_끝나면_약한_제목이_아니다() {
        var title = Paragraph.body("광합성이다.");
        var paragraphs = List.of(title, BODY_41);

        var result = headingDetector.detect(paragraphs);

        assertThat(result).containsExactly(title, BODY_41);
    }

    @Covers("53:AC-15")
    @Test
    void 다음_문단이_본문이_아니면_약한_제목이_아니다() {
        var title = Paragraph.body("광합성");
        var longList = Paragraph.list("가".repeat(40) + ".");
        var paragraphs = List.of(title, longList);

        var result = headingDetector.detect(paragraphs);

        assertThat(result).containsExactly(title, longList);
    }

    @Covers("53:AC-15")
    @Test
    void 번호_꼴_제목이_있는_파일에서는_약한_제목을_찾지_않는다() {
        var title = Paragraph.body("광합성");
        var paragraphs = List.of(Paragraph.body("1장 세포"), BODY, title, BODY_41);

        var result = headingDetector.detect(paragraphs);

        assertThat(result).containsExactly(Paragraph.heading(1, "1장 세포"), BODY, title, BODY_41);
    }

}
