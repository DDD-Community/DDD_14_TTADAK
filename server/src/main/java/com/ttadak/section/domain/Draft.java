package com.ttadak.section.domain;

import java.util.List;
import java.util.stream.Collectors;

/** 초안. 회차 나누기의 결과이고, 회차의 순서는 목록의 순서다. */
public record Draft(
    List<DraftSection> sections
) {

    public Draft {
        sections = List.copyOf(sections);
    }

    public static Draft of(List<DraftSection> sections) {
        return new Draft(sections);
    }

    /** 원문 전체를 회차 하나로 만든 초안. NONE의 AI가 실패할 때 대신 만든다. */
    public static Draft unsplit(String materialTitle, String sourceText) {
        DraftSection section = DraftSection.fromSourceText(materialTitle, sourceText);

        return new Draft(List.of(section));
    }

    /** 결과 검사. 회차가 1개 이상이고, 회차마다 제목, 글, 키워드가 있고, 회차의 글을 이은 글이 공백과 줄바꿈을 빼면 원문과 같은지 본다. */
    public boolean isSplitOf(String sourceText) {
        if (sections.isEmpty() || !sections.stream().allMatch(DraftSection::isComplete)) {
            return false;
        }
        String joined = sections.stream()
            .map(DraftSection::content)
            .collect(Collectors.joining());

        String joinedWithoutWhitespace = withoutWhitespace(joined);
        String sourceWithoutWhitespace = withoutWhitespace(sourceText);

        return joinedWithoutWhitespace.equals(sourceWithoutWhitespace);
    }

    public int characterCount() {
        return sections.stream()
            .mapToInt(DraftSection::characterCount)
            .sum();
    }

    public int estimatedMinutes() {
        return EstimatedMinutes.of(characterCount());
    }

    private static String withoutWhitespace(String text) {
        return text.codePoints()
            .filter(codePoint -> !Character.isWhitespace(codePoint))
            .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
            .toString();
    }

}
