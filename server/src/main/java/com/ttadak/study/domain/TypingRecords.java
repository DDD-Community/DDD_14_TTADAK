package com.ttadak.study.domain;

import com.ttadak.section.domain.TypingSectionIds;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** 회차들의 따라 쓰기 판. */
public record TypingRecords(
    List<StudyRecord> values
) {

    public TypingRecords {
        values = List.copyOf(values);
    }

    /**
     * 진행 중인 판이 있는 회차는 진행 중인 회차다. 완료한 단계를 다시 하는 중인 회차도 같다. 진행 중인 판이 없고 완료한 판이 있는 회차는 완료한 회차다.
     */
    public TypingSectionIds toTypingSectionIds() {
        Set<Long> inProgressSectionIds = values.stream()
            .filter(StudyRecord::isInProgress)
            .map(StudyRecord::getSectionId)
            .collect(Collectors.toSet());

        Set<Long> completedSectionIds = values.stream()
            .filter(StudyRecord::isCompleted)
            .map(StudyRecord::getSectionId)
            .filter(sectionId -> !inProgressSectionIds.contains(sectionId))
            .collect(Collectors.toSet());

        return new TypingSectionIds(inProgressSectionIds, completedSectionIds);
    }

}
