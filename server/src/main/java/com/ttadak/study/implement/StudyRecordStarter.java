package com.ttadak.study.implement;

import com.ttadak.study.domain.Activity;
import com.ttadak.study.domain.StudyRecord;
import com.ttadak.study.infrastructure.SentenceRecordRepository;
import com.ttadak.study.infrastructure.StudyRecordRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@RequiredArgsConstructor
@Component
public class StudyRecordStarter {

    private final StudyRecordRepository studyRecordRepository;
    private final SentenceRecordRepository sentenceRecordRepository;

    /**
     * 새 판을 시작하고 같은 회원, 회차, 단계의 앞 판의 문장 기록을 지운다(R-STUDY-4). 둘은 함께 성공하거나 함께 실패한다(ADR-0014). 진행 중인 판의 유니크 제약에
     * 걸리면 이 트랜잭션은 롤백되고, 위반은 부른 쪽이 잡는다.
     */
    @Transactional
    public StudyRecord start(Long memberId, Long sectionId, Activity activity, LocalDateTime now) {
        StudyRecord started = studyRecordRepository.saveAndFlush(StudyRecord.start(memberId, sectionId, activity, now));

        int deletedCount = sentenceRecordRepository.deleteAllOfOtherStudyRecords(
            memberId,
            sectionId,
            activity,
            started.getId(),
            now
        );
        log.info(
            "[StudyRecordStarter] 판 시작 - studyRecordId={}, memberId={}, sectionId={}, deletedSentenceRecordCount={}",
            started.getId(),
            memberId,
            sectionId,
            deletedCount
        );

        return started;
    }

}
