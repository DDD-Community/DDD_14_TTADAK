package com.ttadak.section.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.shared.Covers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class SentenceSplitterTest {

    @Covers("149:AC-4")
    @ParameterizedTest(name = "\"{0}\"")
    @ValueSource(strings = {".", "?", "!", "。", "…"})
    void 끝_부호_뒤가_공백이면_그_뒤에서_끊는다(String mark) {
        String paragraph = "식물은 빛을 쓴다" + mark + " 물도 쓴다.";

        assertThat(SentenceSplitter.split(paragraph)).containsExactly("식물은 빛을 쓴다" + mark, "물도 쓴다.");
    }

    @Covers("149:AC-4")
    @Test
    void 이어진_끝_부호는_함께_앞_문장에_붙는다() {
        assertThat(SentenceSplitter.split("정말 빛이 필요할까?! 그렇다고 한다."))
            .containsExactly("정말 빛이 필요할까?!", "그렇다고 한다.");
    }

    @Covers("149:AC-4")
    @Test
    void 문단_끝의_끝_부호_뒤에_공백이_있어도_문장은_앞뒤_공백을_지운_글이다() {
        assertThat(SentenceSplitter.split("  식물은 빛을 쓴다. 물도 쓴다.  "))
            .containsExactly("식물은 빛을 쓴다.", "물도 쓴다.");
    }

    @Covers("149:AC-5")
    @ParameterizedTest(name = "\"{0}\"")
    @ValueSource(strings = {"“빛이 필요하다.”", "‘빛이 필요하다.’", "\"빛이 필요하다.\"", "(빛이 필요하다.)", "[빛이 필요하다.]",
        "「빛이 필요하다.」", "『빛이 필요하다.』"})
    void 끝_부호_뒤의_닫는_따옴표와_괄호는_앞_문장에_붙고_그_뒤에서_끊는다(String quoted) {
        assertThat(SentenceSplitter.split(quoted + " 다음 문장이다."))
            .containsExactly(quoted, "다음 문장이다.");
    }

    @Covers("149:AC-5")
    @Test
    void 끝_부호_뒤에_이어진_닫는_따옴표와_괄호는_모두_앞_문장에_붙는다() {
        assertThat(SentenceSplitter.split("(그는 “빛이 필요하다.”) 다음 문장이다."))
            .containsExactly("(그는 “빛이 필요하다.”)", "다음 문장이다.");
    }

    @Covers("149:AC-6")
    @Test
    void 한글과_한글_사이의_끝_부호는_공백이_없어도_그_뒤에서_끊는다() {
        assertThat(SentenceSplitter.split("포도당을 만든다.물이 나온다."))
            .containsExactly("포도당을 만든다.", "물이 나온다.");
    }

    @Covers("149:AC-6")
    @Test
    void 한글과_한글_사이가_아닌_끝_부호는_공백이_없으면_끊지_않는다() {
        assertThat(SentenceSplitter.split("주소는 ttadak.com이다."))
            .containsExactly("주소는 ttadak.com이다.");
    }

    @Covers("149:AC-7")
    @ParameterizedTest(name = "\"{0}\"")
    @ValueSource(strings = {"1.", "12.", "가.", "a.", "Ⅰ."})
    void 문단_맨_앞의_번호의_점에서는_끊지_않는다(String number) {
        assertThat(SentenceSplitter.split(number + " 명반응")).containsExactly(number + " 명반응");
    }

    @Covers("149:AC-7")
    @Test
    void 문단_맨_앞의_번호_뒤에_합치면_90자를_넘는_문장이_와도_번호의_점에서는_끊지_않는다() {
        String paragraph = "12. " + spacedSentence(87);

        assertThat(SentenceSplitter.split(paragraph))
            .first()
            .asString()
            .startsWith("12. ");
    }

    @Covers("149:AC-7")
    @Test
    void 문단_맨_앞이_아닌_자리의_번호_모양의_점에서는_끊는다() {
        assertThat(SentenceSplitter.split("빛을 쓰는 단계는 1. 명반응이다."))
            .containsExactly("빛을 쓰는 단계는 1.", "명반응이다.");
    }

    @Covers("149:AC-8")
    @ParameterizedTest(name = "\"{0}\"")
    @ValueSource(strings = {"원주율은 3.14이다.", "광복은 1945. 8. 15.에 왔다."})
    void 숫자와_숫자_사이의_점에서는_끊지_않는다(String paragraph) {
        assertThat(SentenceSplitter.split(paragraph)).containsExactly(paragraph);
    }

    @Covers("149:AC-8")
    @Test
    void 숫자_뒤의_점_다음이_숫자가_아니면_끊는다() {
        assertThat(SentenceSplitter.split("광복은 1945. 그해 8월이다."))
            .containsExactly("광복은 1945.", "그해 8월이다.");
    }

    @Covers("149:AC-9")
    @ParameterizedTest(name = "\"{0}\"")
    @ValueSource(strings = {"엽록소 e.g. 클로로필 a가 빛을 받는다.", "Dr. Kim이 실험했다.", "1771년 J. Priestley가 처음 관찰했다."})
    void 영어_약어와_대문자_이니셜의_점에서는_끊지_않는다(String paragraph) {
        assertThat(SentenceSplitter.split(paragraph)).containsExactly(paragraph);
    }

    @Covers("149:AC-9")
    @Test
    void 목록에_없는_영어_낱말_뒤의_점에서는_끊는다() {
        assertThat(SentenceSplitter.split("빛을 쓰는 plant. 물을 쓰는 plant."))
            .containsExactly("빛을 쓰는 plant.", "물을 쓰는 plant.");
    }

    @Covers("149:AC-10")
    @ParameterizedTest(name = "{0} {1}")
    @CsvSource(delimiter = '|', value = {"(|)", "[|]", "“|”", "‘|’", "「|」", "『|』", "\"|\""})
    void 여는_것부터_닫는_짝까지_200자이면_그_안의_끝_부호에서_끊지_않는다(String opener, String closer) {
        String inside = "빛이 필요하다. " + spaced(200 - 11);
        String quoted = opener + inside + closer;

        assertThat(quoted).hasSize(200);
        assertThat(SentenceSplitter.split("그는 " + quoted + "라고 했다."))
            .noneMatch(sentence -> sentence.endsWith("필요하다."));
    }

    @Covers("149:AC-10")
    @Test
    void 여는_것부터_닫는_짝까지_201자이면_그_안의_끝_부호에서도_끊는다() {
        String quoted = "(빛이 필요하다. " + "가".repeat(201 - 11) + ")";

        assertThat(quoted).hasSize(201);
        assertThat(SentenceSplitter.split("그는 " + quoted + "라고 했다."))
            .first()
            .isEqualTo("그는 (빛이 필요하다.");
    }

    @Covers("149:AC-10")
    @Test
    void 곧은_따옴표는_문단에서_차례로_둘씩_짝이다() {
        assertThat(SentenceSplitter.split("\"빛\"과 \"물. 그리고 흙\"이 필요하다. 다음 문장이다."))
            .containsExactly("\"빛\"과 \"물. 그리고 흙\"이 필요하다.", "다음 문장이다.");
    }

    @Covers("149:AC-10")
    @Test
    void 곧은_따옴표의_짝_다음의_끝_부호에서는_끊는다() {
        assertThat(SentenceSplitter.split("\"빛\"이 필요하다. 그리고 \"물\"도 필요하다."))
            .containsExactly("\"빛\"이 필요하다.", "그리고 \"물\"도 필요하다.");
    }

    @Covers("149:AC-10")
    @Test
    void 문단_안에서_닫히지_않는_괄호_안의_끝_부호에서는_끊는다() {
        assertThat(SentenceSplitter.split("그는 (빛이 필요하다. 물도 필요하다."))
            .containsExactly("그는 (빛이 필요하다.", "물도 필요하다.");
    }

    @Covers("149:AC-11")
    @Test
    void 문장이_90자이면_나누지_않는다() {
        String sentence = spacedSentence(90);

        assertThat(SentenceSplitter.split(sentence)).containsExactly(sentence);
    }

    @Covers("149:AC-11")
    @Test
    void 문장이_91자이면_자를_자리에서_가장_가까운_공백에서_두_문장으로_나눈다() {
        String sentence = spacedSentence(91);

        assertThat(SentenceSplitter.split(sentence))
            .containsExactly(sentence.substring(0, 44), sentence.substring(45));
    }

    @Covers("149:AC-11")
    @Test
    void 문장이_200자이면_글자_수를_고르게_나눈_자리에서_세_문장으로_나눈다() {
        String sentence = spacedSentence(200);

        assertThat(SentenceSplitter.split(sentence))
            .containsExactly(sentence.substring(0, 64), sentence.substring(65, 134), sentence.substring(135));
    }

    @Covers("149:AC-12")
    @Test
    void 자를_자리에서_20자_떨어진_쉼표가_있으면_더_가까운_공백보다_쉼표_뒤에서_자른다() {
        char[] chars = "가".repeat(91).toCharArray();
        chars[44] = ' ';
        chars[64] = ',';
        chars[90] = '.';
        String sentence = new String(chars);

        assertThat(SentenceSplitter.split(sentence))
            .containsExactly(sentence.substring(0, 65), sentence.substring(65));
    }

    @Covers("149:AC-12")
    @Test
    void 자를_자리에서_21자_떨어진_쉼표만_있으면_가장_가까운_공백에서_자른다() {
        char[] chars = "가".repeat(91).toCharArray();
        chars[44] = ' ';
        chars[65] = ',';
        chars[90] = '.';
        String sentence = new String(chars);

        assertThat(SentenceSplitter.split(sentence))
            .containsExactly(sentence.substring(0, 44), sentence.substring(45));
    }

    @Covers("149:AC-12")
    @Test
    void 공백과_쉼표가_없는_문장은_90자가_넘어도_나누지_않는다() {
        String sentence = "가".repeat(200) + ".";

        assertThat(SentenceSplitter.split(sentence)).containsExactly(sentence);
    }

    @Covers("149:AC-13")
    @Test
    void 글자와_숫자가_3자인_문장은_다음_문장과_합치고_사이의_공백은_그대로다() {
        assertThat(SentenceSplitter.split("왜일까?  식물이 내놓은 기체 덕분이다."))
            .containsExactly("왜일까?  식물이 내놓은 기체 덕분이다.");
    }

    @Covers("149:AC-13")
    @Test
    void 글자와_숫자가_4자인_문장은_합치지_않는다() {
        assertThat(SentenceSplitter.split("왜일까요? 식물이 내놓은 기체 덕분이다."))
            .containsExactly("왜일까요?", "식물이 내놓은 기체 덕분이다.");
    }

    @Covers("149:AC-13")
    @Test
    void 글자와_숫자가_3자인_문장의_다음_문장이_없으면_앞_문장과_합친다() {
        assertThat(SentenceSplitter.split("식물이 내놓은 기체 덕분이다. 왜일까?"))
            .containsExactly("식물이 내놓은 기체 덕분이다. 왜일까?");
    }

    @Covers("149:AC-13")
    @Test
    void 다음_문장과_합쳐_90자이면_다음_문장과_합친다() {
        String next = spacedSentence(85);

        assertThat(SentenceSplitter.split("앞 문장이다. 왜일까? " + next))
            .containsExactly("앞 문장이다.", "왜일까? " + next);
    }

    @Covers("149:AC-13")
    @Test
    void 다음_문장과_합쳐_91자이면_앞_문장과_합친다() {
        String next = spacedSentence(86);

        assertThat(SentenceSplitter.split("앞 문장이다. 왜일까? " + next))
            .containsExactly("앞 문장이다. 왜일까?", next);
    }

    @Covers("149:AC-13")
    @Test
    void 앞_문장과_다음_문장_모두_합쳐_91자이면_합치지_않는다() {
        String previous = spacedSentence(86);
        String next = spacedSentence(86);

        assertThat(SentenceSplitter.split(previous + " 왜일까? " + next))
            .containsExactly(previous, "왜일까?", next);
    }

    @Covers("149:AC-13")
    @Test
    void 문단의_문장이_하나뿐이면_글자와_숫자가_3자여도_그대로다() {
        assertThat(SentenceSplitter.split("왜일까?")).containsExactly("왜일까?");
    }

    @Covers("149:AC-4")
    @Test
    void 끝_부호가_없는_문단은_문장_하나다() {
        assertThat(SentenceSplitter.split("식물은 빛을 쓴다")).containsExactly("식물은 빛을 쓴다");
    }

    @Covers("181:AC-1")
    @ParameterizedTest(name = "\"{0}\"")
    @ValueSource(strings = {
        "같은 타입의 Bean이 여러 개일 때 어떻게 주입되는가? (@Qualifier, @Primary)",
        "Prototype Bean을 Singleton Bean에 주입하면 어떻게 되는가? (Scoped Proxy)",
        "@RequestBody와 @ResponseBody의 동작 원리는? (HttpMessageConverter)",
        "@SpringBootApplication 내부 구성은? (@EnableAutoConfiguration, @ComponentScan)",
        "readOnly = true의 효과는? (성능 최적화 관점)",
        "트랜잭션이 적용되지 않는 경우는? (private 메서드, Self-invocation 등)"})
    void 끝_부호_뒤에_괄호_보충만_남으면_그_끝_부호에서_끊지_않는다(String paragraph) {
        assertThat(SentenceSplitter.split(paragraph)).containsExactly(paragraph);
    }

    @Covers("181:AC-1")
    @Test
    void 괄호_보충은_문단의_마지막_문장에만_붙고_앞의_문장은_그대로_나뉜다() {
        assertThat(SentenceSplitter.split("Bean은 싱글톤이다. 왜 그런가? (메모리 절약)"))
            .containsExactly("Bean은 싱글톤이다.", "왜 그런가? (메모리 절약)");
    }

    @Covers("181:AC-1")
    @Test
    void 괄호_보충_뒤에_공백만_남아도_그_끝_부호에서_끊지_않는다() {
        assertThat(SentenceSplitter.split("왜 그런가? (메모리 절약)  "))
            .containsExactly("왜 그런가? (메모리 절약)");
    }

    @Covers("181:AC-2")
    @ParameterizedTest(name = "{0} {1}")
    @CsvSource(delimiter = '|', value = {
        "어떻게 되는가?|(Scoped Proxy) 프록시가 대신 주입된다.",
        "첫째 단계다.|(2) 둘째 단계다."})
    void 끝_부호_뒤의_소괄호_묶음_뒤에_글이_이어지면_끝_부호_뒤에서_끊는다(String first, String second) {
        assertThat(SentenceSplitter.split(first + " " + second)).containsExactly(first, second);
    }

    @Covers("181:AC-3")
    @Test
    void 괄호_보충을_붙인_문장이_90자이면_문장_하나다() {
        String sentence = spaced(80) + "? (메모리 절약)";

        assertThat(sentence).hasSize(90);
        assertThat(SentenceSplitter.split(sentence)).containsExactly(sentence);
    }

    @Covers("181:AC-3")
    @Test
    void 괄호_보충을_붙인_문장이_91자이면_자를_자리에서_가장_가까운_공백에서_두_문장으로_나눈다() {
        String sentence = spaced(81) + "? (메모리 절약)";

        assertThat(sentence).hasSize(91);
        assertThat(SentenceSplitter.split(sentence))
            .containsExactly(sentence.substring(0, 44), sentence.substring(45));
    }

    @Test
    void 문단_안에서_닫히지_않는_소괄호는_괄호_보충이_아니어서_끝_부호_뒤에서_끊는다() {
        assertThat(SentenceSplitter.split("왜 그런가? (메모리 절약"))
            .containsExactly("왜 그런가?", "(메모리 절약");
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"[메모리 절약]", "「메모리 절약」", "『메모리 절약』", "“메모리 절약”", "‘메모리 절약’", "\"메모리 절약\""})
    void 소괄호가_아닌_괄호와_따옴표의_묶음은_괄호_보충이_아니어서_끝_부호_뒤에서_끊는다(String enclosure) {
        assertThat(SentenceSplitter.split("왜 그런가? " + enclosure))
            .containsExactly("왜 그런가?", enclosure);
    }

    @Test
    void 끝_부호_뒤의_소괄호_묶음이_200자이면_괄호_보충이어서_끝_부호에서_끊지_않는다() {
        String enclosure = "(" + spaced(198) + ")";

        assertThat(enclosure).hasSize(200);
        assertThat(SentenceSplitter.split("왜 그런가? " + enclosure))
            .first()
            .asString()
            .startsWith("왜 그런가? (");
    }

    @Test
    void 끝_부호_뒤의_소괄호_묶음이_201자이면_괄호_보충이_아니어서_끝_부호_뒤에서_끊는다() {
        String enclosure = "(" + spaced(199) + ")";

        assertThat(enclosure).hasSize(201);
        assertThat(SentenceSplitter.split("왜 그런가? " + enclosure))
            .first()
            .isEqualTo("왜 그런가?");
    }

    @Covers("287:AC-1")
    @Test
    void 자를_자리_근처의_쉼표가_숫자_안의_쉼표뿐이면_숫자를_나누지_않고_가장_가까운_공백에서_자른다() {
        String head = "가".repeat(39) + " 1,234,500원";
        String tail = "가".repeat(40) + ".";

        assertThat(SentenceSplitter.split(head + " " + tail)).containsExactly(head, tail);
    }

    @Covers("287:AC-2")
    @Test
    void 숫자_안의_쉼표보다_먼_낱말_뒤의_쉼표가_20자_안에_있으면_낱말_뒤의_쉼표에서_자른다() {
        String head = "가".repeat(29) + ",";
        String tail = "가".repeat(8) + " 1,234,500원 " + "가".repeat(40) + ".";

        assertThat(SentenceSplitter.split(head + " " + tail)).containsExactly(head, tail);
    }

    @Covers("287:AC-3")
    @ParameterizedTest(name = "\"{0}{1}\"")
    @CsvSource(delimiter = '|', value = {"2024,|' 그리고'", "값,|3"})
    void 한쪽만_숫자와_붙은_쉼표에서는_그_뒤에서_자른다(String beforeCut, String afterCut) {
        String head = "가".repeat(30) + beforeCut;
        String tail = afterCut + "가".repeat(15) + " " + "가".repeat(45) + ".";

        assertThat(SentenceSplitter.split(head + tail)).containsExactly(head, tail.strip());
    }

    /** 길이가 {@code length}자이고 열 글자마다 다섯째가 공백이며 점으로 끝나는 문장. 쉼표는 없다. */
    private static String spacedSentence(int length) {
        return spaced(length - 1) + ".";
    }

    /** 길이가 {@code length}자이고 열 글자마다 다섯째가 공백인 글. 끝 부호와 쉼표는 없다. */
    private static String spaced(int length) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < length; i++) {
            text.append(i % 10 == 4 ? ' ' : '가');
        }

        return text.toString();
    }

}
