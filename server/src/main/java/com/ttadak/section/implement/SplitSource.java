package com.ttadak.section.implement;

/** 회차 나누기의 입력. 자료의 이름과 원문이다. */
public record SplitSource(
    String materialTitle,
    String sourceText
) {

}
