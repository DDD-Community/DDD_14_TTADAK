package com.ttadak.section.implement;

import com.ttadak.section.domain.DraftSection;
import java.util.List;

/** 나눈 회차 하나. 제목과 키워드는 고치기 전의 값이다. */
public record SplitSection(
    String title,
    List<String> keywords,
    String content
) {

    public DraftSection toDraftSection() {
        return DraftSection.fromAi(title, keywords, content);
    }

}
