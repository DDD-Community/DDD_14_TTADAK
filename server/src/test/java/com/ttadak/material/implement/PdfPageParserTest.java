package com.ttadak.material.implement;

import static com.ttadak.material.fixture.PdfFixture.J_WIDTH;
import static com.ttadak.material.fixture.PdfFixture.TEXT_HEIGHT;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.material.fixture.PdfFixture;
import com.ttadak.material.fixture.PdfFixture.PageWriter;
import com.ttadak.shared.Covers;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PdfPageParserTest {

    private static final float LEFT_X = 72;
    private static final float TOP = 60;
    private static final float ROW_HEIGHT = 12;
    // 단의 줄은 J 10개라 폭이 50pt다
    private static final String COLUMN_LINE = "J".repeat(10);
    private static final float COLUMN_WIDTH = 10 * J_WIDTH;
    // 두 단을 가로지르는 줄은 J 32개라 폭이 160pt다
    private static final String CROSSING_LINE = "J".repeat(32);
    private static final float WIDE_GAP = 20;
    // 쪽 제목처럼 줄 번호가 짧은 두 단을 가로지르는 줄. 폭이 약 87pt다
    private static final String TITLE_TAIL = "J".repeat(13);

    // LaTeX가 10pt 글자의 낱말 사이에 두는 간격(약 3.3pt)
    private static final float LATEX_WORD_GAP = 3;
    // 낱말 다섯 개라 폭이 87pt다. TITLE_TAIL의 줄처럼 두 단을 가로지른다
    private static final String WORDS_CROSSING = String.join(" ", Collections.nCopies(5, "J".repeat(3)));

    private final PdfPageParser pdfPageParser = new PdfPageParser();

    @Covers({"56:AC-3", "56:AC-4"})
    @ParameterizedTest(name = "왼쪽 단 {0}줄, 오른쪽 단 {1}줄 → {2}")
    @CsvSource({
        "24, 30, SHORT_COLUMNS",
        "25, 30, COLUMNS",
        "26, 30, COLUMNS",
        "30, 24, SHORT_COLUMNS",
        "30, 25, COLUMNS",
        "30, 26, COLUMNS"
    })
    void 두_단이_각각_25줄_이상이어야_단_나눠_읽는다(int leftRows, int rightRows, PdfPage.Layout expected)
        throws IOException {
        byte[] content = PdfFixture.pdf()
            .page(page -> twoColumns(page, leftRows, rightRows, WIDE_GAP, 0))
            .create();

        PdfPage page = read(content);

        assertThat(page.layout()).isEqualTo(expected);
    }

    @Covers({"56:AC-3", "56:AC-4"})
    @ParameterizedTest(name = "틈의 폭 글자 높이 {0} → {1}")
    @CsvSource({"-0.1, DEFAULT", "0, COLUMNS", "0.1, COLUMNS"})
    void 틈의_폭이_글자_높이의_중앙값_이상이어야_단_나눠_읽는다(float widthOverHeight, PdfPage.Layout expected)
        throws IOException {
        byte[] content = PdfFixture.pdf()
            .page(page -> twoColumns(page, 30, 30, TEXT_HEIGHT + widthOverHeight, 0))
            .create();

        PdfPage page = read(content);

        assertThat(page.layout()).isEqualTo(expected);
    }

    /** 조각은 단의 줄과 가로지르는 줄을 합쳐 80개다. */
    @Covers({"56:AC-3", "56:AC-4"})
    @ParameterizedTest(name = "틈을 지나는 조각 {2}/80 → {3}")
    @CsvSource({"35, 34, 11, COLUMNS", "34, 34, 12, COLUMNS", "34, 33, 13, DEFAULT"})
    void 틈을_지나는_줄_조각이_15퍼센트_이하여야_단_나눠_읽는다(
        int leftRows,
        int rightRows,
        int crossingLines,
        PdfPage.Layout expected
    ) throws IOException {
        byte[] content = PdfFixture.pdf()
            .page(page -> twoColumns(page, leftRows, rightRows, WIDE_GAP, crossingLines))
            .create();

        PdfPage page = read(content);

        assertThat(page.layout()).isEqualTo(expected);
    }

    @Covers("56:AC-4")
    @Test
    void 틈이_글이_있는_가로_범위의_가운데_50퍼센트_밖에만_있으면_기본_순서로_읽는다() throws IOException {
        // 왼쪽 줄은 폭 10pt, 오른쪽 줄은 폭 100pt라 틈이 가로 범위의 앞 25% 안에 있다
        byte[] content = PdfFixture.pdf()
            .page(page -> {
                for (int row = 0; row < 30; row++) {
                    float top = TOP + row * ROW_HEIGHT;
                    page.text(LEFT_X, top, "JJ")
                        .text(LEFT_X + 10 + WIDE_GAP, top, "J".repeat(20));
                }
            })
            .create();

        PdfPage page = read(content);

        assertThat(page.layout()).isEqualTo(PdfPage.Layout.DEFAULT);
    }

    @Covers("56:AC-3")
    @Test
    void 두_단의_쪽은_왼쪽_단을_위에서_아래로_다_읽은_뒤_오른쪽_단을_읽는다() throws IOException {
        byte[] content = PdfFixture.pdf()
            .page(page -> {
                for (int row = 1; row <= 25; row++) {
                    float top = TOP + row * ROW_HEIGHT;
                    page.text(LEFT_X, top, "L" + row)
                        .text(LEFT_X + COLUMN_WIDTH + WIDE_GAP, top, "R" + row);
                }
            })
            .create();

        PdfPage page = read(content);

        assertThat(texts(page)).containsExactlyElementsOf(concat(labels("L", 1, 25), labels("R", 1, 25)));
    }

    @Covers("56:AC-3")
    @Test
    void 두_단을_가로지르는_줄에서_쪽을_끊고_끊은_칸마다_왼쪽_단_오른쪽_단_가로지르는_줄의_순서로_읽는다() throws IOException {
        float rightX = LEFT_X + COLUMN_WIDTH + WIDE_GAP;
        byte[] content = PdfFixture.pdf()
            .page(page -> {
                page.text(LEFT_X, TOP, "Title " + TITLE_TAIL);
                for (int row = 1; row <= 13; row++) {
                    page.text(LEFT_X, TOP + row * ROW_HEIGHT, "L" + row)
                        .text(rightX, TOP + row * ROW_HEIGHT, "R" + row);
                }
                page.text(LEFT_X, TOP + 14 * ROW_HEIGHT, "Middle " + TITLE_TAIL);
                for (int row = 14; row <= 26; row++) {
                    page.text(LEFT_X, TOP + (row + 1) * ROW_HEIGHT, "L" + row)
                        .text(rightX, TOP + (row + 1) * ROW_HEIGHT, "R" + row);
                }
            })
            .create();

        PdfPage page = read(content);

        assertThat(texts(page)).containsExactlyElementsOf(
            concat(
                List.of("Title " + TITLE_TAIL),
                labels("L", 1, 13),
                labels("R", 1, 13),
                List.of("Middle " + TITLE_TAIL),
                labels("L", 14, 26),
                labels("R", 14, 26)
            )
        );
    }

    @Covers("56:AC-3")
    @Test
    void 단_안의_상자는_PDF에_늦게_그려도_위치대로_읽는다() throws IOException {
        byte[] content = PdfFixture.pdf()
            .page(page -> {
                for (int row = 1; row <= 25; row++) {
                    page.text(LEFT_X, TOP + row * ROW_HEIGHT, "L" + row)
                        .text(LEFT_X + COLUMN_WIDTH + WIDE_GAP, TOP + row * ROW_HEIGHT, "R" + row);
                }
                // 상자는 L3과 L4 사이에 있다
                page.text(LEFT_X, TOP + 3 * ROW_HEIGHT + ROW_HEIGHT / 2, "Box");
            })
            .create();

        PdfPage page = read(content);

        assertThat(texts(page)).containsSubsequence("L3", "Box", "L4");
    }

    @Covers("56:AC-4")
    @Test
    void 단_나눠_읽지_않는_쪽은_PDF에_그린_순서대로_읽는다() throws IOException {
        byte[] content = PdfFixture.pdf()
            .page(page -> {
                for (int row = 1; row <= 24; row++) {
                    page.text(LEFT_X, TOP + row * ROW_HEIGHT, "L" + row)
                        .text(LEFT_X + COLUMN_WIDTH + WIDE_GAP, TOP + row * ROW_HEIGHT, "R" + row);
                }
            })
            .create();

        PdfPage page = read(content);

        assertThat(texts(page)).startsWith("L1 R1", "L2 R2");
    }

    /** 단의 줄을 위에서부터 한 줄씩 왼쪽, 오른쪽 순서로 그리고, 가로지르는 줄을 그 아래에 그린다. */
    @Test
    void 읽은_쪽을_다루는_우리_코드의_오류는_파일의_문제로_바꾸지_않는다() throws IOException {
        byte[] content = PdfFixture.pdf()
            .page(page -> page.text(LEFT_X, TOP, COLUMN_LINE))
            .create();
        IllegalStateException bug = new IllegalStateException("우리 코드의 버그");

        try (PDDocument document = Loader.loadPDF(content)) {
            assertThatThrownBy(() -> pdfPageParser.parse(document, new PdfReadBudget(System::nanoTime), page -> {
                throw bug;
            })).isSameAs(bug);
        }
    }

    private void twoColumns(PageWriter page, int leftRows, int rightRows, float gap, int crossingLines) {
        float rightX = LEFT_X + COLUMN_WIDTH + gap;
        for (int row = 0; row < Math.max(leftRows, rightRows); row++) {
            float top = TOP + row * ROW_HEIGHT;
            if (row < leftRows) {
                page.text(LEFT_X, top, COLUMN_LINE);
            }
            if (row < rightRows) {
                page.text(rightX, top, COLUMN_LINE);
            }
        }
        for (int line = 0; line < crossingLines; line++) {
            page.text(LEFT_X, TOP + (Math.max(leftRows, rightRows) + line) * ROW_HEIGHT, CROSSING_LINE);
        }
    }

    /** LaTeX처럼 낱말마다 따로 그리고, 낱말 사이는 공백 글자 없이 위치로만 띄운다. */
    private void spacedByPosition(PdfFixture.PageWriter page, float top, String sentence) {
        float x = LEFT_X;
        for (String word : sentence.split(" ")) {
            page.text(x, top, word);
            x += word.length() * J_WIDTH + LATEX_WORD_GAP;
        }
    }

    private PdfPage read(byte[] content) throws IOException {
        try (PDDocument document = Loader.loadPDF(content)) {
            List<PdfPage> pages = new ArrayList<>();
            pdfPageParser.parse(document, new PdfReadBudget(System::nanoTime), pages::add);
            return pages.getFirst();
        }
    }

    private List<String> texts(PdfPage page) {
        return page.lines().stream().map(PdfLine::text).toList();
    }

    private List<String> labels(String prefix, int from, int to) {
        return IntStream.rangeClosed(from, to).mapToObj(row -> prefix + row).toList();
    }

    @Covers("56:AC-3")
    @Test
    void 낱말_사이를_공백_글자_없이_띄운_줄도_두_단을_가로지르는_줄로_읽는다() throws IOException {
        float rightX = LEFT_X + COLUMN_WIDTH + WIDE_GAP;
        byte[] content = PdfFixture.pdf()
            .page(page -> {
                spacedByPosition(page, TOP, WORDS_CROSSING);
                for (int row = 1; row <= 26; row++) {
                    page.text(LEFT_X, TOP + row * ROW_HEIGHT, "L" + row)
                        .text(rightX, TOP + row * ROW_HEIGHT, "R" + row);
                }
            })
            .create();

        PdfPage page = read(content);

        assertThat(texts(page)).containsExactlyElementsOf(
            concat(List.of(WORDS_CROSSING), labels("L", 1, 26), labels("R", 1, 26))
        );
    }

    @Covers("56:AC-3")
    @Test
    void 오른쪽_단에_닿지_않는_긴_왼쪽_단_줄은_가로지르는_줄이_아니다() throws IOException {
        // 틈이 50pt라 오른쪽 단은 172pt에서 시작한다. 긴 줄은 162pt에서 끝나 틈의 가운데를 넘지만 오른쪽 단에 닿지 않는다.
        // 오른쪽 단의 마지막 줄은 단의 폭만큼 채워 두 단의 폭을 같게 한다
        float rightX = LEFT_X + COLUMN_WIDTH + 50;
        String longLine = "J".repeat(18);
        byte[] content = PdfFixture.pdf()
            .page(page -> {
                for (int row = 1; row <= 26; row++) {
                    page.text(LEFT_X, TOP + row * ROW_HEIGHT, row == 5 ? longLine : "L" + row)
                        .text(rightX, TOP + row * ROW_HEIGHT, row == 26 ? COLUMN_LINE : "R" + row);
                }
            })
            .create();

        PdfPage page = read(content);

        assertThat(texts(page)).containsExactlyElementsOf(
            concat(labels("L", 1, 4), List.of(longLine), labels("L", 6, 26), labels("R", 1, 25), List.of(COLUMN_LINE))
        );
    }

    @SafeVarargs
    private List<String> concat(List<String>... parts) {
        List<String> all = new ArrayList<>();
        for (List<String> part : parts) {
            all.addAll(part);
        }
        return all;
    }

}
