package com.ttadak.material.implement;

/** PDF 쪽의 줄 하나. {@code y}는 쪽의 위에서 잰 기준선의 위치다. */
record PdfLine(
    String text,

    float y
) {

    PdfLine withText(String text) {
        return new PdfLine(text, y);
    }

}
