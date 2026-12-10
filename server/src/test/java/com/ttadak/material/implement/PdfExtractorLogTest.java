package com.ttadak.material.implement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.ttadak.material.domain.FailureReason;
import com.ttadak.material.fixture.PdfFixture;
import com.ttadak.shared.Covers;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.slf4j.LoggerFactory;

class PdfExtractorLogTest {

    private static final float TOP = 60;
    private static final float ROW_HEIGHT = 12;
    private static final float RIGHT_X = 152;

    private final PdfExtractor pdfExtractor = new PdfExtractor(
        new PdfStructureCounter(),
        new PdfPageCounter(),
        new PdfSizeCounter(),
        new PdfPageParser(),
        new PdfPageMarginRemover()
    );
    private final Logger extractorLogger = (Logger) LoggerFactory.getLogger(PdfExtractor.class);
    private final ListAppender<ILoggingEvent> extractorLogs = new ListAppender<>();

    @BeforeEach
    void captureExtractorLogs() {
        extractorLogs.start();
        extractorLogger.addAppender(extractorLogs);
    }

    @AfterEach
    void releaseExtractorLogs() {
        extractorLogger.detachAppender(extractorLogs);
    }

    @Covers("56:AC-17")
    @Test
    void 글_뽑기가_끝나면_쪽_판정을_로그_한_줄로_남기고_글은_남기지_않는다() {
        byte[] content = PdfFixture.pdf()
            .page(page -> {
                for (int row = 1; row <= 25; row++) {
                    page.text(72, TOP + row * ROW_HEIGHT, "Left" + row)
                        .text(RIGHT_X, TOP + row * ROW_HEIGHT, "Right" + row);
                }
            })
            .page(page -> {
                for (int row = 1; row <= 24; row++) {
                    page.text(72, TOP + row * ROW_HEIGHT, "Left" + row)
                        .text(RIGHT_X, TOP + row * ROW_HEIGHT, "Right" + row);
                }
            })
            .page(page -> page.image(0, 0, 612, 792))
            .create();

        pdfExtractor.extract(content);

        assertThat(messages()).singleElement()
            .satisfies(message -> {
                assertThat(message).isEqualTo(
                    "[PdfExtractor] PDF 쪽 판정 - pages=3, readPages=3, columnPages=[1], shortColumnPages=[2], emptyPages=[3], "
                        + "imagePages=[3(100%)]"
                );
                assertThat(message).doesNotContain("Left", "Right");
            });
    }

    @Covers("56:AC-17")
    @Test
    void 글_뽑기가_실패해도_쪽_판정을_로그로_남긴다() {
        byte[] content = PdfFixture.pdf()
            .page(page -> page.image(0, 0, 612, 792))
            .create();

        assertThatThrownBy(() -> pdfExtractor.extract(content)).isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.SCANNED_PDF);

        assertThat(messages()).containsExactly(
            "[PdfExtractor] PDF 쪽 판정 - pages=1, readPages=1, columnPages=[], shortColumnPages=[], emptyPages=[1], "
                + "imagePages=[1(100%)]"
        );
    }

    @Covers("56:AC-17")
    @Test
    void 열지_못한_파일은_판정할_쪽이_없어_로그를_남기지_않는다() {
        byte[] pdf = PdfFixture.pdf()
            .page(page -> page.text(72, TOP, "Line"))
            .create();
        // 시그니처는 맞지만 40바이트로 잘려 열리지 않는다
        byte[] content = Arrays.copyOf(pdf, 40);

        assertThatThrownBy(() -> pdfExtractor.extract(content)).isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.EXTRACTION_FAILED);

        assertThat(messages()).isEmpty();
    }

    @Covers("56:AC-17")
    @Test
    void 쪽을_읽다_실패하면_읽은_쪽까지의_판정을_로그로_남긴다() {
        byte[] content = PdfFixture.pdf()
            .page(page -> page.image(0, 0, 612, 792))
            .page(page -> page.overflowingTransform().text(72, 72, "J"))
            .page(page -> page.text(72, 72, "J"))
            .create();

        assertThatThrownBy(() -> pdfExtractor.extract(content)).isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.EXTRACTION_FAILED);

        assertThat(messages()).containsExactly(
            "[PdfExtractor] PDF 쪽 판정 - pages=3, readPages=1, columnPages=[], shortColumnPages=[], emptyPages=[1], "
                + "imagePages=[1(100%)]"
        );
    }

    @Covers("56:AC-17")
    @Test
    void 풀어_읽는_양이_한도를_넘어_실패해도_로그를_남긴다() {
        byte[] content = PdfFixture.pdf()
            .page(page -> page.text(72, 72, "J"))
            .fontBytes(30L * 1024 * 1024 + 1)
            .create();

        assertThatThrownBy(() -> pdfExtractor.extract(content)).isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.CONTENT_TOO_LARGE);

        assertThat(messages()).containsExactly(
            "[PdfExtractor] PDF 쪽 판정 - pages=1, readPages=0, columnPages=[], shortColumnPages=[], emptyPages=[], "
                + "imagePages=[]"
        );
    }

    /** 쪽은 200pt × 200pt이고 그림의 폭은 200pt라, 그림의 높이 60pt가 쪽 넓이의 30%다. */
    @Covers("56:AC-17")
    @ParameterizedTest(name = "그림 높이 {0}pt → {1}")
    @CsvSource(delimiter = '|', value = {
        "58 | imagePages=[]",
        "60 | imagePages=[1(30%)]",
        "62 | imagePages=[1(31%)]"
    })
    void 그림이_쪽_넓이의_30퍼센트_이상인_쪽과_그_비율을_남긴다(float imageHeight, String expected) {
        byte[] content = PdfFixture.pdf()
            .pageSize(200, 200)
            .page(
                page -> page.text(10, 20, "J".repeat(30))
                    .text(10, 32, "J".repeat(30))
                    .image(0, 100, 200, imageHeight)
            )
            .create();

        pdfExtractor.extract(content);

        assertThat(messages()).singleElement().asString().endsWith(expected);
    }

    @Covers("56:AC-17")
    @Test
    void 내용이_없는_쪽도_그_자리의_쪽_번호로_판정한다() {
        // 글 쪽은 120자라, 4쪽의 평균이 50자를 넘는다
        byte[] content = PdfFixture.pdf()
            .page(page -> page.text(72, TOP, "J".repeat(60)).text(72, TOP + ROW_HEIGHT, "J".repeat(60)))
            .pageWithoutResources()
            .page(page -> page.text(72, TOP, "J".repeat(60)).text(72, TOP + ROW_HEIGHT, "J".repeat(60)))
            .pageWithoutResources()
            .create();

        pdfExtractor.extract(content);

        assertThat(messages()).containsExactly(
            "[PdfExtractor] PDF 쪽 판정 - pages=4, readPages=4, columnPages=[], shortColumnPages=[], emptyPages=[2, 4], "
                + "imagePages=[]"
        );
    }

    @Covers("56:AC-17")
    @Test
    void 내용이_없는_쪽_다음_쪽을_읽다_실패하면_내용이_없는_쪽까지_판정한다() {
        byte[] content = PdfFixture.pdf()
            .pageWithoutResources()
            .page(page -> page.overflowingTransform().text(72, 72, "J"))
            .page(page -> page.text(72, 72, "J"))
            .create();

        assertThatThrownBy(() -> pdfExtractor.extract(content)).isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.EXTRACTION_FAILED);

        assertThat(messages()).containsExactly(
            "[PdfExtractor] PDF 쪽 판정 - pages=3, readPages=1, columnPages=[], shortColumnPages=[], emptyPages=[1], "
                + "imagePages=[]"
        );
    }

    @Covers({"56:AC-17", "56:AC-21"})
    @Test
    void 쪽이_한도를_넘으면_쪽을_하나도_읽지_않고_실패한다() {
        PdfFixture fixture = PdfFixture.pdf();
        for (int page = 0; page < 2001; page++) {
            fixture.pageWithoutResources();
        }
        byte[] content = fixture.create();

        assertThatThrownBy(() -> pdfExtractor.extract(content)).isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.CONTENT_TOO_LARGE);

        assertThat(messages()).containsExactly(
            "[PdfExtractor] PDF 쪽 판정 - pages=2001, readPages=0, columnPages=[], shortColumnPages=[], emptyPages=[], "
                + "imagePages=[]"
        );
    }

    @Covers({"56:AC-17", "56:AC-22"})
    @Test
    void 쪽_수_표시가_실제보다_크면_적힌_쪽_수와_실제로_읽은_쪽_수를_함께_남긴다() {
        byte[] content = PdfFixture.pdf()
            .page(page -> page.text(72, TOP, "A".repeat(80)))
            .page(page -> page.text(72, TOP, "B".repeat(80)))
            .page(page -> page.text(72, TOP, "C".repeat(80)))
            .declaredPageCount(5)
            .create();

        pdfExtractor.extract(content);

        assertThat(messages()).containsExactly(
            "[PdfExtractor] PDF 쪽 판정 - pages=5, readPages=3, columnPages=[], shortColumnPages=[], emptyPages=[], "
                + "imagePages=[]"
        );
    }

    @Covers("56:AC-17")
    @Test
    void 데이터가_없는_인라인_그림은_그림_넓이로_세지_않는다() {
        byte[] content = PdfFixture.pdf()
            .pageSize(200, 200)
            .page(
                page -> page.text(10, 20, "J".repeat(30))
                    .text(10, 32, "J".repeat(30))
                    .emptyInlineImage(0, 100, 200, 100)
            )
            .create();

        pdfExtractor.extract(content);

        assertThat(messages()).singleElement().asString().endsWith("imagePages=[]");
    }

    @Covers("56:AC-17")
    @Test
    void 인라인_그림도_그림_넓이로_센다() {
        byte[] content = PdfFixture.pdf()
            .pageSize(200, 200)
            .page(
                page -> page.text(10, 20, "J".repeat(30))
                    .text(10, 32, "J".repeat(30))
                    .inlineImage(0, 100, 200, 100, 4)
            )
            .create();

        pdfExtractor.extract(content);

        assertThat(messages()).singleElement().asString().endsWith("imagePages=[1(50%)]");
    }

    private List<String> messages() {
        return extractorLogs.list.stream().map(ILoggingEvent::getFormattedMessage).toList();
    }

}
