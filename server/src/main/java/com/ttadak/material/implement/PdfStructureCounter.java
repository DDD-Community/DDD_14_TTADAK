package com.ttadak.material.implement;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.BitSet;
import java.util.List;
import java.util.Set;
import org.apache.pdfbox.cos.COSArray;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.cos.COSNumber;
import org.springframework.stereotype.Component;

/**
 * PDF를 열기 전에, PDFBox 3.0.8이 여는 단계와 객체를 찾는 단계에서 통째로 메모리에 푸는 스트림(구조 스트림)을 원본 바이트에서 찾아 풀린 크기를 센다
 * (159 AC-1~8). 합계가 10MB를 넘으면 {@code CONTENT_TOO_LARGE}로 실패한다. PDFBox가 스트림을 고를 때 사전의 키를 확인하기 전에 풀기 때문에, 사전의
 * {@code /Type}과 상관없이 고른다. 구조 스트림은 아래 셋이다.
 * <ul>
 * <li>① {@code startxref}, {@code /Prev}, {@code /XRefStm}의 값이 가리키는 위치의 객체
 * <li>② ①과 ③의 xref 스트림에서 압축 객체(종류 2)를 담는다고 적힌 번호의 객체
 * <li>③ {@code /ObjStm}이나 {@code /XRef} 글자마다, PDFBox 3.0.8의 복구처럼 그 글자에서 거꾸로 찾아 처음 만나는 객체 하나
 * </ul>
 */
@Component
class PdfStructureCounter {

    // 이 PC의 실제 PDF 1,938개에서 합계의 최대는 7.56MB다 (2026-12-11 사용자 결정)
    private static final long MAX_STRUCTURE_SIZE = 10L * 1024 * 1024;
    private static final int COMPRESSED_ENTRY = 2;
    // 약어도 PDFBox가 같은 필터로 푼다
    private static final Set<COSName> IMAGE_FILTERS = Set.of(
        COSName.DCT_DECODE,
        COSName.DCT_DECODE_ABBREVIATION,
        COSName.JPX_DECODE,
        COSName.JBIG2_DECODE,
        COSName.CCITTFAX_DECODE,
        COSName.CCITTFAX_DECODE_ABBREVIATION
    );

    void validate(byte[] content) {
        try (PdfRawFile file = new PdfRawFile(content)) {
            Tally tally = new Tally(file, content.length);
            for (String keyword : List.of("startxref", "/Prev", "/XRefStm")) {
                tally.addXrefCandidates(file.objectsAtOffsetsAfter(keyword));
            }
            for (String marker : List.of("/ObjStm", "/XRef")) {
                tally.addXrefCandidates(file.objectsFoundBefore(marker));
            }
            tally.addObjectStreams();
        }
    }

    /** PDF 하나를 세는 동안의 합계와, 이미 센 객체와, ②로 셀 객체. 객체는 위치로 가리킨다. */
    private static final class Tally {

        private final PdfRawFile file;
        private final PdfDecodedSize size = new PdfDecodedSize("구조 스트림", MAX_STRUCTURE_SIZE);
        private final BitSet counted;
        private final BitSet objectStreams;

        private Tally(PdfRawFile file, int length) {
            this.file = file;
            this.counted = new BitSet(length);
            this.objectStreams = new BitSet(length);
        }

        /** ①과 ③의 객체를 센다. xref 스트림이면 압축 객체를 담는 객체를 ②로 모은다. */
        private void addXrefCandidates(List<Integer> starts) {
            for (int start : starts) {
                if (counted.get(start)) {
                    continue;
                }
                counted.set(start);
                file.streamAt(start).ifPresent(stream -> {
                    if (!(stream.dictionary().getDictionaryObject(COSName.W) instanceof COSArray widths)) {
                        add(stream, OutputStream.nullOutputStream());
                        return;
                    }
                    ByteArrayOutputStream entries = new ByteArrayOutputStream();
                    add(stream, entries);
                    collectObjectStreams(widths, entries.toByteArray());
                });
            }
        }

        /** PDFBox처럼 항목을 {@code /W}의 폭으로 나눠 읽는다. 첫 칸의 폭이 0이면 종류는 1이다. */
        private void collectObjectStreams(COSArray widths, byte[] entries) {
            if (widths.size() < 3) {
                return;
            }
            int[] width = new int[3];
            for (int index = 0; index < 3; index++) {
                if (!(widths.getObject(index) instanceof COSNumber value) || value.intValue() < 0
                    || value.intValue() > 8) {
                    return;
                }
                width[index] = value.intValue();
            }
            int entryWidth = width[0] + width[1] + width[2];
            if (entryWidth == 0) {
                return;
            }
            for (int entry = 0; entry + entryWidth <= entries.length; entry += entryWidth) {
                long type = width[0] == 0 ? 1 : readNumber(entries, entry, width[0]);
                if (type == COMPRESSED_ENTRY) {
                    long number = readNumber(entries, entry + width[0], width[1]);
                    file.objectsNumbered(number).forEach(objectStreams::set);
                }
            }
        }

        /** ②의 객체를 센다. */
        private void addObjectStreams() {
            for (int start = objectStreams.nextSetBit(0); start >= 0; start = objectStreams.nextSetBit(start + 1)) {
                if (!counted.get(start)) {
                    counted.set(start);
                    file.streamAt(start).ifPresent(stream -> add(stream, OutputStream.nullOutputStream()));
                }
            }
        }

        /**
         * 스트림을 풀어 합계에 더한다. 그림 압축 필터가 있으면 {@code EXTRACTION_FAILED}로 실패한다. PDFBox는 그림 압축을 통째로 메모리에 풀어 그림으로
         * 만들고, 그 크기는 풀기 전에 알 수 없다.
         */
        private void add(PdfRawFile.RawStream stream, OutputStream copy) {
            if (PdfDecodedSize.filters(stream.dictionary()).stream().anyMatch(IMAGE_FILTERS::contains)) {
                throw UnextractableFileException.notReadable("PDF 구조 스트림에 그림 압축 필터");
            }
            size.add(stream.dictionary(), file.data(stream), copy);
        }

        private static long readNumber(byte[] bytes, int from, int width) {
            long number = 0;
            for (int index = from; index < from + width; index++) {
                number = number << 8 | (bytes[index] & 0xFF);
            }
            return number;
        }

    }

}
