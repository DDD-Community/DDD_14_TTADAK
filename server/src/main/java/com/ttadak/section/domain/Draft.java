package com.ttadak.section.domain;

import com.ttadak.shared.error.CustomException;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/** 초안. 회차 나누기의 결과이고, 회차의 순서는 목록의 순서다. */
public record Draft(
    List<DraftSection> sections
) {

    private static final int MAX_TOTAL_CHARACTER_COUNT = 100_000;
    private static final int MIN_KEPT_PERCENT = 70;
    private static final int LOST_LINE_BREAK_LENGTH = 600;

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

    /**
     * 600자보다 짧은 회차를 이웃한 회차와 합친 초안. 앞뒤 가운데 합친 글이 1,800자 이하인 이웃과 합치고, 둘 다 되면 더 짧은 이웃과 합친다. 합칠 이웃이 없는
     * 회차는 그대로 둔다.
     */
    public Draft withShortSectionsMerged() {
        List<DraftSection> merged = new ArrayList<>(sections);
        int index = 0;
        while (index < merged.size()) {
            OptionalInt neighbor = mergeableNeighbor(merged, index);
            if (neighbor.isEmpty()) {
                index++;
                continue;
            }
            int first = Math.min(index, neighbor.getAsInt());
            DraftSection joined = merged.get(first).mergedWith(merged.get(first + 1));
            merged.set(first, joined);
            merged.remove(first + 1);
            index = first;
        }
        return new Draft(merged);
    }

    /** 짧은 회차가 합칠 이웃의 자리. 회차가 짧지 않거나 합칠 이웃이 없으면 비어 있다. */
    private static OptionalInt mergeableNeighbor(List<DraftSection> sections, int index) {
        DraftSection section = sections.get(index);
        if (!section.isShort()) {
            return OptionalInt.empty();
        }
        boolean canMergeWithPrevious = index > 0 && section.canMergeWith(sections.get(index - 1));
        boolean canMergeWithNext = index < sections.size() - 1 && section.canMergeWith(sections.get(index + 1));
        if (canMergeWithPrevious && canMergeWithNext) {
            boolean isNextShorter = sections.get(index + 1).characterCount() < sections.get(index - 1).characterCount();
            return OptionalInt.of(isNextShorter ? index + 1 : index - 1);
        }
        if (canMergeWithPrevious) {
            return OptionalInt.of(index - 1);
        }
        if (canMergeWithNext) {
            return OptionalInt.of(index + 1);
        }
        return OptionalInt.empty();
    }

    /** AI가 빠뜨리거나 다르게 옮긴 원문의 앞부분을 첫 회차의 글에 되돌린 초안. */
    public Draft withOpeningRestored(String sourceText) {
        if (sections.isEmpty()) {
            return this;
        }
        SourceOpening opening = SourceOpening.of(sourceText);
        List<DraftSection> restored = new ArrayList<>(sections);
        DraftSection restoredFirst = sections.getFirst().restoredBy(opening);
        restored.set(0, restoredFirst);

        return new Draft(restored);
    }

    /** 문단의 줄바꿈이 사라진 초안이다. 원문에 긴 줄이 없는데 600자 이상인 줄이 있다. */
    public boolean hasLostLineBreaks(String sourceText) {
        boolean hasLongContentLine = sections.stream()
            .map(DraftSection::content)
            .anyMatch(Draft::hasLongLine);

        return hasLongContentLine && !hasLongLine(sourceText);
    }

    /**
     * 결과 검사. 회차가 1개 이상이고, 회차마다 제목, 글, 키워드가 있고, 회차의 글을 이은 글의 글자와 숫자가 원문의 글자와 숫자에 같은 차례로 들어 있고,
     * 그 수가 원문의 70% 이상인지 본다. AI가 지운 마크다운 문법은 견주지 않는다.
     */
    public SplitCheck checkSplitOf(String sourceText) {
        if (sections.isEmpty() || !sections.stream().allMatch(DraftSection::isComplete)) {
            return SplitCheck.INCOMPLETE;
        }
        String joined = sections.stream()
            .map(DraftSection::content)
            .collect(Collectors.joining());

        int[] joinedLetters = lettersAndDigits(joined);
        int[] sourceLetters = lettersAndDigits(sourceText);

        if (!isInOrder(joinedLetters, sourceLetters)) {
            return SplitCheck.NOT_IN_SOURCE_ORDER;
        }
        if (!isEnough(joinedLetters.length, sourceLetters.length)) {
            return SplitCheck.TOO_MUCH_DROPPED;
        }
        return SplitCheck.PASSED;
    }

    /** 회원이 조정한 초안을 확정해 회차를 순서 1부터 만든다. 검사를 모두 끝낸 뒤에 회차를 돌려준다. */
    public List<Section> confirm(Long materialId) {
        if (sections.isEmpty()) {
            throw CustomException.validation("sections", "회차는 1개 이상이어야 합니다.");
        }

        List<Section> confirmedSections = IntStream.range(0, sections.size())
            .mapToObj(index -> Section.confirm(materialId, index + 1, sections.get(index)))
            .toList();
        if (characterCount() > MAX_TOTAL_CHARACTER_COUNT) {
            throw CustomException.validation("sections", "회차 글자 수의 합은 100,000자 이하여야 합니다.");
        }

        return confirmedSections;
    }

    public int characterCount() {
        return sections.stream()
            .mapToInt(DraftSection::characterCount)
            .sum();
    }

    public int estimatedMinutes() {
        return EstimatedMinutes.of(characterCount());
    }

    private static boolean hasLongLine(String text) {
        return text.lines()
            .anyMatch(line -> CharacterCount.of(line) >= LOST_LINE_BREAK_LENGTH);
    }

    /** AI가 원문의 글을 많이 빠뜨린 초안을 거른다. */
    private static boolean isEnough(int keptCount, int sourceCount) {
        return keptCount * 100L >= sourceCount * (long) MIN_KEPT_PERCENT;
    }

    private static int[] lettersAndDigits(String text) {
        return text.codePoints()
            .filter(Character::isLetterOrDigit)
            .toArray();
    }

    private static boolean isInOrder(int[] part, int[] whole) {
        int matched = 0;
        for (int codePoint : whole) {
            if (matched == part.length) {
                break;
            }
            if (codePoint == part[matched]) {
                matched++;
            }
        }
        return matched == part.length;
    }

}
