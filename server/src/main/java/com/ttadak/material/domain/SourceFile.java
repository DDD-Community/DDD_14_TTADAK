package com.ttadak.material.domain;

import com.fasterxml.jackson.annotation.JsonInclude;

/** 글 뽑기 실패({@code failed})는 글 뽑기 실패로 표시한 원본 파일에만 JSON의 키로 낸다 (R-MAT-9). */
public record SourceFile(
    int seq,

    String name,

    FileFormat type,

    @JsonInclude(JsonInclude.Include.NON_DEFAULT)
    boolean failed
) {

    /** 글 뽑기 실패로 표시하지 않은 원본 파일이다. */
    public SourceFile(int seq, String name, FileFormat type) {
        this(seq, name, type, false);
    }

    public SourceFile markFailed() {
        return new SourceFile(seq, name, type, true);
    }

}
