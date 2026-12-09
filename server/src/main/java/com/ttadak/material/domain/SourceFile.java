package com.ttadak.material.domain;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record SourceFile(
    int seq,
    String name,
    FileFormat type,
    Integer pageCount
) {

    /** 쪽수가 없는 원본 파일이다. PDF가 아니면 쪽수가 없다. */
    public static SourceFile withoutPageCount(int seq, String name, FileFormat type) {
        return new SourceFile(seq, name, type, null);
    }

}
