package com.ttadak.material.implement;

/**
 * 파일의 글자 인코딩을 판별하지 못했다. 파일의 문제라 다시 시도하지 않는다 (LOG-202 인코딩, LOG-208 실패).
 */
public class EncodingNotDetectedException extends RuntimeException {

    public EncodingNotDetectedException() {
        super("인코딩을 판별하지 못했습니다.");
    }

}
