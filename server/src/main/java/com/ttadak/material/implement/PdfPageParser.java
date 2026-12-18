package com.ttadak.material.implement;

import java.awt.geom.Point2D;
import java.io.IOException;
import java.io.Writer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Consumer;
import org.apache.pdfbox.contentstream.PDFGraphicsStreamEngine;
import org.apache.pdfbox.contentstream.operator.Operator;
import org.apache.pdfbox.cos.COSBase;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.graphics.image.PDImage;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.TextPosition;
import org.apache.pdfbox.util.Matrix;
import org.apache.pdfbox.util.Vector;
import org.springframework.stereotype.Component;

/**
 * PDF의 쪽들을 차례로 읽어, 쪽마다 줄을 읽는 순서대로 모으고 그림이 쪽에서 차지하는 비율을 잰다. 두 단으로 된 쪽은 위치로 다시 읽고, 아니면
 * PDFBox가 주는 순서로 읽는다
 */
@Component
class PdfPageParser {

    // 틈은 글이 있는 가로 범위의 가운데 50% 안에서 찾는다
    private static final double GAP_SEARCH_START = 0.25;
    private static final double GAP_SEARCH_END = 0.75;
    // 틈을 지나도 되는 줄 조각의 비율(%)
    private static final int MAX_CROSSING_PERCENT = 15;
    // 단 나눠 읽을 때 단마다 있어야 하는 줄 수
    private static final int MIN_COLUMN_ROWS = 25;
    // PDF의 위치는 소수라, 같은 위치를 다시 읽어도 조금 다를 수 있다
    private static final float POSITION_TOLERANCE = 0.01f;
    // 두 단을 가로지르는 줄은 틈의 가운데에서 양쪽으로 글자 높이의 이 배수보다 멀리 뻗는다
    private static final float SPANNING_REACH_IN_TEXT_HEIGHTS = 2;
    // 높이 차이가 글자 높이의 이 비율 이내면 같은 줄이다
    private static final float SAME_ROW_HEIGHT_RATIO = 0.5f;
    // 높이가 0인 글자도 줄과 틈을 판정할 수 있게, 글자의 높이를 이 값(pt) 이상으로 본다
    private static final float MIN_LETTER_HEIGHT = 1;

    /**
     * 쪽을 차례로 읽어 하나씩 {@code pages}에 넘긴다. 문서는 한 번만 훑는다. 쪽마다 문서를 다시 훑으면 걸리는 시간이 쪽 수의 제곱으로 는다. 내용이 없는 쪽은 줄이
     * 없는 쪽으로 넘긴다. 쪽의 내용이 깨져 읽지 못하면 앞 쪽까지 넘긴 뒤 {@code EXTRACTION_FAILED}로 실패한다 (56 AC-12). 읽은 글자는
     * {@code budget}으로 세고, 글자 수나 시간의 한도를 넘으면 그 자리에서 멈춘다 (288 AC-6·8).
     */
    void parse(PDDocument document, PdfReadBudget budget, Consumer<PdfPage> pages) {
        PageCollector collector = new PageCollector(budget, pages);
        try {
            collector.writeText(document, Writer.nullWriter());
        } catch (PageHandlingFailure ex) {
            // 우리 코드의 버그는 파일의 문제로 바꾸지 않는다. 서버 오류로 다시 시도된다
            throw ex.failure;
        } catch (UnextractableFileException | PdfReadTimeoutException ex) {
            // 한도를 넘은 것은 쪽이 깨진 것이 아니라 실패 이유가 다르다
            throw ex;
        } catch (IOException | RuntimeException ex) {
            // 깨진 쪽에서 PDFBox는 RuntimeException도 던진다. 예: 좌표가 무한대가 되면 IllegalArgumentException
            throw UnextractableFileException.notReadable(ex);
        }
    }

    /**
     * 줄 조각 사이의 세로 틈으로 두 단인지 판정한다. 단마다 25줄 이상이어야 단 나눠 읽는다. 틈의 양쪽 끝을 모두 넘는 조각만 두 단을 가로지르는 줄이다. 틈의 가운데를
     * 넘어도 오른쪽 단에 닿지 않는 긴 줄은 왼쪽 단의 줄이다.
     */
    private PdfPage readByLayout(List<PdfLine> lines, List<List<TextPosition>> words, double imageRatio) {
        List<Segment> segments = segments(words);
        if (segments.isEmpty()) {
            return new PdfPage(lines, PdfPage.Layout.DEFAULT, imageRatio);
        }
        float textHeight = medianHeight(segments);
        Gap gap = findGap(segments);
        if (gap == null || gap.width() < textHeight - POSITION_TOLERANCE) {
            return new PdfPage(lines, PdfPage.Layout.DEFAULT, imageRatio);
        }

        float middle = gap.middle();
        float spanningReach = SPANNING_REACH_IN_TEXT_HEIGHTS * textHeight;
        List<Segment> left = new ArrayList<>();
        List<Segment> right = new ArrayList<>();
        List<Segment> spanning = new ArrayList<>();
        for (Segment segment : segments) {
            if (segment.x0() < Math.min(middle - spanningReach, gap.start())
                && segment.x1() > Math.max(middle + spanningReach, gap.end())) {
                spanning.add(segment);
            } else if ((segment.x0() + segment.x1()) / 2 < middle) {
                left.add(segment);
            } else {
                right.add(segment);
            }
        }
        if (rows(left).size() < MIN_COLUMN_ROWS || rows(right).size() < MIN_COLUMN_ROWS) {
            return new PdfPage(lines, PdfPage.Layout.SHORT_COLUMNS, imageRatio);
        }
        return new PdfPage(readColumns(left, right, spanning), PdfPage.Layout.COLUMNS, imageRatio);
    }

    /** 두 단을 가로지르는 줄에서 쪽을 위아래로 끊는다. 끊은 칸마다 왼쪽 단, 오른쪽 단, 가로지르는 줄의 순서로 읽는다. */
    private List<PdfLine> readColumns(List<Segment> left, List<Segment> right, List<Segment> spanning) {
        List<PdfLine> lines = new ArrayList<>();
        List<Segment> cuts = byY(spanning);
        PeekingTake leftTake = new PeekingTake(byY(left).iterator());
        PeekingTake rightTake = new PeekingTake(byY(right).iterator());
        for (int i = 0; i <= cuts.size(); i++) {
            float bottom = i < cuts.size() ? cuts.get(i).y() : Float.POSITIVE_INFINITY;
            lines.addAll(rows(leftTake.upTo(bottom)));
            lines.addAll(rows(rightTake.upTo(bottom)));
            if (i < cuts.size()) {
                lines.addAll(rows(List.of(cuts.get(i))));
            }
        }
        return lines;
    }

    private static List<Segment> byY(List<Segment> segments) {
        return segments.stream().sorted(Comparator.comparingDouble(Segment::y)).toList();
    }

    /** 높이 순으로 정렬한 조각을 앞에서부터 꺼낸다. 끊는 줄마다 조각 전체를 다시 거르지 않기 위해서다. */
    private static final class PeekingTake {

        private final Iterator<Segment> segments;

        private Segment next;

        private PeekingTake(Iterator<Segment> segments) {
            this.segments = segments;
            this.next = segments.hasNext() ? segments.next() : null;
        }

        /** 아직 꺼내지 않은 조각 중 높이가 {@code bottom} 이하인 것. */
        private List<Segment> upTo(float bottom) {
            List<Segment> taken = new ArrayList<>();
            while (next != null && next.y() <= bottom) {
                taken.add(next);
                next = segments.hasNext() ? segments.next() : null;
            }
            return taken;
        }

    }

    /** 높이 차이가 글자 높이의 절반 안인 조각을 한 줄로 보고, 왼쪽부터 공백 하나로 잇는다. 줄은 위에서 아래로 놓는다. */
    private List<PdfLine> rows(List<Segment> segments) {
        List<Segment> sorted = segments.stream()
            .sorted(Comparator.comparingDouble(Segment::y).thenComparingDouble(Segment::x0))
            .toList();
        List<PdfLine> lines = new ArrayList<>();
        List<Segment> row = new ArrayList<>();
        for (Segment segment : sorted) {
            if (!row.isEmpty()
                && Math.abs(segment.y() - row.getFirst().y()) > row.getFirst().height() * SAME_ROW_HEIGHT_RATIO) {
                lines.add(join(row));
                row.clear();
            }
            row.add(segment);
        }
        if (!row.isEmpty()) {
            lines.add(join(row));
        }
        return lines;
    }

    private PdfLine join(List<Segment> row) {
        List<String> texts = row.stream()
            .sorted(Comparator.comparingDouble(Segment::x0))
            .map(segment -> segment.text().strip())
            .toList();
        return new PdfLine(String.join(" ", texts), row.getFirst().y());
    }

    /**
     * 글이 있는 가로 범위의 가운데 50%에서, 지나는 줄 조각이 15% 이하인 가장 넓은 세로 틈을 찾는다. 지나는 조각의 수는 조각의 양 끝에서만 바뀌므로, 끝과 끝
     * 사이의 구간마다 센다.
     */
    private Gap findGap(List<Segment> segments) {
        float minX = (float) segments.stream().mapToDouble(Segment::x0).min().orElseThrow();
        float maxX = (float) segments.stream().mapToDouble(Segment::x1).max().orElseThrow();
        float start = (float) (minX + (maxX - minX) * GAP_SEARCH_START);
        float end = (float) (minX + (maxX - minX) * GAP_SEARCH_END);

        TreeSet<Float> edges = new TreeSet<>(List.of(start, end));
        for (Segment segment : segments) {
            addInside(edges, segment.x0(), start, end);
            addInside(edges, segment.x1(), start, end);
        }

        Crossings crossings = new Crossings(segments);
        Gap best = null;
        Float openStart = null;
        Float previous = null;
        for (float edge : edges) {
            if (previous != null) {
                boolean open = crossings.count((previous + edge) / 2) * 100 <= (long) segments.size()
                    * MAX_CROSSING_PERCENT;
                if (open && openStart == null) {
                    openStart = previous;
                }
                if (!open && openStart != null) {
                    best = wider(best, new Gap(openStart, previous));
                    openStart = null;
                }
            }
            previous = edge;
        }
        if (openStart != null) {
            best = wider(best, new Gap(openStart, end));
        }
        return best;
    }

    private void addInside(TreeSet<Float> edges, float x, float start, float end) {
        if (x > start && x < end) {
            edges.add(x);
        }
    }

    /**
     * 한 가로 위치를 지나는 줄 조각의 수를 센다. 조각의 시작과 끝을 따로 정렬해 두고 이분 탐색으로 센다. 구간마다 조각 전체를 훑으면 조각 수의 제곱만큼 걸린다.
     */
    private static final class Crossings {

        private final float[] starts;

        private final float[] ends;

        private Crossings(List<Segment> segments) {
            // 폭이 없는 조각은 어느 위치도 지나지 않는다
            List<Segment> wide = segments.stream().filter(segment -> segment.x1() > segment.x0()).toList();
            starts = new float[wide.size()];
            ends = new float[wide.size()];
            for (int i = 0; i < wide.size(); i++) {
                starts[i] = wide.get(i).x0();
                ends[i] = wide.get(i).x1();
            }
            Arrays.sort(starts);
            Arrays.sort(ends);
        }

        /** 시작이 {@code x}보다 앞이고 끝이 {@code x}보다 뒤인 조각의 수. */
        private int count(float x) {
            return before(starts, x, false) - before(ends, x, true);
        }

        /** 정렬한 값 중 {@code x}보다 작은 값의 수. {@code inclusive}이면 같은 값도 센다. */
        private static int before(float[] sorted, float x, boolean inclusive) {
            int low = 0;
            int high = sorted.length;
            while (low < high) {
                int mid = (low + high) >>> 1;
                if (sorted[mid] < x || (inclusive && sorted[mid] == x)) {
                    low = mid + 1;
                } else {
                    high = mid;
                }
            }
            return low;
        }

    }

    private Gap wider(Gap current, Gap candidate) {
        return current == null || candidate.width() > current.width() ? candidate : current;
    }

    private float medianHeight(List<Segment> segments) {
        List<Float> heights = segments.stream().map(Segment::height).sorted().toList();
        return heights.get(heights.size() / 2);
    }

    /**
     * PDFBox의 낱말들을 줄 조각으로 나눈다. 낱말 안에서는 앞 글자와의 가로 간격이 글자 크기보다 크거나, 높이가 글자 크기의 절반보다 많이 다르면 새 조각이다.
     * 낱말이 바뀌면 가로 간격이 글자 높이보다 작을 때만 같은 조각에 공백 하나를 두고 잇는다. LaTeX처럼 공백 글자 없이 위치로만 띄운 줄은 PDFBox가 낱말마다
     * 따로 주기 때문이다. 글자 높이 이상의 간격은 단 사이의 틈일 수 있어 잇지 않는다. 공백만 있는 조각은 버린다.
     */
    private List<Segment> segments(List<List<TextPosition>> words) {
        List<Segment> segments = new ArrayList<>();
        SegmentBuilder builder = null;
        for (List<TextPosition> word : words) {
            boolean wordStart = true;
            for (TextPosition position : word) {
                float size = Math.max(position.getFontSizeInPt(), height(position));
                boolean continues = wordStart
                    ? builder != null && builder.continuesWord(position, size)
                    : builder != null && builder.continues(position, size);
                if (builder != null && !continues) {
                    builder.build().ifPresent(segments::add);
                    builder = null;
                }
                if (builder == null) {
                    builder = new SegmentBuilder(position);
                } else if (wordStart) {
                    builder.addWordBreak();
                }
                builder.add(position);
                wordStart = false;
            }
        }
        if (builder != null) {
            builder.build().ifPresent(segments::add);
        }
        return segments;
    }

    private static float height(TextPosition position) {
        return Math.max(position.getHeightDir(), MIN_LETTER_HEIGHT);
    }

    /** 줄 조각. 가로 범위는 {@code x0}~{@code x1}이고, {@code y}는 첫 글자의 기준선, {@code height}는 첫 글자의 높이다. */
    private record Segment(
        float x0,

        float x1,

        float y,

        float height,

        String text
    ) {
    }

    private record Gap(
        float start,

        float end
    ) {

        float width() {
            return end - start;
        }

        float middle() {
            return (start + end) / 2;
        }

    }

    private static final class SegmentBuilder {

        private final float x0;
        private final float y;
        private final float height;
        private final StringBuilder text = new StringBuilder();
        private float x1;

        private SegmentBuilder(TextPosition first) {
            this.x0 = first.getXDirAdj();
            this.y = first.getYDirAdj();
            this.height = PdfPageParser.height(first);
        }

        private boolean continues(TextPosition position, float size) {
            return position.getXDirAdj() - x1 <= size
                && Math.abs(position.getYDirAdj() - y) <= size * SAME_ROW_HEIGHT_RATIO;
        }

        /**
         * 다음 낱말의 첫 글자가 이 조각의 바로 오른쪽에 이어지는가. 간격은 글자 높이보다 작아야 하고, 단 판정처럼 위치의 오차 안이면 같은 값으로 본다. 겹침도
         * 글자 높이보다 작아야 한다. PDFBox는 같은 높이의 오른쪽 단 줄을 왼쪽 단 줄보다 먼저 주기도 한다.
         */
        private boolean continuesWord(TextPosition position, float size) {
            float gap = position.getXDirAdj() - x1;
            float letterHeight = PdfPageParser.height(position);
            return gap > -letterHeight
                && gap < letterHeight - POSITION_TOLERANCE
                && Math.abs(position.getYDirAdj() - y) <= size * SAME_ROW_HEIGHT_RATIO;
        }

        private void addWordBreak() {
            if (!text.isEmpty() && !Character.isWhitespace(text.charAt(text.length() - 1))) {
                text.append(' ');
            }
        }

        private void add(TextPosition position) {
            text.append(position.getUnicode());
            x1 = Math.max(x1, position.getXDirAdj() + position.getWidthDirAdj());
        }

        private Optional<Segment> build() {
            if (text.toString().isBlank()) {
                return Optional.empty();
            }
            return Optional.of(new Segment(x0, x1, y, height, text.toString()));
        }

    }

    /** 쪽에 그린 그림의 넓이를 더해 쪽 넓이에 대한 비율로 센다. 겹친 그림은 겹친 만큼 더 센다. 비율은 1을 넘지 않는다. */
    private static final class ImageAreaCounter extends PDFGraphicsStreamEngine {

        // 색은 그림 넓이와 상관없다. 색 공간을 고르면 PDFBox가 ICC 색 프로필을 통째로 메모리에 푼다
        private static final Set<String> COLOR_OPERATORS = Set
            .of("CS", "cs", "SC", "sc", "SCN", "scn", "G", "g", "RG", "rg", "K", "k", "sh");
        // 인라인 그림. PDFBox는 그림을 만들 때 데이터를 통째로 메모리에 푼다
        private static final String INLINE_IMAGE_OPERATOR = "BI";

        private double imageArea;

        private final PdfReadBudget budget;

        private ImageAreaCounter(PDPage page, PdfReadBudget budget) {
            super(page);
            this.budget = budget;
        }

        private double ratio() throws IOException {
            processPage(getPage());
            PDRectangle box = getPage().getCropBox();
            double pageArea = (double) box.getWidth() * box.getHeight();
            return pageArea <= 0 ? 0 : Math.min(1, imageArea / pageArea);
        }

        @Override
        protected void processOperator(Operator operator, List<COSBase> operands) throws IOException {
            budget.checkTime();
            if (INLINE_IMAGE_OPERATOR.equals(operator.getName())) {
                addInlineImageArea(operator);
                return;
            }
            if (!COLOR_OPERATORS.contains(operator.getName())) {
                super.processOperator(operator, operands);
            }
        }

        @Override
        public void drawImage(PDImage image) {
            addImageArea();
        }

        /** 데이터가 없는 인라인 그림은 PDFBox처럼 그리지 않은 것으로 본다. */
        private void addInlineImageArea(Operator operator) {
            byte[] data = operator.getImageData();
            if (data != null && data.length > 0) {
                addImageArea();
            }
        }

        /** 그림은 단위 정사각형을 현재 변환 행렬로 옮긴 자리에 그려지므로, 그 넓이는 행렬의 행렬식의 절댓값이다. */
        private void addImageArea() {
            Matrix matrix = getGraphicsState().getCurrentTransformationMatrix();
            imageArea += Math.abs(
                (double) matrix.getScaleX() * matrix.getScaleY() - (double) matrix.getShearX() * matrix.getShearY()
            );
        }

        @Override
        public void appendRectangle(Point2D p0, Point2D p1, Point2D p2, Point2D p3) {
        }

        @Override
        public void clip(int windingRule) {
        }

        @Override
        public void moveTo(float x, float y) {
        }

        @Override
        public void lineTo(float x, float y) {
        }

        @Override
        public void curveTo(float x1, float y1, float x2, float y2, float x3, float y3) {
        }

        @Override
        public Point2D getCurrentPoint() {
            return new Point2D.Float();
        }

        @Override
        public void closePath() {
        }

        @Override
        public void endPath() {
        }

        @Override
        public void strokePath() {
        }

        @Override
        public void fillPath(int windingRule) {
        }

        @Override
        public void fillAndStrokePath(int windingRule) {
        }

        @Override
        public void shadingFill(COSName shadingName) {
        }

    }

    /**
     * 쪽마다 PDFBox가 주는 순서대로 줄을 모으고, 쪽이 끝나면 쪽 하나로 만들어 넘긴다. PDFBox는 낱말마다 {@code writeString}을 부르고, 줄이 끝나면 줄 구분이나
     * 문단 끝을 쓴다. 글자가 없는 줄은 버린다. 단을 판정하려고 글자의 위치도 모은다. PDFBox는 내용이 없는 쪽에서 쪽의 시작과 끝을 부르지 않는다.
     */
    private final class PageCollector extends PDFTextStripper {

        private final PdfReadBudget budget;
        private final Consumer<PdfPage> pages;
        private final List<PdfLine> lines = new ArrayList<>();
        private final List<List<TextPosition>> words = new ArrayList<>();
        private final List<String> lineWords = new ArrayList<>();
        private float lineY;
        private int passedPages;

        private PageCollector(PdfReadBudget budget, Consumer<PdfPage> pages) {
            this.budget = budget;
            this.pages = pages;
        }

        @Override
        protected void processOperator(Operator operator, List<COSBase> operands) throws IOException {
            budget.checkTime();
            super.processOperator(operator, operands);
        }

        /** 겹쳐 그려 지우는 글자도 세도록, PDFBox가 글자를 읽는 자리에서 센다. */
        @Override
        protected void showGlyph(Matrix textRenderingMatrix, PDFont font, int code, Vector displacement)
            throws IOException {
            budget.countLetter();
            budget.checkTime();
            super.showGlyph(textRenderingMatrix, font, code, displacement);
        }

        /** 이 쪽 앞의, 내용이 없어 건너뛴 쪽을 먼저 넘긴다. 쪽 번호는 1부터 센다. */
        @Override
        protected void startPage(PDPage page) {
            budget.startPage();
            budget.checkTime();
            passEmptyPagesUpTo(getCurrentPageNo() - 1);
            lines.clear();
            words.clear();
            lineWords.clear();
        }

        @Override
        protected void endPage(PDPage page) throws IOException {
            ImageAreaCounter imageAreaCounter = new ImageAreaCounter(page, budget);
            double imageRatio = imageAreaCounter.ratio();
            // 여기부터는 PDFBox가 아닌 우리 코드다. PDFBox가 부르는 자리라 표시해서 내보낸다
            try {
                PdfPage read = readByLayout(List.copyOf(lines), List.copyOf(words), imageRatio);
                pages.accept(read);
            } catch (RuntimeException ex) {
                throw new PageHandlingFailure(ex);
            }
            passedPages++;
        }

        /** 끝에 있는, 내용이 없어 건너뛴 쪽을 넘긴다. 쪽 수는 쪽 트리의 {@code /Count}가 아니라 실제로 돈 쪽의 수다. 손상된 PDF는 둘이 다르다. */
        @Override
        protected void endDocument(PDDocument document) {
            passEmptyPagesUpTo(getCurrentPageNo() - 1);
        }

        private void passEmptyPagesUpTo(int pageNumber) {
            while (passedPages < pageNumber) {
                pages.accept(new PdfPage(List.of(), PdfPage.Layout.DEFAULT, 0));
                passedPages++;
            }
        }

        @Override
        protected void writeString(String text, List<TextPosition> textPositions) {
            if (lineWords.isEmpty() && !textPositions.isEmpty()) {
                lineY = textPositions.getFirst().getYDirAdj();
            }
            lineWords.add(text);
            words.add(List.copyOf(textPositions));
        }

        @Override
        protected void writeLineSeparator() {
            endLine();
        }

        @Override
        protected void writeParagraphEnd() {
            endLine();
        }

        private void endLine() {
            String text = String.join(getWordSeparator(), lineWords);
            if (!text.isBlank()) {
                lines.add(new PdfLine(text, lineY));
            }
            lineWords.clear();
        }

    }

    /** 읽은 쪽을 다루는 우리 코드가 PDFBox 안에서 던진 예외. {@link #parse}가 원래 예외로 되돌린다. */
    private static final class PageHandlingFailure extends RuntimeException {

        private final RuntimeException failure;

        private PageHandlingFailure(RuntimeException failure) {
            super(failure);
            this.failure = failure;
        }

    }

}
