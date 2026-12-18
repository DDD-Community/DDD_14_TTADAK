package com.ttadak.material.implement;

/** PDF 파일 하나를 읽는 시간이 한도를 넘었다. 파일 탓으로 정할 수 없어 서버 오류처럼 글 뽑기를 다시 한다 (288 AC-8). */
class PdfReadTimeoutException extends RuntimeException {

    PdfReadTimeoutException() {
        super("PDF를 읽는 시간 초과");
    }

}
