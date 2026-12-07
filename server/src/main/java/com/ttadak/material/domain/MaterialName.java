package com.ttadak.material.domain;

import com.ttadak.shared.error.CustomException;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.List;

@Embeddable
public record MaterialName(

    @Column(name = "title", nullable = false, length = 50)
    String value

) {

    public static final int MAX_LENGTH = 30;

    public MaterialName {
        if (value == null || value.isBlank()) {
            throw CustomException.validation("title", "자료 이름은 비어 있을 수 없습니다.");
        }
        if (value.length() > MAX_LENGTH) {
            throw CustomException.validation("title", "자료 이름은 %d자 이하여야 합니다.".formatted(MAX_LENGTH));
        }
    }

    /**
     * 올린 파일의 이름으로 자료 이름을 만든다. 1개면 확장자를 뺀 파일 이름, 여러 개면 "첫 파일 이름 외 n개"이고, 30자를 넘으면 30자에서 자른다
     * (LOG-107 자료 이름).
     */
    public static MaterialName fromFileNames(List<String> fileNames) {
        String first = withoutExtension(fileNames.getFirst());
        String name = fileNames.size() == 1 ? first : "%s 외 %d개".formatted(first, fileNames.size() - 1);
        return new MaterialName(name.length() > MAX_LENGTH ? name.substring(0, MAX_LENGTH) : name);
    }

    /** 확장자를 빼면 이름이 비는 파일(예: ".txt")은 파일 이름 전체를 쓴다. */
    private static String withoutExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex < 0 || fileName.substring(0, dotIndex).isBlank()) {
            return fileName;
        }
        return fileName.substring(0, dotIndex);
    }

}
