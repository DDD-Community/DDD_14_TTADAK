package com.ttadak.material.implement;

/**
 * 파일이 그 형식이 아니거나, 손상됐거나, 암호가 걸려 글을 뽑지 못했다(LOG-106 시그니처). 파일의 문제라 다시 시도하지 않는다 (LOG-208 실패).
 */
public class FileNotReadableException extends RuntimeException {

    public FileNotReadableException(Throwable cause) {
        super("파일을 읽지 못했습니다.", cause);
    }

}
