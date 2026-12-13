package com.ttadak.study.implement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import com.ttadak.study.domain.StudyRecord;
import com.ttadak.study.fixture.StudyRecordFixture;
import com.ttadak.study.infrastructure.StudyRecordRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;

@RequiredArgsConstructor
@IntegrationTest
class StudyRecordReaderTest {

    private static final Long MEMBER_ID = 1L;
    private static final Long OTHER_MEMBER_ID = 2L;

    private final StudyRecordReader studyRecordReader;
    private final StudyRecordRepository studyRecordRepository;

    @Covers("163:AC-12")
    @Test
    void 회원의_판을_찾는다() {
        StudyRecord saved = studyRecordRepository.save(
            StudyRecordFixture.studyRecord()
                .memberId(MEMBER_ID)
                .create()
        );

        StudyRecord found = studyRecordReader.find(MEMBER_ID, saved.getId());

        assertThat(found.getId()).isEqualTo(saved.getId());
    }

    @Covers("163:AC-12")
    @Test
    void 없는_판은_찾지_못한다() {
        assertThatThrownBy(() -> studyRecordReader.find(MEMBER_ID, 999L))
            .isInstanceOfSatisfying(
                CustomException.class,
                ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_NOT_FOUND)
            );
    }

    @Covers("163:AC-12")
    @Test
    void 삭제된_판은_찾지_못한다() {
        StudyRecord deleted = StudyRecordFixture.studyRecord()
            .memberId(MEMBER_ID)
            .create();
        deleted.delete(LocalDateTime.of(2026, 12, 12, 10, 0));
        studyRecordRepository.save(deleted);

        assertThatThrownBy(() -> studyRecordReader.find(MEMBER_ID, deleted.getId()))
            .isInstanceOfSatisfying(
                CustomException.class,
                ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_NOT_FOUND)
            );
    }

    @Covers("163:AC-12")
    @Test
    void 다른_회원의_판은_찾지_못한다() {
        StudyRecord othersRecord = studyRecordRepository.save(
            StudyRecordFixture.studyRecord()
                .memberId(OTHER_MEMBER_ID)
                .create()
        );

        assertThatThrownBy(() -> studyRecordReader.find(MEMBER_ID, othersRecord.getId()))
            .isInstanceOfSatisfying(
                CustomException.class,
                ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_NOT_FOUND)
            );
    }

    @Covers("164:AC-9")
    @Test
    void 기록을_남길_회원의_판을_찾는다() {
        StudyRecord saved = studyRecordRepository.save(
            StudyRecordFixture.studyRecord()
                .memberId(MEMBER_ID)
                .create()
        );

        StudyRecord found = studyRecordReader.findForWrite(MEMBER_ID, saved.getId());

        assertThat(found.getId()).isEqualTo(saved.getId());
    }

    @Covers("164:AC-9")
    @Test
    void 기록을_남길_판이_없으면_찾지_못한다() {
        assertThatThrownBy(() -> studyRecordReader.findForWrite(MEMBER_ID, 999L))
            .isInstanceOfSatisfying(
                CustomException.class,
                ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_NOT_FOUND)
            );
    }

    @Covers("164:AC-9")
    @Test
    void 기록을_남길_판이_삭제됐으면_찾지_못한다() {
        StudyRecord deleted = StudyRecordFixture.studyRecord()
            .memberId(MEMBER_ID)
            .create();
        deleted.delete(LocalDateTime.of(2026, 12, 12, 10, 0));
        studyRecordRepository.save(deleted);

        assertThatThrownBy(() -> studyRecordReader.findForWrite(MEMBER_ID, deleted.getId()))
            .isInstanceOfSatisfying(
                CustomException.class,
                ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_NOT_FOUND)
            );
    }

    @Covers("164:AC-9")
    @Test
    void 기록을_남길_판이_다른_회원의_판이면_찾지_못한다() {
        StudyRecord othersRecord = studyRecordRepository.save(
            StudyRecordFixture.studyRecord()
                .memberId(OTHER_MEMBER_ID)
                .create()
        );

        assertThatThrownBy(() -> studyRecordReader.findForWrite(MEMBER_ID, othersRecord.getId()))
            .isInstanceOfSatisfying(
                CustomException.class,
                ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_NOT_FOUND)
            );
    }

}
