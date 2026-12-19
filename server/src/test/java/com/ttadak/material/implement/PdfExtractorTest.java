package com.ttadak.material.implement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.material.domain.FailureReason;
import com.ttadak.material.domain.FileFormat;
import com.ttadak.material.fixture.PdfBytesFixture;
import com.ttadak.material.fixture.PdfFixture;
import com.ttadak.material.fixture.PdfFixture.PageWriter;
import com.ttadak.shared.Covers;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.apache.pdfbox.cos.COSName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.core.io.ClassPathResource;

class PdfExtractorTest {

    // 공백을 뺀 글자가 50자를 넘어 스캔 PDF가 아니다
    private static final String LINE = "Photosynthesis converts light energy into chemical energy in plants.";
    private static final long MB = 1024L * 1024;
    // 풀면 1GB인 Flate 데이터. 만드는 데 시간이 들어 한 번만 만든다
    private static final byte[] BOMB = PdfBytesFixture.deflated(1024 * MB);

    private final PdfExtractor pdfExtractor = new PdfExtractor(
        new PdfStructureCounter(),
        new PdfPageCounter(),
        new PdfSizeCounter(),
        new PdfPageParser(),
        new PdfPageMarginRemover()
    );

    @Test
    void pdf를_맡는다() {
        assertThat(pdfExtractor.formats()).containsExactly(FileFormat.PDF);
    }

    /** 같은 자리에 겹쳐 그려 원문에는 한 번만 남는 글자도 센다. 한 쪽은 한도 안이고 파일의 합계가 넘는다. */
    @Covers("288:AC-6")
    @Test
    void PDF의_글자가_2000000개를_넘으면_너무_큰_파일이다() {
        PdfFixture fixture = PdfFixture.pdf();
        for (int page = 0; page < 20; page++) {
            fixture.page(PdfExtractorTest::drawLettersUpToPageLimit);
        }
        byte[] content = fixture.page(page -> page.text(72, 72, "J"))
            .create();

        assertThatThrownBy(() -> pdfExtractor.extract(content)).isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.CONTENT_TOO_LARGE);
    }

    @Covers("288:AC-10")
    @Test
    void 쪽마다_100000개면_합계가_100000개를_넘어도_글을_뽑는다() {
        byte[] content = PdfFixture.pdf()
            .page(PdfExtractorTest::drawLettersUpToPageLimit)
            .page(PdfExtractorTest::drawLettersUpToPageLimit)
            .create();

        assertThatCode(() -> pdfExtractor.extract(content)).doesNotThrowAnyException();
    }

    @Covers("288:AC-11")
    @Test
    void PDF의_한_쪽의_글자가_100000개를_넘으면_너무_큰_파일이다() {
        byte[] content = PdfFixture.pdf()
            .page(page -> {
                drawLettersUpToPageLimit(page);
                page.text(72, 72, "J");
            })
            .create();

        assertThatThrownBy(() -> pdfExtractor.extract(content)).isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.CONTENT_TOO_LARGE);
    }

    private static void drawLettersUpToPageLimit(PageWriter page) {
        for (int time = 0; time < 100; time++) {
            page.text(72, 72, "J".repeat(1_000));
        }
    }

    /** 시간을 재는 함수가 부를 때마다 61초씩 흘러, 쪽을 읽는 첫 확인에서 60초를 넘는다. */
    @Covers("288:AC-8")
    @Test
    void 쪽을_읽는_동안_60초를_넘으면_파일의_문제가_아닌_실패로_멈춘다() {
        AtomicLong clock = new AtomicLong();
        PdfExtractor slowExtractor = new PdfExtractor(
            new PdfStructureCounter(),
            new PdfPageCounter(),
            new PdfSizeCounter(),
            new PdfPageParser(),
            new PdfPageMarginRemover(),
            () -> clock.getAndAdd(Duration.ofSeconds(61).toNanos())
        );
        byte[] content = PdfFixture.pdf()
            .page(page -> page.text(72, 72, LINE))
            .create();

        assertThatThrownBy(() -> slowExtractor.extract(content)).isInstanceOf(PdfReadTimeoutException.class);
    }

    /** 시간을 재는 함수가 열 번째 확인까지 0초를 주고 그 뒤에 61초를 줘, 쪽을 읽는 중간에 60초를 넘는다. */
    @Covers("288:AC-8")
    @Test
    void 쪽을_읽는_중간에_60초를_넘으면_그_쪽에서_멈춘다() {
        AtomicInteger checks = new AtomicInteger();
        PdfExtractor slowExtractor = new PdfExtractor(
            new PdfStructureCounter(),
            new PdfPageCounter(),
            new PdfSizeCounter(),
            new PdfPageParser(),
            new PdfPageMarginRemover(),
            () -> checks.incrementAndGet() > 10 ? Duration.ofSeconds(61).toNanos() : 0
        );
        byte[] content = PdfFixture.pdf()
            .page(page -> page.text(72, 72, LINE))
            .create();

        assertThatThrownBy(() -> slowExtractor.extract(content)).isInstanceOf(PdfReadTimeoutException.class);
    }

    @Covers("56:AC-12")
    @Test
    void 첫_5바이트가_PDF_시그니처가_아니면_파일을_읽지_못한다() {
        byte[] content = "PDF-1.7 not a pdf".getBytes(StandardCharsets.US_ASCII);

        assertThatThrownBy(() -> pdfExtractor.extract(content)).isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.EXTRACTION_FAILED);
    }

    @Covers("56:AC-12")
    @Test
    void 시그니처는_맞지만_손상돼_열리지_않으면_파일을_읽지_못한다() {
        byte[] pdf = PdfFixture.pdf()
            .page(page -> page.text(72, 72, LINE))
            .create();
        byte[] content = Arrays.copyOf(pdf, 40);

        assertThatThrownBy(() -> pdfExtractor.extract(content)).isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.EXTRACTION_FAILED);
    }

    @Covers("56:AC-12")
    @Test
    void 열리지만_쪽의_내용이_깨져_읽지_못하면_파일을_읽지_못한다() throws IOException {
        // 바이트 몇 개가 뒤틀려, 열 때는 괜찮고 쪽의 글을 읽을 때 PDF 문법 오류가 난다
        byte[] content = new ClassPathResource("pdf/broken-page.pdf").getContentAsByteArray();

        assertThatThrownBy(() -> pdfExtractor.extract(content)).isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.EXTRACTION_FAILED);
    }

    @Covers("56:AC-12")
    @Test
    void 쪽의_좌표가_깨져_읽지_못하면_파일을_읽지_못한다() {
        byte[] content = PdfFixture.pdf()
            .page(page -> page.overflowingTransform().text(72, 72, LINE))
            .create();

        assertThatThrownBy(() -> pdfExtractor.extract(content)).isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.EXTRACTION_FAILED);
    }

    /** 쪽은 모두 비어 있다. 쪽 수의 한도를 지나면 다음 판정인 스캔 PDF로 실패한다. */
    @Covers({"56:AC-20", "56:AC-21"})
    @ParameterizedTest(name = "{0}쪽 → {1}")
    @CsvSource(delimiter = '|', value = {
        "1999 | SCANNED_PDF",
        "2000 | SCANNED_PDF",
        "2001 | CONTENT_TOO_LARGE"
    })
    void 쪽이_2000쪽을_넘으면_쪽을_읽기_전에_너무_큰_파일이다(int pageCount, FailureReason expected) {
        PdfFixture fixture = PdfFixture.pdf();
        for (int page = 0; page < pageCount; page++) {
            fixture.pageWithoutResources();
        }
        byte[] content = fixture.create();

        assertThatThrownBy(() -> pdfExtractor.extract(content)).isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", expected);
    }

    @Covers({"56:AC-21", "56:AC-22"})
    @Test
    void 쪽_수_표시가_작아도_실제로_달린_쪽이_2000쪽을_넘으면_너무_큰_파일이다() {
        PdfFixture fixture = PdfFixture.pdf();
        for (int page = 0; page < 2001; page++) {
            fixture.pageWithoutResources();
        }
        byte[] content = fixture.declaredPageCount(10).create();

        assertThatThrownBy(() -> pdfExtractor.extract(content)).isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.CONTENT_TOO_LARGE);
    }

    @Covers({"56:AC-7", "56:AC-22"})
    @Test
    void 쪽_수_표시가_실제_쪽_수보다_커도_모든_쪽이_읽히면_글을_뽑는다() {
        // 실제 3쪽에 80자씩. 표시된 5쪽으로 평균을 내면 48자라 스캔 PDF로 잘못 판정된다
        byte[] content = PdfFixture.pdf()
            .page(page -> page.text(72, 72, "A".repeat(80)))
            .page(page -> page.text(72, 72, "B".repeat(80)))
            .page(page -> page.text(72, 72, "C".repeat(80)))
            .declaredPageCount(5)
            .create();

        assertThat(pdfExtractor.extract(content)).isEqualTo(
            "A".repeat(80) + "\n" + "B".repeat(80) + "\n" + "C".repeat(80)
        );
    }

    @Covers("56:AC-18")
    @Test
    void 쪽이_쓰는_색_프로필은_풀지_않고_글을_뽑는다() {
        byte[] content = PdfFixture.pdf()
            .page(page -> page.iccColorSpace(1024 * MB).text(72, 72, LINE))
            .create();

        assertThat(pdfExtractor.extract(content)).isEqualTo(LINE);
    }

    @Covers("56:AC-18")
    @Test
    void 쪽에_그린_인라인_그림은_풀지_않고_글을_뽑는다() {
        // 풀면 테스트 JVM의 힙(512MB)보다 크다. 그림을 풀면 메모리가 바닥난다
        byte[] content = PdfFixture.pdf()
            .page(page -> page.text(72, 72, LINE).inlineImage(0, 0, 612, 792, 1024 * MB))
            .create();

        assertThat(pdfExtractor.extract(content)).isEqualTo(LINE);
    }

    @Covers("56:AC-18")
    @Test
    void 폼을_아주_깊게_겹쳐도_크기를_세고_글을_뽑는다() {
        byte[] content = PdfFixture.pdf()
            .page(page -> page.text(72, 72, LINE).nestedForms(100_000))
            .create();

        assertThat(pdfExtractor.extract(content)).isEqualTo(LINE);
    }

    @Covers("56:AC-12")
    @Test
    void 쪽에_그리지_않는_폼을_풀지_못해도_글을_뽑는다() {
        byte[] content = PdfFixture.pdf()
            .page(page -> page.text(72, 72, LINE).unusedUndecodableForm())
            .create();

        assertThat(pdfExtractor.extract(content)).isEqualTo(LINE);
    }

    @Covers("56:AC-9")
    @Test
    void 여는_데_암호가_필요한_PDF는_암호_PDF로_실패한다() {
        byte[] content = PdfFixture.pdf()
            .page(page -> page.text(72, 72, LINE))
            .userPassword("secret")
            .create();

        assertThatThrownBy(() -> pdfExtractor.extract(content)).isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.ENCRYPTED_PDF);
    }

    @Covers("56:AC-9")
    @Test
    void 여는_데_암호가_필요_없고_권한만_제한한_PDF는_글을_뽑는다() {
        byte[] content = PdfFixture.pdf()
            .page(page -> page.text(72, 72, LINE))
            .contentCopyForbidden()
            .create();

        String text = pdfExtractor.extract(content);

        assertThat(text).isEqualTo(LINE);
    }

    @Covers("56:AC-2")
    @Test
    void 쪽_순서대로_쪽_안에서는_PDF에_그린_순서대로_줄을_잇는다() {
        byte[] content = PdfFixture.pdf()
            .page(
                page -> page.text(72, 300, "1-B " + LINE)
                    .text(72, 100, "1-A " + LINE)
            )
            .page(page -> page.text(72, 100, "2-A " + LINE))
            .create();

        String text = pdfExtractor.extract(content);

        assertThat(text).isEqualTo("1-B " + LINE + "\n1-A " + LINE + "\n2-A " + LINE);
    }

    @Covers("56:AC-8")
    @Test
    void 글자가_없는_쪽은_건너뛰고_빈_줄을_남기지_않는다() {
        byte[] content = PdfFixture.pdf()
            .page(
                page -> page.text(72, 100, "1-A " + LINE)
                    .text(72, 112, "1-B " + LINE)
            )
            .page(page -> page.image(72, 100, 200, 200))
            .page(
                page -> page.text(72, 100, "3-A " + LINE)
                    .text(72, 112, "3-B " + LINE)
            )
            .create();

        String text = pdfExtractor.extract(content);

        assertThat(text).isEqualTo("1-A " + LINE + "\n1-B " + LINE + "\n3-A " + LINE + "\n3-B " + LINE);
    }

    /** 깨진 글자 5개와 다른 글자를 합쳐, 깨진 글자의 비율을 정한다. `(cid:7)` 하나는 한 글자다. */
    @Covers("56:AC-10")
    @ParameterizedTest(name = "깨진 글자 5 / 전체 {0}")
    @ValueSource(ints = {100, 98})
    void 깨진_글자가_5퍼센트_이상이면_파일을_읽지_못한다(int totalLetters) {
        byte[] content = PdfFixture.pdf()
            .page(
                page -> page.text(72, 100, "J".repeat(totalLetters - 5 - 4))
                    .text(72, 112, "Leaf" + "(cid:7)".repeat(5))
            )
            .create();

        assertThatThrownBy(() -> pdfExtractor.extract(content)).isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.EXTRACTION_FAILED);
    }

    @Covers("56:AC-11")
    @Test
    void 깨진_글자가_5퍼센트_미만이면_그_글자만_지우고_글을_뽑는다() {
        // 깨진 글자 5 / 전체 102 = 4.9%
        byte[] content = PdfFixture.pdf()
            .page(
                page -> page.text(72, 100, "J".repeat(102 - 5 - 4))
                    .text(72, 112, "Leaf" + "(cid:7)".repeat(5))
            )
            .create();

        String text = pdfExtractor.extract(content);

        assertThat(text).isEqualTo("J".repeat(93) + "\nLeaf");
    }

    @Covers("56:AC-10")
    @Test
    void 대체_문자도_깨진_글자로_센다() {
        // 대체 문자로 읽히는 X 5 / 전체 100 = 5%
        byte[] content = PdfFixture.pdf()
            .page(
                page -> page.text(72, 100, "J".repeat(91))
                    .text(72, 112, "Leaf" + "X".repeat(5))
            )
            .unreadableLetter('X')
            .create();

        assertThatThrownBy(() -> pdfExtractor.extract(content)).isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.EXTRACTION_FAILED);
    }

    @Covers("56:AC-11")
    @Test
    void 대체_문자가_5퍼센트_미만이면_대체_문자만_지운다() {
        // 대체 문자로 읽히는 X 1 / 전체 100
        byte[] content = PdfFixture.pdf()
            .page(page -> page.text(72, 100, "J".repeat(95) + "Leaf" + "X"))
            .unreadableLetter('X')
            .create();

        String text = pdfExtractor.extract(content);

        assertThat(text).isEqualTo("J".repeat(95) + "Leaf");
    }

    @Covers("R-MAT-14")
    @Test
    void NUL_문자는_지운_뒤에_글자_수를_세어_NUL_문자만_있는_PDF는_스캔_PDF로_실패한다() {
        byte[] content = PdfFixture.pdf()
            .page(page -> page.text(72, 100, "X".repeat(60)))
            .nulLetter('X')
            .create();

        assertThatThrownBy(() -> pdfExtractor.extract(content)).isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.SCANNED_PDF);
    }

    @Covers("56:AC-7")
    @Test
    void 공백을_뺀_글자_수의_쪽당_평균이_50자_미만이면_스캔_PDF로_실패한다() {
        // 두 쪽에 49자씩, 쪽당 평균 49자
        byte[] content = PdfFixture.pdf()
            .page(page -> page.text(72, 100, "J".repeat(40) + " " + "J".repeat(9)))
            .page(page -> page.text(72, 100, "J".repeat(49)))
            .create();

        assertThatThrownBy(() -> pdfExtractor.extract(content)).isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.SCANNED_PDF);
    }

    @Covers("56:AC-7")
    @ParameterizedTest(name = "쪽당 평균 {0}자")
    @ValueSource(ints = {50, 51})
    void 공백을_뺀_글자_수의_쪽당_평균이_50자_이상이면_글을_뽑는다(int lettersPerPage) {
        byte[] content = PdfFixture.pdf()
            .page(page -> page.text(72, 100, "J".repeat(lettersPerPage)))
            .page(page -> page.text(72, 100, "J".repeat(lettersPerPage)))
            .create();

        String text = pdfExtractor.extract(content);

        assertThat(text).isEqualTo("J".repeat(lettersPerPage) + "\n" + "J".repeat(lettersPerPage));
    }

    @Covers("56:AC-7")
    @Test
    void 내용이_없는_쪽도_쪽당_평균의_쪽_수에_센다() {
        // 글 쪽 99자와 내용이 없는 쪽, 쪽당 평균 49.5자
        byte[] content = PdfFixture.pdf()
            .page(page -> page.text(72, 100, "J".repeat(99)))
            .pageWithoutResources()
            .create();

        assertThatThrownBy(() -> pdfExtractor.extract(content)).isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.SCANNED_PDF);
    }

    @Covers("56:AC-7")
    @Test
    void 쪽이_없는_PDF는_스캔_PDF로_실패한다() {
        byte[] content = PdfFixture.pdf().create();

        assertThatThrownBy(() -> pdfExtractor.extract(content)).isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.SCANNED_PDF);
    }

    @Covers("56:AC-13")
    @Test
    void 풀어_쓴_자모의_한글은_합친_글자로_바꾼다() throws IOException {
        byte[] content = new ClassPathResource("pdf/nfd-hangul.pdf").getContentAsByteArray();

        String text = pdfExtractor.extract(content);

        assertThat(text)
            .isEqualTo("광합성은 식물이 빛 에너지를 화학 에너지로 바꾸는 과정이다. 엽록체에서 일어나며 산소를 내놓는다. 식물은 이 과정으로 포도당을 만들어 에너지로 쓴다.");
    }

    @Covers("56:AC-18")
    @ParameterizedTest(name = "100MB에 {0}바이트를 더한 합계")
    @ValueSource(longs = {-1, 0})
    void 쪽_내용과_폼과_Type3_글자_그리기를_푼_크기의_합계가_100MB_이하이면_글을_뽑는다(long offset) {
        byte[] content = PdfFixture.pdf()
            .page(page -> page.text(72, 72, LINE))
            .contentBytes(100 * MB + offset)
            .create();

        assertThat(pdfExtractor.extract(content)).isEqualTo(LINE);
    }

    @Covers("56:AC-19")
    @Test
    void 쪽_내용과_폼과_Type3_글자_그리기를_푼_크기의_합계가_100MB를_넘으면_너무_큰_파일이다() {
        // 셋 중 하나라도 세지 않으면 합계가 100MB 이하가 된다
        byte[] content = PdfFixture.pdf()
            .page(page -> page.text(72, 72, LINE).type3Glyph(10 * MB))
            .contentBytes(100 * MB + 1)
            .create();

        assertThatThrownBy(() -> pdfExtractor.extract(content)).isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.CONTENT_TOO_LARGE);
    }

    @Covers("56:AC-18")
    @ParameterizedTest(name = "100MB에 {0}바이트를 더한 합계")
    @ValueSource(longs = {-1, 0})
    void 필터를_여럿_건_스트림도_다_푼_크기로_세어_합계가_100MB_이하이면_글을_뽑는다(long offset) {
        byte[] content = PdfFixture.pdf()
            .page(page -> page.text(72, 72, LINE))
            .contentBytes(100 * MB + offset)
            .contentFilteredTwice()
            .create();

        assertThat(pdfExtractor.extract(content)).isEqualTo(LINE);
    }

    @Covers("56:AC-19")
    @Test
    void 필터를_여럿_건_스트림도_다_푼_크기로_세어_합계가_100MB를_넘으면_너무_큰_파일이다() {
        byte[] content = PdfFixture.pdf()
            .page(page -> page.text(72, 72, LINE))
            .contentBytes(100 * MB + 1)
            .contentFilteredTwice()
            .create();

        assertThatThrownBy(() -> pdfExtractor.extract(content)).isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.CONTENT_TOO_LARGE);
    }

    @Covers("56:AC-18")
    @ParameterizedTest(name = "30MB에 {0}바이트를 더한 글꼴")
    @ValueSource(longs = {-1, 0})
    void 넣은_글꼴_파일을_푼_크기의_합계가_30MB_이하이면_글을_뽑는다(long offset) {
        byte[] content = PdfFixture.pdf()
            .page(page -> page.text(72, 72, LINE))
            .fontBytes(30 * MB + offset)
            .create();

        assertThat(pdfExtractor.extract(content)).isEqualTo(LINE);
    }

    @Covers("56:AC-19")
    @Test
    void 넣은_글꼴_파일을_푼_크기의_합계가_30MB를_넘으면_너무_큰_파일이다() {
        byte[] content = PdfFixture.pdf()
            .page(page -> page.text(72, 72, LINE))
            .fontBytes(30 * MB + 1)
            .create();

        assertThatThrownBy(() -> pdfExtractor.extract(content)).isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.CONTENT_TOO_LARGE);
    }

    @Covers("56:AC-19")
    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"ToUnicode", "Encoding", "CIDToGIDMap"})
    void 글꼴의_보조_스트림도_글꼴로_세어_합계가_30MB를_넘으면_너무_큰_파일이다(String key) {
        byte[] content = PdfFixture.pdf()
            .page(page -> page.text(72, 72, LINE).fontAuxiliary(COSName.getPDFName(key), 30 * MB + 1))
            .create();

        assertThatThrownBy(() -> pdfExtractor.extract(content)).isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.CONTENT_TOO_LARGE);
    }

    @Covers("56:AC-19")
    @Test
    void 그래픽_상태에_넣은_글꼴도_세어_합계가_30MB를_넘으면_너무_큰_파일이다() {
        byte[] content = PdfFixture.pdf()
            .page(page -> page.text(72, 72, LINE))
            .fontBytes(30 * MB + 1)
            .fontInGraphicsState()
            .create();

        assertThatThrownBy(() -> pdfExtractor.extract(content)).isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.CONTENT_TOO_LARGE);
    }

    @Covers("56:AC-18")
    @Test
    void 여러_쪽이_같은_폼과_글꼴을_써도_한_번만_센다() {
        // 쪽마다 세면 폼은 200MB, 글꼴은 60MB가 된다
        byte[] content = PdfFixture.pdf()
            .page(page -> page.text(72, 72, LINE))
            .page(page -> page.text(72, 72, LINE))
            .contentBytes(100 * MB)
            .fontBytes(30 * MB)
            .create();

        assertThat(pdfExtractor.extract(content)).isEqualTo(LINE + "\n" + LINE);
    }

    @Covers("56:AC-18")
    @Test
    void 자원이_없는_쪽이_있어도_크기를_세고_글을_뽑는다() {
        byte[] content = PdfFixture.pdf()
            .page(page -> page.text(72, 72, LINE).text(72, 90, LINE))
            .pageWithoutResources()
            .create();

        assertThat(pdfExtractor.extract(content)).isEqualTo(LINE + "\n" + LINE);
    }

    @Covers("56:AC-19")
    @Test
    void 풀면_서버의_메모리보다_큰_PDF도_한도에서_멈추고_너무_큰_파일이다() {
        // 테스트 JVM의 힙(512MB)보다 크다. 다 풀어서 세면 메모리가 바닥난다
        byte[] content = PdfFixture.pdf()
            .page(page -> page.text(72, 72, LINE))
            .contentBytes(1024 * MB)
            .create();

        assertThatThrownBy(() -> pdfExtractor.extract(content)).isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.CONTENT_TOO_LARGE);
    }

    @Covers("159:AC-1")
    @Test
    void 객체_스트림을_풀면_1GB가_되는_PDF는_열기_전에_너무_큰_파일이다() {
        // xref 스트림이 객체 3을 객체 스트림 1에 담는다고 적는다
        byte[] entries = {2, 1, 0};
        byte[] content = PdfBytesFixture.pdf()
            .stream(1, "/Type /ObjStm /N 1 /First 0 /Filter /FlateDecode", BOMB)
            .stream(
                2,
                "/Type /XRef /W [1 1 1] /Size 4 /Index [3 1] /Root 3 0 R /Filter /FlateDecode",
                PdfBytesFixture.deflated(entries)
            )
            .startxref(2)
            .create();

        assertThatThrownBy(() -> pdfExtractor.extract(content)).isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.CONTENT_TOO_LARGE);
    }

    @Covers("159:AC-2")
    @Test
    void xref_스트림을_풀면_1GB가_되는_PDF는_열기_전에_너무_큰_파일이다() {
        byte[] content = PdfBytesFixture.pdf()
            .stream(1, "/Type /XRef /W [1 1 1] /Size 1 /Filter /FlateDecode", BOMB)
            .startxref(1)
            .create();

        assertThatThrownBy(() -> pdfExtractor.extract(content)).isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.CONTENT_TOO_LARGE);
    }

    @Covers("159:AC-3")
    @Test
    void xref가_없는_PDF에_풀면_1GB가_되는_객체_스트림이_있으면_열기_전에_너무_큰_파일이다() {
        byte[] content = PdfBytesFixture.pdf()
            .stream(1, "/Type /ObjStm /N 1 /First 0 /Filter /FlateDecode", BOMB)
            .create();

        assertThatThrownBy(() -> pdfExtractor.extract(content)).isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.CONTENT_TOO_LARGE);
    }

}
