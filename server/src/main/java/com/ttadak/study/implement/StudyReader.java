package com.ttadak.study.implement;

import com.ttadak.section.domain.TypingSectionIds;
import com.ttadak.shared.entity.EntityStatus;
import com.ttadak.study.domain.Activity;
import com.ttadak.study.domain.StudyRecord;
import com.ttadak.study.domain.TypingRecords;
import com.ttadak.study.infrastructure.StudyRecordRepository;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class StudyReader {

    private final StudyRecordRepository studyRecordRepository;

    /** 받은 자료들 중 회차에 학습 기록이 하나라도 있는 자료의 id를 읽는다. 판이 진행 중이든 완료했든 같다. */
    public Set<Long> findStartedMaterialIds(Collection<Long> materialIds) {
        List<Long> startedMaterialIds = studyRecordRepository.findMaterialIdsByMaterialIdInAndStatus(
            materialIds,
            EntityStatus.ACTIVE
        );

        return new HashSet<>(startedMaterialIds);
    }

    /** 받은 회차들의 따라 쓰기 판으로 진행 중인 회차와 완료한 회차를 찾는다. 회차는 요청한 회원의 자료에서 읽은 것이라 회원으로 거르지 않는다. */
    public TypingSectionIds findTypingSectionIds(Collection<Long> sectionIds) {
        List<StudyRecord> studyRecords = studyRecordRepository.findBySectionIdInAndActivityAndStatus(
            sectionIds,
            Activity.TYPING,
            EntityStatus.ACTIVE
        );

        return new TypingRecords(studyRecords).toTypingSectionIds();
    }

}
