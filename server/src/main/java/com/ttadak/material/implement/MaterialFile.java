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
                    "형식을 검사하지 않은 파일 - size=" + size
                )
            );
    }

    /**
     * record의 기본 toString은 파일 이름을 담는다. 이 객체는 {@code @Async} 메서드의 인자라서 예외가 빠져나오면 비동기 예외 처리기가 인자를 toString으로 로그에
     * 남긴다. 처리기는 인자를 가리지 않고 남기므로, 개인정보인 파일 이름은 이 타입이 막아 이름과 내용 없이 크기만 남긴다.
     */
    @Override
    public String toString() {
        return "MaterialFile[size=" + size + "]";
    }

}
