package com.ttadak.material.implement;

import com.ttadak.material.domain.FileFormat;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;

/**
 * 올린 파일 하나. 비동기 추출에서 쓰려고 요청의 파일에서 바이트를 미리 읽어 둔다.
 */
public record MaterialFile(
    String fileName,
    byte[] content,
    long size
) {

    /** {@link FileValidator}가 받은 파일의 형식이다. 검사하지 않은 파일이면 고칠 버그라서 `DEFAULT_INTERNAL_ERROR`를 던진다. */
    public FileFormat format() {
        return FileFormat.fromFileName(fileName)
            .orElseThrow(
                () -> new CustomException(
                    ErrorCode.DEFAULT_INTERNAL_ERROR,
                    "형식을 검사하지 않은 파일 - fileName=" + fileName
                )
            );
    }

}
