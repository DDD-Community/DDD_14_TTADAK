package com.ttadak.material.fixture;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.function.Consumer;
import java.util.zip.DeflaterOutputStream;
import org.apache.pdfbox.cos.COSArray;
import org.apache.pdfbox.cos.COSDictionary;
import org.apache.pdfbox.cos.COSFloat;
import org.apache.pdfbox.cos.COSInteger;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.cos.COSStream;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.PDResources;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.common.PDStream;
import org.apache.pdfbox.pdmodel.encryption.AccessPermission;
import org.apache.pdfbox.pdmodel.encryption.StandardProtectionPolicy;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.util.Matrix;

/**
 * 테스트의 PDF를 만든다. 글은 PDFBox의 기본 글꼴(Helvetica) 10pt로, 정한 위치에 그린다. 위치는 쪽의 왼쪽 위가 0이고 아래로 커진다. Helvetica의 `J`는
 * 10pt에서 폭이 5pt라 줄의 폭을 맞추기 쉽다.
 */
public final class PdfFixture {

    public static final float FONT_SIZE = 10;
    public static final float J_WIDTH = 5;
    // PDFBox가 Helvetica 10pt의 글자에 주는 높이
    public static final float TEXT_HEIGHT = 5.78f;

    private final List<Consumer<PageWriter>> pages = new ArrayList<>();
    private PDRectangle pageSize = PDRectangle.LETTER;
    private String userPassword;
    private boolean contentCopyForbidden;
    private Character mappedLetter;
    private int mappedCodePoint;
    private Long contentBytes;
    private boolean contentFilteredTwice;
    private Long fontBytes;
    private boolean fontInGraphicsState;
    private long type3Bytes;
    private Integer declaredPageCount;

    private PdfFixture() {
    }

    public static PdfFixture pdf() {
        return new PdfFixture();
    }

    public PdfFixture page(Consumer<PageWriter> page) {
        pages.add(page);
        return this;
    }

    /** 내용도 자원(`/Resources`)도 없는 빈 쪽을 더한다. */
    public PdfFixture pageWithoutResources() {
        pages.add(null);
        return this;
    }

    public PdfFixture pageSize(float width, float height) {
        this.pageSize = new PDRectangle(width, height);
        return this;
    }

    /** 여는 데 이 암호가 필요하다. */
    public PdfFixture userPassword(String userPassword) {
        this.userPassword = userPassword;
        return this;
    }

    /** 여는 데 암호가 필요 없고, 글 복사 권한만 막는다. */
    public PdfFixture contentCopyForbidden() {
        this.contentCopyForbidden = true;
        return this;
    }

    /** 이 글자는 PDF에서 대체 문자(U+FFFD)로 읽힌다. 글꼴의 ToUnicode가 그 글자를 U+FFFD에 잇는다. */
    public PdfFixture unreadableLetter(char letter) {
        this.mappedLetter = letter;
        this.mappedCodePoint = 0xFFFD;
        return this;
    }

    /** 이 글자는 PDF에서 NUL 문자(U+0000)로 읽힌다. 글꼴의 ToUnicode가 그 글자를 U+0000에 잇는다. */
    public PdfFixture nulLetter(char letter) {
        this.mappedLetter = letter;
        this.mappedCodePoint = 0x0000;
        return this;
    }

    /**
     * 쪽 내용, 폼, Type3 글꼴의 글자 그리기를 푼 크기의 합계를 이 값에 맞춘다. 모자란 만큼 공백으로 된 폼을 하나 만들어 모든 쪽의 자원에 넣는다. 폼은 그리지 않는다.
     */
    public PdfFixture contentBytes(long contentBytes) {
        this.contentBytes = contentBytes;
        return this;
    }

    /** {@link #contentBytes}의 폼을 Flate로 두 번 압축하고, 필터를 둘 단다. */
    public PdfFixture contentFilteredTwice() {
        this.contentFilteredTwice = true;
        return this;
    }

    /**
     * 이 크기의 글꼴 파일을 하나 넣는다. 글꼴 사전 둘이 이 파일을 함께 쓰고, 두 사전을 모든 쪽의 자원에 둔다. 글꼴 파일은 0으로 채우고, 글에는 쓰지 않는다.
     */
    public PdfFixture fontBytes(long fontBytes) {
        this.fontBytes = fontBytes;
        return this;
    }

    /** {@link #fontBytes}의 글꼴 사전을 쪽의 글꼴 자원이 아니라 그래픽 상태(ExtGState)의 글꼴로 둔다. */
    public PdfFixture fontInGraphicsState() {
        this.fontInGraphicsState = true;
        return this;
    }

    /** 쪽 트리에 적는 쪽 수({@code /Count})를 실제 쪽 수와 다른 이 값으로 적는다. 손상된 PDF의 한 꼴이다. */
    public PdfFixture declaredPageCount(int declaredPageCount) {
        this.declaredPageCount = declaredPageCount;
        return this;
    }

    public byte[] create() {
        try (PDDocument document = new PDDocument()) {
            PDType1Font font = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            mapLetter(document, font);
            for (Consumer<PageWriter> page : pages) {
                PDPage pdPage = new PDPage(pageSize);
                document.addPage(pdPage);
                if (page == null) {
                    continue;
                }
                try (PDPageContentStream stream = new PDPageContentStream(document, pdPage)) {
                    page.accept(new PageWriter(this, document, pdPage, stream, font, pageSize.getHeight()));
                }
            }
            addContentPadding(document);
            addFontPadding(document);
            protect(document);
            if (declaredPageCount != null) {
                document.getPages().getCOSObject().setInt(COSName.COUNT, declaredPageCount);
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            document.save(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    private void addContentPadding(PDDocument document) throws IOException {
        if (contentBytes == null) {
            return;
        }
        long current = type3Bytes;
        for (PDPage page : document.getPages()) {
            if (page.getCOSObject().getDictionaryObject(COSName.CONTENTS) instanceof COSStream contents) {
                current += decodedSize(contents);
            }
        }
        COSStream form = contentFilteredTwice
            ? twiceFilledStream(document, contentBytes - current, (byte) ' ')
            : filledStream(document, contentBytes - current, (byte) ' ');
        form.setItem(COSName.TYPE, COSName.XOBJECT);
        form.setItem(COSName.SUBTYPE, COSName.FORM);
        form.setItem(COSName.BBOX, new PDRectangle(1, 1).getCOSArray());
        for (PDPage page : document.getPages()) {
            resources(page, COSName.XOBJECT).setItem(COSName.getPDFName("Padding"), form);
        }
    }

    private void addFontPadding(PDDocument document) throws IOException {
        if (fontBytes == null) {
            return;
        }
        COSStream file = filledStream(document, fontBytes, (byte) 0);
        for (String name : List.of("Padding", "PaddingBold")) {
            COSDictionary descriptor = new COSDictionary();
            descriptor.setItem(COSName.TYPE, COSName.FONT_DESC);
            descriptor.setItem(COSName.FONT_NAME, COSName.getPDFName(name));
            descriptor.setInt(COSName.FLAGS, 32);
            descriptor.setItem(COSName.FONT_FILE2, file);
            COSDictionary paddingFont = new COSDictionary();
            paddingFont.setItem(COSName.TYPE, COSName.FONT);
            paddingFont.setItem(COSName.SUBTYPE, COSName.TRUE_TYPE);
            paddingFont.setItem(COSName.BASE_FONT, COSName.getPDFName(name));
            paddingFont.setItem(COSName.FONT_DESC, descriptor);
            for (PDPage page : document.getPages()) {
                if (fontInGraphicsState) {
                    COSDictionary graphicsState = new COSDictionary();
                    graphicsState.setItem(COSName.TYPE, COSName.EXT_G_STATE);
                    graphicsState.setItem(COSName.FONT, new COSArray(List.of(paddingFont, COSInteger.get(10))));
                    resources(page, COSName.EXT_G_STATE).setItem(COSName.getPDFName(name), graphicsState);
                } else {
                    resources(page, COSName.FONT).setItem(COSName.getPDFName(name), paddingFont);
                }
            }
        }
    }

    private static COSDictionary resources(PDPage page, COSName kind) {
        if (page.getResources() == null) {
            page.setResources(new PDResources());
        }
        COSDictionary resources = page.getResources().getCOSObject();
        COSDictionary named = resources.getCOSDictionary(kind);
        if (named == null) {
            named = new COSDictionary();
            resources.setItem(kind, named);
        }
        return named;
    }

    /** 풀면 {@code size}바이트가 {@code filler}로 찬 스트림이다. 아주 큰 크기도 메모리에 모으지 않고 조금씩 압축해 쓴다. */
    private static COSStream filledStream(PDDocument document, long size, byte filler) throws IOException {
        COSStream stream = document.getDocument().createCOSStream();
        byte[] chunk = new byte[1024 * 1024];
        java.util.Arrays.fill(chunk, filler);
        try (OutputStream out = new DeflaterOutputStream(stream.createRawOutputStream())) {
            for (long written = 0; written < size; written += chunk.length) {
                out.write(chunk, 0, (int) Math.min(chunk.length, size - written));
            }
        }
        stream.setItem(COSName.FILTER, COSName.FLATE_DECODE);
        return stream;
    }

    /** {@link #filledStream}과 같으나 Flate로 두 번 압축해, 풀 때 필터 둘을 차례로 지난다. */
    private static COSStream twiceFilledStream(PDDocument document, long size, byte filler) throws IOException {
        COSStream stream = document.getDocument().createCOSStream();
        byte[] chunk = new byte[1024 * 1024];
        java.util.Arrays.fill(chunk, filler);
        try (OutputStream out = new DeflaterOutputStream(new DeflaterOutputStream(stream.createRawOutputStream()))) {
            for (long written = 0; written < size; written += chunk.length) {
                out.write(chunk, 0, (int) Math.min(chunk.length, size - written));
            }
        }
        stream.setItem(COSName.FILTER, new COSArray(List.of(COSName.FLATE_DECODE, COSName.FLATE_DECODE)));
        return stream;
    }

    private static long decodedSize(COSStream stream) throws IOException {
        try (InputStream in = stream.createInputStream()) {
            return in.transferTo(OutputStream.nullOutputStream());
        }
    }

    private void mapLetter(PDDocument document, PDType1Font font) throws IOException {
        if (mappedLetter == null) {
            return;
        }
        String cmap = """
            /CIDInit /ProcSet findresource begin 12 dict begin begincmap
            /CMapName /Unreadable def
            1 begincodespacerange <00> <FF> endcodespacerange
            1 beginbfchar <%02X> <%04X> endbfchar
            endcmap CMapName currentdict /CMap defineresource pop end end
            """.formatted((int) mappedLetter, mappedCodePoint);
        PDStream toUnicode = new PDStream(document);
        try (OutputStream out = toUnicode.createOutputStream()) {
            out.write(cmap.getBytes(StandardCharsets.US_ASCII));
        }
        font.getCOSObject().setItem(COSName.TO_UNICODE, toUnicode);
    }

    private void protect(PDDocument document) throws IOException {
        if (userPassword == null && !contentCopyForbidden) {
            return;
        }
        AccessPermission permission = new AccessPermission();
        permission.setCanExtractContent(!contentCopyForbidden);
        StandardProtectionPolicy policy = new StandardProtectionPolicy(
            "owner",
            userPassword == null ? "" : userPassword,
            permission
        );
        document.protect(policy);
    }

    public static final class PageWriter {

        private final PdfFixture fixture;
        private final PDDocument document;
        private final PDPage page;
        private final PDPageContentStream stream;
        private final PDType1Font font;
        private final float pageHeight;

        private PageWriter(
            PdfFixture fixture,
            PDDocument document,
            PDPage page,
            PDPageContentStream stream,
            PDType1Font font,
            float pageHeight
        ) {
            this.fixture = fixture;
            this.document = document;
            this.page = page;
            this.stream = stream;
            this.font = font;
            this.pageHeight = pageHeight;
        }

        /** 글을 왼쪽 끝 {@code x}, 위에서 {@code top}의 기준선에 그린다. */
        public PageWriter text(float x, float top, String text) {
            try {
                stream.beginText();
                stream.setFont(font, FONT_SIZE);
                stream.newLineAtOffset(x, pageHeight - top);
                stream.showText(text);
                stream.endText();
                return this;
            } catch (IOException ex) {
                throw new UncheckedIOException(ex);
            }
        }

        /**
         * 쓰지 않는 Type0 글꼴을 이 쪽의 자원에 넣고, 그 글꼴의 보조 스트림 하나({@code key})를 풀면 {@code size}바이트(공백)로 채운다. ToUnicode와 Encoding은
         * 글꼴 사전에, CIDToGIDMap은 자식 글꼴에 둔다.
         */
        public PageWriter fontAuxiliary(COSName key, long size) {
            try {
                COSDictionary descendant = new COSDictionary();
                descendant.setItem(COSName.TYPE, COSName.FONT);
                descendant.setItem(COSName.SUBTYPE, COSName.CID_FONT_TYPE2);
                descendant.setItem(COSName.BASE_FONT, COSName.getPDFName("Auxiliary"));
                COSDictionary font = new COSDictionary();
                font.setItem(COSName.TYPE, COSName.FONT);
                font.setItem(COSName.SUBTYPE, COSName.TYPE0);
                font.setItem(COSName.BASE_FONT, COSName.getPDFName("Auxiliary"));
                font.setItem(COSName.ENCODING, COSName.IDENTITY_H);
                font.setItem(COSName.DESCENDANT_FONTS, new COSArray(List.of(descendant)));
                COSStream stream = filledStream(document, size, (byte) ' ');
                if (COSName.CID_TO_GID_MAP.equals(key)) {
                    descendant.setItem(key, stream);
                } else {
                    font.setItem(key, stream);
                }
                resources(page, COSName.FONT).setItem(COSName.getPDFName("Auxiliary"), font);
                return this;
            } catch (IOException ex) {
                throw new UncheckedIOException(ex);
            }
        }

        /** 폼 안에 폼을 {@code depth}번 겹쳐 이 쪽의 자원에 넣는다. 쪽에는 그리지 않는다. */
        public PageWriter nestedForms(int depth) {
            // 바깥 폼부터 붙인다. 안쪽부터 붙이면 PDFBox가 붙일 때마다 자식을 재귀로 따라가 스택이 넘친다
            COSDictionary holder = resources(page, COSName.XOBJECT);
            COSName name = COSName.getPDFName("Nested");
            for (int level = 0; level < depth; level++) {
                COSStream form = document.getDocument().createCOSStream();
                form.setItem(COSName.TYPE, COSName.XOBJECT);
                form.setItem(COSName.SUBTYPE, COSName.FORM);
                form.setItem(COSName.BBOX, new PDRectangle(1, 1).getCOSArray());
                holder.setItem(name, form);
                COSDictionary resources = new COSDictionary();
                form.setItem(COSName.RESOURCES, resources);
                holder = new COSDictionary();
                resources.setItem(COSName.XOBJECT, holder);
                name = COSName.getPDFName("Inner");
            }
            return this;
        }

        /** 풀면 {@code size}바이트인 ICC 색 프로필을 이 쪽의 색 공간으로 두고, 쪽의 맨 앞에서 그 색 공간을 고른다. */
        public PageWriter iccColorSpace(long size) {
            try {
                COSStream profile = filledStream(document, size, (byte) 0);
                profile.setInt(COSName.N, 3);
                resources(page, COSName.COLORSPACE)
                    .setItem(COSName.getPDFName("Icc"), new COSArray(List.of(COSName.ICCBASED, profile)));
                COSStream choose = document.getDocument().createCOSStream();
                try (OutputStream out = choose.createRawOutputStream()) {
                    out.write("/Icc cs 0 0 0 scn\n".getBytes(StandardCharsets.US_ASCII));
                }
                // 이 쪽에 쓰고 있는 내용 스트림 앞에 색을 고르는 스트림을 둔다
                COSStream drawing = (COSStream) page.getCOSObject().getDictionaryObject(COSName.CONTENTS);
                page.getCOSObject().setItem(COSName.CONTENTS, new COSArray(List.of(choose, drawing)));
                return this;
            } catch (IOException ex) {
                throw new UncheckedIOException(ex);
            }
        }

        /** 변환 행렬을 두 번 크게 곱해, 쪽을 읽을 때 좌표가 무한대가 되게 한다. 손상된 쪽의 한 꼴이다. */
        public PageWriter overflowingTransform() {
            try {
                stream.transform(new Matrix(1e38f, 0, 0, 1e38f, 0, 0));
                stream.transform(new Matrix(1e38f, 0, 0, 1e38f, 0, 0));
                return this;
            } catch (IOException ex) {
                throw new UncheckedIOException(ex);
            }
        }

        /** 글자 하나의 그리기가 풀면 {@code size}바이트(공백)인 Type3 글꼴을 이 쪽의 자원에 넣는다. 글에는 쓰지 않는다. */
        public PageWriter type3Glyph(long size) {
            try {
                COSDictionary charProcs = new COSDictionary();
                charProcs.setItem(COSName.getPDFName("a"), filledStream(document, size, (byte) ' '));
                COSDictionary encoding = new COSDictionary();
                encoding.setItem(COSName.TYPE, COSName.ENCODING);
                encoding
                    .setItem(COSName.DIFFERENCES, new COSArray(List.of(COSInteger.get('a'), COSName.getPDFName("a"))));
                COSDictionary type3 = new COSDictionary();
                type3.setItem(COSName.TYPE, COSName.FONT);
                type3.setItem(COSName.SUBTYPE, COSName.TYPE3);
                type3.setItem(COSName.FONT_BBOX, new PDRectangle(1, 1).getCOSArray());
                type3.setItem(
                    COSName.FONT_MATRIX,
                    new COSArray(
                        List.of(
                            new COSFloat(0.001f),
                            COSInteger.ZERO,
                            COSInteger.ZERO,
                            new COSFloat(0.001f),
                            COSInteger.ZERO,
                            COSInteger.ZERO
                        )
                    )
                );
                type3.setItem(COSName.CHAR_PROCS, charProcs);
                type3.setItem(COSName.ENCODING, encoding);
                type3.setInt(COSName.FIRST_CHAR, 'a');
                type3.setInt(COSName.LAST_CHAR, 'a');
                type3.setItem(COSName.WIDTHS, new COSArray(List.of(COSInteger.ZERO)));
                resources(page, COSName.FONT).setItem(COSName.getPDFName("Glyph"), type3);
                fixture.type3Bytes += size;
                return this;
            } catch (IOException ex) {
                throw new UncheckedIOException(ex);
            }
        }

        /** PDFBox가 모르는 필터라 풀지 못하는 폼을 이 쪽의 자원에 넣는다. 쪽에는 그리지 않는다. */
        public PageWriter unusedUndecodableForm() {
            try {
                COSStream form = document.getDocument().createCOSStream();
                try (OutputStream out = form.createRawOutputStream()) {
                    out.write("0 0 m 1 1 l S".getBytes(StandardCharsets.US_ASCII));
                }
                form.setItem(COSName.FILTER, COSName.getPDFName("UnknownDecode"));
                form.setItem(COSName.TYPE, COSName.XOBJECT);
                form.setItem(COSName.SUBTYPE, COSName.FORM);
                form.setItem(COSName.BBOX, new PDRectangle(1, 1).getCOSArray());
                resources(page, COSName.XOBJECT).setItem(COSName.getPDFName("Broken"), form);
                return this;
            } catch (IOException ex) {
                throw new UncheckedIOException(ex);
            }
        }

        /**
         * 인라인 그림(`BI … ID … EI`)을 왼쪽 위 ({@code x}, {@code top})에서 폭 {@code width}, 높이 {@code height}로 그린다. 그림의 데이터는 풀면
         * {@code decodedSize}바이트(0)다. Flate로 압축한 뒤 ASCIIHex로 적어, 데이터에 `EI`가 끼지 않는다. 이 쪽의 내용 스트림 뒤에 스트림 하나로 붙인다.
         */
        public PageWriter inlineImage(float x, float top, float width, float height, long decodedSize) {
            try {
                ByteArrayOutputStream deflated = new ByteArrayOutputStream();
                byte[] chunk = new byte[1024 * 1024];
                try (OutputStream out = new DeflaterOutputStream(deflated)) {
                    for (long written = 0; written < decodedSize; written += chunk.length) {
                        out.write(chunk, 0, (int) Math.min(chunk.length, decodedSize - written));
                    }
                }
                COSStream inline = document.getDocument().createCOSStream();
                try (OutputStream out = inline.createRawOutputStream()) {
                    String head = "q %s 0 0 %s %s %s cm\nBI /W %d /H 1 /BPC 8 /CS /G /F [/AHx /Fl] ID\n"
                        .formatted(width, height, x, pageHeight - top - height, decodedSize);
                    out.write(head.getBytes(StandardCharsets.US_ASCII));
                    out.write(
                        HexFormat.of()
                            .withUpperCase()
                            .formatHex(deflated.toByteArray())
                            .getBytes(StandardCharsets.US_ASCII)
                    );
                    out.write(">\nEI\nQ\n".getBytes(StandardCharsets.US_ASCII));
                }
                COSStream drawing = (COSStream) page.getCOSObject().getDictionaryObject(COSName.CONTENTS);
                page.getCOSObject().setItem(COSName.CONTENTS, new COSArray(List.of(drawing, inline)));
                return this;
            } catch (IOException ex) {
                throw new UncheckedIOException(ex);
            }
        }

        /** 데이터가 없는 인라인 그림(`BI … ID EI`)을 왼쪽 위 ({@code x}, {@code top})에서 폭 {@code width}, 높이 {@code height}로 그린다. */
        public PageWriter emptyInlineImage(float x, float top, float width, float height) {
            try {
                COSStream inline = document.getDocument().createCOSStream();
                try (OutputStream out = inline.createRawOutputStream()) {
                    String drawing = "q %s 0 0 %s %s %s cm\nBI /W 1 /H 1 /BPC 8 /CS /G ID EI\nQ\n"
                        .formatted(width, height, x, pageHeight - top - height);
                    out.write(drawing.getBytes(StandardCharsets.US_ASCII));
                }
                COSStream drawing = (COSStream) page.getCOSObject().getDictionaryObject(COSName.CONTENTS);
                page.getCOSObject().setItem(COSName.CONTENTS, new COSArray(List.of(drawing, inline)));
                return this;
            } catch (IOException ex) {
                throw new UncheckedIOException(ex);
            }
        }

        /** 그림을 왼쪽 위 ({@code x}, {@code top})에서 폭 {@code width}, 높이 {@code height}로 그린다. */
        public PageWriter image(float x, float top, float width, float height) {
            try {
                PDImageXObject image = LosslessFactory
                    .createFromImage(document, new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB));
                stream.drawImage(image, x, pageHeight - top - height, width, height);
                return this;
            } catch (IOException ex) {
                throw new UncheckedIOException(ex);
            }
        }

    }

}
