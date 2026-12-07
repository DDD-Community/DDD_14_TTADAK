package com.ttadak.material.implement;

/**
 * 올린 파일 하나. 비동기 추출에서 쓰려고 요청의 파일에서 바이트를 미리 읽어 둔다.
 */
public record MaterialFile(
    String fileName,
    byte[] content,
    long size
) {

}
