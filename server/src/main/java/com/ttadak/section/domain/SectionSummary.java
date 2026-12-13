package com.ttadak.section.domain;

import java.util.List;

/** 회차 목록에 보이는 회차의 값. 글(content)은 읽지 않는다. */
public record SectionSummary(
    Long id,
    int sectionOrder,
    String title,
    List<String> keywords,
    int characterCount
) {

    public int estimatedMinutes() {
        return EstimatedMinutes.of(characterCount);
    }

}
