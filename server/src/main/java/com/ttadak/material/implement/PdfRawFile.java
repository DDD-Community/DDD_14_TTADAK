package com.ttadak.material.implement;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.apache.pdfbox.cos.COSArray;
import org.apache.pdfbox.cos.COSBase;
import org.apache.pdfbox.cos.COSDictionary;
import org.apache.pdfbox.cos.COSDocument;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.cos.COSNumber;
import org.apache.pdfbox.cos.COSObject;
import org.apache.pdfbox.cos.COSObjectKey;
import org.apache.pdfbox.pdfparser.PDFStreamParser;

/**
 * PDF를 열지 않고 원본 바이트에서 객체와 스트림을 찾는다. PDFBox의 문서 객체를 만들지 않는다. 객체의 머리는 {@code 번호 세대 obj}이고, 위치는 번호의 첫
 * 글자다.
 */
final class PdfRawFile implements AutoCloseable {

    // 20MB 안의 위치는 8자리를 넘지 않는다. 더 긴 정수는 위치가 아니다
    private static final int MAX_OFFSET_DIGITS = 9;
    // 정수로 담을 수 있는 객체 번호의 자릿수
    private static final int MAX_NUMBER_DIGITS = 10;
    // 세대는 65,535까지다
    private static final int MAX_GENERATION_DIGITS = 5;
    // PDFBox 3.0.8이 손상된 PDF를 복구할 때 객체 스트림과 xref 스트림의 머리를 거꾸로 찾는 구간의 크기와 수
    private static final int RECOVERY_STEP = 10;
    private static final int RECOVERY_STEPS = 39;
    private static final byte[] OBJ = ascii("obj");
    private static final byte[] SPACED_OBJ = ascii(" obj");
    private static final byte[] STREAM = ascii("stream");
    private static final byte[] END_STREAM = ascii("endstream");
    private static final byte[] END_OBJ = ascii("endobj");
    private static final byte[] END_PREFIX = ascii("end");

    private final byte[] content;
    private final COSDocument document = new COSDocument();
    private final ValueParser parser;
    // 객체의 번호와 위치를 (번호 << 32 | 위치)로 담아 정렬한 색인. 처음 쓸 때 만든다
    private long[] numberIndex;
    private int[] endKeywords;
    private int[] spacedObjKeywords;
    // 같은 참조를 스트림마다 다시 찾지 않는다. 찾지 못한 참조는 null이다
    private final Map<COSObjectKey, COSBase> resolved = new HashMap<>();

    PdfRawFile(byte[] content) {
        this.content = content;
        this.parser = new ValueParser(content, document);
    }

    /**
     * 글자 {@code marker}가 나오는 곳마다, PDFBox 3.0.8이 손상된 PDF를 복구할 때처럼 거꾸로 찾아 처음 만나는 객체의 위치. 글자 바로 앞의 10바이트
     * 구간부터 390바이트 앞까지 구간을 하나씩 거슬러 보고, 처음으로 {@code " obj"}가 있는 구간에서 그 구간의 첫 {@code " obj"}의 객체를 고른다.
     */
    List<Integer> objectsFoundBefore(String marker) {
        List<Integer> objects = new ArrayList<>();
        byte[] markerBytes = ascii(marker);
        int[] keywords = spacedObjKeywords();
        for (int found = indexOf(markerBytes, 0); found >= 0; found = indexOf(markerBytes, found + 1)) {
            // 글자보다 앞에 있는 가장 가까운 " obj"가 든 구간을 찾는다
            int position = Arrays.binarySearch(keywords, found);
            int nearest = (position < 0 ? -position - 1 : position) - 1;
            if (nearest < 0) {
                continue;
            }
            int step = (found - keywords[nearest] + RECOVERY_STEP - 1) / RECOVERY_STEP;
            int stepStart = found - step * RECOVERY_STEP;
            if (step > RECOVERY_STEPS || stepStart <= 0) {
                continue;
            }
            // 그 구간 안의 첫 " obj"
            int first = Arrays.binarySearch(keywords, stepStart);
            int keyword = keywords[first < 0 ? -first - 1 : first];
            int start = objectStartBefore(keyword + 1);
            if (start >= 0) {
                objects.add(start);
            }
        }
        return objects;
    }

    /** {@code " obj"} 글자의 위치를 차례로. 처음 쓸 때 한 번 찾는다. */
    private int[] spacedObjKeywords() {
        if (spacedObjKeywords != null) {
            return spacedObjKeywords;
        }
        int[] keywords = new int[16];
        int size = 0;
        for (int index = indexOf(SPACED_OBJ, 0); index >= 0; index = indexOf(SPACED_OBJ, index + 1)) {
            if (size == keywords.length) {
                keywords = Arrays.copyOf(keywords, size * 2);
            }
            keywords[size++] = index;
        }
        spacedObjKeywords = Arrays.copyOf(keywords, size);
        return spacedObjKeywords;
    }

    /**
     * 글자 {@code keyword} 뒤의 정수가 가리키는 위치에서 시작하는 객체의 위치. 위치 앞의 공백 문자는 건너뛴다. 정수 뒤에 {@code 세대 R}이 오면 위치가 아니라
     * 간접 참조라서 건너뛴다.
     */
    List<Integer> objectsAtOffsetsAfter(String keyword) {
        List<Integer> objects = new ArrayList<>();
        byte[] keywordBytes = ascii(keyword);
        for (int found = indexOf(keywordBytes, 0); found >= 0; found = indexOf(keywordBytes, found + 1)) {
            int numberStart = skipSpaces(found + keywordBytes.length);
            int numberEnd = skipDigits(numberStart);
            if (numberEnd == numberStart || numberEnd - numberStart > MAX_OFFSET_DIGITS || isReference(numberEnd)) {
                continue;
            }
            long offset = Long
                .parseLong(new String(content, numberStart, numberEnd - numberStart, StandardCharsets.US_ASCII));
            if (offset < content.length) {
                int start = skipSpaces((int) offset);
                if (bodyStart(start) >= 0) {
                    objects.add(start);
                }
            }
        }
        return objects;
    }

    /** 정수가 {@code numberEnd}에서 끝날 때, 그 뒤가 {@code 세대 R}이다. */
    private boolean isReference(int numberEnd) {
        int generationStart = skipWhitespace(numberEnd);
        int generationEnd = skipDigits(generationStart);
        if (generationStart == numberEnd || generationEnd == generationStart) {
            return false;
        }
        int marker = skipWhitespace(generationEnd);
        return marker < content.length && content[marker] == 'R';
    }

    /** 번호가 {@code number}인 객체의 위치. 세대와 상관없이 모두 찾는다. */
    List<Integer> objectsNumbered(long number) {
        List<Integer> objects = new ArrayList<>();
        if (number < 0 || number > Integer.MAX_VALUE) {
            return objects;
        }
        long[] index = numberIndex();
        int position = Arrays.binarySearch(index, number << 32);
        for (int at = position < 0 ? -position - 1 : position; at < index.length && index[at] >>> 32 == number; at++) {
            objects.add((int) index[at]);
        }
        return objects;
    }

    private long[] numberIndex() {
        if (numberIndex != null) {
            return numberIndex;
        }
        long[] index = new long[16];
        int size = 0;
        for (int keyword = indexOf(OBJ, 0); keyword >= 0; keyword = indexOf(OBJ, keyword + 1)) {
            int start = objectStartBefore(keyword);
            int numberEnd = skipDigits(Math.max(start, 0));
            if (start < 0 || numberEnd - start > MAX_NUMBER_DIGITS) {
                continue;
            }
            long number = Long.parseLong(new String(content, start, numberEnd - start, StandardCharsets.US_ASCII));
            if (number > Integer.MAX_VALUE) {
                continue;
            }
            if (size == index.length) {
                index = Arrays.copyOf(index, size * 2);
            }
            index[size++] = number << 32 | start;
        }
        numberIndex = Arrays.copyOf(index, size);
        Arrays.sort(numberIndex);
        return numberIndex;
    }

    /** {@code start}의 객체가 스트림이면 그 사전과 데이터. 사전을 읽지 못하면 스트림이 아니다. */
    Optional<RawStream> streamAt(int start) {
        int body = bodyStart(start);
        if (body < 0) {
            return Optional.empty();
        }
        try {
            COSDictionary dictionary = parser.dictionaryAt(body);
            int keyword = skipSpaces(parser.position());
            if (!matches(STREAM, keyword)) {
                return Optional.empty();
            }
            int dataStart = skipLineBreak(keyword + STREAM.length);
            resolveReferences(dictionary);
            return Optional.of(new RawStream(dictionary, dataStart, dataEnd(dictionary, dataStart)));
        } catch (IOException ex) {
            return Optional.empty();
        }
    }

    /**
     * 스트림을 풀고 xref 스트림을 읽을 때 PDFBox가 따라가는 간접 참조({@code /Length}, {@code /DecodeParms}, {@code /Filter}와
     * {@code /W}, 그리고 두 배열의 값)를 원본에서 찾은 값으로
     * 바꾼다. 찾지 못한 참조는 그대로 둔다.
     */
    private void resolveReferences(COSDictionary dictionary) {
        for (COSName key : List.of(COSName.LENGTH, COSName.FILTER, COSName.DECODE_PARMS, COSName.W)) {
            COSBase value = resolve(dictionary.getItem(key));
            if (value != null) {
                dictionary.setItem(key, value);
            }
        }
        for (COSName key : List.of(COSName.FILTER, COSName.W)) {
            if (dictionary.getItem(key) instanceof COSArray array) {
                for (int index = 0; index < array.size(); index++) {
                    COSBase element = resolve(array.get(index));
                    if (element != null) {
                        array.set(index, element);
                    }
                }
            }
        }
    }

    /** {@code value}가 간접 참조이면, 같은 번호와 세대의 객체 중 파일에서 가장 뒤의 것의 값. 참조가 아니거나 찾지 못하면 null이다. */
    private COSBase resolve(COSBase value) {
        if (!(value instanceof COSObject reference)) {
            return null;
        }
        COSObjectKey key = reference.getKey();
        if (!resolved.containsKey(key)) {
            resolved.put(key, find(key));
        }
        return resolved.get(key);
    }

    private COSBase find(COSObjectKey key) {
        List<Integer> objects = objectsNumbered(key.getNumber());
        for (int index = objects.size() - 1; index >= 0; index--) {
            int start = objects.get(index);
            int body = bodyStart(start);
            if (generationAt(start) != key.getGeneration()) {
                continue;
            }
            try {
                COSBase found = parser.valueAt(body);
                if (found != null && !(found instanceof COSObject)) {
                    return found;
                }
            } catch (IOException ex) {
                // 값을 읽지 못한 객체는 건너뛴다
            }
        }
        return null;
    }

    /** {@code start}의 객체 머리에 적힌 세대. 자릿수가 많아 정수로 담지 못하면 -1이다. */
    private int generationAt(int start) {
        int generationStart = skipWhitespace(skipDigits(start));
        int generationEnd = skipDigits(generationStart);
        if (generationEnd - generationStart > MAX_GENERATION_DIGITS) {
            return -1;
        }
        return Integer
            .parseInt(new String(content, generationStart, generationEnd - generationStart, StandardCharsets.US_ASCII));
    }

    /**
     * PDFBox처럼 {@code /Length}가 맞으면 그 길이를, 아니면 데이터 뒤의 첫 {@code endstream}이나 {@code endobj}까지를 데이터로 본다. 길이는 0보다
     * 크고, 그 끝 뒤에 {@code endstream}이 있으면 맞다.
     */
    private int dataEnd(COSDictionary dictionary, int dataStart) {
        if (dictionary.getItem(COSName.LENGTH) instanceof COSNumber length) {
            long end = dataStart + length.longValue();
            if (length.longValue() > 0 && end <= content.length && matches(END_STREAM, skipSpaces((int) end))) {
                return (int) end;
            }
        }
        int[] ends = endKeywords();
        int position = Arrays.binarySearch(ends, dataStart);
        int next = position < 0 ? -position - 1 : position;
        return next < ends.length ? ends[next] : content.length;
    }

    /** {@code endstream}과 {@code endobj} 글자의 위치를 차례로. 스트림마다 파일을 다시 훑지 않게 처음 쓸 때 한 번 찾는다. */
    private int[] endKeywords() {
        if (endKeywords != null) {
            return endKeywords;
        }
        int[] ends = new int[16];
        int size = 0;
        for (int index = indexOf(END_PREFIX, 0); index >= 0; index = indexOf(END_PREFIX, index + 1)) {
            if (matches(END_STREAM, index) || matches(END_OBJ, index)) {
                if (size == ends.length) {
                    ends = Arrays.copyOf(ends, size * 2);
                }
                ends[size++] = index;
            }
        }
        endKeywords = Arrays.copyOf(ends, size);
        return endKeywords;
    }

    /** {@code obj} 글자가 {@code keyword}에 있을 때, 그 앞의 {@code 번호 세대}가 시작하는 위치. 머리가 아니면 -1이다. */
    private int objectStartBefore(int keyword) {
        int index = keyword - 1;
        while (index >= 0 && isWhitespace(content[index])) {
            index--;
        }
        int generationEnd = index;
        while (index >= 0 && isDigit(content[index])) {
            index--;
        }
        if (index == generationEnd) {
            return -1;
        }
        int spaceEnd = index;
        while (index >= 0 && isWhitespace(content[index])) {
            index--;
        }
        if (index == spaceEnd) {
            return -1;
        }
        int numberEnd = index;
        while (index >= 0 && isDigit(content[index])) {
            index--;
        }
        return index == numberEnd ? -1 : index + 1;
    }

    /** {@code start}에서 {@code 번호 세대 obj}를 읽고 그 뒤의 위치. 머리가 아니면 -1이다. */
    private int bodyStart(int start) {
        int index = skipDigits(start);
        if (index == start) {
            return -1;
        }
        int spaced = skipWhitespace(index);
        if (spaced == index) {
            return -1;
        }
        index = skipDigits(spaced);
        if (index == spaced) {
            return -1;
        }
        index = skipWhitespace(index);
        return matches(OBJ, index) ? index + OBJ.length : -1;
    }

    /** PDFBox처럼 공백 문자와 주석을 건너뛴다. */
    private int skipSpaces(int from) {
        int index = from;
        while (index < content.length) {
            if (content[index] == '%') {
                while (index < content.length && content[index] != '\n' && content[index] != '\r') {
                    index++;
                }
            } else if (isWhitespace(content[index])) {
                index++;
            } else {
                break;
            }
        }
        return index;
    }

    /** PDFBox처럼 {@code stream} 뒤의 스페이스와 줄바꿈 하나(CRLF, CR, LF)를 건너뛴다. */
    private int skipLineBreak(int from) {
        int index = from;
        while (index < content.length && content[index] == ' ') {
            index++;
        }
        if (index < content.length && content[index] == '\r') {
            index++;
            return index < content.length && content[index] == '\n' ? index + 1 : index;
        }
        return index < content.length && content[index] == '\n' ? index + 1 : index;
    }

    private int skipWhitespace(int from) {
        int index = from;
        while (index < content.length && isWhitespace(content[index])) {
            index++;
        }
        return index;
    }

    private int skipDigits(int from) {
        int index = from;
        while (index < content.length && isDigit(content[index])) {
            index++;
        }
        return index;
    }

    private int indexOf(byte[] target, int from) {
        for (int index = from; index <= content.length - target.length; index++) {
            if (matches(target, index)) {
                return index;
            }
        }
        return -1;
    }

    private boolean matches(byte[] target, int at) {
        if (at < 0 || at + target.length > content.length) {
            return false;
        }
        for (int index = 0; index < target.length; index++) {
            if (content[at + index] != target[index]) {
                return false;
            }
        }
        return true;
    }

    private static boolean isWhitespace(byte value) {
        return value == ' ' || value == '\n' || value == '\r' || value == '\t' || value == '\f' || value == 0;
    }

    private static boolean isDigit(byte value) {
        return value >= '0' && value <= '9';
    }

    private static byte[] ascii(String text) {
        return text.getBytes(StandardCharsets.US_ASCII);
    }

    @Override
    public void close() {
        try {
            document.close();
        } catch (IOException ex) {
            // 메모리에만 있는 문서라 닫다 실패할 일이 없다
        }
    }

    /** 스트림의 사전과, 원본에서 데이터가 놓인 범위 [{@code dataStart}, {@code dataEnd}). */
    record RawStream(
        COSDictionary dictionary,
        int dataStart,
        int dataEnd
    ) {
    }

    InputStream data(RawStream stream) {
        return new ByteArrayInputStream(content, stream.dataStart(), stream.dataEnd() - stream.dataStart());
    }

    /** 원본의 아무 위치에서 PDF의 값을 읽는다. 간접 참조는 따라가지 않고, 번호만 가진 {@link COSObject}로 둔다. */
    private static final class ValueParser extends PDFStreamParser {

        private ValueParser(byte[] content, COSDocument document) {
            super(content);
            this.document = document;
        }

        private COSDictionary dictionaryAt(int position) throws IOException {
            source.seek(position);
            skipSpaces();
            return parseCOSDictionary(true);
        }

        private COSBase valueAt(int position) throws IOException {
            source.seek(position);
            skipSpaces();
            return parseDirObject();
        }

        private int position() throws IOException {
            return (int) source.getPosition();
        }

    }

}
