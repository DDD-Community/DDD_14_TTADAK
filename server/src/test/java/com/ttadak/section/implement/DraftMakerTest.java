package com.ttadak.section.implement;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.section.domain.Draft;
import com.ttadak.section.domain.DraftSection;
import com.ttadak.shared.Covers;
import com.ttadak.shared.FakeSectionSplitter;
import java.util.List;
import org.junit.jupiter.api.Test;

class DraftMakerTest {

    private static final String MATERIAL_TITLE = "한국사 핵심정리";
    private static final String SOURCE_TEXT = "구석기 시대에는 뗀석기를 썼다.\n\n신석기 시대에는 간석기를 썼다.";

    private final FakeSectionSplitter sectionSplitter = new FakeSectionSplitter();
    private final DraftMaker draftMaker = new DraftMaker(sectionSplitter);

    @Test
    void AI가_나눈_결과가_결과_검사를_통과하면_제목을_고친_초안이_된다() {
        String paleolithic = "구석기 시대에는 뗀석기를 썼다. ".repeat(40).strip();
        String neolithic = "신석기 시대에는 간석기를 썼다. ".repeat(40).strip();
        sectionSplitter.willAnswer(
            List.of(
                new SplitSection(" 구석기\n시대 ", List.of("뗀석기"), paleolithic),
                new SplitSection("신석기 시대", List.of("간석기"), neolithic)
            )
        );

        Draft draft = draftMaker.make(paleolithic + "\n\n" + neolithic).orElseThrow();

        assertThat(draft.sections()).containsExactly(
            new DraftSection("구석기 시대", List.of("뗀석기"), paleolithic),
            new DraftSection("신석기 시대", List.of("간석기"), neolithic)
        );
    }

    @Covers("82:AC-7")
    @Test
    void AI의_요청이_실패하고_다시_요청한_것이_성공하면_AI를_두_번_부르고_두_번째_결과로_초안을_만든다() {
        sectionSplitter.willFail();
        sectionSplitter.willAnswer(
            List.of(
                new SplitSection("선사 시대", List.of("뗀석기"), SOURCE_TEXT)
            )
        );

        Draft draft = draftMaker.make(SOURCE_TEXT).orElseThrow();

        assertThat(sectionSplitter.requests()).containsExactly(SOURCE_TEXT, SOURCE_TEXT);
        assertThat(draft.sections()).containsExactly(
            new DraftSection("선사 시대", List.of("뗀석기"), SOURCE_TEXT)
        );
    }

    @Covers("82:AC-8")
    @Test
    void AI의_요청이_두_번_실패하면_AI를_두_번만_부르고_회차_나누기가_실패한다() {
        sectionSplitter.willFail();
        sectionSplitter.willFail();
        sectionSplitter.willAnswer(
            List.of(
                new SplitSection("선사 시대", List.of("뗀석기"), SOURCE_TEXT)
            )
        );

        var draft = draftMaker.make(SOURCE_TEXT);

        assertThat(sectionSplitter.requests()).hasSize(2);
        assertThat(draft).isEmpty();
    }

    @Covers("82:AC-6")
    @Test
    void AI가_나눈_결과가_결과_검사에_걸리면_회차_나누기가_실패한다() {
        sectionSplitter.willAnswer(
            List.of(
                new SplitSection("구석기 시대", List.of("뗀석기"), "구석기 시대에는 뗀석기와 비파형 동검을 썼다.")
            )
        );

        var draft = draftMaker.make(SOURCE_TEXT);

        assertThat(draft).isEmpty();
    }

    @Covers({"145:AC-13", "R-SECTION-15"})
    @Test
    void AI가_나눈_회차_가운데_600자보다_짧은_회차는_이웃한_회차와_합쳐진_초안이_된다() {
        String paleolithic = "구석기 시대에는 뗀석기를 썼다. ".repeat(60).strip();
        String neolithic = "신석기 시대에는 간석기를 썼다. ".repeat(20).strip();
        sectionSplitter.willAnswer(
            List.of(
                new SplitSection("구석기 시대", List.of("뗀석기"), paleolithic),
                new SplitSection("신석기 시대", List.of("간석기"), neolithic)
            )
        );

        var draft = draftMaker.make(paleolithic + "\n\n" + neolithic);

        assertThat(draft).isPresent();
        assertThat(draft.get().sections()).containsExactly(
            new DraftSection("구석기 시대", List.of("뗀석기", "간석기"), paleolithic + "\n\n" + neolithic)
        );
    }

    @Covers("84:AC-8")
    @Test
    void 정제하면_AI에_원문_전체를_보내고_돌려받은_글과_고친_제목과_키워드의_회차_하나가_초안이다() {
        sectionSplitter.willAnswerRefine(
            new SplitSection(" 구석기\n시대 ", List.of("구석기", "철기"), SOURCE_TEXT)
        );

        Draft draft = draftMaker.makeRefined(new SplitSource(MATERIAL_TITLE, SOURCE_TEXT));

        assertThat(sectionSplitter.requests()).containsExactly(SOURCE_TEXT);
        assertThat(draft.sections()).containsExactly(
            new DraftSection("구석기 시대", List.of("구석기"), SOURCE_TEXT)
        );
    }

    @Covers("84:AC-9")
    @Test
    void 정제_요청이_실패하고_다시_요청한_것이_성공하면_AI를_두_번_부르고_두_번째_결과로_초안을_만든다() {
        sectionSplitter.willFailRefine();
        sectionSplitter.willAnswerRefine(
            new SplitSection("선사 시대", List.of("구석기"), SOURCE_TEXT)
        );

        Draft draft = draftMaker.makeRefined(new SplitSource(MATERIAL_TITLE, SOURCE_TEXT));

        assertThat(sectionSplitter.requests()).containsExactly(SOURCE_TEXT, SOURCE_TEXT);
        assertThat(draft.sections()).containsExactly(
            new DraftSection("선사 시대", List.of("구석기"), SOURCE_TEXT)
        );
    }

    @Covers("84:AC-10")
    @Test
    void 정제_요청이_두_번_실패하면_AI를_두_번만_부르고_정제하지_않은_원문과_자료의_이름으로_1회차를_만든다() {
        sectionSplitter.willFailRefine();
        sectionSplitter.willFailRefine();
        sectionSplitter.willAnswerRefine(
            new SplitSection("선사 시대", List.of("구석기"), SOURCE_TEXT)
        );

        Draft draft = draftMaker.makeRefined(new SplitSource(MATERIAL_TITLE, SOURCE_TEXT));

        assertThat(sectionSplitter.requests()).hasSize(2);
        assertThat(draft).isEqualTo(Draft.unsplit(MATERIAL_TITLE, SOURCE_TEXT));
    }

    @Covers("84:AC-10")
    @Test
    void 정제한_1회차가_결과_검사에_걸리면_정제하지_않은_원문과_자료의_이름으로_1회차를_만든다() {
        sectionSplitter.willAnswerRefine(
            new SplitSection("선사 시대", List.of("구석기"), "구석기 시대에는 뗀석기와 비파형 동검을 썼다.")
        );

        Draft draft = draftMaker.makeRefined(new SplitSource(MATERIAL_TITLE, SOURCE_TEXT));

        assertThat(draft).isEqualTo(Draft.unsplit(MATERIAL_TITLE, SOURCE_TEXT));
    }

}
