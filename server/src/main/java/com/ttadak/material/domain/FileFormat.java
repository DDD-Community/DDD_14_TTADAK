package com.ttadak.material.domain;

import java.util.Arrays;
import java.util.Optional;

public enum FileFormat {

    TXT,
    MD,
    DOCX,
    PDF;

    /** 파일 이름의 마지막 확장자로 형식을 정한다. 대소문자는 가리지 않는다 (LOG-101 형식 판별). */
    public static Optional<FileFormat> fromFileName(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex < 0) {
            return Optional.empty();
        }

        String extension = fileName.substring(dotIndex + 1);
        return Arrays.stream(values())
            .filter(format -> format.name().equalsIgnoreCase(extension))
            .findFirst();
    }

}
