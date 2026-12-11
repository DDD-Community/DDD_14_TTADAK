package com.ttadak.study.implement;

import com.ttadak.shared.entity.EntityStatus;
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

}
