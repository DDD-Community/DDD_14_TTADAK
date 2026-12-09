package com.ttadak.section.implement;

import java.util.List;

/** 원문을 회차로 나눈다. 회차의 경계, 제목, 키워드를 함께 정한다. 구현은 AI다. */
public interface SectionSplitter {

    /** 나누지 못하면 예외를 던진다. */
    List<SplitSection> split(String sourceText);

}
