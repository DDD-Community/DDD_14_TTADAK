package com.ttadak.section.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.shared.Covers;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class DraftTest {

    private static final String SOURCE_TEXT = "구석기 시대에는 뗀석기를 썼다.\n\n신석기 시대에는 간석기를 썼다.\n\n청동기 시대에는 고인돌을 만들었다.";

    @Covers({"82:AC-5", "R-SECTION-2", "R-SECTION-3", "R-SECTION-4"})
    @Test
    void 회차의_글을_이은_글이_공백과_줄바꿈을_빼면_원문과_같으면_결과_검사를_통과한다() {
        Draft draft = Draft.of(
            List.of(
                section("구석기 시대에는 뗀석기를 썼다.\n\n신석기 시대에는"),
                section(" 간석기를 썼다.  청동기 시대에는 고인돌을 만들었다.\n")
            )
        );

        assertThat(draft.isSplitOf(SOURCE_TEXT)).isTrue();
    }

    @Covers({"82:AC-6", "R-SECTION-2", "R-SECTION-3", "R-SECTION-4", "R-SECTION-6"})
    @ParameterizedTest(name = "{0}")
    @MethodSource("brokenDrafts")
    void 원문과_다르거나_빈_곳이_있는_초안은_결과_검사에_걸린다(String reason, List<DraftSection> sections) {
        Draft draft = Draft.of(sections);

        assertThat(draft.isSplitOf(SOURCE_TEXT)).isFalse();
    }

    static Stream<Arguments> brokenDrafts() {
        return Stream.of(
            Arguments.of(
                "빠진 글",
                List.of(
                    section("구석기 시대에는 뗀석기를 썼다."),
                    section("청동기 시대에는 고인돌을 만들었다.")
                )
            ),
            Arguments.of(
                "겹친 글",
                List.of(
                    section("구석기 시대에는 뗀석기를 썼다.\n\n신석기 시대에는 간석기를 썼다."),
                    section("신석기 시대에는 간석기를 썼다.\n\n청동기 시대에는 고인돌을 만들었다.")
                )
            ),
            Arguments.of(
                "순서가 바뀐 글",
                List.of(
                    section("신석기 시대에는 간석기를 썼다."),
                    section("구석기 시대에는 뗀석기를 썼다."),
                    section("청동기 시대에는 고인돌을 만들었다.")
                )
            ),
            Arguments.of("회차 0개", List.of()),
            Arguments.of(
                "빈 제목",
                List.of(
                    new DraftSection(" ", List.of("뗀석기"), SOURCE_TEXT)
                )
            ),
            Arguments.of(
                "빈 글",
                List.of(
                    section(SOURCE_TEXT),
                    new DraftSection("2회차", List.of("뗀석기"), "  ")
                )
            ),
            Arguments.of(
                "키워드 0개",
                List.of(
                    new DraftSection("1회차", List.of(), SOURCE_TEXT)
                )
            )
        );
    }

    @Covers("84:AC-10")
    @Test
    void 나누지_않은_초안은_원문이_글이고_자료의_이름이_제목이고_첫_낱말이_키워드인_회차_하나다() {
        Draft draft = Draft.unsplit("한국사 핵심정리", SOURCE_TEXT);

        assertThat(draft.sections()).containsExactly(
            new DraftSection("한국사 핵심정리", List.of("구석기"), SOURCE_TEXT)
        );
    }

    @Covers("84:AC-11")
    @ParameterizedTest(name = "{2}")
    @CsvSource({
        "'가나다라마바사아자차카타 시대', 가나다라마바사아자차카타, 첫 낱말 12자",
        "'가나다라마바사아자차카타파 시대', 가나다라마바사아자차카타, 첫 낱말 13자",
        "'  구석기 시대', 구석기, 앞의 공백",
        "'구석기\u3000시대', 구석기, 전각 공백",
        "'\u00A0구석기 시대', 구석기, 앞의 줄바꿈 없는 공백"
    })
    void 나누지_않은_초안의_키워드는_앞뒤_공백을_지운_원문의_첫_낱말의_앞_12자까지다(
        String sourceText,
        String expectedKeyword,
        String description
    ) {
        Draft draft = Draft.unsplit("한국사 핵심정리", sourceText);

        assertThat(draft.sections().getFirst().keywords()).containsExactly(expectedKeyword);
    }

    @Covers({"84:AC-12", "R-SECTION-2", "R-SECTION-3", "R-SECTION-4", "R-SECTION-6"})
    @Test
    void 나누지_않은_초안은_결과_검사를_통과한다() {
        Draft draft = Draft.unsplit("한국사 핵심정리", SOURCE_TEXT);

        assertThat(draft.isSplitOf(SOURCE_TEXT)).isTrue();
    }

    @Covers("85:AC-6")
    @Test
    void 초안의_글자_수는_회차_글자_수의_합이다() {
        Draft draft = Draft.of(
            List.of(
                section("가".repeat(1_243)),
                section("가".repeat(1_156))
            )
        );

        assertThat(draft.characterCount()).isEqualTo(2_399);
    }

    @Covers("85:AC-6")
    @Test
    void 초안의_예상_시간은_회차의_예상_시간을_더하지_않고_회차_글자_수의_합으로_계산한다() {
        Draft draft = Draft.of(
            List.of(
                section("가".repeat(1_243)),
                section("가".repeat(1_156)),
                section("가".repeat(1_150)),
                section("가".repeat(1_109)),
                section("가".repeat(356)),
                section("가".repeat(1_006))
            )
        );

        assertThat(draft.estimatedMinutes()).isEqualTo(60);
    }

    private static DraftSection section(String content) {
        return new DraftSection("선사 시대", List.of("시대"), content);
    }

}
