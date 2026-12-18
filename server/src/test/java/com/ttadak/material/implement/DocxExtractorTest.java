package com.ttadak.material.implement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import com.ttadak.material.domain.FailureReason;
import com.ttadak.material.domain.FileFormat;
import com.ttadak.shared.Covers;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.text.Normalizer;
import java.time.Duration;
import java.util.Arrays;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;
import org.apache.poi.poifs.crypt.EncryptionInfo;
import org.apache.poi.poifs.crypt.EncryptionMode;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;
import org.apache.poi.wp.usermodel.HeaderFooterType;
import org.apache.poi.xwpf.usermodel.XWPFAbstractNum;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFNum;
import org.apache.poi.xwpf.usermodel.XWPFStyle;
import org.apache.xmlbeans.XmlException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTBody;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTNumbering;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTStyles;

class DocxExtractorTest {

    private static final String NAMESPACES = """
        xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main" \
        xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" \
        xmlns:wp="http://schemas.openxmlformats.org/drawingml/2006/wordprocessingDrawing" \
        xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" \
        xmlns:pic="http://schemas.openxmlformats.org/drawingml/2006/picture" \
        xmlns:wps="http://schemas.microsoft.com/office/word/2010/wordprocessingShape" \
        xmlns:mc="http://schemas.openxmlformats.org/markup-compatibility/2006" \
        xmlns:v="urn:schemas-microsoft-com:vml\"""";

    private static final long MB = 1024L * 1024;
    private static final int NO_MARK = 0;
    private static final int BYTES_PER_MARK = 32_000;

    private final DocxExtractor docxExtractor = new DocxExtractor();

    @Test
    void docx를_맡는다() {
        assertThat(docxExtractor.formats()).containsExactly(FileFormat.DOCX);
    }

    @Covers("55:AC-2")
    @Test
    void 본문의_문단과_표를_파일_안의_순서대로_문단_하나와_표의_행_하나를_한_줄로_뽑는다() {
        byte[] content = docx("""
            <w:p><w:r><w:t>강화 학습의 기법</w:t></w:r></w:p>
            <w:tbl>
              <w:tr>
                <w:tc><w:p><w:r><w:t>기법</w:t></w:r></w:p></w:tc>
                <w:tc><w:p><w:r><w:t>원리</w:t></w:r></w:p></w:tc>
              </w:tr>
              <w:tr>
                <w:tc><w:p><w:r><w:t>강화</w:t></w:r></w:p></w:tc>
                <w:tc><w:p><w:r><w:t>보상</w:t></w:r></w:p></w:tc>
              </w:tr>
            </w:tbl>
            <w:p><w:r><w:t xml:space="preserve">표 뒤의 </w:t></w:r><w:r><w:t>문단</w:t></w:r></w:p>
            """);

        String text = docxExtractor.extract(content);

        assertThat(text).isEqualTo("""
            강화 학습의 기법
            기법 / 원리
            강화 / 보상
            표 뒤의 문단""");
    }

    @Covers("55:AC-2")
    @Test
    void 문단_안의_줄바꿈은_공백으로_탭은_탭으로_두어_문단이_한_줄이다() {
        byte[] content = docx("""
            <w:p><w:r><w:t>첫 줄</w:t><w:br/><w:t>둘째 줄</w:t><w:tab/><w:t>탭 뒤</w:t></w:r></w:p>
            """);

        String text = docxExtractor.extract(content);

        assertThat(text).isEqualTo("첫 줄 둘째 줄\t탭 뒤");
    }

    @Covers("55:AC-2")
    @Test
    void 본문의_콘텐츠_컨트롤_안의_문단도_순서대로_뽑는다() {
        byte[] content = docx("""
            <w:p><w:r><w:t>앞</w:t></w:r></w:p>
            <w:sdt><w:sdtPr/><w:sdtContent>
              <w:p><w:r><w:t>컨트롤 안</w:t></w:r></w:p>
            </w:sdtContent></w:sdt>
            <w:p><w:r><w:t>뒤</w:t></w:r></w:p>
            """);

        String text = docxExtractor.extract(content);

        assertThat(text).isEqualTo("앞\n컨트롤 안\n뒤");
    }

    @Covers({"55:AC-2", "55:AC-3"})
    @ParameterizedTest(name = "{0}")
    @MethodSource("wrappedBlocks")
    void 콘텐츠_컨트롤이나_사용자_XML로_감싼_문단_표의_행_칸도_뽑는다(String name, String bodyXml, String expected) {
        byte[] content = docx(bodyXml);

        String text = docxExtractor.extract(content);

        assertThat(text).isEqualTo(expected);
    }

    static Stream<Arguments> wrappedBlocks() {
        return Stream.of(
            Arguments.of("본문의 사용자 XML 안의 문단", """
                <w:customXml w:element="note"><w:p><w:r><w:t>감싼 문단</w:t></w:r></w:p></w:customXml>
                """, "감싼 문단"),
            Arguments.of(
                "콘텐츠 컨트롤 안의 표의 행",
                """
                    <w:tbl>
                      <w:tr><w:tc><w:p><w:r><w:t>기법</w:t></w:r></w:p></w:tc><w:tc><w:p><w:r><w:t>원리</w:t></w:r></w:p></w:tc></w:tr>
                      <w:sdt><w:sdtPr/><w:sdtContent>
                        <w:tr><w:tc><w:p><w:r><w:t>강화</w:t></w:r></w:p></w:tc><w:tc><w:p><w:r><w:t>보상</w:t></w:r></w:p></w:tc></w:tr>
                      </w:sdtContent></w:sdt>
                    </w:tbl>
                    """,
                "기법 / 원리\n강화 / 보상"
            ),
            Arguments.of(
                "사용자 XML 안의 표의 행",
                """
                    <w:tbl>
                      <w:tr><w:tc><w:p><w:r><w:t>기법</w:t></w:r></w:p></w:tc><w:tc><w:p><w:r><w:t>원리</w:t></w:r></w:p></w:tc></w:tr>
                      <w:customXml w:element="row">
                        <w:tr><w:tc><w:p><w:r><w:t>강화</w:t></w:r></w:p></w:tc><w:tc><w:p><w:r><w:t>보상</w:t></w:r></w:p></w:tc></w:tr>
                      </w:customXml>
                    </w:tbl>
                    """,
                "기법 / 원리\n강화 / 보상"
            ),
            Arguments.of("콘텐츠 컨트롤 안의 칸", """
                <w:tbl><w:tr>
                  <w:tc><w:p><w:r><w:t>강화</w:t></w:r></w:p></w:tc>
                  <w:sdt><w:sdtPr/><w:sdtContent>
                    <w:tc><w:p><w:r><w:t>보상</w:t></w:r></w:p></w:tc>
                  </w:sdtContent></w:sdt>
                </w:tr></w:tbl>
                """, "강화 / 보상"),
            Arguments.of("칸 안의 콘텐츠 컨트롤 안의 문단", """
                <w:tbl><w:tr>
                  <w:tc><w:p><w:r><w:t>강화</w:t></w:r></w:p></w:tc>
                  <w:tc><w:sdt><w:sdtPr/><w:sdtContent>
                    <w:p><w:r><w:t>보상</w:t></w:r></w:p>
                  </w:sdtContent></w:sdt></w:tc>
                </w:tr></w:tbl>
                """, "강화 / 보상")
        );
    }

    @Covers("55:AC-3")
    @Test
    void 표의_칸_안의_문단_여럿은_공백으로_잇는다() {
        byte[] content = docx("""
            <w:tbl>
              <w:tr>
                <w:tc><w:p><w:r><w:t>강화</w:t></w:r></w:p></w:tc>
                <w:tc>
                  <w:p><w:r><w:t>행동 뒤에</w:t></w:r></w:p>
                  <w:p><w:r><w:t>보상을 준다</w:t></w:r></w:p>
                </w:tc>
              </w:tr>
            </w:tbl>
            """);

        String text = docxExtractor.extract(content);

        assertThat(text).isEqualTo("강화 / 행동 뒤에 보상을 준다");
    }

    @Covers("55:AC-4")
    @Test
    void 머리글_바닥글_각주_미주_메모의_글은_뽑지_않는다() {
        byte[] content = docx(document -> {
            document.createHeader(HeaderFooterType.DEFAULT).createParagraph().createRun().setText("머리글");
            document.createFooter(HeaderFooterType.DEFAULT).createParagraph().createRun().setText("바닥글");
            var footnote = document.createFootnote();
            footnote.createParagraph().createRun().setText("각주");
            var endnote = document.createEndnote();
            endnote.createParagraph().createRun().setText("미주");
            var comment = document.createComments().createComment(BigInteger.ONE);
            comment.createParagraph().createRun().setText("메모");
            return """
                <w:p>
                  <w:commentRangeStart w:id="1"/>
                  <w:r><w:t>본문</w:t></w:r>
                  <w:commentRangeEnd w:id="1"/>
                  <w:r><w:commentReference w:id="1"/></w:r>
                  <w:r><w:footnoteReference w:id="%s"/></w:r>
                  <w:r><w:endnoteReference w:id="%s"/></w:r>
                </w:p>
                """.formatted(footnote.getId(), endnote.getId());
        });

        String text = docxExtractor.extract(content);

        assertThat(text).isEqualTo("본문");
    }

    @Covers("55:AC-4")
    @ParameterizedTest(name = "{0}")
    @MethodSource("paragraphPartsNotExtracted")
    void 텍스트_상자_도형_이미지_변경_추적에서_지운_글은_뽑지_않는다(String name, String partXml) {
        byte[] content = docx(
            "<w:p><w:r><w:t xml:space=\"preserve\">앞 </w:t></w:r>" + partXml + "<w:r><w:t>뒤</w:t></w:r></w:p>"
        );

        String text = docxExtractor.extract(content);

        assertThat(text).isEqualTo("앞 뒤");
    }

    static Stream<Arguments> paragraphPartsNotExtracted() {
        return Stream.of(
            Arguments.of(
                "텍스트 상자",
                """
                    <w:r><mc:AlternateContent>
                      <mc:Choice Requires="wps"><w:drawing><wp:anchor><wp:docPr id="1" name="상자"/><a:graphic>
                        <a:graphicData uri="http://schemas.microsoft.com/office/word/2010/wordprocessingShape">
                          <wps:wsp><wps:txbx><w:txbxContent><w:p><w:r><w:t>상자 글</w:t></w:r></w:p></w:txbxContent></wps:txbx></wps:wsp>
                        </a:graphicData>
                      </a:graphic></wp:anchor></w:drawing></mc:Choice>
                      <mc:Fallback><w:pict><v:shape><v:textbox><w:txbxContent>
                        <w:p><w:r><w:t>상자 글</w:t></w:r></w:p>
                      </w:txbxContent></v:textbox></v:shape></w:pict></mc:Fallback>
                    </mc:AlternateContent></w:r>
                    """
            ),
            Arguments.of(
                "대체 내용 없이 그림 요소 안에 바로 있는 텍스트 상자",
                """
                    <w:r><w:drawing><wp:anchor><wp:docPr id="5" name="상자"/><a:graphic>
                      <a:graphicData uri="http://schemas.microsoft.com/office/word/2010/wordprocessingShape">
                        <wps:wsp><wps:txbx><w:txbxContent><w:p><w:r><w:t>상자 글</w:t></w:r></w:p></w:txbxContent></wps:txbx></wps:wsp>
                      </a:graphicData>
                    </a:graphic></wp:anchor></w:drawing></w:r>
                    """
            ),
            Arguments.of("도형", """
                <w:r><w:pict><v:shape><v:textbox><w:txbxContent>
                  <w:p><w:r><w:t>도형 글</w:t></w:r></w:p>
                </w:txbxContent></v:textbox></v:shape></w:pict></w:r>
                """),
            Arguments.of(
                "이미지",
                """
                    <w:r><w:drawing><wp:inline><wp:docPr id="2" name="그림" descr="그림 설명"/><a:graphic>
                      <a:graphicData uri="http://schemas.openxmlformats.org/drawingml/2006/picture">
                        <pic:pic><pic:nvPicPr><pic:cNvPr id="2" name="그림" descr="그림 설명"/><pic:cNvPicPr/></pic:nvPicPr></pic:pic>
                      </a:graphicData>
                    </a:graphic></wp:inline></w:drawing></w:r>
                    """
            ),
            Arguments.of("변경 추적에서 지운 글", """
                <w:del w:id="3" w:author="작성자"><w:r><w:delText>지운 글</w:delText></w:r></w:del>
                """),
            Arguments.of("변경 추적에서 옮겨 간 자리의 글", """
                <w:moveFrom w:id="4" w:author="작성자"><w:r><w:t>옮긴 글</w:t></w:r></w:moveFrom>
                """)
        );
    }

    @Covers("55:AC-4")
    @Test
    void 변경_추적에서_넣은_글은_뽑는다() {
        byte[] content = docx("""
            <w:p>
              <w:r><w:t xml:space="preserve">앞 </w:t></w:r>
              <w:ins w:id="1" w:author="작성자"><w:r><w:t xml:space="preserve">넣은 글 </w:t></w:r></w:ins>
              <w:r><w:t>뒤</w:t></w:r>
            </w:p>
            """);

        String text = docxExtractor.extract(content);

        assertThat(text).isEqualTo("앞 넣은 글 뒤");
    }

    @Covers("55:AC-10")
    @Test
    void 풀어_쓴_자모는_합친_글자로_바꾼다() {
        String decomposed = Normalizer.normalize("한글", Normalizer.Form.NFD);
        byte[] content = docx("<w:p><w:r><w:t>" + decomposed + "</w:t></w:r></w:p>");

        String text = docxExtractor.extract(content);

        assertThat(text).isEqualTo("한글");
    }

    @Covers("55:AC-5")
    @Test
    void 자동_번호가_걸린_문단은_번호_글자와_공백_하나를_문단_글_앞에_붙인다() {
        String numbering = abstractNum(1, lvl(0, 1, "decimal", "%1.")) + num(1, 1);
        byte[] content = docx(numbering, """
            %s
            %s
            """.formatted(numbered(1, 0, "학습은"), numbered(1, 0, "기억은")));

        String text = docxExtractor.extract(content);

        assertThat(text).isEqualTo("1. 학습은\n2. 기억은");
    }

    @Covers("55:AC-5")
    @Test
    void 단계마다_따로_세고_윗단계의_문단이_나오면_아래_단계는_시작_번호부터_다시_센다() {
        String numbering = abstractNum(1, lvl(0, 1, "decimal", "%1."), lvl(1, 1, "lowerLetter", "%2.")) + num(1, 1);
        byte[] content = docx(
            numbering,
            String.join(
                "",
                numbered(1, 0, "학습"),
                numbered(1, 1, "지연"),
                numbered(1, 1, "강화"),
                numbered(1, 0, "기억"),
                numbered(1, 1, "부호화")
            )
        );

        String text = docxExtractor.extract(content);

        assertThat(text).isEqualTo("1. 학습\na. 지연\nb. 강화\n2. 기억\na. 부호화");
    }

    @Covers("55:AC-5")
    @Test
    void 번호_정의가_같아도_목록마다_따로_센다() {
        String numbering = abstractNum(1, lvl(0, 1, "decimal", "%1.")) + num(1, 1) + num(2, 1);
        byte[] content = docx(
            numbering,
            String.join(
                "",
                numbered(1, 0, "첫 목록"),
                numbered(2, 0, "둘째 목록"),
                numbered(1, 0, "첫 목록")
            )
        );

        String text = docxExtractor.extract(content);

        assertThat(text).isEqualTo("1. 첫 목록\n1. 둘째 목록\n2. 첫 목록");
    }

    @Covers("55:AC-5")
    @Test
    void 번호_정의의_시작_번호부터_센다() {
        String numbering = abstractNum(1, lvl(0, 3, "decimal", "%1.")) + num(1, 1);
        byte[] content = docx(numbering, numbered(1, 0, "셋째") + numbered(1, 0, "넷째"));

        String text = docxExtractor.extract(content);

        assertThat(text).isEqualTo("3. 셋째\n4. 넷째");
    }

    @Covers("55:AC-5")
    @Test
    void 목록이_시작_번호를_바꿨으면_바꾼_시작_번호부터_센다() {
        String numbering = abstractNum(1, lvl(0, 1, "decimal", "%1."))
            + "<w:num w:numId=\"1\"><w:abstractNumId w:val=\"1\"/>"
            + "<w:lvlOverride w:ilvl=\"0\"><w:startOverride w:val=\"5\"/></w:lvlOverride></w:num>";
        byte[] content = docx(numbering, numbered(1, 0, "다섯째") + numbered(1, 0, "여섯째"));

        String text = docxExtractor.extract(content);

        assertThat(text).isEqualTo("5. 다섯째\n6. 여섯째");
    }

    @Covers("55:AC-5")
    @Test
    void 번호가_걸린_빈_문단은_수만_세고_번호_글자를_붙이지_않는다() {
        String numbering = abstractNum(1, lvl(0, 1, "decimal", "%1.")) + num(1, 1);
        byte[] content = docx(numbering, numbered(1, 0, "학습") + numbered(1, 0, "") + numbered(1, 0, "기억"));

        String text = docxExtractor.extract(content);

        assertThat(text).isEqualTo("1. 학습\n\n3. 기억");
    }

    @Covers("55:AC-6")
    @Test
    void 여러_단계의_수를_함께_쓰는_번호는_각_단계의_수를_그_단계의_형식으로_넣는다() {
        String numbering = abstractNum(
            1,
            lvl(0, 1, "upperRoman", "%1."),
            lvl(1, 1, "decimal", "%1.%2"),
            lvl(2, 1, "decimal", "%1.%2.%3")
        ) + num(1, 1);
        byte[] content = docx(
            numbering,
            String.join(
                "",
                numbered(1, 0, "학습"),
                numbered(1, 1, "고전적 조건형성"),
                numbered(1, 1, "조작적 조건형성"),
                numbered(1, 2, "강화")
            )
        );

        String text = docxExtractor.extract(content);

        assertThat(text).isEqualTo("I. 학습\nI.1 고전적 조건형성\nI.2 조작적 조건형성\nI.2.1 강화");
    }

    @Covers("55:AC-8")
    @ParameterizedTest(name = "{0} {2} → {3}")
    @CsvSource(delimiter = '|', textBlock = """
        decimal                 | %1. | 1  | 1.
        decimalZero             | %1. | 1  | 01.
        decimalZero             | %1. | 10 | 10.
        lowerLetter             | %1. | 1  | a.
        upperLetter             | %1. | 1  | A.
        lowerRoman              | %1. | 4  | iv.
        upperRoman              | %1. | 4  | IV.
        ganada                  | %1. | 1  | 가.
        chosung                 | %1. | 1  | ㄱ.
        decimalEnclosedCircle   | %1  | 1  | ①
        decimalEnclosedCircle   | %1  | 20 | ⑳
        decimalEnclosedCircle   | %1  | 21 | 21
        decimalEnclosedParen    | %1  | 1  | ⑴
        decimalEnclosedFullstop | %1  | 1  | ⒈
        decimalFullWidth        | %1. | 12 | １２.
        japaneseCounting        | %1. | 3  | 3.
        """)
    void 자동_번호의_형식대로_번호_글자를_붙이고_다루지_않는_형식은_숫자로_붙인다(String numFmt, String lvlText, int start, String expected) {
        String numbering = abstractNum(1, lvl(0, start, numFmt, lvlText)) + num(1, 1);
        byte[] content = docx(numbering, numbered(1, 0, "엽록체"));

        String text = docxExtractor.extract(content);

        assertThat(text).isEqualTo(expected + " 엽록체");
    }

    @Covers("55:AC-9")
    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', textBlock = """
        bullet | •
        none   | ''
        """)
    void 글머리_기호나_모양_없는_번호가_걸린_문단은_앞에_아무것도_붙이지_않는다(String numFmt, String lvlText) {
        String numbering = abstractNum(1, lvl(0, 1, numFmt, lvlText)) + num(1, 1);
        byte[] content = docx(numbering, numbered(1, 0, "엽록체"));

        String text = docxExtractor.extract(content);

        assertThat(text).isEqualTo("엽록체");
    }

    @Covers("288:AC-1")
    @ParameterizedTest(name = "{0}")
    @MethodSource("labelsWithinLimit")
    void 번호_글자가_100자_이하면_문단_글_앞에_붙인다(String name, String numFmt, int start, String lvlText, String label) {
        String numbering = abstractNum(1, lvl(0, start, numFmt, lvlText)) + num(1, 1);
        byte[] content = docx(numbering, numbered(1, 0, "엽록체"));

        String text = docxExtractor.extract(content);

        assertThat(text).isEqualTo(label + " 엽록체");
    }

    static Stream<Arguments> labelsWithinLimit() {
        return Stream.of(
            Arguments.of("99자", "decimal", 1, "%1".repeat(99), "1".repeat(99)),
            Arguments.of("100자", "decimal", 1, "%1".repeat(100), "1".repeat(100)),
            Arguments.of("UTF-16으로는 200이지만 코드 포인트로는 100자", "decimal", 1, "𝟏".repeat(100), "𝟏".repeat(100)),
            Arguments.of("영문자를 100번 겹쳐 쓰는 번호", "lowerLetter", 2600, "%1", "z".repeat(100))
        );
    }

    @Covers("288:AC-2")
    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', textBlock = """
        자리 앞의 글자까지 101자          | decimal     | 1          | %1  | 100 | 0
        자리 뒤의 글자까지 101자          | decimal     | 1          | %1  | 0   | 100
        영문자를 101번 겹쳐 쓰는 번호     | lowerLetter | 2601       | %1  | 0   | 0
        영문자 번호의 시작 번호가 최댓값  | upperLetter | 2147483647 | %1  | 0   | 0
        """)
    void 번호_글자가_100자를_넘으면_너무_큰_파일이다(
        String name,
        String numFmt,
        int start,
        String lvlText,
        int before,
        int after
    ) {
        String padded = "가".repeat(before) + lvlText + "가".repeat(after);
        String numbering = abstractNum(1, lvl(0, start, numFmt, padded)) + num(1, 1);
        byte[] content = docx(numbering, numbered(1, 0, "엽록체"));

        assertThatThrownBy(() -> docxExtractor.extract(content))
            .isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.CONTENT_TOO_LARGE);
    }

    @Covers("288:AC-3")
    @Test
    void 번호_정의가_10000개이고_번호가_걸린_문단이_5000개인_docx를_10초_안에_뽑는다() {
        String definitions = IntStream.rangeClosed(2, 10_000)
            .mapToObj(id -> abstractNum(id, lvl(0, 1, "decimal", "%1.")) + num(id, id))
            .collect(Collectors.joining());
        byte[] one = docx(
            abstractNum(1, lvl(0, 1, "decimal", "%1.")) + num(1, 1),
            numbered(10_000, 0, "엽록체").repeat(5_000)
        );
        // POI로 정의를 하나씩 더하면 느려, numbering.xml의 글에 한 번에 더한다
        byte[] content = replacedInEntry(one, "word/numbering.xml", "</w:numbering>", definitions + "</w:numbering>");

        String text = assertTimeoutPreemptively(Duration.ofSeconds(10), () -> docxExtractor.extract(content));

        String expected = IntStream.rangeClosed(1, 5_000)
            .mapToObj(number -> number + ". 엽록체")
            .collect(Collectors.joining("\n"));
        assertThat(text).isEqualTo(expected);
    }

    @Covers("288:AC-4")
    @Test
    void 스타일_2000개가_한_줄로_이어지고_첫_스타일을_쓰는_문단이_2000개인_docx를_10초_안에_뽑는다() {
        // S0 → S1 → … → S1999로 물려받고, 번호는 마지막 스타일에만 걸렸다
        String chain = IntStream.range(0, 1_999).mapToObj(index -> """
            <w:style w:type="paragraph" w:styleId="S%d"><w:basedOn w:val="S%d"/></w:style>
            """.formatted(index, index + 1)).collect(Collectors.joining());
        String numberedStyle = """
            <w:style w:type="paragraph" w:styleId="S1999"><w:pPr><w:numPr><w:numId w:val="1"/></w:numPr></w:pPr></w:style>
            """;
        byte[] content = docx(document -> {
            addNumbering(document, abstractNum(1, lvl(0, 1, "decimal", "%1.")) + num(1, 1));
            addStyles(document, chain + numberedStyle);
            return """
                <w:p><w:pPr><w:pStyle w:val="S0"/></w:pPr><w:r><w:t>엽록체</w:t></w:r></w:p>
                """.repeat(2_000);
        });

        String text = assertTimeoutPreemptively(Duration.ofSeconds(10), () -> docxExtractor.extract(content));

        String expected = IntStream.rangeClosed(1, 2_000)
            .mapToObj(number -> number + ". 엽록체")
            .collect(Collectors.joining("\n"));
        assertThat(text).isEqualTo(expected);
    }

    @Covers("55:AC-18")
    @ParameterizedTest(name = "{0}")
    @MethodSource("brokenNumbering")
    void 번호_정의의_값이_깨진_문단은_번호_없이_글만_뽑는다(String name, String numberingXml, String paragraphXml) {
        byte[] content = docx(numberingXml, paragraphXml);

        String text = docxExtractor.extract(content);

        assertThat(text).isEqualTo("학습은");
    }

    static Stream<Arguments> brokenNumbering() {
        var test = new DocxExtractorTest();
        String numbering = test.abstractNum(1, test.lvl(0, 1, "decimal", "%1.")) + test.num(1, 1);
        String brokenStart = test.abstractNum(1, """
            <w:lvl w:ilvl="0"><w:start w:val="x"/><w:numFmt w:val="decimal"/><w:lvlText w:val="%1."/></w:lvl>
            """) + test.num(1, 1);
        String brokenLevel = test.abstractNum(1, """
            <w:lvl w:ilvl="x"><w:start w:val="1"/><w:numFmt w:val="decimal"/><w:lvlText w:val="%1."/></w:lvl>
            """) + test.num(1, 1);
        String brokenOverride = test.abstractNum(1, test.lvl(0, 1, "decimal", "%1."))
            + "<w:num w:numId=\"1\"><w:abstractNumId w:val=\"1\"/>"
            + "<w:lvlOverride w:ilvl=\"0\"><w:startOverride w:val=\"x\"/></w:lvlOverride></w:num>";
        String brokenAbstractNumId = test.abstractNum(1, test.lvl(0, 1, "decimal", "%1."))
            + "<w:num w:numId=\"1\"><w:abstractNumId w:val=\"x\"/></w:num>";
        return Stream.of(
            Arguments.of("문단의 단계가 범위 밖", numbering, test.numbered(1, 12, "학습은")),
            Arguments.of("문단의 단계가 숫자가 아님", numbering, paragraph("x", "1")),
            Arguments.of("문단의 목록 번호가 숫자가 아님", numbering, paragraph("0", "a")),
            Arguments.of("번호 정의의 시작 번호가 숫자가 아님", brokenStart, test.numbered(1, 0, "학습은")),
            Arguments.of("번호 정의의 단계가 숫자가 아님", brokenLevel, test.numbered(1, 0, "학습은")),
            Arguments.of("목록이 바꾼 시작 번호가 숫자가 아님", brokenOverride, test.numbered(1, 0, "학습은")),
            Arguments.of("목록이 가리키는 번호 정의의 번호가 숫자가 아님", brokenAbstractNumId, test.numbered(1, 0, "학습은"))
        );
    }

    @Covers("55:AC-5")
    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "다른 목록의 번호가 숫자가 아님, w:numId=\"9\", w:numId=\"x\"",
        "다른 번호 정의의 번호가 숫자가 아님, w:abstractNumId=\"9\", w:abstractNumId=\"x\""
    })
    void 쓰지_않는_번호_정의의_값이_깨져도_문단의_번호를_붙인다(String name, String valid, String broken) {
        // POI는 깨진 정의를 만들지 못해, 멀쩡한 정의 9를 만든 뒤 numbering.xml의 글을 바꾼다
        // 깨진 정의를 문단의 정의보다 앞에 둔다
        String numbering = abstractNum(9, lvl(0, 1, "decimal", "%1.")) + abstractNum(1, lvl(0, 1, "decimal", "%1."))
            + num(9, 9) + num(1, 1);
        byte[] docx = docx(numbering, numbered(1, 0, "학습은"));
        byte[] content = replacedInEntry(docx, "word/numbering.xml", valid, broken);

        String text = docxExtractor.extract(content);

        assertThat(text).isEqualTo("1. 학습은");
    }

    private static String paragraph(String ilvl, String numId) {
        return """
            <w:p><w:pPr><w:numPr><w:ilvl w:val="%s"/><w:numId w:val="%s"/></w:numPr></w:pPr><w:r><w:t>학습은</w:t></w:r></w:p>
            """
            .formatted(ilvl, numId);
    }

    @Covers("55:AC-7")
    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', textBlock = """
        번호가 걸린 스타일          | Heading2
        그 스타일을 물려받은 스타일 | MyHeading
        """)
    void 문단의_스타일이나_그_스타일이_물려받은_스타일에_걸린_자동_번호를_붙인다(String name, String styleId) {
        String numbering = abstractNum(1, lvl(0, 1, "decimal", "%1."), lvl(1, 1, "decimal", "%1.%2")) + num(1, 1);
        String styles = """
            <w:style w:type="paragraph" w:styleId="Heading2">
              <w:name w:val="heading 2"/>
              <w:pPr><w:numPr><w:ilvl w:val="1"/><w:numId w:val="1"/></w:numPr></w:pPr>
            </w:style>
            <w:style w:type="paragraph" w:styleId="MyHeading">
              <w:name w:val="My Heading"/>
              <w:basedOn w:val="Heading2"/>
            </w:style>
            """;
        byte[] content = docx(document -> {
            addNumbering(document, numbering);
            addStyles(document, styles);
            return numbered(1, 0, "학습") + """
                <w:p><w:pPr><w:pStyle w:val="%s"/></w:pPr><w:r><w:t>조작적 조건형성</w:t></w:r></w:p>
                """.formatted(styleId);
        });

        String text = docxExtractor.extract(content);

        assertThat(text).isEqualTo("1. 학습\n1.1 조작적 조건형성");
    }

    @Covers("55:AC-5")
    @Test
    void 서로_물려받는_스타일은_어느_쪽을_쓰는_문단에도_번호를_붙인다() {
        String styles = """
            <w:style w:type="paragraph" w:styleId="A"><w:basedOn w:val="B"/></w:style>
            <w:style w:type="paragraph" w:styleId="B">
              <w:basedOn w:val="A"/><w:pPr><w:numPr><w:numId w:val="1"/></w:numPr></w:pPr>
            </w:style>
            """;
        byte[] content = docx(document -> {
            addNumbering(document, abstractNum(1, lvl(0, 1, "decimal", "%1.")) + num(1, 1));
            addStyles(document, styles);
            return """
                <w:p><w:pPr><w:pStyle w:val="B"/></w:pPr><w:r><w:t>학습</w:t></w:r></w:p>
                <w:p><w:pPr><w:pStyle w:val="A"/></w:pPr><w:r><w:t>기억</w:t></w:r></w:p>
                """;
        });

        String text = docxExtractor.extract(content);

        assertThat(text).isEqualTo("1. 학습\n2. 기억");
    }

    @Covers("55:AC-5")
    @Test
    void 번호_정의를_함께_쓰는_목록_중_하나가_바꾼_시작_번호는_다른_목록에_쓰지_않는다() {
        String numbering = abstractNum(1, lvl(0, 1, "decimal", "%1."))
            + "<w:num w:numId=\"1\"><w:abstractNumId w:val=\"1\"/>"
            + "<w:lvlOverride w:ilvl=\"0\"><w:startOverride w:val=\"5\"/></w:lvlOverride></w:num>" + num(2, 1);
        byte[] content = docx(numbering, numbered(1, 0, "바꾼 목록") + numbered(2, 0, "그대로인 목록"));

        String text = docxExtractor.extract(content);

        assertThat(text).isEqualTo("5. 바꾼 목록\n1. 그대로인 목록");
    }

    @Covers("55:AC-7")
    @Test
    void 번호_속성이_겹치면_문단이_스타일보다_자식_스타일이_부모_스타일보다_먼저다() {
        String numbering = abstractNum(1, lvl(0, 1, "decimal", "%1."), lvl(1, 1, "lowerLetter", "%2."))
            + abstractNum(2, lvl(0, 1, "upperRoman", "%1.")) + num(1, 1) + num(2, 2);
        String styles = """
            <w:style w:type="paragraph" w:styleId="Parent">
              <w:pPr><w:numPr><w:ilvl w:val="0"/><w:numId w:val="1"/></w:numPr></w:pPr>
            </w:style>
            <w:style w:type="paragraph" w:styleId="Child">
              <w:basedOn w:val="Parent"/><w:pPr><w:numPr><w:numId w:val="2"/></w:numPr></w:pPr>
            </w:style>
            """;
        byte[] content = docx(document -> {
            addNumbering(document, numbering);
            addStyles(document, styles);
            return """
                <w:p><w:pPr><w:pStyle w:val="Parent"/><w:numPr><w:ilvl w:val="1"/></w:numPr></w:pPr><w:r><w:t>문단</w:t></w:r></w:p>
                <w:p><w:pPr><w:pStyle w:val="Child"/></w:pPr><w:r><w:t>자식</w:t></w:r></w:p>
                """;
        });

        String text = docxExtractor.extract(content);

        assertThat(text).isEqualTo("a. 문단\nI. 자식");
    }

    /** 목록 번호를 `1`, `01`, `001`처럼 다르게 적어도 그 목록의 정의는 한 번만 읽는다. */
    @Covers("288:AC-3")
    @Test
    void 목록_번호를_다르게_적은_문단이_많아도_10초_안에_뽑는다() {
        String numbering = abstractNum(1, lvl(0, 1, "decimal", "%1."))
            + "<w:num w:numId=\"1\"><w:abstractNumId w:val=\"1\"/>"
            + "<w:lvlOverride w:ilvl=\"0\"/>".repeat(50_000) + "</w:num>";
        String body = IntStream.range(0, 3_000)
            .mapToObj(zeros -> paragraph("0", "0".repeat(zeros) + "1"))
            .collect(Collectors.joining());
        byte[] content = docx(numbering, body);

        String text = assertTimeoutPreemptively(Duration.ofSeconds(10), () -> docxExtractor.extract(content));

        assertThat(text.lines()).hasSize(3_000);
    }

    @Covers("55:AC-12")
    @ParameterizedTest(name = "{0}")
    @MethodSource("unreadableDocx")
    void 열리지_않는_docx는_파일을_읽지_못한다(String name, byte[] content) {
        assertThatThrownBy(() -> docxExtractor.extract(content))
            .isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.EXTRACTION_FAILED);
    }

    static Stream<Arguments> unreadableDocx() {
        byte[] docx = new DocxExtractorTest().docx("<w:p><w:r><w:t>본문</w:t></w:r></w:p>");
        return Stream.of(
            Arguments.of("zip이 아니다", "글 파일".getBytes(StandardCharsets.UTF_8)),
            Arguments.of("zip 안에 word/document.xml이 없다", withoutEntry(docx, "word/document.xml")),
            Arguments.of("손상됐다", Arrays.copyOf(docx, docx.length / 2)),
            Arguments.of("암호가 걸렸다", encrypt(docx))
        );
    }

    @Covers("55:AC-13")
    @Test
    void docx_안의_항목의_압축률이_0_1퍼센트_이상이면_글을_뽑는다() {
        long size = 10 * MB;
        assertThat(compressionRatio(size, BYTES_PER_MARK)).isBetween(0.001, 0.0011);
        byte[] content = withEmf(docx("<w:p><w:r><w:t>본문</w:t></w:r></w:p>"), size, BYTES_PER_MARK);

        String text = docxExtractor.extract(content);

        assertThat(text).isEqualTo("본문");
    }

    @Covers("55:AC-14")
    @Test
    void docx_안의_항목의_압축률이_0_1퍼센트_미만이면_너무_큰_파일이다() {
        long size = 10 * MB;
        assertThat(compressionRatio(size, NO_MARK)).isStrictlyBetween(0.0009, 0.001);
        byte[] content = withEmf(docx("<w:p><w:r><w:t>본문</w:t></w:r></w:p>"), size, NO_MARK);

        assertThatThrownBy(() -> docxExtractor.extract(content))
            .isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.CONTENT_TOO_LARGE);
    }

    @Covers("55:AC-16")
    @Test
    void docx_하나의_항목들의_풀린_크기의_합계가_정확히_30MB이면_글을_뽑는다() {
        byte[] docx = docx("<w:p><w:r><w:t>본문</w:t></w:r></w:p>");
        long rest = 30 * MB - unpackedSize(withEmfs(docx, BYTES_PER_MARK));
        byte[] content = withEmf(docx, rest, BYTES_PER_MARK);

        String text = docxExtractor.extract(content);

        assertThat(text).isEqualTo("본문");
    }

    @Covers("55:AC-17")
    @Test
    void docx_하나의_항목들의_풀린_크기의_합계가_30MB를_넘으면_너무_큰_파일이다() {
        byte[] docx = docx("<w:p><w:r><w:t>본문</w:t></w:r></w:p>");
        long rest = 30 * MB - unpackedSize(withEmfs(docx, BYTES_PER_MARK)) + 1;
        byte[] content = withEmf(docx, rest, BYTES_PER_MARK);

        assertThatThrownBy(() -> docxExtractor.extract(content))
            .isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.CONTENT_TOO_LARGE);
    }

    @Covers("55:AC-17")
    @Test
    void zip의_앞에_분할_표시가_있어도_풀린_크기의_합계가_30MB를_넘으면_너무_큰_파일이다() {
        byte[] docx = docx("<w:p><w:r><w:t>본문</w:t></w:r></w:p>");
        long rest = 30 * MB - unpackedSize(withEmfs(docx, BYTES_PER_MARK)) + 1;
        // 항목 하나는 30MB보다 작다
        byte[] withEmfs = withEmfs(docx, BYTES_PER_MARK, 15 * MB, rest - 15 * MB);
        byte[] content = withSplitMarker(withEmfs);

        assertThatThrownBy(() -> docxExtractor.extract(content))
            .isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.CONTENT_TOO_LARGE);
    }

    @Covers("55:AC-13")
    @Test
    void docx_안의_항목의_앞부분만_압축이_아주_잘_되어도_항목의_압축률이_0_1퍼센트_이상이면_글을_뽑는다() {
        byte[] docx = docx("<w:p><w:r><w:t>본문</w:t></w:r></w:p>");
        // 앞 10MB는 0x00이라 압축이 아주 잘 되고, 뒤 1MB는 무작위라 압축이 거의 안 된다. 항목의 압축률은 약 9%다
        byte[] emf = new byte[(int) (11 * MB)];
        byte[] random = new byte[(int) MB];
        new Random(1).nextBytes(random);
        System.arraycopy(random, 0, emf, (int) (10 * MB), random.length);
        byte[] content = withEmfs(docx, zip -> zip.write(emf));

        String text = docxExtractor.extract(content);

        assertThat(text).isEqualTo("본문");
    }

    private static byte[] withEmf(byte[] docx, long size, int markEvery) {
        return withEmfs(docx, markEvery, size);
    }

    /**
     * docx에 크기가 sizes인 EMF 그림 항목들을 더한다. 항목은 0x00으로 채우고 markEvery 바이트마다 값을 바꾼 바이트를 하나 넣는다. 모두 0x00이면 deflate의
     * 압축률이 0.1% 아래로, 바꾼 바이트를 넣으면 그 위로 간다.
     */
    private static byte[] withEmfs(byte[] docx, int markEvery, long... sizes) {
        EmfWriter[] writers = Arrays.stream(sizes)
            .mapToObj(size -> (EmfWriter) zip -> writePattern(zip, size, markEvery))
            .toArray(EmfWriter[]::new);
        return withEmfs(docx, writers);
    }

    /** docx에 EMF 그림 항목들을 더한다. 항목마다 writer가 내용을 쓴다. */
    private static byte[] withEmfs(byte[] docx, EmfWriter... writers) {
        try {
            var out = new ByteArrayOutputStream();
            try (var in = new ZipInputStream(new ByteArrayInputStream(docx)); var zip = new ZipOutputStream(out)) {
                for (var entry = in.getNextEntry(); entry != null; entry = in.getNextEntry()) {
                    zip.putNextEntry(new ZipEntry(entry.getName()));
                    if (entry.getName().equals("[Content_Types].xml")) {
                        String contentTypes = new String(in.readAllBytes(), StandardCharsets.UTF_8)
                            .replace("<Default ", "<Default Extension=\"emf\" ContentType=\"image/x-emf\"/><Default ");
                        zip.write(contentTypes.getBytes(StandardCharsets.UTF_8));
                    } else {
                        in.transferTo(zip);
                    }
                    zip.closeEntry();
                }
                for (int i = 0; i < writers.length; i++) {
                    zip.putNextEntry(new ZipEntry("word/media/image" + (i + 1) + ".emf"));
                    writers[i].write(zip);
                    zip.closeEntry();
                }
            }
            return out.toByteArray();
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    /** zip의 앞에 단일 조각 분할 표시(`PK00`)를 붙인다. zip을 읽는 프로그램에 따라 이 표시를 건너뛰고 읽는다. */
    private static byte[] withSplitMarker(byte[] docx) {
        byte[] marked = new byte[docx.length + 4];
        marked[0] = 'P';
        marked[1] = 'K';
        marked[2] = '0';
        marked[3] = '0';
        System.arraycopy(docx, 0, marked, 4, docx.length);
        return marked;
    }

    @FunctionalInterface
    private interface EmfWriter {

        void write(OutputStream out) throws IOException;

    }

    /** docx(zip) 안 항목들의 풀린 크기의 합계 */
    private static long unpackedSize(byte[] docx) {
        try (var in = new ZipInputStream(new ByteArrayInputStream(docx))) {
            long total = 0;
            for (var entry = in.getNextEntry(); entry != null; entry = in.getNextEntry()) {
                total += in.transferTo(OutputStream.nullOutputStream());
            }
            return total;
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    /** 항목을 deflate로 압축한 크기 ÷ 풀린 크기 */
    private static double compressionRatio(long size, int markEvery) {
        var counter = new CountingOutputStream();
        try (var deflater = new DeflaterOutputStream(counter)) {
            writePattern(deflater, size, markEvery);
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
        return (double) counter.count / size;
    }

    private static void writePattern(OutputStream out, long size, int markEvery) throws IOException {
        byte[] chunk = new byte[(int) MB];
        if (markEvery != NO_MARK) {
            for (int i = 0; i < chunk.length; i += markEvery) {
                chunk[i] = (byte) (i / markEvery);
            }
        }
        for (long written = 0; written < size; written += chunk.length) {
            out.write(chunk, 0, (int) Math.min(chunk.length, size - written));
        }
    }

    private static final class CountingOutputStream extends OutputStream {

        private long count;

        @Override
        public void write(int b) {
            count++;
        }

        @Override
        public void write(byte[] b, int off, int len) {
            count += len;
        }

    }

    /** docx(zip)의 항목을 그대로 옮기되 이름이 entryName인 항목은 뺀다. */
    private static byte[] withoutEntry(byte[] docx, String entryName) {
        try {
            var out = new ByteArrayOutputStream();
            try (var in = new ZipInputStream(new ByteArrayInputStream(docx)); var zip = new ZipOutputStream(out)) {
                for (var entry = in.getNextEntry(); entry != null; entry = in.getNextEntry()) {
                    if (!entry.getName().equals(entryName)) {
                        zip.putNextEntry(new ZipEntry(entry.getName()));
                        in.transferTo(zip);
                        zip.closeEntry();
                    }
                }
            }
            return out.toByteArray();
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    /** docx(zip)의 항목을 그대로 옮기되 이름이 entryName인 항목의 글에서 target을 모두 replacement로 바꾼다. */
    private static byte[] replacedInEntry(byte[] docx, String entryName, String target, String replacement) {
        try {
            var out = new ByteArrayOutputStream();
            try (var in = new ZipInputStream(new ByteArrayInputStream(docx)); var zip = new ZipOutputStream(out)) {
                for (var entry = in.getNextEntry(); entry != null; entry = in.getNextEntry()) {
                    byte[] data = in.readAllBytes();
                    if (entry.getName().equals(entryName)) {
                        String text = new String(data, StandardCharsets.UTF_8);
                        assertThat(text).contains(target);
                        data = text.replace(target, replacement).getBytes(StandardCharsets.UTF_8);
                    }
                    zip.putNextEntry(new ZipEntry(entry.getName()));
                    zip.write(data);
                    zip.closeEntry();
                }
            }
            return out.toByteArray();
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    /** Word의 암호 걸기와 같은 방식(agile)으로 docx를 암호화한다. */
    private static byte[] encrypt(byte[] docx) {
        try (var fileSystem = new POIFSFileSystem()) {
            var encryptor = new EncryptionInfo(EncryptionMode.agile).getEncryptor();
            encryptor.confirmPassword("암호");
            try (var stream = encryptor.getDataStream(fileSystem)) {
                stream.write(docx);
            }
            var out = new ByteArrayOutputStream();
            fileSystem.writeFilesystem(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException(ex);
        }
    }

    /** POI로 빈 docx를 만들고 본문을 XML 조각으로 바꿔 넣는다. */
    private byte[] docx(String bodyXml) {
        return docx(document -> bodyXml);
    }

    /** 본문 밖의 부분(머리글, 각주 등)을 POI로 만든 뒤, 돌려받은 XML 조각으로 본문을 바꿔 넣는다. */
    private byte[] docx(Function<XWPFDocument, String> partsAndBody) {
        try (var document = new XWPFDocument()) {
            String bodyXml = partsAndBody.apply(document);
            document.getDocument().setBody(CTBody.Factory.parse(fragment(bodyXml)));
            return write(document);
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        } catch (XmlException ex) {
            throw new IllegalArgumentException(ex);
        }
    }

    /** 본문과 번호 정의(numbering.xml의 내용)로 docx를 만든다. */
    private byte[] docx(String numberingXml, String bodyXml) {
        return docx(document -> {
            addNumbering(document, numberingXml);
            return bodyXml;
        });
    }

    private void addNumbering(XWPFDocument document, String numberingXml) {
        try {
            var parsed = CTNumbering.Factory.parse(fragment(numberingXml));
            var numbering = document.createNumbering();
            for (var abstractNum : parsed.getAbstractNumArray()) {
                numbering.addAbstractNum(new XWPFAbstractNum(abstractNum));
            }
            for (var num : parsed.getNumArray()) {
                numbering.addNum(new XWPFNum(num));
            }
        } catch (XmlException ex) {
            throw new IllegalArgumentException(ex);
        }
    }

    private void addStyles(XWPFDocument document, String stylesXml) {
        try {
            var styles = document.createStyles();
            for (var style : CTStyles.Factory.parse(fragment(stylesXml)).getStyleArray()) {
                styles.addStyle(new XWPFStyle(style));
            }
        } catch (XmlException ex) {
            throw new IllegalArgumentException(ex);
        }
    }

    private String abstractNum(int abstractNumId, String... levels) {
        return "<w:abstractNum w:abstractNumId=\"%d\">%s</w:abstractNum>"
            .formatted(abstractNumId, String.join("", levels));
    }

    private String lvl(int ilvl, int start, String numFmt, String lvlText) {
        return """
            <w:lvl w:ilvl="%d"><w:start w:val="%d"/><w:numFmt w:val="%s"/><w:lvlText w:val="%s"/></w:lvl>
            """.formatted(ilvl, start, numFmt, lvlText);
    }

    private String num(int numId, int abstractNumId) {
        return "<w:num w:numId=\"%d\"><w:abstractNumId w:val=\"%d\"/></w:num>".formatted(numId, abstractNumId);
    }

    private String numbered(int numId, int ilvl, String text) {
        return """
            <w:p><w:pPr><w:numPr><w:ilvl w:val="%d"/><w:numId w:val="%d"/></w:numPr></w:pPr><w:r><w:t>%s</w:t></w:r></w:p>
            """
            .formatted(ilvl, numId, text);
    }

    /** XmlBeans는 xml-fragment 요소의 안을 그 타입의 내용으로 읽는다. */
    private String fragment(String xml) {
        return "<xml-fragment " + NAMESPACES + ">" + xml + "</xml-fragment>";
    }

    private byte[] write(XWPFDocument document) throws IOException {
        var out = new ByteArrayOutputStream();
        document.write(out);
        return out.toByteArray();
    }

}
