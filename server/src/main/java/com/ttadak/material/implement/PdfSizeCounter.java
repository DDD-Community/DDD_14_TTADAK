package com.ttadak.material.implement;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import org.apache.pdfbox.cos.COSArray;
import org.apache.pdfbox.cos.COSBase;
import org.apache.pdfbox.cos.COSDictionary;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.cos.COSStream;
import org.apache.pdfbox.filter.FilterFactory;
import org.apache.pdfbox.io.RandomAccessInputStream;
import org.apache.pdfbox.io.RandomAccessOutputStream;
import org.apache.pdfbox.io.RandomAccessReadWriteBuffer;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDResources;
import org.springframework.stereotype.Component;

/**
 * 쪽을 읽기 전에 PDF를 풀면 얼마나 커지는지 센다 (56 AC-18·19). 아래 합계 중 하나가 한도를 넘으면 {@code CONTENT_TOO_LARGE}로 실패한다.
 * <ul>
 * <li>① 쪽 내용, 폼 XObject, Type3 글꼴의 글자 그리기: 100MB
 * <li>② 글꼴 파일과, 글꼴의 ToUnicode·Encoding CMap·CIDToGIDMap: 30MB
 * </ul>
 * 같은 스트림은 여러 쪽이 써도 한 번만 세고, 한도를 넘는 순간 푸는 것을 멈춘다. 글꼴 객체를 만들지 않고 PDF의 사전만 따라간다. 글꼴 객체를 만들면 PDFBox가
 * 글꼴을 통째로 메모리에 올린다.
 */
@Component
class PdfSizeCounter {

    // 쪽 내용은 조금씩 풀려 시간이 들고, 글꼴은 통째로 올라가 메모리가 든다. 그래서 한도를 따로 둔다
    private static final long MAX_CONTENT_SIZE = 100L * 1024 * 1024;
    private static final long MAX_FONT_SIZE = 30L * 1024 * 1024;
    // 중간 결과를 담는 조각의 크기. 남는 자리는 조각 하나보다 작다
    private static final int INTERMEDIATE_CHUNK_SIZE = 64 * 1024;
    private static final List<COSName> FONT_FILES = List.of(COSName.FONT_FILE, COSName.FONT_FILE2, COSName.FONT_FILE3);

    void validate(PDDocument document) {
        Tally tally = new Tally();
        for (PDPage page : document.getPages()) {
            tally.addContents(page.getCOSObject().getDictionaryObject(COSName.CONTENTS));
            // 쪽의 자원은 부모에게서 물려받기도 하고, 없기도 하다
            PDResources resources = page.getResources();
            if (resources != null) {
                tally.addResources(resources.getCOSObject());
            }
        }
    }

    /** PDF 하나를 세는 동안의 합계와, 이미 센 사전과 스트림. */
    private static final class Tally {

        private final Set<COSBase> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        // 폼과 글꼴은 서로를 아주 깊게 품을 수 있어, 재귀하지 않고 목록에 쌓아 하나씩 센다
        private final Deque<COSDictionary> resourcesToCount = new ArrayDeque<>();
        private final Deque<COSDictionary> fontsToCount = new ArrayDeque<>();
        private final SizeBudget contentBudget = new SizeBudget("쪽 내용", MAX_CONTENT_SIZE);
        private final SizeBudget fontBudget = new SizeBudget("글꼴", MAX_FONT_SIZE);

        /** 쪽 내용은 스트림 하나이거나 스트림의 배열이다. PDFBox처럼 배열은 한 단계만 본다. */
        private void addContents(COSBase contents) {
            if (contents instanceof COSStream stream) {
                addContentStream(stream);
            }
            if (contents instanceof COSArray array) {
                for (int index = 0; index < array.size(); index++) {
                    if (array.getObject(index) instanceof COSStream stream) {
                        addContentStream(stream);
                    }
                }
            }
        }

        private void addContentStream(COSStream stream) {
            if (visited.add(stream)) {
                contentBudget.add(stream);
            }
        }

        /** 쪽의 자원과, 거기서 이어지는 폼과 글꼴을 모두 센다. */
        private void addResources(COSDictionary resources) {
            queueResources(resources);
            while (!resourcesToCount.isEmpty() || !fontsToCount.isEmpty()) {
                if (!fontsToCount.isEmpty()) {
                    countFont(fontsToCount.pop());
                } else {
                    countResources(resourcesToCount.pop());
                }
            }
        }

        private void queueResources(COSDictionary resources) {
            if (resources != null && visited.add(resources)) {
                resourcesToCount.push(resources);
            }
        }

        private void queueFont(COSDictionary font) {
            if (visited.add(font)) {
                fontsToCount.push(font);
            }
        }

        private void countResources(COSDictionary resources) {
            COSDictionary xObjects = resources.getCOSDictionary(COSName.XOBJECT);
            if (xObjects != null) {
                for (COSName name : xObjects.keySet()) {
                    if (xObjects.getDictionaryObject(name) instanceof COSStream form
                        && COSName.FORM.equals(form.getCOSName(COSName.SUBTYPE))) {
                        addContentStream(form);
                        queueResources(form.getCOSDictionary(COSName.RESOURCES));
                    }
                }
            }
            COSDictionary fonts = resources.getCOSDictionary(COSName.FONT);
            if (fonts != null) {
                for (COSName name : fonts.keySet()) {
                    if (fonts.getDictionaryObject(name) instanceof COSDictionary font) {
                        queueFont(font);
                    }
                }
            }
            // 그래픽 상태(ExtGState)도 글꼴을 정한다. 값은 [글꼴, 크기]다
            COSDictionary graphicsStates = resources.getCOSDictionary(COSName.EXT_G_STATE);
            if (graphicsStates != null) {
                for (COSName name : graphicsStates.keySet()) {
                    if (graphicsStates.getDictionaryObject(name) instanceof COSDictionary graphicsState
                        && graphicsState.getCOSArray(COSName.FONT) instanceof COSArray fontSetting
                        && fontSetting.size() > 0
                        && fontSetting.getObject(0) instanceof COSDictionary font) {
                        queueFont(font);
                    }
                }
            }
        }

        /** Type3 글꼴은 글자마다 그리기를 갖고, Type0 글꼴은 글꼴 파일을 자식 글꼴에 둔다. */
        private void countFont(COSDictionary font) {
            // 글자를 유니코드나 글꼴 안의 글자로 잇는 표도 PDFBox가 글꼴을 만들 때 통째로 푼다. Type3 글꼴도 ToUnicode를 쓴다
            addFontStream(font.getDictionaryObject(COSName.TO_UNICODE));
            addFontStream(font.getDictionaryObject(COSName.CID_TO_GID_MAP));
            COSBase encoding = font.getDictionaryObject(COSName.ENCODING);
            // Encoding CMap은 UseCMap으로 다른 CMap을 이어 쓴다
            while (encoding instanceof COSStream cMap && !visited.contains(cMap)) {
                addFontStream(cMap);
                encoding = cMap.getDictionaryObject(COSName.USE_CMAP);
            }
            if (COSName.TYPE3.equals(font.getCOSName(COSName.SUBTYPE))) {
                COSDictionary glyphs = font.getCOSDictionary(COSName.CHAR_PROCS);
                if (glyphs != null) {
                    for (COSName name : glyphs.keySet()) {
                        if (glyphs.getDictionaryObject(name) instanceof COSStream glyph) {
                            addContentStream(glyph);
                        }
                    }
                }
                queueResources(font.getCOSDictionary(COSName.RESOURCES));
                return;
            }
            COSArray descendants = font.getCOSArray(COSName.DESCENDANT_FONTS);
            if (descendants != null) {
                for (int index = 0; index < descendants.size(); index++) {
                    if (descendants.getObject(index) instanceof COSDictionary descendant) {
                        queueFont(descendant);
                    }
                }
            }
            COSDictionary descriptor = font.getCOSDictionary(COSName.FONT_DESC);
            if (descriptor == null) {
                return;
            }
            for (COSName key : FONT_FILES) {
                addFontStream(descriptor.getDictionaryObject(key));
            }
        }

        private void addFontStream(COSBase stream) {
            if (stream instanceof COSStream fontStream && visited.add(fontStream)) {
                fontBudget.add(fontStream);
            }
        }

    }

    /** 풀린 크기의 합계 하나와 그 한도. 한도를 넘는 순간 {@code CONTENT_TOO_LARGE}로 실패한다. */
    private static final class SizeBudget {

        private final String kind;
        private final long limit;
        private long used;

        private SizeBudget(String kind, long limit) {
            this.kind = kind;
            this.limit = limit;
        }

        private void add(COSStream stream) {
            used += decodedSize(stream, limit - used);
        }

        /**
         * 스트림을 풀며 크기를 세고, {@code remaining}을 넘는 순간 멈춘다. PDFBox의 {@link COSStream#createInputStream()}은 통째로 메모리에 푼 뒤
         * 돌려주므로, 압축된 원본을 필터로 풀어 세는 출력에 바로 흘린다. 필터가 여럿이면 중간 결과는 한도까지만 담는다. 그래서 중간 결과가 한도를 넘는
         * 스트림은 다 푼 크기가 한도 안이어도 너무 크다. 중간 결과를 메모리에 담아야 다음 필터로 풀 수 있기 때문이다. 중간 결과는 조각으로 나눠 담아, 커질 때
         * 배열을 늘려 옮기거나 읽을 때 복사하지 않는다.
         */
        private long decodedSize(COSStream stream, long remaining) {
            List<COSName> filters = filters(stream);
            LimitedOutputStream counted = new LimitedOutputStream(remaining, kind, OutputStream.nullOutputStream());
            try (InputStream raw = stream.createRawInputStream()) {
                InputStream encoded = raw;
                for (int index = 0; index < filters.size() - 1; index++) {
                    RandomAccessReadWriteBuffer decoded = new RandomAccessReadWriteBuffer(INTERMEDIATE_CHUNK_SIZE);
                    LimitedOutputStream kept = new LimitedOutputStream(
                        remaining,
                        kind,
                        new RandomAccessOutputStream(decoded)
                    );
                    FilterFactory.INSTANCE.getFilter(filters.get(index)).decode(encoded, kept, stream, index);
                    decoded.seek(0);
                    encoded = new RandomAccessInputStream(decoded);
                }
                if (filters.isEmpty()) {
                    encoded.transferTo(counted);
                } else {
                    int last = filters.size() - 1;
                    FilterFactory.INSTANCE.getFilter(filters.get(last)).decode(encoded, counted, stream, last);
                }
            } catch (IOException ex) {
                // 풀지 못한 스트림은 거기까지 푼 크기만 센다. 그 스트림을 글 뽑기가 쓰면 쪽을 읽는 단계가 손상으로 판정한다 (56 AC-12)
            }
            return counted.size;
        }

        /** 스트림의 필터는 이름 하나이거나 이름의 배열이다. */
        private static List<COSName> filters(COSStream stream) {
            COSBase filters = stream.getFilters();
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

    }

    /** 쓴 바이트를 세다가 {@code limit}을 넘는 순간 {@code CONTENT_TOO_LARGE}로 실패한다. 센 바이트는 {@code target}에 넘긴다. */
    private static final class LimitedOutputStream extends OutputStream {

        private final long limit;
        private final String kind;
        private final OutputStream target;
        private long size;

        private LimitedOutputStream(long limit, String kind, OutputStream target) {
            this.limit = limit;
            this.kind = kind;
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
