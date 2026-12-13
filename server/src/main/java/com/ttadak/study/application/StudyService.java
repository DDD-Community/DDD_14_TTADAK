package com.ttadak.study.application;

import com.ttadak.section.domain.Section;
import com.ttadak.section.domain.Sentence;
import com.ttadak.section.implement.SectionReader;
import com.ttadak.section.implement.SentenceReader;
import com.ttadak.study.application.dto.NewSentenceRecord;
import com.ttadak.study.application.dto.OpenSentence;
import com.ttadak.study.application.dto.OpenStudy;
import com.ttadak.study.application.dto.OpenedStudy;
import com.ttadak.study.application.dto.RecordCellCounts;
import com.ttadak.study.application.dto.StudyResult;
import com.ttadak.study.domain.SentenceRecords;
import com.ttadak.study.domain.StudyRecord;
import com.ttadak.study.implement.LastStudiedAtRecorder;
import com.ttadak.study.implement.NewSentence;
import com.ttadak.study.implement.SentenceRecordReader;
import com.ttadak.study.implement.StudyRecordManager;
import com.ttadak.study.implement.StudyRecordReader;
import com.ttadak.study.implement.SubmittedCellCount;
import com.ttadak.study.implement.WrittenSentenceRecord;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class StudyService {

    private final SectionReader sectionReader;
    private final SentenceReader sentenceReader;
    private final StudyRecordManager studyRecordManager;
    private final StudyRecordReader studyRecordReader;
    private final SentenceRecordReader sentenceRecordReader;
    private final LastStudiedAtRecorder lastStudiedAtRecorder;

    /** 판을 만드는 저장과 제약 위반 뒤의 다시 읽기가 다른 트랜잭션이어야 해서 트랜잭션을 열지 않는다. */
    public OpenedStudy open(Long memberId, OpenStudy openStudy) {
        Long sectionId = openStudy.sectionId();
        Section section = sectionReader.find(memberId, sectionId);

        StudyRecord studyRecord = studyRecordManager
            .open(memberId, sectionId, openStudy.activity(), LocalDateTime.now());

        List<Sentence> sentences = sentenceReader.findAll(sectionId);
        SentenceRecords sentenceRecords = sentenceRecordReader.findAll(studyRecord.getId());

        return OpenedStudy.of(studyRecord, section, sentences, sentenceRecords);
    }

    /** 칸 수를 검사할 문장과 진행 값을 셀 문장 기록을 같은 트랜잭션에서 읽는다. */
    @Transactional
    public StudyResult recordCellCounts(Long memberId, RecordCellCounts recordCellCounts) {
        StudyRecord studyRecord = studyRecordReader.find(memberId, recordCellCounts.studyRecordId());

        List<Sentence> sentences = sentenceReader.findAll(studyRecord.getSectionId());
        SentenceRecords sentenceRecords = sentenceRecordReader.findAll(studyRecord.getId());

        List<SubmittedCellCount> submittedCellCounts = recordCellCounts.toSubmittedCellCounts();
        studyRecordManager.recordCellCounts(
            studyRecord,
            submittedCellCounts,
            sentences,
            sentenceRecords,
            LocalDateTime.now()
        );

        return StudyResult.of(studyRecord, sentenceRecords);
    }

    /** 연 문장의 순번을 판의 이어 하기 위치로 남긴다. 판을 읽은 트랜잭션에서 저장해야 바뀐 칼럼만 UPDATE된다. */
    @Transactional
    public void updateLastOpenedSeq(Long memberId, OpenSentence openSentence) {
        StudyRecord studyRecord = studyRecordReader.find(memberId, openSentence.studyRecordId());
        int sentenceCount = sentenceReader.count(studyRecord.getSectionId());

        studyRecordManager.openSentence(studyRecord, openSentence.seq(), sentenceCount);
    }

    /**
     * 판에 문장 기록을 남기고, 새 기록이면 그 뒤에 자료의 최근 학습 시각을 바꾼다. 둘은 다른 트랜잭션이어야 해서 트랜잭션을 열지 않는다(ADR-0015). 판이 없으면 기록을 남기기
     * 전에 거절한다.
     */
    public StudyResult writeSentenceRecord(Long memberId, NewSentenceRecord newSentenceRecord) {
        Long studyRecordId = newSentenceRecord.studyRecordId();
        StudyRecord studyRecord = studyRecordReader.find(memberId, studyRecordId);
        Section section = sectionReader.find(memberId, studyRecord.getSectionId());
        LocalDateTime now = LocalDateTime.now();

        NewSentence newSentence = newSentenceRecord.toNewSentence();
        WrittenSentenceRecord written = studyRecordManager.writeSentence(memberId, studyRecordId, newSentence, now);
        if (written.written()) {
            lastStudiedAtRecorder.record(section.getMaterialId(), now);
        }

        return StudyResult.of(written.studyRecord(), written.sentenceRecords());
    }

}
