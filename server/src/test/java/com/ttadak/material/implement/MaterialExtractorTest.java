package com.ttadak.material.implement;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.spi.ThrowableProxy;
import ch.qos.logback.core.read.ListAppender;
import com.ttadak.material.domain.FailureReason;
import com.ttadak.material.domain.FileFormat;
import com.ttadak.material.domain.FileText;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.ProcessingStatus;
import com.ttadak.material.fixture.PdfBytesFixture;
import com.ttadak.material.fixture.PdfFixture;
import com.ttadak.material.infrastructure.MaterialContentRepository;
import com.ttadak.material.infrastructure.MaterialRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

@RequiredArgsConstructor
@IntegrationTest
class MaterialExtractorTest {

    private static final long MEMBER_ID = 1L;
    // 30자 이상이라 분량 안이다
    private static final String TEXT = "광합성은 식물이 빛 에너지를 화학 에너지로 바꾸는 과정이다.";

    private final MaterialManager materialManager;
    private final MaterialRepository materialRepository;
    private final MaterialContentRepository materialContentRepository;
    private final Logger extractorLogger = (Logger) LoggerFactory.getLogger(MaterialExtractor.class);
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

    @Covers("53:AC-2")
    @Test
    void 글_뽑기가_끝나면_파일의_글이_원문의_파일별_글이_되고_자료는_회차를_나누는_중이_된다() {
        var files = List.of(file("1주차.txt", TEXT));
        Material material = materialManager.upload(MEMBER_ID, "생물", files);

        extractor(new CountingExtractor(0)).extract(material.getId(), files);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.SPLITTING);
        assertThat(materialContentRepository.findAll()).singleElement()
            .satisfies(
                materialContent -> assertThat(materialContent.getContent()).containsExactly(new FileText(1, TEXT))
            );
    }

    @Covers("53:AC-3")
    @Test
    void 파일이_여러_개면_원문의_파일별_글이_파일_이름의_자연_정렬_순서다() {
        var files = List.of(file("10주차.txt", "셋째 " + TEXT), file("2주차.txt", "둘째"), file("1주차.txt", "첫째"));
        Material material = materialManager.upload(MEMBER_ID, "생물", files);

        extractor(new CountingExtractor(0)).extract(material.getId(), files);

        assertThat(materialContentRepository.findAll()).singleElement()
            .satisfies(
                materialContent -> assertThat(materialContent.getContent()).containsExactly(
                    new FileText(1, "첫째"),
                    new FileText(2, "둘째"),
                    new FileText(3, "셋째 " + TEXT)
                )
            );
    }

    @Covers("54:AC-2")
    @Test
    void md의_글_뽑기가_끝나면_마크다운_기호가_남은_글이_원문의_파일별_글이_되고_자료는_회차를_나누는_중이_된다() {
        String markdown = "# 1장\n- 항목\n**굵게** " + TEXT;
        var files = List.of(file("노트.md", markdown));
        Material material = materialManager.upload(MEMBER_ID, "생물", files);

        extractor(new CountingExtractor(0)).extract(material.getId(), files);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.SPLITTING);
        assertThat(materialContentRepository.findAll()).singleElement()
            .satisfies(
                materialContent -> assertThat(materialContent.getContent()).containsExactly(new FileText(1, markdown))
            );
    }

    @Covers("54:AC-3")
    @Test
    void txt와_md를_함께_올리면_두_파일의_글이_파일_이름의_자연_정렬_순서로_원문이_된다() {
        var files = List.of(file("10주차.markdown", "# 셋째 " + TEXT), file("2주차.txt", "둘째"), file("1주차.md", "# 첫째"));
        Material material = materialManager.upload(MEMBER_ID, "생물", files);

        extractor(new CountingExtractor(0)).extract(material.getId(), files);

        assertThat(materialContentRepository.findAll()).singleElement()
            .satisfies(
                materialContent -> assertThat(materialContent.getContent()).containsExactly(
                    new FileText(1, "# 첫째"),
                    new FileText(2, "둘째"),
                    new FileText(3, "# 셋째 " + TEXT)
                )
            );
    }

    @Covers({"55:AC-2", "55:AC-11"})
    @Test
    void txt_md_docx를_함께_올리면_세_파일의_글이_파일_이름의_자연_정렬_순서로_원문이_되고_자료는_회차를_나누는_중이_된다() {
        var files = List.of(docxFile("10주차.docx", "셋째 " + TEXT), file("2주차.md", "# 둘째"), file("1주차.txt", "첫째"));
        Material material = materialManager.upload(MEMBER_ID, "생물", files);
        var extractor = new MaterialExtractor(List.of(new PlainTextExtractor(), new DocxExtractor()), materialManager);

        extractor.extract(material.getId(), files);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.SPLITTING);
        assertThat(materialContentRepository.findAll()).singleElement()
            .satisfies(
                materialContent -> assertThat(materialContent.getContent()).containsExactly(
                    new FileText(1, "첫째"),
                    new FileText(2, "# 둘째"),
                    new FileText(3, "셋째 " + TEXT)
                )
            );
    }

    @Covers({"150:AC-1", "R-MAT-3"})
    @Test
    void 공백뿐인_파일을_올리면_자료가_분량_밖으로_실패하고_원문이_저장되지_않는다() {
        var files = List.of(file("빈칸.txt", " \t\n".repeat(15)));
        Material material = materialManager.upload(MEMBER_ID, "생물", files);

        extractor(new CountingExtractor(0)).extract(material.getId(), files);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(saved.getFailureReason()).isEqualTo(FailureReason.TOO_SHORT);
        assertThat(materialContentRepository.findAll()).isEmpty();
    }

    @Covers("150:AC-2")
    @Test
    void 공백뿐이_아닌_파일을_올리면_앞뒤_공백과_겹친_공백이_원문에_그대로_남는다() {
        String text = "  광합성은   식물이 빛 에너지를\n\n 화학 에너지로 바꾸는 과정이다.  ";
        var files = List.of(file("1주차.txt", text));
        Material material = materialManager.upload(MEMBER_ID, "생물", files);

        extractor(new CountingExtractor(0)).extract(material.getId(), files);

        assertThat(materialContentRepository.findAll()).singleElement()
            .satisfies(
                materialContent -> assertThat(materialContent.getContent()).containsExactly(new FileText(1, text))
            );
    }

    @Covers("53:AC-12")
    @Test
    void 인코딩을_판별하지_못하면_다시_뽑지_않고_인코딩_실패로_자료가_실패한다() {
        byte[] unknownEncoding = {(byte) 0xFF, (byte) 0xFF};
        var files = List.of(new MaterialFile("1주차.txt", unknownEncoding, unknownEncoding.length));
        Material material = materialManager.upload(MEMBER_ID, "생물", files);
        var plainTextExtractor = new CountingExtractor(0);

        extractor(plainTextExtractor).extract(material.getId(), files);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(saved.getFailureReason()).isEqualTo(FailureReason.ENCODING_FAILED);
        assertThat(plainTextExtractor.calls).isEqualTo(1);
    }

    @Covers("125:AC-1")
    @Test
    void 여러_파일_중_한_파일의_인코딩을_판별하지_못하면_그_파일이_실패한_파일이다() {
        byte[] unknownEncoding = {(byte) 0xFF, (byte) 0xFF};
        var files = List.of(
            file("1주차.txt", TEXT),
            new MaterialFile("2주차.txt", unknownEncoding, unknownEncoding.length)
        );
        Material material = materialManager.upload(MEMBER_ID, "생물", files);

        extractor(new CountingExtractor(0)).extract(material.getId(), files);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(saved.getFailureReason()).isEqualTo(FailureReason.ENCODING_FAILED);
        assertThat(saved.failedFileName()).isEqualTo("2주차.txt");
    }

    @Covers("53:AC-13")
    @Test
    void 앞_8KB에_0x00이_있으면_다시_뽑지_않고_인코딩_실패로_자료가_실패한다() {
        byte[] utf16 = TEXT.getBytes(StandardCharsets.UTF_16LE);
        var files = List.of(new MaterialFile("1주차.txt", utf16, utf16.length));
        Material material = materialManager.upload(MEMBER_ID, "생물", files);
        var plainTextExtractor = new CountingExtractor(0);

        extractor(plainTextExtractor).extract(material.getId(), files);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(saved.getFailureReason()).isEqualTo(FailureReason.ENCODING_FAILED);
        assertThat(plainTextExtractor.calls).isEqualTo(1);
    }

    @Covers("55:AC-12")
    @Test
    void 파일을_읽지_못하면_다시_뽑지_않고_글_뽑기_실패로_자료가_실패한다() {
        byte[] notZip = TEXT.getBytes(StandardCharsets.UTF_8);
        var files = List.of(new MaterialFile("1주차.docx", notZip, notZip.length));
        Material material = materialManager.upload(MEMBER_ID, "생물", files);
        var docxExtractor = new CountingDocxExtractor();

        new MaterialExtractor(List.of(docxExtractor), materialManager).extract(material.getId(), files);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(saved.getFailureReason()).isEqualTo(FailureReason.EXTRACTION_FAILED);
        assertThat(docxExtractor.calls).isEqualTo(1);
    }

    @Covers({"55:AC-14", "55:AC-17"})
    @Test
    void 압축을_풀면_너무_큰_파일이면_다시_뽑지_않고_너무_큰_파일로_자료가_실패한다() {
        byte[] docx = TEXT.getBytes(StandardCharsets.UTF_8);
        var files = List.of(new MaterialFile("1주차.docx", docx, docx.length));
        Material material = materialManager.upload(MEMBER_ID, "생물", files);
        var tooLargeExtractor = new TooLargeExtractor();

        new MaterialExtractor(List.of(tooLargeExtractor), materialManager).extract(material.getId(), files);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(saved.getFailureReason()).isEqualTo(FailureReason.CONTENT_TOO_LARGE);
        assertThat(tooLargeExtractor.calls).isEqualTo(1);
    }

    @Test
    void 파일의_문제로_실패하면_원인을_로그로_남기고_파일_이름은_남기지_않는다() {
        byte[] docx = TEXT.getBytes(StandardCharsets.UTF_8);
        var files = List.of(new MaterialFile("1주차.docx", docx, docx.length));
        Material material = materialManager.upload(MEMBER_ID, "생물", files);

        new MaterialExtractor(List.of(new TooLargeExtractor()), materialManager).extract(material.getId(), files);

        assertThat(extractorLogs.list).singleElement()
            .satisfies(event -> {
                assertThat(event.getFormattedMessage()).isEqualTo(
                    "[MaterialExtractor] 파일의 문제로 글 뽑기 실패 - materialId=" + material.getId()
                        + ", fileSequence=1, reason=CONTENT_TOO_LARGE"
                );
                assertThat(((ThrowableProxy) event.getThrowableProxy()).getThrowable())
                    .isInstanceOf(UnextractableFileException.class);
                assertThat(event.getFormattedMessage()).doesNotContain("1주차");
            });
    }

    @Covers({"55:AC-12", "R-MAT-9"})
    @Test
    void 여러_파일_중_한_docx를_읽지_못하면_그_파일이_실패한_파일이다() {
        byte[] notZip = TEXT.getBytes(StandardCharsets.UTF_8);
        var files = List.of(
            file("1주차.txt", TEXT),
            new MaterialFile("2주차.docx", notZip, notZip.length)
        );
        Material material = materialManager.upload(MEMBER_ID, "생물", files);

        new MaterialExtractor(List.of(new PlainTextExtractor(), new DocxExtractor()), materialManager)
            .extract(material.getId(), files);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getFailureReason()).isEqualTo(FailureReason.EXTRACTION_FAILED);
        assertThat(saved.failedFileName()).isEqualTo("2주차.docx");
    }

    @Covers({"55:AC-14", "55:AC-17", "R-MAT-9"})
    @Test
    void 여러_파일_중_한_docx가_압축을_풀면_너무_크면_그_파일이_실패한_파일이다() {
        byte[] docx = TEXT.getBytes(StandardCharsets.UTF_8);
        var files = List.of(
            file("1주차.txt", TEXT),
            new MaterialFile("2주차.docx", docx, docx.length)
        );
        Material material = materialManager.upload(MEMBER_ID, "생물", files);

        new MaterialExtractor(List.of(new PlainTextExtractor(), new TooLargeExtractor()), materialManager)
            .extract(material.getId(), files);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getFailureReason()).isEqualTo(FailureReason.CONTENT_TOO_LARGE);
        assertThat(saved.failedFileName()).isEqualTo("2주차.docx");
    }

    @Covers("56:AC-14")
    @Test
    void txt_md_pdf를_함께_올리면_세_파일의_글이_파일_이름의_자연_정렬_순서로_원문이_되고_자료는_회차를_나누는_중이_된다() {
        String pdfLine = "Photosynthesis converts light energy into chemical energy in plants.";
        byte[] pdf = PdfFixture.pdf()
            .page(page -> page.text(72, 72, pdfLine))
            .create();
        var files = List.of(
            new MaterialFile("10주차.pdf", pdf, pdf.length),
            file("2주차.md", "# 둘째"),
            file("1주차.txt", "첫째")
        );
        Material material = materialManager.upload(MEMBER_ID, "생물", files);
        var extractor = new MaterialExtractor(
            List.of(
                new PlainTextExtractor(),
                new PdfExtractor(
                    new PdfStructureCounter(),
                    new PdfPageCounter(),
                    new PdfSizeCounter(),
                    new PdfPageParser(),
                    new PdfPageMarginRemover()
                )
            ),
            materialManager
        );

        extractor.extract(material.getId(), files);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.SPLITTING);
        assertThat(materialContentRepository.findAll()).singleElement()
            .satisfies(
                materialContent -> assertThat(materialContent.getContent()).containsExactly(
                    new FileText(1, "첫째"),
                    new FileText(2, "# 둘째"),
                    new FileText(3, pdfLine)
                )
            );
    }

    @Covers({"56:AC-7", "R-MAT-9"})
    @Test
    void 스캔_PDF가_있으면_다시_뽑지_않고_스캔_PDF로_자료가_실패하고_그_파일이_실패한_파일이다() {
        byte[] imageOnly = PdfFixture.pdf()
            .page(page -> page.image(0, 0, 612, 792))
            .create();
        var files = List.of(file("1주차.txt", TEXT), new MaterialFile("2주차.pdf", imageOnly, imageOnly.length));
        Material material = materialManager.upload(MEMBER_ID, "생물", files);
        var pdfExtractor = new CountingPdfExtractor();

        new MaterialExtractor(List.of(new PlainTextExtractor(), pdfExtractor), materialManager)
            .extract(material.getId(), files);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(saved.getFailureReason()).isEqualTo(FailureReason.SCANNED_PDF);
        assertThat(saved.failedFileName()).isEqualTo("2주차.pdf");
        assertThat(pdfExtractor.calls).isEqualTo(1);
    }

    @Covers({"56:AC-9", "R-MAT-9"})
    @Test
    void 여는_데_암호가_필요한_PDF가_있으면_다시_뽑지_않고_암호_PDF로_자료가_실패하고_그_파일이_실패한_파일이다() {
        byte[] encrypted = PdfFixture.pdf()
            .page(page -> page.text(72, 72, "Photosynthesis converts light energy into chemical energy in plants."))
            .userPassword("secret")
            .create();
        var files = List.of(file("1주차.txt", TEXT), new MaterialFile("2주차.pdf", encrypted, encrypted.length));
        Material material = materialManager.upload(MEMBER_ID, "생물", files);
        var pdfExtractor = new CountingPdfExtractor();

        new MaterialExtractor(List.of(new PlainTextExtractor(), pdfExtractor), materialManager)
            .extract(material.getId(), files);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(saved.getFailureReason()).isEqualTo(FailureReason.ENCRYPTED_PDF);
        assertThat(saved.failedFileName()).isEqualTo("2주차.pdf");
        assertThat(pdfExtractor.calls).isEqualTo(1);
    }

    @Covers({"159:AC-1", "R-MAT-9"})
    @Test
    void 구조_스트림을_풀면_너무_큰_PDF가_있으면_다시_뽑지_않고_너무_큰_파일로_자료가_실패하고_그_파일이_실패한_파일이다() {
        byte[] bomb = PdfBytesFixture.pdf()
            .stream(
                1,
                "/Type /ObjStm /N 1 /First 0 /Filter /FlateDecode",
                PdfBytesFixture.deflated(10L * 1024 * 1024 + 1)
            )
            .create();
        var files = List.of(file("1주차.txt", TEXT), new MaterialFile("2주차.pdf", bomb, bomb.length));
        Material material = materialManager.upload(MEMBER_ID, "생물", files);
        var pdfExtractor = new CountingPdfExtractor();

        new MaterialExtractor(List.of(new PlainTextExtractor(), pdfExtractor), materialManager)
            .extract(material.getId(), files);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(saved.getFailureReason()).isEqualTo(FailureReason.CONTENT_TOO_LARGE);
        assertThat(saved.failedFileName()).isEqualTo("2주차.pdf");
        assertThat(pdfExtractor.calls).isEqualTo(1);
    }

    @Covers("53:AC-17")
    @Test
    void 글_뽑기에서_예외가_한_번_나면_처음부터_다시_뽑아_글_뽑기를_마친다() {
        var files = List.of(file("1주차.txt", TEXT));
        Material material = materialManager.upload(MEMBER_ID, "생물", files);
        var plainTextExtractor = new CountingExtractor(1);

        extractor(plainTextExtractor).extract(material.getId(), files);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.SPLITTING);
        assertThat(plainTextExtractor.calls).isEqualTo(2);
    }

    @Covers({"53:AC-17", "125:AC-3"})
    @Test
    void 다시_뽑아도_예외가_나면_글_뽑기_실패로_자료가_실패하고_실패한_파일이_없다() {
        var files = List.of(file("1주차.txt", TEXT));
        Material material = materialManager.upload(MEMBER_ID, "생물", files);
        var plainTextExtractor = new CountingExtractor(2);

        extractor(plainTextExtractor).extract(material.getId(), files);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(saved.getFailureReason()).isEqualTo(FailureReason.EXTRACTION_FAILED);
        assertThat(saved.failedFileName()).isNull();
        assertThat(plainTextExtractor.calls).isEqualTo(2);
    }

    @Covers("129:AC-4")
    @Test
    void 글_뽑기를_맡을_곳이_없는_형식이면_파일_이름과_형식을_담은_서버_내부_오류가_글_뽑기_오류로_남는다() {
        var files = List.of(file("노트.docx", TEXT));
        Material material = materialManager.upload(MEMBER_ID, "생물", files);

        extractor(new CountingExtractor(0)).extract(material.getId(), files);

        assertThat(extractorLogs.list).filteredOn(event -> event.getLevel() == Level.WARN)
            .first()
            .extracting(event -> ((ThrowableProxy) event.getThrowableProxy()).getThrowable())
            .isInstanceOfSatisfying(CustomException.class, exception -> {
                assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_INTERNAL_ERROR);
                assertThat(exception.getMessage()).contains("fileName=노트.docx", "format=DOCX");
            });
    }

    private MaterialExtractor extractor(PlainTextExtractor plainTextExtractor) {
        return new MaterialExtractor(List.of(plainTextExtractor), materialManager);
    }

    private MaterialFile file(String fileName, String text) {
        byte[] content = text.getBytes(StandardCharsets.UTF_8);
        return new MaterialFile(fileName, content, content.length);
    }

    /** 문단 하나에 글을 넣은 docx 파일 */
    private MaterialFile docxFile(String fileName, String paragraph) {
        try (var document = new XWPFDocument()) {
            document.createParagraph().createRun().setText(paragraph);
            var out = new ByteArrayOutputStream();
            document.write(out);
            return new MaterialFile(fileName, out.toByteArray(), out.size());
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    /** 부른 횟수를 세고, 앞의 몇 번은 예외를 낸다. */
    private static final class CountingExtractor extends PlainTextExtractor {

        private final int failures;
        private int calls;

        private CountingExtractor(int failures) {
            this.failures = failures;
        }

        @Override
        public String extract(byte[] content) {
            calls++;
            if (calls <= failures) {
                throw new IllegalStateException("글 뽑기 오류");
            }
            return super.extract(content);
        }

    }

    /** 압축을 풀면 너무 큰 docx로 보고, 부른 횟수를 센다. */
    private static final class TooLargeExtractor implements FileTextExtractor {

        private int calls;

        @Override
        public Set<FileFormat> formats() {
            return Set.of(FileFormat.DOCX);
        }

        @Override
        public String extract(byte[] content) {
            calls++;
            throw UnextractableFileException.contentTooLarge("합계 초과");
        }

    }

    /** 부른 횟수를 센다. */
    private static final class CountingPdfExtractor extends PdfExtractor {

        private int calls;

        private CountingPdfExtractor() {
            super(
                new PdfStructureCounter(),
                new PdfPageCounter(),
                new PdfSizeCounter(),
                new PdfPageParser(),
                new PdfPageMarginRemover()
            );
        }

        @Override
        public String extract(byte[] content) {
            calls++;
            return super.extract(content);
        }

    }

    /** 부른 횟수를 센다. */
    private static final class CountingDocxExtractor extends DocxExtractor {

        private int calls;

        @Override
        public String extract(byte[] content) {
            calls++;
            return super.extract(content);
        }

    }

}
