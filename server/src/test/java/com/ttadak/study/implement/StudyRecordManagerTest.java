package com.ttadak.study.implement;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import com.ttadak.study.domain.Activity;
import com.ttadak.study.domain.SentenceRecord;
import com.ttadak.study.domain.StudyRecord;
import com.ttadak.study.fixture.SentenceRecordFixture;
import com.ttadak.study.fixture.StudyRecordFixture;
import com.ttadak.study.infrastructure.SentenceRecordRepository;
import com.ttadak.study.infrastructure.StudyRecordRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;

@RequiredArgsConstructor
@IntegrationTest
class StudyRecordManagerTest {

    private static final Long SECTION_ID = 1L;
    private static final LocalDateTime DELETED_AT = LocalDateTime.of(2026, 12, 11, 10, 0);

    private final StudyRecordManager studyRecordManager;
    private final StudyRecordRepository studyRecordRepository;
    private final SentenceRecordRepository sentenceRecordRepository;

    @Covers("174:AC-1")
    @Test
    void 회차의_학습_기록을_지우면_그_회차의_학습_기록과_문장_기록이_넘긴_시각으로_삭제_상태가_된다() {
        StudyRecord trace = studyRecordRepository.save(
            StudyRecordFixture.studyRecord()
                .sectionId(SECTION_ID)
                .activity(Activity.TRACE)
                .create()
        );
        StudyRecord recall = studyRecordRepository.save(
            StudyRecordFixture.studyRecord()
                .sectionId(SECTION_ID)
                .activity(Activity.RECALL)
                .create()
        );
        sentenceRecordRepository.save(
            SentenceRecordFixture.sentenceRecord()
                .studyRecordId(trace.getId())
                .sentenceId(1L)
                .create()
        );
        sentenceRecordRepository.save(
            SentenceRecordFixture.sentenceRecord()
                .studyRecordId(recall.getId())
                .sentenceId(1L)
                .create()
        );

        studyRecordManager.delete(List.of(SECTION_ID), DELETED_AT);

        assertThat(studyRecordRepository.findAll()).hasSize(2).allSatisfy(studyRecord -> {
            assertThat(studyRecord.isDeleted()).isTrue();
            assertThat(studyRecord.getDeletedAt()).isEqualTo(DELETED_AT);
        });
        assertThat(sentenceRecordRepository.findAll()).hasSize(2).allSatisfy(sentenceRecord -> {
            assertThat(sentenceRecord.isDeleted()).isTrue();
            assertThat(sentenceRecord.getDeletedAt()).isEqualTo(DELETED_AT);
        });
    }

    @Covers("174:AC-2")
    @Test
    void 회차의_학습_기록을_지워도_다른_회차의_학습_기록과_문장_기록은_삭제_상태가_아니다() {
        Long otherSectionId = 2L;
        StudyRecord studyRecord = studyRecordRepository.save(
            StudyRecordFixture.studyRecord()
                .sectionId(SECTION_ID)
                .create()
        );
        StudyRecord otherStudyRecord = studyRecordRepository.save(
            StudyRecordFixture.studyRecord()
                .sectionId(otherSectionId)
                .create()
        );
        sentenceRecordRepository.save(
            SentenceRecordFixture.sentenceRecord()
                .studyRecordId(studyRecord.getId())
                .create()
        );
        SentenceRecord otherSentenceRecord = sentenceRecordRepository.save(
            SentenceRecordFixture.sentenceRecord()
                .studyRecordId(otherStudyRecord.getId())
                .create()
        );

        studyRecordManager.delete(List.of(SECTION_ID), DELETED_AT);

        assertThat(studyRecordRepository.findById(otherStudyRecord.getId()).orElseThrow().isDeleted()).isFalse();
        assertThat(sentenceRecordRepository.findById(otherSentenceRecord.getId()).orElseThrow().isDeleted()).isFalse();
    }

}
