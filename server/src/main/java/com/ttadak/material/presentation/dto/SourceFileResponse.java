package com.ttadak.material.presentation.dto;

import com.ttadak.material.domain.SourceFile;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record SourceFileResponse(
    @Schema(description = "파일의 순번. 파일 이름의 자연 정렬 순서다", example = "1")
    int seq,

    @Schema(description = "올린 파일의 이름", example = "1장.txt")
    String name,

    @Schema(description = "파일 형식. PDF, TXT, MD, DOCX", example = "TXT")
    String type,

    @Schema(description = "파일 크기 (바이트)", example = "2048")
    long bytes
) {

    public static SourceFileResponse from(SourceFile sourceFile) {
        return SourceFileResponse.builder()
            .seq(sourceFile.seq())
            .name(sourceFile.name())
            .type(sourceFile.type())
            .bytes(sourceFile.bytes())
            .build();
    }

}
