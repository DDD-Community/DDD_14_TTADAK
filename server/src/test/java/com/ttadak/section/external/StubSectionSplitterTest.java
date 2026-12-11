package com.ttadak.section.external;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.section.domain.CharacterCount;
import com.ttadak.section.domain.Draft;
import com.ttadak.section.domain.DraftSection;
import com.ttadak.section.implement.SplitSection;
import com.ttadak.shared.Covers;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StubSectionSplitterTest {

    private final StubSectionSplitter client = new StubSectionSplitter();

    @Covers("82:AC-9")
    @Test
    void 셋째_문단을_담으면_1200자에서_더_멀어지면_그_앞에서_자른다() {
        String sourceText = "가".repeat(500) + "\n\n" + "나".repeat(500) + "\n\n" + "다".repeat(500);

        List<SplitSection> sections = client.split(sourceText);

        assertThat(sections).extracting(SplitSection::content)
            .containsExactly(
                "가".repeat(500) + "\n\n" + "나".repeat(500),
                "다".repeat(500)
            );
        assertThat(sections).extracting(section -> CharacterCount.of(section.content())).containsExactly(1000, 500);
    }

    @Covers("82:AC-9")
    @Test
    void 자르면_1200자에서_더_멀어지는_두_문단은_한_회차가_된다() {
        String sourceText = "가".repeat(700) + "\n\n" + "나".repeat(700);

        List<SplitSection> sections = client.split(sourceText);

        assertThat(sections).extracting(SplitSection::content).containsExactly(sourceText);
    }

    @Covers("82:AC-9")
    @Test
    void 목표_분량을_넘는_문단_하나는_자르지_않고_한_회차가_된다() {
        String sourceText = "가".repeat(2000);

        List<SplitSection> sections = client.split(sourceText);

        assertThat(sections).extracting(SplitSection::content).containsExactly(sourceText);
    }

    @Covers("82:AC-9")
    @ParameterizedTest(name = "900자 뒤의 {0}자 문단 → 회차 {1}개")
    @CsvSource({"599, 1", "600, 1", "601, 2"})
    void 다음_문단을_담아도_1200자와의_거리가_같거나_가까우면_담는다(int nextLength, int sectionCount) {
        String sourceText = "가".repeat(900) + "\n\n" + "나".repeat(nextLength);

        List<SplitSection> sections = client.split(sourceText);

        assertThat(sections).hasSize(sectionCount);
    }

    @Covers("82:AC-9")
    @Test
    void 회차마다_제목은_순서이고_키워드는_그_회차의_글에_있는_낱말이다() {
        String sourceText = "구석기 시대에는 뗀석기를 썼다. " + "가".repeat(1000) + "\n\n"
            + "신석기혁명이후의농경생활과정착 " + "나".repeat(1000);

        List<SplitSection> sections = client.split(sourceText);

        assertThat(sections).extracting(SplitSection::title).containsExactly("1회차", "2회차");
        assertThat(sections).extracting(SplitSection::keywords)
            .containsExactly(
                List.of("구석기"),
                List.of("신석기혁명이후의농경생활")
            );
    }

    @Covers("82:AC-9")
    @Test
    void 가짜_AI가_나눈_결과는_결과_검사를_통과한다() {
        String sourceText = "구석기 시대에는 뗀석기를 썼다.\n" + "가".repeat(600) + "\n\n\n"
            + "신석기 시대에는 간석기를 썼다. " + "나".repeat(800) + "\n  \n"
            + "청동기 시대에는 고인돌을 만들었다.";

        Draft draft = Draft.of(
            client.split(sourceText)
                .stream()
                .map(section -> DraftSection.fromAi(section.title(), section.keywords(), section.content()))
                .toList()
        );

        assertThat(draft.isSplitOf(sourceText)).isTrue();
    }

    @Test
    void 정제하면_글은_원문이고_제목은_1회차이고_키워드는_첫_낱말이다() {
        String sourceText = "구석기 시대에는 뗀석기를 썼다.\n\n" + "가".repeat(2000);

        SplitSection section = client.refine(sourceText);

        assertThat(section).isEqualTo(new SplitSection("1회차", List.of("구석기"), sourceText));
    }

    @Test
    void 가짜_AI가_정제한_회차_하나는_결과_검사를_통과한다() {
        String sourceText = "구석기 시대에는 뗀석기를 썼다.\n\n신석기 시대에는 간석기를 썼다.";
        SplitSection section = client.refine(sourceText);

        Draft draft = Draft.of(
            List.of(DraftSection.fromAi(section.title(), section.keywords(), section.content()))
        );

        assertThat(draft.isSplitOf(sourceText)).isTrue();
    }

}
