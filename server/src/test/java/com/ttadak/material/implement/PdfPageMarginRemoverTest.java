package com.ttadak.material.implement;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.shared.Covers;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class PdfPageMarginRemoverTest {

    private final PdfPageMarginRemover pdfPageMarginRemover = new PdfPageMarginRemover();

    @Covers({"56:AC-5", "56:AC-6"})
    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"3", "- 3 -", "(3)", "[3]", "3 / 18", "p. 3", "page 3", "3쪽"})
    void 맨_아래_후보가_쪽_번호_꼴이면_지운다(String pageNumber) {
        var pages = List.of(page("본문 1", "본문 2", "본문 3", "본문 4", "본문 5", pageNumber));

        var removed = pdfPageMarginRemover.remove(pages);

        assertThat(texts(removed)).containsExactly(List.of("본문 1", "본문 2", "본문 3", "본문 4", "본문 5"));
    }

    @Covers("56:AC-5")
    @Test
    void 맨_위_2줄과_맨_아래_2줄이_아닌_줄은_쪽_번호_꼴이어도_남긴다() {
        var pages = List.of(page("본문 1", "본문 2", "3", "본문 4", "본문 5", "본문 6"));

        var removed = pdfPageMarginRemover.remove(pages);

        assertThat(texts(removed)).containsExactly(List.of("본문 1", "본문 2", "3", "본문 4", "본문 5", "본문 6"));
    }

    @Covers("56:AC-5")
    @Test
    void 후보는_읽는_순서가_아니라_쪽의_위치로_맨_위_2줄과_맨_아래_2줄이다() {
        // 쪽 번호는 맨 처음에 읽었지만 쪽의 맨 아래에 있다
        var pages = List.of(
            new PdfPage(
                List.of(
                    new PdfLine("7", 700),
                    new PdfLine("본문 1", 100),
                    new PdfLine("본문 2", 112),
                    new PdfLine("본문 3", 124),
                    new PdfLine("본문 4", 136),
                    new PdfLine("본문 5", 148)
                ),
                PdfPage.Layout.DEFAULT,
                0
            )
        );

        var removed = pdfPageMarginRemover.remove(pages);

        assertThat(texts(removed)).containsExactly(List.of("본문 1", "본문 2", "본문 3", "본문 4", "본문 5"));
    }

    @Covers("56:AC-5")
    @Test
    void 숫자를_샵으로_바꿔_같은_후보_줄이_3쪽_이상이고_전체_쪽의_50퍼센트_이상이면_모든_쪽에서_지운다() {
        var pages = List.of(
            page("SQLD 요약 1장", "가 첫째", "가 둘째", "가 셋째", "가 넷째", "1 / 6"),
            page("SQLD 요약 2장", "나 첫째", "나 둘째", "나 셋째", "나 넷째", "2 / 6"),
            page("SQLD 요약 3장", "다 첫째", "다 둘째", "다 셋째", "다 넷째", "3 / 6")
        );

        var removed = pdfPageMarginRemover.remove(pages);

        assertThat(texts(removed)).containsExactly(
            List.of("가 첫째", "가 둘째", "가 셋째", "가 넷째"),
            List.of("나 첫째", "나 둘째", "나 셋째", "나 넷째"),
            List.of("다 첫째", "다 둘째", "다 셋째", "다 넷째")
        );
    }

    @Covers("56:AC-5")
    @Test
    void 머리말로_본_줄은_후보가_아닌_자리에_있어도_지운다() {
        var pages = List.of(
            page("머리말", "가 첫째", "가 둘째", "머리말", "가 넷째", "가 다섯째"),
            page("머리말", "나 첫째", "나 둘째", "나 셋째", "나 넷째", "나 다섯째"),
            page("머리말", "다 첫째", "다 둘째", "다 셋째", "다 넷째", "다 다섯째")
        );

        var removed = pdfPageMarginRemover.remove(pages);

        assertThat(texts(removed).getFirst()).containsExactly("가 첫째", "가 둘째", "가 넷째", "가 다섯째");
    }

    @Covers("56:AC-5")
    @Test
    void 쪽마다_쪽_번호가_있어도_본문의_숫자만_있는_줄은_남긴다() {
        var pages = List.of(
            page("가 첫째", "가 둘째", "12", "가 넷째", "가 다섯째", "1"),
            page("나 첫째", "나 둘째", "나 셋째", "나 넷째", "나 다섯째", "2"),
            page("다 첫째", "다 둘째", "다 셋째", "다 넷째", "다 다섯째", "3")
        );

        var removed = pdfPageMarginRemover.remove(pages);

        assertThat(texts(removed).getFirst()).containsExactly("가 첫째", "가 둘째", "12", "가 넷째", "가 다섯째");
    }

    @Covers({"56:AC-5", "56:AC-6"})
    @ParameterizedTest(name = "전체 {0}쪽 중 {1}쪽에 있으면 남는 줄 수 {2}")
    @CsvSource({
        "2, 2, 6",
        "3, 2, 6",
        "3, 3, 5",
        "6, 3, 5",
        "7, 3, 6"
    })
    void 같은_후보_줄이_3쪽_미만이거나_전체_쪽의_50퍼센트_미만이면_남긴다(int pageCount, int repeatedPages, int remainingLines) {
        List<PdfPage> pages = new ArrayList<>();
        for (int index = 0; index < pageCount; index++) {
            char letter = "가나다라마바사".charAt(index);
            String top = index < repeatedPages ? "반복 줄" : letter + " 다른 줄";
            pages.add(page(top, letter + " 첫째", letter + " 둘째", letter + " 셋째", letter + " 넷째", letter + " 다섯째"));
        }

        var removed = pdfPageMarginRemover.remove(pages);

        assertThat(removed.getFirst().lines()).hasSize(remainingLines);
    }

    /** 줄을 위에서부터 12pt 간격으로 놓는다. 숫자는 비교할 때 `#`이 되므로, 쪽마다 다른 본문은 숫자가 아닌 글자로 가른다. */
    private PdfPage page(String... texts) {
        List<PdfLine> lines = IntStream.range(0, texts.length)
            .mapToObj(index -> new PdfLine(texts[index], 100 + index * 12))
            .toList();
        return new PdfPage(lines, PdfPage.Layout.DEFAULT, 0);
    }

    private List<List<String>> texts(List<PdfPage> pages) {
        return pages.stream().map(page -> page.lines().stream().map(PdfLine::text).toList()).toList();
    }

}
