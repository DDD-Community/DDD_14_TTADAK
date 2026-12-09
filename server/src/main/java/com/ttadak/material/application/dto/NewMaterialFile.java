package com.ttadak.material.application.dto;

import com.ttadak.material.implement.MaterialFile;
import lombok.AccessLevel;
import lombok.Builder;

/**
 * 올린 파일 하나. 응답 뒤의 글 뽑기에서는 요청의 파일을 읽을 수 없어, 컨트롤러가 바이트를 미리 읽어 둔다.
 */
@Builder(access = AccessLevel.PRIVATE)
public record NewMaterialFile(
    String fileName,
    byte[] content
) {

    public static NewMaterialFile of(String fileName, byte[] content) {
        return NewMaterialFile.builder()
            .fileName(fileName)
            .content(content)
            .build();
    }

    public MaterialFile toMaterialFile() {
        return new MaterialFile(fileName, content, content.length);
    }

}
