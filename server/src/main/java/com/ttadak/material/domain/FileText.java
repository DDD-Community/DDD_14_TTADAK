package com.ttadak.material.domain;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record FileText(
    Integer fileSeq,
    String text
) {

}
