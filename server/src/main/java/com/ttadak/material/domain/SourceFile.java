package com.ttadak.material.domain;

import com.fasterxml.jackson.annotation.JsonInclude;

/** 글 뽑기 실패({@code failed})는 글 뽑기 실패로 표시한 원본 파일에만 JSON의 키로 낸다 (R-MAT-9). */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record SourceFile(
    int seq,

    String name,

    FileFormat type,

    Integer pageCount,

    @JsonInclude(JsonInclude.Include.NON_DEFAULT)
    boolean failed
) {

    public SourceFile markFailed() {
        return new SourceFile(seq, name, type, pageCount, true);
    }

}
