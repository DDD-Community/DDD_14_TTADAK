package com.ttadak.section.implement;

import java.util.List;

/** 원문으로 회차를 받는다. 구현은 AI다. */
public interface SectionSplitter {

    /** 회차의 경계, 제목, 키워드를 함께 정한다. 나누지 못하면 예외를 던진다. */
    List<SplitSection> split(String sourceText);

    /** 경계를 정하지 않고 원문 전체를 정제한 회차 하나로 받는다. 받지 못하면 예외를 던진다. */
    SplitSection refine(String sourceText);

}
