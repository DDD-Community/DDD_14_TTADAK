package com.ttadak.section.domain;

import com.ttadak.shared.error.CustomException;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/** 초안. 회차 나누기의 결과이고, 회차의 순서는 목록의 순서다. */
public record Draft(
    List<DraftSection> sections
) {

    private static final int MIN_SECTION_COUNT_FOR_LENGTH_RULE = 2;
    private static final int MIN_SECTION_CHARACTER_COUNT = 600;
    private static final int MAX_SECTION_CHARACTER_COUNT = 1_800;
    private static final int MAX_TOTAL_CHARACTER_COUNT = 100_000;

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

    /** 회원이 조정한 초안을 확정해 회차를 순서 1부터 만든다. 검사를 모두 끝낸 뒤에 회차를 돌려준다. */
    public List<Section> confirm(Long materialId) {
        if (sections.isEmpty()) {
            throw CustomException.validation("sections", "회차는 1개 이상이어야 합니다.");
        }

        List<Section> confirmedSections = IntStream.range(0, sections.size())
            .mapToObj(index -> Section.confirm(materialId, index + 1, sections.get(index)))
            .toList();
        validateSectionLengths();
        if (characterCount() > MAX_TOTAL_CHARACTER_COUNT) {
            throw CustomException.validation("sections", "회차 글자 수의 합은 100,000자 이하여야 합니다.");
        }

        return confirmedSections;
    }

    /** 회차가 2개 이상이면 회차마다 600자 이상 1,800자 이하다. 회차가 1개이면 분량을 제한하지 않는다 (R-SECTION-8). */
    private void validateSectionLengths() {
        if (sections.size() < MIN_SECTION_COUNT_FOR_LENGTH_RULE) {
            return;
        }
        for (int index = 0; index < sections.size(); index++) {
            int characterCount = sections.get(index).characterCount();

            if (characterCount < MIN_SECTION_CHARACTER_COUNT || characterCount > MAX_SECTION_CHARACTER_COUNT) {
                throw CustomException.validation(
                    "sections[" + index + "].content",
                    "회차가 2개 이상이면 회차의 글은 600자 이상 1,800자 이하여야 합니다."
                );
            }
        }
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
