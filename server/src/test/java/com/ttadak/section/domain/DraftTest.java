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

        assertThat(draft.checkSplitOf(SOURCE_TEXT)).isEqualTo(SplitCheck.PASSED);
    }

    @Covers({"145:AC-1", "R-SECTION-2"})
    @Test
    void 마크다운_문법과_링크_주소를_지운_글은_결과_검사를_통과한다() {
        Draft draft = Draft.of(List.of(section("개요\n스프링은 자바로 서버를 만드는 프레임워크다. 자세한 내용은 공식 문서를 참고한다.")));

        assertThat(
            draft.checkSplitOf("## 개요\n스프링은 자바로 서버를 만드는 프레임워크다. 자세한 내용은 [공식 문서](https://spring.io)를 **참고**한다.")
        ).isEqualTo(SplitCheck.PASSED);
    }

    @Covers({"145:AC-5", "R-SECTION-2"})
    @Test
    void 원문의_글이_조금_빠진_초안은_결과_검사를_통과한다() {
        String sourceText = SOURCE_TEXT + "\n\n철기 시대에는 철제 농기구를 썼다.";
        Draft draft = Draft.of(
            List.of(
                section("구석기 시대에는 뗀석기를 썼다."),
                section("청동기 시대에는 고인돌을 만들었다.\n\n철기 시대에는 철제 농기구를 썼다.")
            )
        );

        assertThat(draft.checkSplitOf(sourceText)).isEqualTo(SplitCheck.PASSED);
    }

    @Covers({"145:AC-15", "R-SECTION-2"})
    @ParameterizedTest(name = "원문의 글자 100개 가운데 {0}개가 남으면 {1}")
    @CsvSource({"69, TOO_MUCH_DROPPED", "70, PASSED", "71, PASSED"})
    void 초안에_남은_글자와_숫자가_원문의_70퍼센트보다_적으면_결과_검사에_걸린다(int keptLetters, SplitCheck expected) {
        String sourceText = "가".repeat(100);
        Draft draft = Draft.of(List.of(section("가".repeat(keptLetters))));

        assertThat(draft.checkSplitOf(sourceText)).isEqualTo(expected);
    }

    @Covers({"82:AC-6", "145:AC-2", "145:AC-3", "145:AC-4", "R-SECTION-2", "R-SECTION-3", "R-SECTION-4", "R-SECTION-6"})
    @ParameterizedTest(name = "{0}")
    @MethodSource("brokenDrafts")
    void 원문에_없거나_겹치거나_차례가_바뀐_글이나_빈_곳이_있는_초안은_그_이유로_결과_검사에_걸린다(
        String description,
        List<DraftSection> sections,
        SplitCheck expected
    ) {
        Draft draft = Draft.of(sections);

        assertThat(draft.checkSplitOf(SOURCE_TEXT)).isEqualTo(expected);
    }

    static Stream<Arguments> brokenDrafts() {
        return Stream.of(
            Arguments.of(
                "원문에 없는 낱말",
                List.of(
                    section("구석기 시대에는 뗀석기를 썼다.\n\n신석기 시대에는 간석기를 썼다."),
                    section("청동기 시대에는 비파형 동검과 고인돌을 만들었다.")
                ),
                SplitCheck.NOT_IN_SOURCE_ORDER
            ),
            Arguments.of(
                "겹친 글",
                List.of(
                    section("구석기 시대에는 뗀석기를 썼다.\n\n신석기 시대에는 간석기를 썼다."),
                    section("신석기 시대에는 간석기를 썼다.\n\n청동기 시대에는 고인돌을 만들었다.")
                ),
                SplitCheck.NOT_IN_SOURCE_ORDER
            ),
            Arguments.of(
                "회차의 차례가 반대",
                List.of(
                    section("신석기 시대에는 간석기를 썼다.\n\n청동기 시대에는 고인돌을 만들었다."),
                    section("구석기 시대에는 뗀석기를 썼다.")
                ),
                SplitCheck.NOT_IN_SOURCE_ORDER
            ),
            Arguments.of("회차 0개", List.of(), SplitCheck.INCOMPLETE),
            Arguments.of(
                "빈 제목",
                List.of(
                    new DraftSection(" ", List.of("뗀석기"), SOURCE_TEXT)
                ),
                SplitCheck.INCOMPLETE
            ),
            Arguments.of(
                "빈 글",
                List.of(
                    section(SOURCE_TEXT),
                    new DraftSection("2회차", List.of("뗀석기"), "  ")
                ),
                SplitCheck.INCOMPLETE
            ),
            Arguments.of(
                "키워드 0개",
                List.of(
                    new DraftSection("1회차", List.of(), SOURCE_TEXT)
                ),
                SplitCheck.INCOMPLETE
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

        assertThat(draft.checkSplitOf(SOURCE_TEXT)).isEqualTo(SplitCheck.PASSED);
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
                DraftSection.adjusted("구석기", List.of("구석기", "시대"), firstContent),
                DraftSection.adjusted("신석기", List.of("신석기"), secondContent),
                DraftSection.adjusted("청동기", List.of("청동기"), thirdContent)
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

    @Covers("256:AC-3")
    @ParameterizedTest(name = "{0}자")
    @ValueSource(ints = {599, 2_500})
    void 회차가_둘인_초안은_한_회차가_599자이거나_2500자여도_확정된다(int length) {
        Draft adjustedDraft = Draft.of(
            List.of(
                DraftSection.adjusted("선사 시대", List.of("가"), "가".repeat(1_200)),
                DraftSection.adjusted("선사 시대", List.of("나"), "나".repeat(length))
            )
        );

        List<Section> sections = adjustedDraft.confirm(1L);

        assertThat(sections)
            .extracting(Section::getCharacterCount)
            .containsExactly(1_200, length);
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
            Collections.nCopies(count, DraftSection.adjusted("선사 시대", List.of("가"), "가".repeat(length)))
        );
        sections.add(DraftSection.adjusted("선사 시대", List.of("가"), "가".repeat(lastLength)));

        return sections;
    }

    @Covers({"145:AC-13", "R-SECTION-15"})
    @Test
    void 짧은_회차는_이웃한_회차와_합쳐지고_글은_차례대로_이어지고_제목은_더_긴_회차의_것이다() {
        Draft draft = Draft.of(
            List.of(
                new DraftSection("회차 나누기", List.of("경계", "분량"), "가".repeat(1_000)),
                new DraftSection("참고", List.of("기록", "분량", "문서"), "나".repeat(599))
            )
        );

        Draft merged = draft.withShortSectionsMerged();

        assertThat(merged.sections()).containsExactly(
            new DraftSection("회차 나누기", List.of("경계", "분량", "기록"), "가".repeat(1_000) + "\n\n" + "나".repeat(599))
        );
    }

    @Covers({"145:AC-13", "R-SECTION-15"})
    @ParameterizedTest(name = "{0}자 회차는 {1}개로 남는다")
    @CsvSource({"599, 1", "600, 2", "601, 2"})
    void 회차는_600자보다_짧을_때에만_이웃과_합쳐진다(int length, int expectedCount) {
        Draft draft = Draft.of(List.of(sized("앞", 1_000), sized("뒤", length)));

        Draft merged = draft.withShortSectionsMerged();

        assertThat(merged.sections()).hasSize(expectedCount);
    }

    @Covers({"145:AC-14", "R-SECTION-15"})
    @ParameterizedTest(name = "합쳐서 {0}자면 {1}개로 남는다")
    @CsvSource({"1799, 1", "1800, 1", "1801, 2"})
    void 짧은_회차는_합친_글이_1800자_이하일_때에만_합쳐진다(int mergedLength, int expectedCount) {
        Draft draft = Draft.of(List.of(sized("앞", mergedLength - 500), sized("뒤", 500)));

        Draft merged = draft.withShortSectionsMerged();

        assertThat(merged.sections()).hasSize(expectedCount);
    }

    @Covers({"145:AC-13", "R-SECTION-15"})
    @Test
    void 짧은_회차는_앞뒤_가운데_더_짧은_이웃과_합쳐진다() {
        Draft draft = Draft.of(List.of(sized("앞", 1_200), sized("가운데", 300), sized("뒤", 700)));

        Draft merged = draft.withShortSectionsMerged();

        assertThat(merged.sections()).extracting(DraftSection::title).containsExactly("앞", "뒤");
        assertThat(merged.sections().getLast().content()).startsWith("가운데").contains("\n\n뒤");
    }

    @Covers({"145:AC-13", "R-SECTION-15"})
    @Test
    void 짧은_회차는_앞의_이웃이_더_짧으면_앞과_합쳐진다() {
        Draft draft = Draft.of(List.of(sized("앞", 700), sized("가운데", 300), sized("뒤", 1_200)));

        Draft merged = draft.withShortSectionsMerged();

        assertThat(merged.sections()).extracting(DraftSection::title).containsExactly("앞", "뒤");
        assertThat(merged.sections().getFirst().content()).startsWith("앞").contains("\n\n가운데");
    }

    @Covers({"145:AC-13", "R-SECTION-15"})
    @Test
    void 짧은_회차는_앞뒤_이웃의_글자_수가_같으면_앞과_합쳐진다() {
        Draft draft = Draft.of(List.of(sized("앞", 800), sized("가운데", 300), sized("뒤", 800)));

        Draft merged = draft.withShortSectionsMerged();

        assertThat(merged.sections()).extracting(DraftSection::title).containsExactly("앞", "뒤");
        assertThat(merged.sections().getFirst().content()).startsWith("앞").contains("\n\n가운데");
    }

    @Covers({"145:AC-13", "R-SECTION-15"})
    @Test
    void 글자_수가_같은_두_회차를_합치면_제목과_첫_키워드는_앞_회차의_것이다() {
        Draft draft = Draft.of(List.of(sized("앞", 500), sized("뒤", 500)));

        Draft merged = draft.withShortSectionsMerged();

        DraftSection section = merged.sections().getFirst();
        assertThat(merged.sections()).hasSize(1);
        assertThat(section.title()).isEqualTo("앞");
        assertThat(section.keywords()).containsExactly("앞", "뒤");
    }

    @Covers({"145:AC-14", "R-SECTION-15"})
    @Test
    void 짧은_회차는_한쪽_이웃과_합치면_1800자를_넘으면_다른_쪽_이웃과_합쳐진다() {
        Draft draft = Draft.of(List.of(sized("앞", 1_500), sized("가운데", 400), sized("뒤", 1_300)));

        Draft merged = draft.withShortSectionsMerged();

        assertThat(merged.sections()).extracting(DraftSection::title).containsExactly("앞", "뒤");
        assertThat(merged.sections().getLast().content()).startsWith("가운데");
    }

    @Covers({"145:AC-13", "R-SECTION-15"})
    @Test
    void 합친_회차가_아직_짧으면_다시_이웃과_합쳐진다() {
        Draft draft = Draft.of(List.of(sized("하나", 200), sized("둘", 200), sized("셋", 1_000)));

        Draft merged = draft.withShortSectionsMerged();

        assertThat(merged.sections()).extracting(DraftSection::title).containsExactly("셋");
    }

    @Covers("285:AC-6")
    @Test
    void 원문의_앞부분을_되돌리면_첫_회차의_글만_바뀌고_제목과_키워드는_그대로다() {
        Draft draft = Draft.of(
            List.of(
                section("신석기 시대에는 간석기를 썼다."),
                section("청동기 시대에는 고인돌을 만들었다.")
            )
        );

        Draft restored = draft.withOpeningRestored(SOURCE_TEXT);

        assertThat(restored.sections()).containsExactly(
            section("구석기 시대에는 뗀석기를 썼다.\n신석기 시대에는 간석기를 썼다."),
            section("청동기 시대에는 고인돌을 만들었다.")
        );
    }

    @Test
    void 다르게_옮긴_글에만_있던_키워드는_되돌린_첫_회차에서_빠진다() {
        Draft draft = Draft.of(
            List.of(
                new DraftSection("선사 시대", List.of("유물", "석기"), "선사 유물\n뗀석기를 썼다.")
            )
        );

        Draft restored = draft.withOpeningRestored("선사 시대\n뗀석기를 썼다.");

        assertThat(restored.sections()).containsExactly(
            new DraftSection("선사 시대", List.of("석기"), "선사 시대\n뗀석기를 썼다.")
        );
    }

    @ParameterizedTest(name = "첫 회차의 글이 [{0}]")
    @ValueSource(strings = {"", "  "})
    void 글이_빈_첫_회차를_이웃과_합쳐도_빈_키워드가_생기지_않는다(String blank) {
        Draft draft = Draft.of(
            List.of(
                DraftSection.fromAi("선사 시대", List.of(), blank),
                DraftSection.fromAi("선사 시대", List.of("석기"), "뗀석기 석기를 썼다.")
            )
        );

        Draft merged = draft.withOpeningRestored("뗀석기 석기를 썼다.").withShortSectionsMerged();

        assertThat(merged.sections()).singleElement()
            .extracting(DraftSection::keywords)
            .isEqualTo(List.of("석기"));
    }

    @ParameterizedTest(name = "가장 긴 줄이 {0}자면 줄바꿈이 사라진 것은 {1}")
    @CsvSource({"599, false", "600, true", "601, true"})
    void 초안에_600자_이상인_줄이_있으면_줄바꿈이_사라진_초안이다(int lineLength, boolean expected) {
        Draft draft = Draft.of(List.of(section("가\n" + "가".repeat(lineLength))));

        assertThat(draft.hasLostLineBreaks("가\n가")).isEqualTo(expected);
    }

    @Covers("285:AC-5")
    @Test
    void 원문에도_600자_이상인_줄이_있으면_줄바꿈이_사라진_초안이_아니다() {
        String longLine = "가".repeat(600);
        Draft draft = Draft.of(List.of(section(longLine)));

        assertThat(draft.hasLostLineBreaks("제목\n" + longLine)).isFalse();
    }

    /** 제목으로 시작하고 글자 수가 {@code length}인 글의 회차. */
    private static DraftSection sized(String title, int length) {
        String content = title + "가".repeat(length - title.length());

        return new DraftSection(title, List.of(title), content);
    }

    private static DraftSection section(String content) {
        return new DraftSection("선사 시대", List.of("시대"), content);
    }

}
