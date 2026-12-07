package com.ttadak.material.application.dto;

import com.ttadak.material.implement.MaterialFile;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record NewMaterialFile(
    String fileName,
    byte[] content,
    long size
) {

    public static NewMaterialFile of(String fileName, byte[] content, long size) {
        return NewMaterialFile.builder()
            .fileName(fileName)
            .content(content)
            .size(size)
            .build();
    }

    public MaterialFile toMaterialFile() {
        return new MaterialFile(fileName, content, size);
    }

}
