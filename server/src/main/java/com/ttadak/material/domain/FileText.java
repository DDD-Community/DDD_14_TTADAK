package com.ttadak.material.domain;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record FileText(
    Integer fileSeq,
    String text
) {

    /** 코드 포인트 하나를 한 글자로 센다. 공백은 세고 줄바꿈(\n, \r)은 세지 않는다 (LOG-410 글자 수). */
    public int countCharacters() {
        return (int) text.codePoints()
            .filter(codePoint -> codePoint != '\n' && codePoint != '\r')
            .count();
    }

}
