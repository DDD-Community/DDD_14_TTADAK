package com.ttadak.section.implement;

import com.ttadak.section.domain.DraftSection;
import java.util.List;

/** 회원이 조정한 회차 하나. 제목과 키워드는 앞뒤 공백을 지우기 전의 값이다. */
public record AdjustedSection(
    String title,
    List<String> keywords,
    String content
) {

    public DraftSection toDraftSection() {
        return DraftSection.fromMember(title, keywords, content);
    }

}
