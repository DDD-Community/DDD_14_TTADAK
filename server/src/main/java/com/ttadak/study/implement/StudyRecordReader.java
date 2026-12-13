package com.ttadak.study.implement;

import com.ttadak.shared.entity.EntityStatus;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import com.ttadak.study.domain.StudyRecord;
import com.ttadak.study.infrastructure.StudyRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Component
public class StudyRecordReader {

    /** 같은 판의 앞 요청을 기다리는 시간의 상한(ADR-0015, 2026-12-12 사용자 결정). */
    private static final String LOCK_TIMEOUT = "3s";

    private final StudyRecordRepository studyRecordRepository;

    public StudyRecord find(Long memberId, Long studyRecordId) {
        return studyRecordRepository.findByIdAndMemberIdAndStatus(studyRecordId, memberId, EntityStatus.ACTIVE)
            .orElseThrow(() -> new CustomException(ErrorCode.DEFAULT_NOT_FOUND));
    }

    /**
     * 문장 기록을 남길 판을 찾는다. 같은 판의 저장 요청이 차례로 처리되도록 판을 이 트랜잭션이 끝날 때까지 잡아 두고, 앞 요청을 3초 넘게 기다리면 중단한다(ADR-0015).
     */
    @Transactional
    public StudyRecord findForWrite(Long memberId, Long studyRecordId) {
        studyRecordRepository.setLocalLockTimeout(LOCK_TIMEOUT);

        return studyRecordRepository.findWithLockByIdAndMemberIdAndStatus(studyRecordId, memberId, EntityStatus.ACTIVE)
            .orElseThrow(() -> new CustomException(ErrorCode.DEFAULT_NOT_FOUND));
    }

}
