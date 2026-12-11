package com.ttadak.material.implement;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import org.apache.pdfbox.cos.COSArray;
import org.apache.pdfbox.cos.COSBase;
import org.apache.pdfbox.cos.COSDictionary;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.cos.COSStream;
import org.apache.pdfbox.filter.FilterFactory;
import org.apache.pdfbox.io.RandomAccessInputStream;
import org.apache.pdfbox.io.RandomAccessOutputStream;
import org.apache.pdfbox.io.RandomAccessReadWriteBuffer;

/** PDF 스트림을 푼 크기의 합계 하나와 그 한도. 한도를 넘는 순간 푸는 것을 멈추고 {@code CONTENT_TOO_LARGE}로 실패한다. */
final class PdfDecodedSize {

    // 중간 결과를 담는 조각의 크기. 남는 자리는 조각 하나보다 작다
    private static final int INTERMEDIATE_CHUNK_SIZE = 64 * 1024;

    private final String kind;
    private final long limit;
    private long used;

    PdfDecodedSize(String kind, long limit) {
        this.kind = kind;
        this.limit = limit;
    }

    void add(COSStream stream) {
        try (InputStream raw = stream.createRawInputStream()) {
            add(stream, raw, OutputStream.nullOutputStream());
        } catch (IOException ex) {
            // 원본을 읽지 못한 스트림은 세지 않는다. 그 스트림을 글 뽑기가 쓰면 쪽을 읽는 단계가 손상으로 판정한다 (56 AC-12)
        }
    }

    /**
     * 압축된 원본 {@code raw}를 스트림 사전 {@code dictionary}의 필터로 풀며 크기를 합계에 더하고, 푼 바이트를 {@code copy}에도 쓴다. PDFBox의
     * {@link COSStream#createInputStream()}은 통째로 메모리에 푼 뒤 돌려주므로, 원본을 필터로 풀어 세는 출력에 바로 흘린다. 필터가 여럿이면 중간 결과는
     * 남은 한도까지만 담는다. 그래서 중간 결과가 남은 한도를 넘는 스트림은 다 푼 크기가 한도 안이어도 너무 크다. 중간 결과를 메모리에 담아야 다음 필터로 풀 수
     * 있기 때문이다. 중간 결과는 조각으로 나눠 담아, 커질 때 배열을 늘려 옮기거나 읽을 때 복사하지 않는다.
     */
    void add(COSDictionary dictionary, InputStream raw, OutputStream copy) {
        List<COSName> filters = filters(dictionary);
        long remaining = limit - used;
        LimitedOutputStream counted = new LimitedOutputStream(remaining, copy);
        try {
            InputStream encoded = raw;
            for (int index = 0; index < filters.size() - 1; index++) {
                RandomAccessReadWriteBuffer decoded = new RandomAccessReadWriteBuffer(INTERMEDIATE_CHUNK_SIZE);
                LimitedOutputStream kept = new LimitedOutputStream(remaining, new RandomAccessOutputStream(decoded));
                FilterFactory.INSTANCE.getFilter(filters.get(index)).decode(encoded, kept, dictionary, index);
                decoded.seek(0);
                encoded = new RandomAccessInputStream(decoded);
            }
            if (filters.isEmpty()) {
                encoded.transferTo(counted);
            } else {
                int last = filters.size() - 1;
                FilterFactory.INSTANCE.getFilter(filters.get(last)).decode(encoded, counted, dictionary, last);
            }
        } catch (IOException ex) {
            // 풀지 못한 스트림은 거기까지 푼 크기만 센다. 그 스트림을 글 뽑기가 쓰면 쪽을 읽는 단계가 손상으로 판정한다 (56 AC-12)
        }
        used += counted.size;
    }

    /** 스트림의 필터는 이름 하나이거나 이름의 배열이다. */
    static List<COSName> filters(COSDictionary dictionary) {
        COSBase filters = dictionary.getDictionaryObject(COSName.FILTER);
        if (filters instanceof COSName name) {
            return List.of(name);
        }
        List<COSName> names = new ArrayList<>();
        if (filters instanceof COSArray array) {
            for (int index = 0; index < array.size(); index++) {
                if (array.getObject(index) instanceof COSName name) {
                    names.add(name);
                }
            }
        }
        return names;
    }

    /** 쓴 바이트를 세다가 {@code limit}을 넘는 순간 {@code CONTENT_TOO_LARGE}로 실패한다. 센 바이트는 {@code target}에 넘긴다. */
    private final class LimitedOutputStream extends OutputStream {

        private final long limit;
        private final OutputStream target;
        private long size;

        private LimitedOutputStream(long limit, OutputStream target) {
            this.limit = limit;
            this.target = target;
        }

        @Override
        public void write(int value) throws IOException {
            count(1);
            target.write(value);
        }

        @Override
        public void write(byte[] bytes, int offset, int length) throws IOException {
            count(length);
            target.write(bytes, offset, length);
        }

        private void count(int length) {
            size += length;
            if (size > limit) {
                throw UnextractableFileException.contentTooLarge("PDF " + kind + "의 풀린 크기의 합계 초과");
            }
        }

    }

}
