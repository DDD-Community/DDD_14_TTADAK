package com.ttadak.study.implement;

import com.ttadak.study.domain.SentenceRecord;
import com.ttadak.study.domain.SentenceRecords;
import com.ttadak.study.domain.StudyRecord;
import com.ttadak.study.infrastructure.SentenceRecordRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Component
public class SentenceRecordWriter {

    private final StudyRecordReader studyRecordReader;
    private final SentenceRecordReader sentenceRecordReader;
    private final SentenceRecordRepository sentenceRecordRepository;

    /**
     * 판을 잡아 둔 채 판의 문장 기록을 읽고 새 기록을 남긴다. 같은 판의 요청은 차례로 처리되어, 뒤 요청은 앞 요청이 남긴 기록을 보고 판을 끝낸다(ADR-0015). 기록과 판의
     * 완료는 함께 저장된다.
     */
    @Transactional
    public WrittenSentenceRecord write(Long memberId, Long studyRecordId, NewSentence newSentence, LocalDateTime now) {
        StudyRecord studyRecord = studyRecordReader.findForWrite(memberId, studyRecordId);
        SentenceRecords sentenceRecords = sentenceRecordReader.findAll(studyRecordId);

        Optional<SentenceRecord> written = studyRecord.writeSentence(
            newSentence.sentenceId(),
            newSentence.firstCorrectCount(),
            newSentence.durationSec(),
            newSentence.completedAt(),
            sentenceRecords,
            now
        );
        if (written.isEmpty()) {
            return new WrittenSentenceRecord(studyRecord, sentenceRecords, false);
        }

        SentenceRecord saved = sentenceRecordRepository.save(written.get());

        return new WrittenSentenceRecord(studyRecord, sentenceRecords.with(saved), true);
    }

}
