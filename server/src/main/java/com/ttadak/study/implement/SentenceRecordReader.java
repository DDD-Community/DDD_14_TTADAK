package com.ttadak.study.implement;

import com.ttadak.shared.entity.EntityStatus;
import com.ttadak.study.domain.SentenceRecord;
import com.ttadak.study.domain.SentenceRecords;
import com.ttadak.study.infrastructure.SentenceRecordRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class SentenceRecordReader {

    private final SentenceRecordRepository sentenceRecordRepository;

    public SentenceRecords findAll(Long studyRecordId) {
        List<SentenceRecord> sentenceRecords = sentenceRecordRepository.findAllByStudyRecordIdAndStatus(
            studyRecordId,
            EntityStatus.ACTIVE
        );

        return new SentenceRecords(sentenceRecords);
    }

}
