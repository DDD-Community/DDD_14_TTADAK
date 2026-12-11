package com.ttadak.material.implement;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.material.domain.FailureReason;
import com.ttadak.material.fixture.PdfBytesFixture;
import com.ttadak.shared.Covers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PdfStructureCounterTest {

    private static final long MB = 1024L * 1024;

    private final PdfStructureCounter pdfStructureCounter = new PdfStructureCounter();

    @Covers("159:AC-4")
    @ParameterizedTest(name = "10MB에 {0}바이트를 더한 합계")
    @ValueSource(longs = {-1, 0})
    void 구조_스트림을_푼_크기의_합계가_10MB_이하이면_통과한다(long offset) {
        byte[] content = PdfBytesFixture.pdf()
            .stream(1, "/Type /ObjStm /N 1 /First 0 /Filter /FlateDecode", PdfBytesFixture.deflated(10 * MB + offset))
            .create();

        assertThatCode(() -> pdfStructureCounter.validate(content)).doesNotThrowAnyException();
    }

    @Covers("159:AC-5")
    @Test
    void 구조_스트림_둘을_푼_크기의_합계가_10MB를_넘으면_너무_큰_파일이다() {
        byte[] content = PdfBytesFixture.pdf()
            .stream(1, "/Type /ObjStm /N 1 /First 0 /Filter /FlateDecode", PdfBytesFixture.deflated(5 * MB))
            .stream(2, "/Type /ObjStm /N 1 /First 0 /Filter /FlateDecode", PdfBytesFixture.deflated(5 * MB + 1))
            .create();

        assertThatThrownBy(() -> pdfStructureCounter.validate(content))
            .isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.CONTENT_TOO_LARGE);
    }

    @Covers("159:AC-5")
    @Test
    void 객체_스트림을_푼_크기가_10MB를_넘으면_너무_큰_파일이다() {
        byte[] content = PdfBytesFixture.pdf()
            .stream(1, "/Type /ObjStm /N 1 /First 0 /Filter /FlateDecode", PdfBytesFixture.deflated(10 * MB + 1))
            .create();

        assertThatThrownBy(() -> pdfStructureCounter.validate(content))
            .isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.CONTENT_TOO_LARGE);
    }

    @Covers("159:AC-6")
    @Test
    void startxref가_가리키는_스트림은_사전에_Type이_없어도_구조_스트림으로_센다() {
        byte[] content = PdfBytesFixture.pdf()
            .stream(1, "/W [1 1 1] /Size 1 /Filter /FlateDecode", PdfBytesFixture.deflated(10 * MB + 1))
            .startxref(1)
            .create();

        assertThatThrownBy(() -> pdfStructureCounter.validate(content))
            .isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.CONTENT_TOO_LARGE);
    }

    @Covers("159:AC-6")
    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"/Prev", "/XRefStm"})
    void 트레일러의_위치가_가리키는_스트림은_사전에_Type이_없어도_구조_스트림으로_센다(String key) {
        PdfBytesFixture pdf = PdfBytesFixture.pdf()
            .stream(1, "/W [1 1 1] /Size 1 /Filter /FlateDecode", PdfBytesFixture.deflated(10 * MB + 1));
        byte[] content = pdf.text("trailer\n<< /Size 2 " + key + " " + pdf.offsetOf(1) + " >>\n%%EOF\n").create();

        assertThatThrownBy(() -> pdfStructureCounter.validate(content))
            .isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.CONTENT_TOO_LARGE);
    }

    @Covers("159:AC-6")
    @Test
    void xref_스트림이_압축_객체를_담는다고_적은_번호의_스트림은_사전에_Type이_없어도_구조_스트림으로_센다() {
        // 종류 2, 객체 스트림 번호 5, 순번 0인 항목 하나
        byte[] entries = {2, 5, 0};
        byte[] content = PdfBytesFixture.pdf()
            .stream(5, "/Filter /FlateDecode", PdfBytesFixture.deflated(10 * MB + 1))
            .stream(1, "/W [1 1 1] /Size 6 /Index [4 1] /Filter /FlateDecode", PdfBytesFixture.deflated(entries))
            .startxref(1)
            .create();

        assertThatThrownBy(() -> pdfStructureCounter.validate(content))
            .isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.CONTENT_TOO_LARGE);
    }

    @Covers("159:AC-6")
    @Test
    void startxref가_없어도_XRef_글자_앞의_스트림을_구조_스트림으로_센다() {
        byte[] content = PdfBytesFixture.pdf()
            .stream(1, "/Type /XRef /W [1 1 1] /Size 1 /Filter /FlateDecode", PdfBytesFixture.deflated(10 * MB + 1))
            .create();

        assertThatThrownBy(() -> pdfStructureCounter.validate(content))
            .isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.CONTENT_TOO_LARGE);
    }

    @Covers("159:AC-5")
    @Test
    void 데이터에_endstream_글자가_있어도_Length가_맞으면_그_길이만큼을_푼다() {
        // 데이터를 endstream 글자까지만 보면 풀린 크기가 10MB를 넘지 않는다
        byte[] data = PdfBytesFixture.deflatedAfterText("endstream", 10 * MB);
        byte[] content = PdfBytesFixture.pdf()
            .stream(1, "/Type /ObjStm /N 1 /First 0 /Filter /FlateDecode", data)
            .create();

        assertThatThrownBy(() -> pdfStructureCounter.validate(content))
            .isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.CONTENT_TOO_LARGE);
    }

    @Covers("159:AC-5")
    @Test
    void Length가_간접_참조이면_그_객체의_값을_길이로_쓴다() {
        byte[] data = PdfBytesFixture.deflatedAfterText("endstream", 10 * MB);
        byte[] content = PdfBytesFixture.pdf()
            .streamWithLength(1, "/Type /ObjStm /N 1 /First 0 /Filter /FlateDecode", "2 0 R", data)
            .object(2, String.valueOf(data.length))
            .create();

        assertThatThrownBy(() -> pdfStructureCounter.validate(content))
            .isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.CONTENT_TOO_LARGE);
    }

    @Covers("159:AC-5")
    @Test
    void Length가_틀리면_다음_endstream까지를_데이터로_본다() {
        byte[] content = PdfBytesFixture.pdf()
            .streamWithLength(
                1,
                "/Type /ObjStm /N 1 /First 0 /Filter /FlateDecode",
                "5",
                PdfBytesFixture.deflated(10 * MB + 1)
            )
            .create();

        assertThatThrownBy(() -> pdfStructureCounter.validate(content))
            .isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.CONTENT_TOO_LARGE);
    }

    @Covers("159:AC-8")
    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"DCTDecode", "JPXDecode", "JBIG2Decode", "CCITTFaxDecode"})
    void 구조_스트림의_필터에_그림_압축이_있으면_파일을_읽지_못한다(String filter) {
        byte[] content = PdfBytesFixture.pdf()
            .stream(
                1,
                "/Type /ObjStm /N 1 /First 0 /Filter [/FlateDecode /" + filter + "]",
                PdfBytesFixture.deflated(10)
            )
            .create();

        assertThatThrownBy(() -> pdfStructureCounter.validate(content))
            .isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.EXTRACTION_FAILED);
    }

    @Covers("159:AC-5")
    @Test
    void Filter가_간접_참조이면_그_객체의_필터로_푼다() {
        byte[] content = PdfBytesFixture.pdf()
            .stream(1, "/Type /ObjStm /N 1 /First 0 /Filter 2 0 R", PdfBytesFixture.deflated(10 * MB + 1))
            .object(2, "/FlateDecode")
            .create();

        assertThatThrownBy(() -> pdfStructureCounter.validate(content))
            .isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.CONTENT_TOO_LARGE);
    }

    @Covers("159:AC-7")
    @Test
    void 구조_스트림이_아닌_스트림은_풀면_10MB를_넘어도_세지_않는다() {
        byte[] entries = {1, 0, 0};
        byte[] content = PdfBytesFixture.pdf()
            .stream(2, "/Type /XObject /Subtype /Image /Filter /FlateDecode", PdfBytesFixture.deflated(10 * MB + 1))
            .stream(1, "/Type /XRef /W [1 1 1] /Size 1 /Filter /FlateDecode", PdfBytesFixture.deflated(entries))
            .startxref(1)
            .create();

        assertThatCode(() -> pdfStructureCounter.validate(content)).doesNotThrowAnyException();
    }

    @Covers("159:AC-6")
    @Test
    void xref_스트림의_W가_간접_참조여도_압축_객체를_담는_번호의_스트림을_센다() {
        byte[] entries = {2, 5, 0};
        byte[] content = PdfBytesFixture.pdf()
            .stream(5, "/Filter /FlateDecode", PdfBytesFixture.deflated(10 * MB + 1))
            .object(3, "[1 1 1]")
            .stream(1, "/W 3 0 R /Size 6 /Index [4 1] /Filter /FlateDecode", PdfBytesFixture.deflated(entries))
            .startxref(1)
            .create();

        assertThatThrownBy(() -> pdfStructureCounter.validate(content))
            .isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.CONTENT_TOO_LARGE);
    }

    @Covers("159:AC-11")
    @Test
    void 객체_스트림_바로_앞의_작은_그림은_구조_스트림이_아니다() {
        // 그림 10의 머리는 /ObjStm 글자 앞 400바이트 안에 있지만, 거꾸로 찾아 처음 만나는 객체는 11이다
        byte[] content = PdfBytesFixture.pdf()
            .stream(10, "/Subtype /Image /Filter /DCTDecode", new byte[200])
            .stream(11, "/Type /ObjStm /N 1 /First 0 /Filter /FlateDecode", PdfBytesFixture.deflated(10))
            .create();

        assertThatCode(() -> pdfStructureCounter.validate(content)).doesNotThrowAnyException();
    }

}
