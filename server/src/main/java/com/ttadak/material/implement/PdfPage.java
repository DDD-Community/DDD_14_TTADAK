package com.ttadak.material.implement;

import java.util.List;

/** PDF 쪽 하나에서 읽는 순서대로 모은 줄과 쪽의 판정이다. {@code imageRatio}는 그림이 쪽 넓이에서 차지하는 비율(0~1)이다. */
record PdfPage(
    List<PdfLine> lines,

    Layout layout,

    double imageRatio
) {

    boolean isEmpty() {
        return lines.isEmpty();
    }

    PdfPage withLines(List<PdfLine> lines) {
        return new PdfPage(lines, layout, imageRatio);
    }

    /** 공백을 뺀 글자 수. 깨진 글자도 센다. */
    long letterCount() {
        return lines.stream().mapToLong(PdfLine::letterCount).sum();
    }

    long brokenLetterCount() {
        return lines.stream().mapToLong(PdfLine::brokenLetterCount).sum();
    }

    /** 깨진 글자를 지운다. 지워서 빈 줄은 버린다. */
    PdfPage withoutBrokenLetters() {
        return withLines(lines.stream().map(PdfLine::withoutBrokenLetters).filter(line -> !line.isBlank()).toList());
    }

    /** 줄의 NUL 문자를 지우고 NFC로 맞춘다. 지워서 빈 줄은 버린다. */
    PdfPage normalized() {
        return withLines(lines.stream().map(PdfLine::normalized).filter(line -> !line.isBlank()).toList());
    }

    enum Layout {
        /** PDFBox가 주는 기본 순서로 읽었다. */
        DEFAULT,
        /** 두 단을 찾아 위치로 읽었다. */
        COLUMNS,
        /** 단 사이의 틈은 찾았으나 어느 단이 기준보다 짧아 기본 순서로 읽었다. */
        SHORT_COLUMNS
    }

}
