package com.ttadak.study.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** 판 하나의 문장 기록. */
public record SentenceRecords(
    List<SentenceRecord> values
) {

    public SentenceRecords {
        values = List.copyOf(values);
    }

    public boolean contains(Long sentenceId) {
        return values.stream()
            .anyMatch(sentenceRecord -> sentenceRecord.getSentenceId().equals(sentenceId));
    }

    /** 이 문장 기록을 더한 문장 기록. */
    public SentenceRecords with(SentenceRecord sentenceRecord) {
        List<SentenceRecord> added = new ArrayList<>(values);
        added.add(sentenceRecord);

        return new SentenceRecords(added);
    }

    public Set<Long> sentenceIds() {
        return values.stream()
            .map(SentenceRecord::getSentenceId)
            .collect(Collectors.toUnmodifiableSet());
    }

    /** 처음에 맞힌 칸 수 합 ÷ 문장 기록의 칸 수 합을 정수 %로 내림한다(LOG-710). 문장 기록이 없거나 칸 수 합이 0이면 null이다. */
    public Integer accuracyPercent() {
        int cellCount = values.stream()
            .mapToInt(sentenceRecord -> sentenceRecord.getDetail().cellCount())
            .sum();
        if (cellCount == 0) {
            return null;
        }

        int firstCorrectCount = values.stream()
            .mapToInt(sentenceRecord -> sentenceRecord.getDetail().firstCorrectCount())
            .sum();

        return (int) ((long) firstCorrectCount * 100 / cellCount);
    }

}
