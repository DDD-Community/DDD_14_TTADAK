package com.ttadak.study.domain;

import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 판에 남긴 회차의 문장마다의 칸 수. 순번의 순서다. */
public record CellCounts(
    List<CellCount> values
) {

    private static final String FIELD = "cellCounts";

    public CellCounts {
        values = List.copyOf(values);
    }

    /** 보낸 칸 수가 회차의 문장과 하나씩 맞으면 문장의 순번을 붙여 만든다. 빠진 문장, 같은 문장 둘, 이 회차가 아닌 문장은 거절한다. */
    public static CellCounts of(List<SentenceCellCount> submitted, Map<Long, Integer> seqBySentenceId) {
        long distinctCount = submitted.stream()
            .map(SentenceCellCount::sentenceId)
            .distinct()
            .count();
        boolean isAllInSection = submitted.stream()
            .allMatch(cellCount -> seqBySentenceId.containsKey(cellCount.sentenceId()));

        if (distinctCount != submitted.size() || submitted.size() != seqBySentenceId.size() || !isAllInSection) {
            throw CustomException.validation(FIELD, "회차의 문장마다 칸 수를 하나씩 보내야 합니다.");
        }

        List<CellCount> values = submitted.stream()
            .map(
                cellCount -> new CellCount(
                    cellCount.sentenceId(),
                    seqBySentenceId.get(cellCount.sentenceId()),
                    cellCount.cellCount()
                )
            )
            .sorted(Comparator.comparingInt(CellCount::seq))
            .toList();

        return new CellCounts(values);
    }

    /** 판에 남긴 그 문장의 칸 수. 판의 칸 수에 없는 문장이면 찾지 못한 것으로 거절한다. */
    public int cellCountOf(Long sentenceId) {
        return values.stream()
            .filter(cellCount -> cellCount.sentenceId().equals(sentenceId))
            .findFirst()
            .map(CellCount::cellCount)
            .orElseThrow(() -> new CustomException(ErrorCode.DEFAULT_NOT_FOUND));
    }

    public int totalCellCount() {
        return values.stream()
            .mapToInt(CellCount::cellCount)
            .sum();
    }

    /** 씀인 문장의 칸 수 합 ÷ 모든 문장의 칸 수 합을 정수 %로 내림한다(LOG-902). 모든 문장의 칸 수 합이 0이면 100이다. */
    public int progressPercent(Set<Long> recordedSentenceIds) {
        int total = totalCellCount();
        if (total == 0) {
            return 100;
        }

        int written = values.stream()
            .filter(cellCount -> isWritten(cellCount, recordedSentenceIds))
            .mapToInt(CellCount::cellCount)
            .sum();

        return (int) ((long) written * 100 / total);
    }

    public int remainingSentenceCount(Set<Long> recordedSentenceIds) {
        return (int) values.stream()
            .filter(cellCount -> !isWritten(cellCount, recordedSentenceIds))
            .count();
    }

    public boolean isAllWritten(Set<Long> recordedSentenceIds) {
        return remainingSentenceCount(recordedSentenceIds) == 0;
    }

    /**
     * 이어 열 문장의 순번(R-STUDY-7). 이어 하기 위치의 문장부터 뒤로 첫 안 씀 문장을 찾고, 없으면 앞에서부터 찾는다. 위치가 0이면 앞에서부터 찾는다. 안 씀 문장이 없으면
     * null이다.
     */
    public Integer resumeSeq(Set<Long> recordedSentenceIds, int lastOpenedSeq) {
        List<CellCount> unwritten = values.stream()
            .filter(cellCount -> !isWritten(cellCount, recordedSentenceIds))
            .toList();

        return unwritten.stream()
            .filter(cellCount -> cellCount.seq() >= lastOpenedSeq)
            .findFirst()
            .or(() -> unwritten.stream().findFirst())
            .map(CellCount::seq)
            .orElse(null);
    }

    /** 씀은 판에 문장 기록이 있거나 칸 수가 0인 문장이다(LOG-901). */
    private static boolean isWritten(CellCount cellCount, Set<Long> recordedSentenceIds) {
        return cellCount.cellCount() == 0 || recordedSentenceIds.contains(cellCount.sentenceId());
    }

}
