package com.ttadak.section.domain;

/** 결과 검사의 결과. 걸리면 처음 걸린 검사가 이유다. */
public enum SplitCheck {

    PASSED,
    /** 회차가 없거나, 제목, 글, 키워드가 빈 회차가 있다. */
    INCOMPLETE,
    /** 회차의 글에 원문에 없는 글이 있거나, 글의 차례가 원문과 다르다. */
    NOT_IN_SOURCE_ORDER,
    /** 회차의 글에 남은 글자와 숫자가 원문의 70%보다 적다. */
    TOO_MUCH_DROPPED;

    public boolean isPassed() {
        return this == PASSED;
    }

}
