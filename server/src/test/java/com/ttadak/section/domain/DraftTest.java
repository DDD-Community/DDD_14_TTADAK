package com.ttadak.section.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import com.ttadak.shared.Covers;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import com.ttadak.shared.error.FieldViolation;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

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

    @Covers({"86:AC-1", "R-SECTION-1"})
    @Test
    void 조정한_초안을_확정하면_회차가_보낸_순서대로_순서_1부터_만들어지고_받은_값과_글자_수를_갖는다() {
        String firstContent = "구석기 시대\n" + "가".repeat(600);
        String secondContent = "신석기 시대 " + "나".repeat(700);
        String thirdContent = "청동기 시대 " + "다".repeat(800);
        Draft adjustedDraft = Draft.of(
            List.of(
                DraftSection.fromMember("구석기", List.of("구석기", "시대"), firstContent),
                DraftSection.fromMember("신석기", List.of("신석기"), secondContent),
                DraftSection.fromMember("청동기", List.of("청동기"), thirdContent)
            )
        );

        List<Section> sections = adjustedDraft.confirm(1L);

        assertThat(sections)
            .extracting(
                Section::getMaterialId,
                Section::getSectionOrder,
                Section::getTitle,
                Section::getKeywords,
                Section::getContent,
                Section::getCharacterCount
            )
            .containsExactly(
                tuple(1L, 1, "구석기", List.of("구석기", "시대"), List.of(new SectionText(firstContent)), 606),
                tuple(1L, 2, "신석기", List.of("신석기"), List.of(new SectionText(secondContent)), 707),
                tuple(1L, 3, "청동기", List.of("청동기"), List.of(new SectionText(thirdContent)), 807)
            );
    }

    @Covers({"86:AC-3", "R-SECTION-3"})
    @Test
    void 회차가_없는_초안은_확정하지_못한다() {
        Draft adjustedDraft = Draft.of(List.of());

        assertThatThrownBy(() -> adjustedDraft.confirm(1L))
            .isInstanceOf(CustomException.class)
            .satisfies(ex -> {
                CustomException exception = (CustomException) ex;
                assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_VALIDATION_FAILED);
                assertThat(exception.getErrors())
                    .extracting(FieldViolation::field)
                    .containsExactly("sections");
            });
    }

    @Covers({"86:AC-7", "R-SECTION-8"})
    @ParameterizedTest(name = "{0}자")
    @ValueSource(ints = {600, 1_800})
    void 회차가_둘인_초안은_회차마다_600자_이상_1800자_이하이면_확정된다(int length) {
        Draft adjustedDraft = Draft.of(
            List.of(
                DraftSection.fromMember("선사 시대", List.of("가"), "가".repeat(1_200)),
                DraftSection.fromMember("선사 시대", List.of("나"), "나".repeat(length))
            )
        );

        List<Section> sections = adjustedDraft.confirm(1L);

        assertThat(sections)
            .extracting(Section::getCharacterCount)
            .containsExactly(1_200, length);
    }

    @Covers({"86:AC-7", "R-SECTION-8"})
    @ParameterizedTest(name = "{0}자")
    @ValueSource(ints = {599, 1_801})
    void 회차가_둘인_초안은_한_회차가_599자이거나_1801자이면_확정하지_못한다(int length) {
        Draft adjustedDraft = Draft.of(
            List.of(
                DraftSection.fromMember("선사 시대", List.of("가"), "가".repeat(1_200)),
                DraftSection.fromMember("선사 시대", List.of("나"), "나".repeat(length))
            )
        );

        assertThatThrownBy(() -> adjustedDraft.confirm(1L))
            .isInstanceOf(CustomException.class)
            .satisfies(ex -> {
                CustomException exception = (CustomException) ex;
                assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_VALIDATION_FAILED);
                assertThat(exception.getErrors())
                    .extracting(FieldViolation::field)
                    .containsExactly("sections[1].content");
            });
    }

    @Covers({"86:AC-7", "R-SECTION-8"})
    @Test
    void 회차의_분량은_줄바꿈을_세지_않은_글자_수로_본다() {
        String content = "나".repeat(900) + "\n\r\n" + "나".repeat(900);
        Draft adjustedDraft = Draft.of(
            List.of(
                DraftSection.fromMember("선사 시대", List.of("가"), "가".repeat(1_200)),
                DraftSection.fromMember("선사 시대", List.of("나"), content)
            )
        );

        List<Section> sections = adjustedDraft.confirm(1L);

        assertThat(sections.getLast().getCharacterCount()).isEqualTo(1_800);
    }

    @Covers({"86:AC-8", "R-SECTION-8"})
    @ParameterizedTest(name = "{0}자")
    @ValueSource(ints = {599, 1_801})
    void 회차가_하나인_초안은_599자이거나_1801자여도_확정된다(int length) {
        Draft adjustedDraft = Draft.of(
            List.of(
                DraftSection.fromMember("선사 시대", List.of("가"), "가".repeat(length))
            )
        );

        List<Section> sections = adjustedDraft.confirm(1L);

        assertThat(sections)
            .extracting(Section::getCharacterCount)
            .containsExactly(length);
    }

    @Covers({"86:AC-9", "R-SECTION-12"})
    @Test
    void 회차_글자_수의_합이_100000자이면_확정된다() {
        Draft adjustedDraft = Draft.of(sectionsOf(55, 1_800, 1_000));

        List<Section> sections = adjustedDraft.confirm(1L);

        assertThat(sections).hasSize(56);
    }

    @Covers({"86:AC-9", "R-SECTION-12"})
    @Test
    void 회차_글자_수의_합이_100001자이면_확정하지_못한다() {
        Draft adjustedDraft = Draft.of(sectionsOf(55, 1_800, 1_001));

        assertThatThrownBy(() -> adjustedDraft.confirm(1L))
            .isInstanceOf(CustomException.class)
            .satisfies(ex -> {
                CustomException exception = (CustomException) ex;
                assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_VALIDATION_FAILED);
                assertThat(exception.getErrors())
                    .extracting(FieldViolation::field)
                    .containsExactly("sections");
            });
    }

    /** 같은 글자 수의 회차 {@code count}개와 마지막 회차 하나. */
    private static List<DraftSection> sectionsOf(int count, int length, int lastLength) {
        List<DraftSection> sections = new ArrayList<>(
            Collections.nCopies(count, DraftSection.fromMember("선사 시대", List.of("가"), "가".repeat(length)))
        );
        sections.add(DraftSection.fromMember("선사 시대", List.of("가"), "가".repeat(lastLength)));

        return sections;
    }

    private static DraftSection section(String content) {
        return new DraftSection("선사 시대", List.of("시대"), content);
    }

}
