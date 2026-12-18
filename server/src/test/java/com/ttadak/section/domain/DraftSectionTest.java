package com.ttadak.section.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.shared.Covers;
import java.text.Normalizer;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class DraftSectionTest {

    private static final String CONTENT = "구석기 시대 사람들은 뗀석기를 쓰며 고인돌을 남겼다.";

    @Covers({"82:AC-1", "R-SECTION-5"})
    @ParameterizedTest
    @ValueSource(strings = {"  선사 시대\n고조선  ", "  선사 시대\r\n고조선  "})
    void AI가_붙인_제목의_줄바꿈은_공백이_되고_앞뒤_공백은_지워진다(String title) {
        DraftSection section = DraftSection.fromAi(title, List.of("고인돌"), CONTENT);

        assertThat(section.title()).isEqualTo("선사 시대 고조선");
    }

    @Covers({"82:AC-2", "R-SECTION-5"})
    @Test
    void AI가_붙인_제목이_29자이면_그대로다() {
        String title = "가".repeat(29);

        DraftSection section = DraftSection.fromAi(title, List.of("고인돌"), CONTENT);

        assertThat(section.title()).isEqualTo(title);
    }

    @Covers({"82:AC-2", "R-SECTION-5"})
    @Test
    void AI가_붙인_제목이_30자이면_그대로다() {
        String title = "가".repeat(30);

        DraftSection section = DraftSection.fromAi(title, List.of("고인돌"), CONTENT);

        assertThat(section.title()).isEqualTo(title);
    }

    @Covers({"82:AC-2", "R-SECTION-5"})
    @Test
    void AI가_붙인_제목이_31자이면_앞의_30자만_남는다() {
        String title = "가".repeat(30) + "나";

        DraftSection section = DraftSection.fromAi(title, List.of("고인돌"), CONTENT);

        assertThat(section.title()).isEqualTo("가".repeat(30));
    }

    @Covers({"82:AC-2", "R-SECTION-5"})
    @Test
    void 자모로_나뉜_한글_30자의_제목은_합친_한_글자씩_세어_자르지_않는다() {
        String title = Normalizer.normalize("한".repeat(30), Normalizer.Form.NFD);

        DraftSection section = DraftSection.fromAi(title, List.of("고인돌"), CONTENT);

        assertThat(section.title()).isEqualTo("한".repeat(30));
    }

    @Covers({"82:AC-3", "R-SECTION-6"})
    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "뗀석기를쓰며고인돌을남겼다", "빗살무늬토기"})
    void 빈_키워드_12자를_넘는_키워드_글에_없는_키워드는_빠진다(String keyword) {
        String content = "구석기 시대 사람들은 뗀석기를쓰며고인돌을남겼다.";

        DraftSection section = DraftSection.fromAi("선사 시대", List.of(keyword, "구석기"), content);

        assertThat(section.keywords()).containsExactly("구석기");
    }

    @Covers({"145:AC-17", "R-SECTION-6"})
    @ParameterizedTest(name = "{2}")
    @CsvSource({
        "'Spring Boot의 자동 설정은 조건에 맞는 Bean을 등록한다.', Spring, 첫 낱말 6자",
        "'SecurityFilterChain은 요청을 거르는 필터의 묶음이다.', SecurityFilt, 첫 낱말 20자는 앞의 12자"
    })
    void AI가_붙인_키워드가_모두_빠지면_글의_첫_낱말의_앞_12자까지가_키워드다(
        String content,
        String expectedKeyword,
        String description
    ) {
        List<String> keywords = List.of("Auto Configuration", "SecurityFilterChain", "트랜잭션");

        DraftSection section = DraftSection.fromAi("Spring Boot", keywords, content);

        assertThat(section.keywords()).containsExactly(expectedKeyword);
    }

    @Covers({"82:AC-3", "R-SECTION-6"})
    @Test
    void 글에_있는_11자의_키워드는_남는다() {
        String content = "구석기 시대 사람들은 뗀석기를쓰며고인돌을남겼다.";

        DraftSection section = DraftSection.fromAi("선사 시대", List.of("뗀석기를쓰며고인돌을남"), content);

        assertThat(section.keywords()).containsExactly("뗀석기를쓰며고인돌을남");
    }

    @Covers({"82:AC-3", "R-SECTION-6"})
    @Test
    void 글에_있는_12자의_키워드는_남는다() {
        String content = "구석기 시대 사람들은 뗀석기를쓰며고인돌을남겼다.";

        DraftSection section = DraftSection.fromAi("선사 시대", List.of("뗀석기를쓰며고인돌을남겼"), content);

        assertThat(section.keywords()).containsExactly("뗀석기를쓰며고인돌을남겼");
    }

    @Covers({"82:AC-3", "R-SECTION-6"})
    @Test
    void 키워드의_앞뒤_공백은_지워진다() {
        DraftSection section = DraftSection.fromAi("선사 시대", List.of("  고인돌 "), CONTENT);

        assertThat(section.keywords()).containsExactly("고인돌");
    }

    @Covers({"82:AC-4", "R-SECTION-6"})
    @Test
    void 같은_키워드가_둘이면_하나만_남는다() {
        DraftSection section = DraftSection.fromAi("선사 시대", List.of("고인돌", " 고인돌", "뗀석기"), CONTENT);

        assertThat(section.keywords()).containsExactly("고인돌", "뗀석기");
    }

    @Covers({"82:AC-4", "R-SECTION-6"})
    @Test
    void 남은_키워드가_3개를_넘으면_앞의_3개만_남는다() {
        DraftSection section = DraftSection.fromAi(
            "선사 시대",
            List.of("없는말", "구석기", "고인돌", "구석기", "뗀석기", "시대"),
            CONTENT
        );

        assertThat(section.keywords()).containsExactly("구석기", "고인돌", "뗀석기");
    }

    @Covers({"82:AC-4", "R-SECTION-6"})
    @ParameterizedTest(name = "남은 키워드 {0}개 → {1}개")
    @CsvSource({"2, 2", "3, 3", "4, 3"})
    void 남은_키워드는_3개까지_그대로이고_넘으면_앞의_3개만_남는다(int count, int expectedCount) {
        List<String> keywords = List.of("구석기", "시대", "뗀석기", "고인돌").subList(0, count);

        DraftSection section = DraftSection.fromAi("선사 시대", keywords, CONTENT);

        assertThat(section.keywords()).containsExactlyElementsOf(keywords.subList(0, expectedCount));
    }

    @Covers("86:AC-2")
    @Test
    void 회원이_조정한_회차는_제목과_키워드의_앞뒤_공백이_지워지고_글은_그대로다() {
        String content = "  구석기 시대 사람들은 뗀석기를 썼다.\n";

        DraftSection section = DraftSection.adjusted("  선사 시대 ", List.of(" 구석기", "뗀석기  "), content);

        assertThat(section.title()).isEqualTo("선사 시대");
        assertThat(section.keywords()).containsExactly("구석기", "뗀석기");
        assertThat(section.content()).isEqualTo(content);
    }

    @Covers("289:AC-5")
    @Test
    void 회원이_조정한_회차는_제목과_키워드와_글의_NUL_문자가_지워진다() {
        DraftSection section = DraftSection.adjusted("\0 선사\0 시대", List.of("구석\0기\0 "), "구석기\0 시대\0\n뗀석기");

        assertThat(section.title()).isEqualTo("선사 시대");
        assertThat(section.keywords()).containsExactly("구석기");
        assertThat(section.content()).isEqualTo("구석기 시대\n뗀석기");
    }

    @Covers("85:AC-4")
    @Test
    void 회차_글자_수는_글의_공백을_세고_줄바꿈을_세지_않는다() {
        DraftSection section = new DraftSection("선사 시대", List.of("구석기"), "구석기 시대\n뗀석기\r\n고인돌");

        assertThat(section.characterCount()).isEqualTo(12);
    }

    @Covers("85:AC-5")
    @Test
    void 회차의_예상_시간은_회차_글자_수로_계산한다() {
        DraftSection section = new DraftSection("선사 시대", List.of("가"), "가".repeat(1_243));

        assertThat(section.estimatedMinutes()).isEqualTo(12);
    }

    @Covers("145:AC-16")
    @ParameterizedTest(name = "\"{0}\"는 \"{1}\"가 된다")
    @CsvSource(delimiter = '|', value = {
        "# 개요|개요",
        "### 소제목|소제목",
        "- 항목|항목",
        "* 항목|항목",
        "+ 항목|항목",
        "> 인용|인용"
    })
    void AI가_돌려준_글의_줄_맨_앞의_표시는_지워진다(String line, String expected) {
        DraftSection section = DraftSection.fromAi("선사 시대", List.of("고인돌"), line + "\n고인돌을 남겼다.");

        assertThat(section.content()).isEqualTo(expected + "\n고인돌을 남겼다.");
    }

    @Covers("145:AC-16")
    @Test
    void 모든_줄의_맨_앞의_표시가_지워지고_목록의_번호는_남는다() {
        String content = "# 개요\n- 하나\n1. 첫째\n2) 둘째\n\n> 인용\n일반 문장 20MB";

        DraftSection section = DraftSection.fromAi("선사 시대", List.of("개요"), content);

        assertThat(section.content()).isEqualTo("개요\n하나\n1. 첫째\n2) 둘째\n\n인용\n일반 문장 20MB");
    }

    @Covers("145:AC-16")
    @ParameterizedTest(name = "\"{0}\"는 그대로다")
    @ValueSource(strings = {
        "1. 목록의 번호는 원문의 글이다",
        "12) 괄호 번호도 같다",
        "-5도까지 내려갔다",
        "#해시태그는 표시가 아니다",
        "1.5배로 늘었다",
        "2026. 12. 10.에 정했다",
        "문장 안의 2. 숫자와 - 기호",
        "    # 들여쓴 줄은 코드의 주석일 수 있다",
        "---"
    })
    void 목록의_번호와_표시가_아닌_줄과_들여쓴_줄은_그대로다(String line) {
        DraftSection section = DraftSection.fromAi("선사 시대", List.of("고인돌"), line + "\n고인돌을 남겼다.");

        assertThat(section.content()).isEqualTo(line + "\n고인돌을 남겼다.");
    }

    @Covers("145:AC-16")
    @Test
    void 키워드는_표시를_지운_글에서_찾는다() {
        DraftSection section = DraftSection.fromAi("선사 시대", List.of("고인돌", "- 고인돌"), "- 고인돌을 남겼다.");

        assertThat(section.keywords()).containsExactly("고인돌");
    }

    @Covers("145:AC-16")
    @Test
    void AI_없이_원문으로_만든_회차의_글은_표시를_지우지_않는다() {
        String sourceText = "# 개요\n- 항목\n1. 첫째";

        Draft draft = Draft.unsplit("자료", sourceText);

        assertThat(draft.sections().getFirst().content()).isEqualTo(sourceText);
    }

}
