package com.ttadak.section.domain;

import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** 따라 쓰기가 진행 중인 회차의 id 목록과 완료한 회차의 id 목록. 학습 도메인이 만든다. */
public record TypingSectionIds(
    Set<Long> inProgressSectionIds,
    Set<Long> completedSectionIds
) {

    /** 진행 중인 회차와 완료한 회차는 겹치지 않는다. 겹치면 학습 도메인이 잘못 만든 것이다. */
    public TypingSectionIds {
        inProgressSectionIds = Set.copyOf(inProgressSectionIds);
        completedSectionIds = Set.copyOf(completedSectionIds);

        Set<Long> overlapped = new HashSet<>(inProgressSectionIds);
        overlapped.retainAll(completedSectionIds);
        if (!overlapped.isEmpty()) {
            throw new CustomException(
                ErrorCode.DEFAULT_INTERNAL_ERROR,
                "진행 중이면서 완료한 회차 - sectionIds=" + overlapped
            );
        }
    }

    /** 회차의 단계 상태. TYPING, BLANKS, RECALL의 차례다. 1사이클에 빈칸과 백지는 시작 전이다. */
    public List<SectionStep> stepsOf(Long sectionId) {
        return List.of(
            new SectionStep(Activity.TYPING, typingStatusOf(sectionId)),
            new SectionStep(Activity.BLANKS, StepStatus.NOT_STARTED),
            new SectionStep(Activity.RECALL, StepStatus.NOT_STARTED)
        );
    }

    private StepStatus typingStatusOf(Long sectionId) {
        if (inProgressSectionIds.contains(sectionId)) {
            return StepStatus.IN_PROGRESS;
        }
        if (completedSectionIds.contains(sectionId)) {
            return StepStatus.COMPLETED;
        }

        return StepStatus.NOT_STARTED;
    }

}
