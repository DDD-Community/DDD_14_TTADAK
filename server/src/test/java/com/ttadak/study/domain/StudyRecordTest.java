package com.ttadak.study.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.shared.Covers;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import com.ttadak.study.fixture.SentenceRecordFixture;
import com.ttadak.study.fixture.StudyRecordFixture;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class StudyRecordTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 12, 10, 0);

    /** 회차의 문장 id와 순번. 문장 11, 12, 13이 순번 1, 2, 3이다. */
    private static final Map<Long, Integer> SECTION_SENTENCES = Map.of(11L, 1, 12L, 2, 13L, 3);

    private static final SentenceRecords NO_RECORDS = new SentenceRecords(List.of());

    @Covers({"163:AC-4", "R-STUDY-8"})
    @ParameterizedTest
    @EnumSource(value = Activity.class, names = {"BLANKS", "RECALL"})
    void 따라_쓰기가_아닌_단계의_판은_시작하지_못한다(Activity activity) {
        assertThatThrownBy(() -> StudyRecord.start(1L, 1L, activity, NOW))
            .isInstanceOfSatisfying(CustomException.class, ex -> {
                assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.STUDY_ACTIVITY_NOT_AVAILABLE);
                assertThat(ex.getErrors().getFirst().field()).isEqualTo("activity");
            });
    }

    @Covers("163:AC-1")
    @Test
    void 따라_쓰기의_판을_시작하면_진행_중이고_이어_하기_위치가_0이다() {
        StudyRecord studyRecord = StudyRecord.start(1L, 1L, Activity.TYPING, NOW);

        assertThat(studyRecord.isInProgress()).isTrue();
        assertThat(studyRecord.getLastOpenedSeq()).isZero();
        assertThat(studyRecord.getCellCounts()).isNull();
    }

    @Covers("163:AC-7")
    @Test
    void 칸_수를_남기지_않은_판에_칸_수를_남기면_문장마다_남고_판은_진행_중이다() {
        StudyRecord studyRecord = StudyRecordFixture.studyRecord().create();

        studyRecord.recordCellCounts(
            List.of(new SentenceCellCount(11L, 0), new SentenceCellCount(12L, 25), new SentenceCellCount(13L, 17)),
            SECTION_SENTENCES,
            NO_RECORDS,
            NOW
        );

        assertThat(studyRecord.getCellCounts()).containsExactly(
            new CellCount(11L, 1, 0),
            new CellCount(12L, 2, 25),
            new CellCount(13L, 3, 17)
        );
        assertThat(studyRecord.isInProgress()).isTrue();
        assertThat(studyRecord.writtenCharCount()).isNull();
    }

    @Covers({"163:AC-8", "R-STUDY-9"})
    @Test
    void 칸_수를_이미_남긴_판에_온_칸_수는_검사하지_않고_버린다() {
        StudyRecord studyRecord = StudyRecordFixture.studyRecord().create();
        studyRecord.recordCellCounts(
            List.of(new SentenceCellCount(11L, 0), new SentenceCellCount(12L, 25), new SentenceCellCount(13L, 17)),
            SECTION_SENTENCES,
            NO_RECORDS,
            NOW
        );

        studyRecord.recordCellCounts(List.of(new SentenceCellCount(99L, 30)), SECTION_SENTENCES, NO_RECORDS, NOW);

        assertThat(studyRecord.getCellCounts()).containsExactly(
            new CellCount(11L, 1, 0),
            new CellCount(12L, 2, 25),
            new CellCount(13L, 3, 17)
        );
    }

    @Covers("163:AC-9")
    @Test
    void 회차의_문장과_맞지_않는_칸_수는_거절되고_판에_남지_않는다() {
        StudyRecord studyRecord = StudyRecordFixture.studyRecord().create();

        assertThatThrownBy(
            () -> studyRecord.recordCellCounts(
                List.of(new SentenceCellCount(11L, 0)),
                SECTION_SENTENCES,
                NO_RECORDS,
                NOW
            )
        )
            .isInstanceOfSatisfying(
                CustomException.class,
                ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_VALIDATION_FAILED)
            );
        assertThat(studyRecord.getCellCounts()).isNull();
    }

    @Covers({"163:AC-10", "R-STUDY-6"})
    @Test
    void 칸_수를_남긴_순간_모든_문장이_씀이면_판이_끝난다() {
        StudyRecord studyRecord = StudyRecordFixture.studyRecord().create();

        studyRecord.recordCellCounts(
            List.of(new SentenceCellCount(11L, 0), new SentenceCellCount(12L, 0), new SentenceCellCount(13L, 0)),
            SECTION_SENTENCES,
            NO_RECORDS,
            NOW
        );

        assertThat(studyRecord.isInProgress()).isFalse();
        assertThat(studyRecord.getCompletedAt()).isEqualTo(NOW);
        assertThat(studyRecord.writtenCharCount()).isZero();
    }

    @Covers({"163:AC-10", "R-STUDY-6"})
    @Test
    void 끝난_판의_쓴_글자_수는_모든_문장의_칸_수_합이다() {
        StudyRecord studyRecord = StudyRecordFixture.studyRecord().create();
        SentenceRecords allRecorded = new SentenceRecords(
            List.of(
                SentenceRecordFixture.sentenceRecord()
                    .sentenceId(12L)
                    .create(),
                SentenceRecordFixture.sentenceRecord()
                    .sentenceId(13L)
                    .create()
            )
        );

        studyRecord.recordCellCounts(
            List.of(new SentenceCellCount(11L, 0), new SentenceCellCount(12L, 25), new SentenceCellCount(13L, 17)),
            SECTION_SENTENCES,
            allRecorded,
            NOW
        );

        assertThat(studyRecord.isInProgress()).isFalse();
        assertThat(studyRecord.writtenCharCount()).isEqualTo(42);
    }

    @Covers({"163:AC-11", "R-STUDY-5"})
    @Test
    void 끝난_판에는_칸_수를_남기지_못한다() {
        StudyRecord studyRecord = StudyRecordFixture.studyRecord().create();
        studyRecord.recordCellCounts(
            List.of(new SentenceCellCount(11L, 0), new SentenceCellCount(12L, 0), new SentenceCellCount(13L, 0)),
            SECTION_SENTENCES,
            NO_RECORDS,
            NOW
        );

        assertThatThrownBy(
            () -> studyRecord.recordCellCounts(
                List.of(new SentenceCellCount(11L, 5), new SentenceCellCount(12L, 5), new SentenceCellCount(13L, 5)),
                SECTION_SENTENCES,
                NO_RECORDS,
                NOW
            )
        )
            .isInstanceOfSatisfying(
                CustomException.class,
                ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.STUDY_RECORD_NOT_IN_PROGRESS)
            );
        assertThat(studyRecord.getCellCounts()).extracting(CellCount::cellCount).containsOnly(0);
    }

    @Covers({"163:AC-7", "163:AC-14"})
    @Test
    void 진행_값은_남긴_칸_수와_판의_문장_기록으로_센다() {
        StudyRecord studyRecord = StudyRecordFixture.studyRecord().create();
        SentenceRecords sentenceRecords = new SentenceRecords(
            List.of(
                SentenceRecordFixture.sentenceRecord()
                    .sentenceId(12L)
                    .detail(
                        SentenceRecordDetail.builder()
                            .cellCount(25)
                            .firstCorrectCount(23)
                            .build()
                    )
                    .create()
            )
        );
        studyRecord.recordCellCounts(
            List.of(new SentenceCellCount(11L, 0), new SentenceCellCount(12L, 25), new SentenceCellCount(13L, 17)),
            SECTION_SENTENCES,
            sentenceRecords,
            NOW
        );

        StudyProgress progress = studyRecord.progress(sentenceRecords);

        assertThat(progress).isEqualTo(new StudyProgress(59, 1, 92, 3));
    }

}
