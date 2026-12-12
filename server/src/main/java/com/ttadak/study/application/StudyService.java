package com.ttadak.study.application;

import com.ttadak.section.domain.Section;
import com.ttadak.section.domain.Sentence;
import com.ttadak.section.implement.SectionReader;
import com.ttadak.section.implement.SentenceReader;
import com.ttadak.study.application.dto.OpenStudy;
import com.ttadak.study.application.dto.OpenedStudy;
import com.ttadak.study.application.dto.RecordCellCounts;
import com.ttadak.study.application.dto.StudyResult;
import com.ttadak.study.domain.SentenceRecords;
import com.ttadak.study.domain.StudyRecord;
import com.ttadak.study.implement.SentenceRecordReader;
import com.ttadak.study.implement.StudyRecordManager;
import com.ttadak.study.implement.StudyRecordReader;
import com.ttadak.study.implement.SubmittedCellCount;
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

}
