package com.ttadak.material.domain;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record SourceFile(
    int seq,
    String name,
    FileFormat type,
    Integer pageCount
) {

}
