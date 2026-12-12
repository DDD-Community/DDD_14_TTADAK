package com.ttadak.study.implement;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.section.domain.Sentence;
import com.ttadak.section.fixture.SentenceFixture;
import com.ttadak.section.infrastructure.SentenceRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import com.ttadak.shared.entity.EntityStatus;
import com.ttadak.study.domain.Activity;
import com.ttadak.study.domain.CellCount;
import com.ttadak.study.domain.SentenceCellCount;
import com.ttadak.study.domain.SentenceRecord;
import com.ttadak.study.domain.SentenceRecords;
import com.ttadak.study.domain.StudyRecord;
import com.ttadak.study.fixture.SentenceRecordFixture;
import com.ttadak.study.fixture.StudyRecordFixture;
import com.ttadak.study.infrastructure.SentenceRecordRepository;
import com.ttadak.study.infrastructure.StudyRecordRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;

@RequiredArgsConstructor
@IntegrationTest
class StudyRecordManagerTest {

    private static final Long MEMBER_ID = 1L;
    private static final Long SECTION_ID = 10L;
    private static final Long OTHER_SECTION_ID = 20L;
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 12, 10, 0);

    private final StudyRecordManager studyRecordManager;
    private final StudyRecordRepository studyRecordRepository;
    private final SentenceRecordRepository sentenceRecordRepository;
    private final SentenceRepository sentenceRepository;

    @Covers({"163:AC-1", "R-STUDY-3"})
    @Test
    void 진행_중인_판이_없으면_새_판을_시작한다() {
        StudyRecord opened = studyRecordManager.open(MEMBER_ID, SECTION_ID, Activity.TYPING, NOW);

        StudyRecord saved = studyRecordRepository.findById(opened.getId()).orElseThrow();
        assertThat(saved.getMemberId()).isEqualTo(MEMBER_ID);
        assertThat(saved.getSectionId()).isEqualTo(SECTION_ID);
        assertThat(saved.isInProgress()).isTrue();
        assertThat(saved.getStartedAt()).isEqualTo(NOW);
    }

    @Covers({"163:AC-2", "R-STUDY-3"})
    @Test
    void 진행_중인_판이_있으면_새_판을_만들지_않고_그_판을_이어_한다() {
        StudyRecord inProgress = studyRecordRepository.save(
            StudyRecordFixture.studyRecord()
                .memberId(MEMBER_ID)
                .sectionId(SECTION_ID)
                .create()
        );

        StudyRecord opened = studyRecordManager.open(MEMBER_ID, SECTION_ID, Activity.TYPING, NOW);

        assertThat(opened.getId()).isEqualTo(inProgress.getId());
        assertThat(studyRecordRepository.count()).isEqualTo(1);
    }

    @Covers({"163:AC-3", "R-STUDY-3", "R-STUDY-4"})
    @Test
    void 끝낸_판만_있으면_새_판을_시작하고_앞_판의_문장_기록은_지우고_학습_기록은_남긴다() {
        StudyRecord completed = studyRecordRepository.save(
            completed(
                StudyRecordFixture.studyRecord()
                    .memberId(MEMBER_ID)
                    .sectionId(SECTION_ID)
                    .create()
            )
        );
        SentenceRecord previousRecord = sentenceRecordRepository.save(
            SentenceRecordFixture.sentenceRecord()
                .studyRecordId(completed.getId())
                .sentenceId(11L)
                .create()
        );

        StudyRecord opened = studyRecordManager.open(MEMBER_ID, SECTION_ID, Activity.TYPING, NOW);

        assertThat(opened.getId()).isNotEqualTo(completed.getId());
        assertThat(studyRecordRepository.findById(completed.getId()).orElseThrow().isDeleted()).isFalse();
        SentenceRecord deleted = sentenceRecordRepository.findById(previousRecord.getId()).orElseThrow();
        assertThat(deleted.getStatus()).isEqualTo(EntityStatus.DELETED);
        assertThat(deleted.getDeletedAt()).isEqualTo(NOW);
    }

    @Covers("R-STUDY-4")
    @Test
    void 새_판을_시작해도_다른_회차의_판의_문장_기록은_지우지_않는다() {
        StudyRecord otherSection = studyRecordRepository.save(
            completed(
                StudyRecordFixture.studyRecord()
                    .memberId(MEMBER_ID)
                    .sectionId(OTHER_SECTION_ID)
                    .create()
            )
        );
        SentenceRecord otherSectionRecord = sentenceRecordRepository.save(
            SentenceRecordFixture.sentenceRecord()
                .studyRecordId(otherSection.getId())
                .sentenceId(21L)
                .create()
        );

        studyRecordManager.open(MEMBER_ID, SECTION_ID, Activity.TYPING, NOW);

        assertThat(sentenceRecordRepository.findById(otherSectionRecord.getId()).orElseThrow().isDeleted()).isFalse();
    }

    @Covers("163:AC-7")
    @Test
    void 남긴_칸_수가_DB에_남는다() {
        StudyRecord studyRecord = studyRecordRepository.save(
            StudyRecordFixture.studyRecord()
                .sectionId(SECTION_ID)
                .create()
        );
        List<Sentence> sentences = List.of(sentence(1), sentence(2));

        studyRecordManager.recordCellCounts(
            studyRecord,
            List.of(
                new SubmittedCellCount(sentences.get(0).getId(), 0),
                new SubmittedCellCount(sentences.get(1).getId(), 25)
            ),
            sentences,
            new SentenceRecords(List.of()),
            NOW
        );

        StudyRecord saved = studyRecordRepository.findById(studyRecord.getId()).orElseThrow();
        assertThat(saved.getCellCounts()).containsExactly(
            new CellCount(sentences.get(0).getId(), 1, 0),
            new CellCount(sentences.get(1).getId(), 2, 25)
        );
        assertThat(saved.isInProgress()).isTrue();
    }

    @Covers({"163:AC-10", "R-STUDY-6"})
    @Test
    void 칸_수를_남긴_순간_모두_씀이면_끝낸_판이_DB에_남는다() {
        StudyRecord studyRecord = studyRecordRepository.save(
            StudyRecordFixture.studyRecord()
                .sectionId(SECTION_ID)
                .create()
        );
        List<Sentence> sentences = List.of(sentence(1));

        studyRecordManager.recordCellCounts(
            studyRecord,
            List.of(new SubmittedCellCount(sentences.get(0).getId(), 0)),
            sentences,
            new SentenceRecords(List.of()),
            NOW
        );

        StudyRecord saved = studyRecordRepository.findById(studyRecord.getId()).orElseThrow();
        assertThat(saved.isInProgress()).isFalse();
        assertThat(saved.getCompletedAt()).isEqualTo(NOW);
    }

    private Sentence sentence(int seq) {
        return sentenceRepository.save(
            SentenceFixture.sentence()
                .sectionId(SECTION_ID)
                .seq(seq)
                .create()
        );
    }

    /** 문장 하나의 칸 수가 0인 회차라 칸 수를 남긴 순간 판이 끝난다. */
    private static StudyRecord completed(StudyRecord studyRecord) {
        studyRecord.recordCellCounts(
            List.of(new SentenceCellCount(11L, 0)),
            Map.of(11L, 1),
            new SentenceRecords(List.of()),
            NOW.minusDays(1)
        );

        return studyRecord;
    }

}
