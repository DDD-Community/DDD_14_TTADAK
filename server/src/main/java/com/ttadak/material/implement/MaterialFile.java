package com.ttadak.material.implement;

import com.ttadak.material.domain.FileFormat;

/**
 * 올린 파일 하나. 비동기 추출에서 쓰려고 요청의 파일에서 바이트를 미리 읽어 둔다.
 */
public record MaterialFile(
    String fileName,
    byte[] content,
    long size
) {

    /** {@link FileValidator}가 받은 파일의 형식이다. 검사하지 않은 파일이면 버그다. */
    public FileFormat format() {
        return FileFormat.fromFileName(fileName)
            .orElseThrow(() -> new IllegalStateException("형식을 검사하지 않은 파일입니다. fileName=" + fileName));
    }

}
