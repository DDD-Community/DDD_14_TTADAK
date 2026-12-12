package com.ttadak.study.implement;

import com.ttadak.shared.entity.EntityStatus;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import com.ttadak.study.domain.StudyRecord;
import com.ttadak.study.infrastructure.StudyRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class StudyRecordReader {

    private final StudyRecordRepository studyRecordRepository;

    public StudyRecord find(Long memberId, Long studyRecordId) {
        return studyRecordRepository.findByIdAndMemberIdAndStatus(studyRecordId, memberId, EntityStatus.ACTIVE)
            .orElseThrow(() -> new CustomException(ErrorCode.DEFAULT_NOT_FOUND));
    }

}
