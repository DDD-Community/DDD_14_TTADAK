package com.ttadak.material.implement;

import com.ttadak.material.domain.FileFormat;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveInputStream;
import org.apache.poi.UnsupportedFileFormatException;
import org.apache.poi.ooxml.POIXMLException;
import org.apache.poi.openxml4j.util.ZipArchiveFakeEntry;
import org.apache.poi.openxml4j.util.ZipSecureFile;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Component;
import org.w3c.dom.Node;

/**
 * docx의 본문에서 문단과 표를 파일 안의 순서대로 뽑는다. 문단 하나와 표의 행 하나가 한 줄이다. 머리글, 바닥글, 각주, 미주, 메모는 본문 밖에 있어
 * 읽지 않는다. 자동 번호는 파일의 글이 아니라 번호 정의에만 있어 {@link DocxNumbering}이 만들어 문단 앞에 붙인다.
 */
@Component
public class DocxExtractor implements FileTextExtractor {

    private static final String MC = "http://schemas.openxmlformats.org/markup-compatibility/2006";
    // 문단 안에서 읽지 않는 요소: 속성, 변경 추적에서 지우거나 옮겨 간 글, 그림·도형·텍스트 상자
    private static final Set<String> SKIPPED_IN_PARAGRAPH = Set
        .of("pPr", "rPr", "del", "moveFrom", "drawing", "pict", "object");
    private static final String CELL_SEPARATOR = " / ";
    // 항목마다 압축률(압축한 크기 ÷ 풀린 크기)의 하한과, 모든 항목의 풀린 크기 합계의 상한. 어기면 열지 않는다 (55 AC-13·14·16·17)
    private static final double MIN_INFLATE_RATIO = 0.001;
    private static final long MAX_TOTAL_SIZE = 30L * 1024 * 1024;

    // POI의 전역 설정이라 이 클래스가 처음 쓰일 때 한 번 정한다.
    // - 압축률 검사는 끈다. POI는 읽는 도중의 압축률을 봐서, 항목 전체로는 기준을 통과하는 파일도 막는다. 압축률은 validateUnpackedSize가 본다
    // - 항목 하나는 합계를 넘을 수 없어, 항목의 한도와 항목을 메모리에 읽을 때의 한도(기본 1억 바이트)를 합계의 상한으로 맞춘다
    static {
        ZipSecureFile.setMinInflateRatio(0);
        ZipSecureFile.setMaxEntrySize(MAX_TOTAL_SIZE);
        ZipArchiveFakeEntry.setMaxEntrySize((int) MAX_TOTAL_SIZE);
    }

    @Override
    public Set<FileFormat> formats() {
        return Set.of(FileFormat.DOCX);
    }

    /**
     * 뽑은 글은 NFC로 맞춘다. 파일의 문제로 글을 뽑지 못하면 {@link UnextractableFileException}을 던진다. 실패 이유는 zip이
     * 아니거나, {@code word/document.xml}이 없거나, 손상됐거나, 암호가 걸렸으면 {@code EXTRACTION_FAILED}, 압축을 풀면 너무 커지거나
     * 번호 글자 하나가 100자를 넘으면 {@code CONTENT_TOO_LARGE}다.
     */
    @Override
    public String extract(byte[] content) {
        try (XWPFDocument document = open(content)) {
            DocxNumbering numbering = new DocxNumbering(document);
            List<String> lines = new ArrayList<>();
            readBlocks(document.getDocument().getBody().getDomNode(), numbering, lines);
            return Normalizer.normalize(String.join("\n", lines), Normalizer.Form.NFC);
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    /** 암호가 걸린 docx는 zip이 아닌 OLE2 파일이라 zip이 아닌 파일과 같이 실패한다. */
    private XWPFDocument open(byte[] content) {
        validateUnpackedSize(content);
        try {
            return new XWPFDocument(new ByteArrayInputStream(content));
        } catch (IOException | POIXMLException | UnsupportedFileFormatException ex) {
            throw UnextractableFileException.notReadable(ex);
        }
    }

    /**
     * POI는 항목을 모두 메모리에 풀어 두므로, 열기 전에 항목을 실제로 풀어 보며 항목마다 압축률과 모든 항목의 풀린 크기 합계를 센다. 풀린 바이트는 버린다. 항목의
     * 크기 정보는 파일이 속일 수 있어 믿지 않는다. POI와 같은 zip 읽기(commons-compress)를 써서 POI가 여는 항목을 빠짐없이 센다.
     */
    private void validateUnpackedSize(byte[] content) {
        byte[] buffer = new byte[8 * 1024];
        long total = 0;
        try (ZipArchiveInputStream zip = new ZipArchiveInputStream(new ByteArrayInputStream(content))) {
            for (ZipArchiveEntry entry = zip.getNextEntry(); entry != null; entry = zip.getNextEntry()) {
                long entrySize = 0;
                for (int read = zip.read(buffer); read != -1; read = zip.read(buffer)) {
                    entrySize += read;
                    total += read;
                    if (total > MAX_TOTAL_SIZE) {
                        throw UnextractableFileException.contentTooLarge(
                            "풀린 크기의 합계 초과 - entry=" + entry.getName()
                        );
                    }
                }
                // 항목을 끝까지 읽어야 압축한 크기를 안다
                if (entrySize > 0 && (double) zip.getCompressedCount() / entrySize < MIN_INFLATE_RATIO) {
                    throw UnextractableFileException.contentTooLarge(
                        "압축률 미만 - entry=" + entry.getName()
                    );
                }
            }
        } catch (IOException ex) {
            throw UnextractableFileException.notReadable(ex);
        }
    }

    private void readBlocks(Node parent, DocxNumbering numbering, List<String> lines) {
        for (Node child = parent.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (WordXml.is(child, "p")) {
                lines.add(numberedParagraphText(child, numbering));
            } else if (WordXml.is(child, "tbl")) {
                readTable(child, numbering, lines);
            } else if (WordXml.is(child, "sdt")) {
                WordXml.children(child, "sdtContent").forEach(content -> readBlocks(content, numbering, lines));
            } else if (WordXml.is(child, "customXml")) {
                readBlocks(child, numbering, lines);
            }
        }
    }

    /** 번호가 걸린 빈 문단은 수만 세고 번호 글자를 붙이지 않는다. */
    private String numberedParagraphText(Node paragraph, DocxNumbering numbering) {
        String label = numbering.next(paragraph);
        String text = paragraphText(paragraph);
        return label.isEmpty() || text.isBlank() ? text : label + " " + text;
    }

    /** 행마다 칸의 글을 ` / `로 잇는다. 칸 안의 표는 읽지 않는다. */
    private void readTable(Node table, DocxNumbering numbering, List<String> lines) {
        for (Node row : WordXml.contents(table, "tr")) {
            List<String> cells = WordXml.contents(row, "tc").stream().map(cell -> cellText(cell, numbering)).toList();
            lines.add(String.join(CELL_SEPARATOR, cells));
        }
    }

    /** 칸 안의 문단 여럿은 공백으로 잇는다. 칸 안 문단의 번호는 세기만 하고 붙이지 않는다. */
    private String cellText(Node cell, DocxNumbering numbering) {
        List<String> paragraphs = new ArrayList<>();
        for (Node paragraph : WordXml.contents(cell, "p")) {
            numbering.next(paragraph);
            paragraphs.add(paragraphText(paragraph));
        }
        return String.join(" ", paragraphs);
    }

    private String paragraphText(Node paragraph) {
        StringBuilder text = new StringBuilder();
        appendText(paragraph, text);
        return text.toString();
    }

    private void appendText(Node parent, StringBuilder text) {
        for (Node child = parent.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (child.getNodeType() == Node.TEXT_NODE) {
                if (WordXml.is(parent, "t")) {
                    text.append(child.getNodeValue());
                }
            } else if (WordXml.is(child, "tab")) {
                text.append('\t');
            } else if (WordXml.is(child, "br") || WordXml.is(child, "cr")) {
                // 문단 하나가 한 줄이라 문단 안의 줄바꿈은 공백으로 둔다
                text.append(' ');
            } else if (!isSkipped(child)) {
                appendText(child, text);
            }
        }
    }

    private boolean isSkipped(Node node) {
        boolean skippedWord = WordXml.W.equals(node.getNamespaceURI())
            && SKIPPED_IN_PARAGRAPH.contains(node.getLocalName());
        boolean alternateContent = MC.equals(node.getNamespaceURI()) && "AlternateContent".equals(node.getLocalName());
        return skippedWord || alternateContent;
    }

}
