package com.ttadak.section.domain;

import java.util.List;

/** 자료의 회차 목록. 목록의 차례가 회차의 순서다. */
public record Sections(
    List<SectionSummary> sections
) {

    public Sections {
        sections = List.copyOf(sections);
    }

    public int characterCount() {
        return sections.stream()
            .mapToInt(SectionSummary::characterCount)
            .sum();
    }

    public List<Long> sectionIds() {
        return sections.stream()
            .map(SectionSummary::id)
            .toList();
    }

    public int estimatedMinutes() {
        return EstimatedMinutes.of(characterCount());
    }

}
