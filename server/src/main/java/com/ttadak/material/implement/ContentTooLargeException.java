package com.ttadak.material.implement;

/**
 * 압축을 풀면 너무 커지는 파일이다. 파일의 문제라 다시 시도하지 않는다 (LOG-208 실패, 55 AC-14·17).
 */
public class ContentTooLargeException extends RuntimeException {

    public ContentTooLargeException(String detail) {
        super("압축을 풀면 너무 큰 파일입니다. " + detail);
    }

}
