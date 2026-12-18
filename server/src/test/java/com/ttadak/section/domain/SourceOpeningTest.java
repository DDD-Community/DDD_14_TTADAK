package com.ttadak.section.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeout;

import com.ttadak.shared.Covers;
import java.time.Duration;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SourceOpeningTest {

    private static final String BODY = "사람은 새로운 정보를 기존의 지식과 연결한다.\n반복은 기억을 오래 남긴다.";

    @Covers("285:AC-6")
    @ParameterizedTest(name = "원문의 {0}번째 줄부터 옮긴 글")
    @ValueSource(ints = {2, 9, 10})
    void AI의_글이_원문의_10번째_줄까지의_어느_줄부터_시작하면_그_앞의_줄을_차례대로_되돌린다(int firstLine) {
        SourceOpening opening = SourceOpening.of(numberedLines(1, 12));

        String restored = opening.restore(numberedLines(firstLine, 12));

        assertThat(restored).isEqualTo(numberedLines(1, 12));
    }

    @Covers("285:AC-6")
    @ParameterizedTest(name = "원문의 {0}번째 줄부터 옮긴 글")
    @ValueSource(ints = {11})
    void AI의_글이_원문의_11번째_줄부터_시작하면_되돌리지_않는다(int firstLine) {
        SourceOpening opening = SourceOpening.of(numberedLines(1, 12));

        String restored = opening.restore(numberedLines(firstLine, 12));

        assertThat(restored).isEqualTo(numberedLines(firstLine, 12));
    }

    @Covers("285:AC-7")
    @ParameterizedTest(name = "첫 줄을 {0}로 옮긴 글")
    @ValueSource(strings = {"기억의 원리", "기억의 원리와 학습"})
    void AI가_첫_줄을_다르게_옮기면_원문의_줄로_바꾼다(String altered) {
        String body = "사람은 새로운 정보를 기존의 지식과 연결한다.\n반복은 기억을 오래 남긴다.";
        SourceOpening opening = SourceOpening.of("기억과 학습의 원리\n\n" + body);

        String restored = opening.restore(altered + "\n\n" + body);

        assertThat(restored).isEqualTo("기억과 학습의 원리\n\n" + body);
    }

    @Test
    void 다르게_옮긴_글의_글자가_되돌릴_줄의_글자보다_많으면_바꾸지_않는다() {
        String body = "사람은 새로운 정보를 기존의 지식과 연결한다.";
        SourceOpening opening = SourceOpening.of("기억의 원리\n" + body);
        String content = "기억과 학습의 원리\n" + body;

        String restored = opening.restore(content);

        assertThat(restored).isEqualTo(content);
    }

    @ParameterizedTest(name = "되돌릴 줄은 5자, 옮긴 글은 {0}")
    @ValueSource(strings = {"기억의원", "기억의원칙"})
    void 다르게_옮긴_글의_글자가_되돌릴_줄의_글자_수_이하이면_원문의_줄로_바꾼다(String altered) {
        String body = "사람은 새로운 정보를 기존의 지식과 연결한다.";
        SourceOpening opening = SourceOpening.of("기억의 원리\n" + body);

        String restored = opening.restore(altered + "\n" + body);

        assertThat(restored).isEqualTo("기억의 원리\n" + body);
    }

    @Test
    void 다르게_옮긴_글의_글자가_되돌릴_줄의_글자보다_1자_많으면_바꾸지_않는다() {
        String body = "사람은 새로운 정보를 기존의 지식과 연결한다.";
        SourceOpening opening = SourceOpening.of("기억의 원리\n" + body);
        String content = "기억의 원칙들\n" + body;

        String restored = opening.restore(content);

        assertThat(restored).isEqualTo(content);
    }

    @Test
    void 첫_줄로_시작하는_글은_뒤에서_원문과_어긋나도_바꾸지_않는다() {
        SourceOpening opening = SourceOpening.of("기억의 원리\n" + BODY);
        String content = "기억의 원리\n사람은 정보를 기존의 지식과 연결한다.\n반복은 기억을 오래 남긴다.";

        String restored = opening.restore(content);

        assertThat(restored).isEqualTo(content);
    }

    @Test
    void 다르게_옮긴_첫_줄의_앞부분이_뒤의_짧은_줄과_같아도_이어지는_글이_가장_길게_맞는_곳에서_바꾼다() {
        String body = "HTTP\n캐시는 응답을 저장해 둔 것이다.";
        SourceOpening opening = SourceOpening.of("HTTP 캐시 정리\n" + body);

        String restored = opening.restore("HTTP 캐시\n" + body);

        assertThat(restored).isEqualTo("HTTP 캐시 정리\n" + body);
    }

    @Covers("285:AC-8")
    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {
        "![로고](logo.png)",
        "[안내 문서](https://example.com)",
        "<p align=\"center\">가운데 글</p>",
        "<!-- 편집 메모 -->",
        "**중요** 안내",
        "*기울임* 안내",
        "_기울임_ 안내",
        "`application.yml` 설정",
        "~~취소~~ 안내",
        "| 이름 | 값 |",
        "```java",
        "~~~bash",
        ":::note",
        "## 개요 {#intro}",
        "[![CI][ci-badge]][ci-url]",
        "![로고][logo]",
        "[안내 문서][1]",
        "[1]: https://example.com/docs",
        "<P ALIGN=\"center\">가운데 글</P>",
        "<picture>",
        "<section id=\"a\">",
        "<https://example.com>",
        "<!-- a < b 메모 -->"
    })
    void 지울_마크다운_문법이나_HTML_태그가_있는_줄은_되돌리지_않고_나머지_줄만_되돌린다(String markdownLine) {
        SourceOpening opening = SourceOpening.of(markdownLine + "\n기억과 학습의 원리\n" + BODY);

        String restored = opening.restore(BODY);

        assertThat(restored).isEqualTo("기억과 학습의 원리\n" + BODY);
    }

    @Covers("285:AC-8")
    @Test
    void 맨_앞의_설정은_되돌리지_않는다() {
        SourceOpening opening = SourceOpening.of("---\ntitle: 정리\ntags: memo\n---\n기억과 학습의 원리\n" + BODY);

        String restored = opening.restore(BODY);

        assertThat(restored).isEqualTo("기억과 학습의 원리\n" + BODY);
    }

    @Covers("285:AC-8")
    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {
        "# 기억의 원리",
        "- 기억의 원리",
        "* 기억의 원리",
        "+ 기억의 원리",
        "> 기억의 원리",
        ">기억의 원리",
        "  - 기억의 원리",
        "> - 기억의 원리"
    })
    void 줄_맨_앞의_표시는_지우고_되돌린다(String markedLine) {
        SourceOpening opening = SourceOpening.of(markedLine + "\n" + BODY);

        String restored = opening.restore(BODY);

        assertThat(restored).isEqualTo("기억의 원리\n" + BODY);
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"max_pool_size 설정", "Optional<T> 사용법", "Comparable<A> 정리", "2 * 3 * 4 계산", "arr[0][1] 접근",
        "타닥 | 회의록"})
    void 마크다운_문법이_아닌_기호가_있는_줄은_되돌린다(String line) {
        SourceOpening opening = SourceOpening.of(line + "\n" + BODY);

        String restored = opening.restore(BODY);

        assertThat(restored).isEqualTo(line + "\n" + BODY);
    }

    @Test
    void 링크가_있는_줄을_주소_없이_옮긴_글은_지우지_않고_그_앞의_줄만_되돌린다() {
        SourceOpening opening = SourceOpening.of("기억과 학습의 원리\n[안내](https://example.com) 참고\n" + BODY);

        String restored = opening.restore("안내 참고\n" + BODY);

        assertThat(restored).isEqualTo("기억과 학습의 원리\n안내 참고\n" + BODY);
    }

    @ParameterizedTest(name = "원문의 둘째 줄이 {0}")
    @ValueSource(strings = {"**핵심** 반복이 답이다.", "[핵심](https://example.com) 반복이 답이다."})
    void 마크다운_문법을_지우고_옮긴_줄은_뒤의_줄을_다르게_옮겨도_지우지_않는다(String markedLine) {
        SourceOpening opening = SourceOpening.of("기억과 학습의 원리\n" + markedLine + "\n인출 연습은 효과가 크다.\n" + BODY);
        String content = "핵심 반복이 답이다.\n인출 연습은 크다.\n" + BODY;

        String restored = opening.restore(content);

        assertThat(restored).isEqualTo("기억과 학습의 원리\n" + content);
    }

    @Test
    void 끊긴_줄을_이어_옮긴_문단은_뒤의_줄을_다르게_옮겨도_원문의_끊긴_줄로_바꾸지_않는다() {
        SourceOpening opening = SourceOpening.of("기억과 학습의 원리\n반복해서 떠올리면 기억이\n오래 남는다.\n인출 연습은 효과가 크다.\n" + BODY);
        String content = "반복해서 떠올리면 기억이 오래 남는다.\n인출 연습은 크다.\n" + BODY;

        String restored = opening.restore(content);

        assertThat(restored).isEqualTo("기억과 학습의 원리\n" + content);
    }

    @Test
    void 지울_문법이_있는_줄까지_다르게_옮겼으면_옮긴_글을_지우지_않는다() {
        SourceOpening opening = SourceOpening.of("기억과 학습의 원리\n**핵심** 반복이 답이다.\n" + BODY);
        String content = "핵심 반복은 답이다.\n" + BODY;

        String restored = opening.restore(content);

        assertThat(restored).isEqualTo(content);
    }

    @Covers("285:AC-9")
    @ParameterizedTest(name = "원문의 첫 줄이 {0}")
    @ValueSource(strings = {
        "기억의 원리",
        "## 기억의  원리",
        "**기억**의 원리",
        "[기억의 원리](https://example.com)",
        "![로고](logo.png)\n기억의 원리",
        "---\ntitle: 정리\n---\n기억의 원리"
    })
    void AI의_글이_원문의_첫_줄로_시작하면_바꾸지_않는다(String sourceOpening) {
        SourceOpening opening = SourceOpening.of(sourceOpening + "\n" + BODY);
        String content = "기억의 원리\n" + BODY;

        String restored = opening.restore(content);

        assertThat(restored).isEqualTo(content);
    }

    @Covers("285:AC-8")
    @Test
    void 앞의_세로줄이_없는_표의_줄은_되돌리지_않는다() {
        SourceOpening opening = SourceOpening.of("이름 | 값\n--- | ---\n하나 | 1\n\n기억과 학습의 원리\n" + BODY);

        String restored = opening.restore(BODY);

        assertThat(restored).isEqualTo("기억과 학습의 원리\n" + BODY);
    }

    @ParameterizedTest(name = "{0}가 이어지는 10만 자의 줄")
    @ValueSource(strings = {"> ", "- ", "# ", "[", "![", "<!--", "{#", "[a](", "![a]("})
    void 기호가_이어지는_긴_줄이_있어도_5초_안에_끝낸다(String unit) {
        String longLine = unit.repeat(100_000 / unit.length()) + "가";

        assertTimeout(Duration.ofSeconds(5), () -> SourceOpening.of(longLine + "\n" + BODY).restore(BODY));
    }

    private static String numberedLines(int from, int to) {
        return IntStream.rangeClosed(from, to)
            .mapToObj("%d번째 문단이다."::formatted)
            .collect(Collectors.joining("\n"));
    }

}
