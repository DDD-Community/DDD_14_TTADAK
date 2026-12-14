package com.ttadak.study.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.section.domain.TypingSectionIds;
import com.ttadak.shared.Covers;
import com.ttadak.study.fixture.StudyRecordFixture;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class TypingRecordsTest {

    private static final LocalDateTime COMPLETED_AT = LocalDateTime.of(2026, 12, 12, 10, 0);

    @Covers("166:AC-2")
    @Test
    void 진행_중인_판만_있는_회차는_진행_중인_회차다() {
        TypingRecords typingRecords = new TypingRecords(List.of(inProgress(1L)));

        TypingSectionIds typingSectionIds = typingRecords.toTypingSectionIds();

        assertThat(typingSectionIds.inProgressSectionIds()).containsExactly(1L);
        assertThat(typingSectionIds.completedSectionIds()).isEmpty();
    }

    @Covers("166:AC-3")
    @Test
    void 진행_중인_판이_없고_완료한_판이_있는_회차는_완료한_회차다() {
        TypingRecords typingRecords = new TypingRecords(List.of(completed(1L)));

        TypingSectionIds typingSectionIds = typingRecords.toTypingSectionIds();

        assertThat(typingSectionIds.inProgressSectionIds()).isEmpty();
        assertThat(typingSectionIds.completedSectionIds()).containsExactly(1L);
    }

    @Covers("166:AC-4")
    @Test
    void 완료한_판과_진행_중인_판이_함께_있는_회차는_진행_중인_회차이고_완료한_회차가_아니다() {
        TypingRecords typingRecords = new TypingRecords(List.of(completed(1L), inProgress(1L)));

        TypingSectionIds typingSectionIds = typingRecords.toTypingSectionIds();

        assertThat(typingSectionIds.inProgressSectionIds()).containsExactly(1L);
        assertThat(typingSectionIds.completedSectionIds()).isEmpty();
    }

    @Covers("166:AC-1")
    @Test
    void 판이_없으면_어느_목록에도_회차가_없다() {
        TypingRecords typingRecords = new TypingRecords(List.of());

        TypingSectionIds typingSectionIds = typingRecords.toTypingSectionIds();

        assertThat(typingSectionIds.inProgressSectionIds()).isEmpty();
        assertThat(typingSectionIds.completedSectionIds()).isEmpty();
    }

    @Covers("166:AC-6")
    @Test
    void 회차_여럿의_판이_섞여도_회차마다_따로_정한다() {
        TypingRecords typingRecords = new TypingRecords(
            List.of(
                completed(1L),
                inProgress(2L),
                completed(2L),
                completed(3L),
                completed(3L)
            )
        );

        TypingSectionIds typingSectionIds = typingRecords.toTypingSectionIds();

        assertThat(typingSectionIds.inProgressSectionIds()).containsExactly(2L);
        assertThat(typingSectionIds.completedSectionIds()).containsExactlyInAnyOrder(1L, 3L);
    }

    private static StudyRecord completed(Long sectionId) {
        return StudyRecordFixture.studyRecord()
            .sectionId(sectionId)
            .completedAt(COMPLETED_AT)
            .create();
    }

    private static StudyRecord inProgress(Long sectionId) {
        return StudyRecordFixture.studyRecord()
            .sectionId(sectionId)
            .create();
    }

}
