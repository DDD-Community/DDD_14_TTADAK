package com.ttadak.study.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import com.ttadak.study.domain.SentenceCellCount;
import com.ttadak.study.domain.SentenceRecords;
import com.ttadak.study.domain.StudyRecord;
import com.ttadak.study.fixture.StudyRecordFixture;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

@RequiredArgsConstructor
@IntegrationTest
class StudyRecordRepositoryTest {

    private final StudyRecordRepository studyRecordRepository;

    @Covers({"R-STUDY-1", "163:AC-6"})
    @Test
    void 같은_회원_회차_단계에_진행_중인_판은_DB가_두_번_저장하지_않는다() {
        studyRecordRepository.saveAndFlush(
            StudyRecordFixture.studyRecord()
                .memberId(1L)
                .sectionId(1L)
                .create()
        );
        var secondInProgress = StudyRecordFixture.studyRecord()
            .memberId(1L)
            .sectionId(1L)
            .create();

        assertThatThrownBy(() -> studyRecordRepository.saveAndFlush(secondInProgress))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Covers("R-STUDY-1")
    @Test
    void 같은_회원_회차_단계에_끝낸_판은_여럿_저장된다() {
        studyRecordRepository.saveAndFlush(completed(StudyRecordFixture.studyRecord().create()));
        studyRecordRepository.saveAndFlush(completed(StudyRecordFixture.studyRecord().create()));

        studyRecordRepository.saveAndFlush(StudyRecordFixture.studyRecord().create());

        assertThat(studyRecordRepository.count()).isEqualTo(3);
    }

    /** 문장 하나의 칸 수가 0인 회차라 칸 수를 남긴 순간 판이 끝난다. */
    private static StudyRecord completed(StudyRecord studyRecord) {
        studyRecord.recordCellCounts(
            List.of(new SentenceCellCount(11L, 0)),
            Map.of(11L, 1),
            new SentenceRecords(List.of()),
            LocalDateTime.of(2026, 12, 12, 10, 0)
        );

        return studyRecord;
    }

}
