package com.ttadak.material.implement;

/**
 * 글 파일이 아니거나(LOG-106 시그니처) 글자 인코딩을 판별하지 못했다(LOG-202 인코딩). 파일의 문제라 다시 시도하지 않는다 (LOG-208 실패).
 */
public class EncodingNotDetectedException extends RuntimeException {

    public EncodingNotDetectedException() {
        super("인코딩을 판별하지 못했습니다.");
    }

}
