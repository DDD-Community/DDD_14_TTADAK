package com.ttadak.study.implement;

import com.ttadak.shared.entity.EntityStatus;
import com.ttadak.study.infrastructure.SentenceRecordRepository;
import com.ttadak.study.infrastructure.StudyRecordRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@RequiredArgsConstructor
@Component
public class StudyRecordManager {

    private final StudyRecordRepository studyRecordRepository;
    private final SentenceRecordRepository sentenceRecordRepository;

    /** 회차의 학습 기록과 그 학습 기록의 문장 기록을 삭제 상태로 바꾼다. */
    @Transactional
    public void delete(List<Long> sectionIds, LocalDateTime deletedAt) {
        sentenceRecordRepository.softDeleteByStudyRecordSectionIdInAndStatus(
            sectionIds,
            EntityStatus.ACTIVE,
            deletedAt
        );
        studyRecordRepository.softDeleteBySectionIdInAndStatus(sectionIds, EntityStatus.ACTIVE, deletedAt);

        log.info("[StudyRecordManager] 학습 기록 삭제 - sectionCount={}", sectionIds.size());
    }

    /** 회차의 학습 기록과 그 학습 기록의 문장 기록의 행을 DB에서 지운다. */
    @Transactional
    public void purge(List<Long> sectionIds) {
        sentenceRecordRepository.deleteByStudyRecordSectionIdIn(sectionIds);
        studyRecordRepository.deleteBySectionIdIn(sectionIds);

        log.info("[StudyRecordManager] 학습 기록 정리 - sectionCount={}", sectionIds.size());
    }

}
