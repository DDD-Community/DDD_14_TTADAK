package com.ttadak.study.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.material.domain.Material;
import com.ttadak.material.fixture.MaterialFixture;
import com.ttadak.material.infrastructure.MaterialRepository;
import com.ttadak.section.domain.DraftSection;
import com.ttadak.section.domain.Section;
import com.ttadak.section.domain.Sentence;
import com.ttadak.section.fixture.SentenceFixture;
import com.ttadak.section.infrastructure.SectionRepository;
import com.ttadak.section.infrastructure.SentenceRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import com.ttadak.study.application.dto.OpenStudy;
import com.ttadak.study.application.dto.OpenedStudy;
import com.ttadak.study.application.dto.RecordCellCounts;
import com.ttadak.study.application.dto.RecordCellCounts.CellCountInput;
import com.ttadak.study.application.dto.StudyResult;
import com.ttadak.study.domain.Activity;
import com.ttadak.study.domain.SentenceRecordDetail;
import com.ttadak.study.domain.StudyRecord;
import com.ttadak.study.fixture.SentenceRecordFixture;
import com.ttadak.study.infrastructure.SentenceRecordRepository;
import com.ttadak.study.infrastructure.StudyRecordRepository;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;

@RequiredArgsConstructor
@IntegrationTest
class StudyServiceTest {

    private static final int REQUEST_COUNT = 5;
    private static final Long MEMBER_ID = 1L;
    private static final Long OTHER_MEMBER_ID = 2L;

    private final StudyService studyService;
    private final StudyRecordRepository studyRecordRepository;
    private final SentenceRecordRepository sentenceRecordRepository;
    private final MaterialRepository materialRepository;
    private final SectionRepository sectionRepository;
    private final SentenceRepository sentenceRepository;

    @Covers({"163:AC-6", "R-STUDY-1"})
    @Test
    void 같은_회차의_따라_쓰기를_동시에_열면_모두_같은_판을_받고_진행_중인_판은_하나다() throws InterruptedException {
        Section section = sectionOf(MEMBER_ID);
        OpenStudy openStudy = OpenStudy.of(section.getId(), Activity.TYPING);
        var start = new CountDownLatch(1);
        var done = new CountDownLatch(REQUEST_COUNT);
        Queue<Long> openedIds = new ConcurrentLinkedQueue<>();
        Queue<Throwable> unexpected = new ConcurrentLinkedQueue<>();

        try (ExecutorService executor = Executors.newFixedThreadPool(REQUEST_COUNT)) {
            for (int i = 0; i < REQUEST_COUNT; i++) {
                executor.submit(() -> {
                    try {
                        start.await();
                        OpenedStudy opened = studyService.open(MEMBER_ID, openStudy);
                        openedIds.add(opened.studyRecord().getId());
                    } catch (Throwable ex) {
                        unexpected.add(ex);
                    } finally {
                        done.countDown();
                    }
                });
            }
            start.countDown();
            assertThat(done.await(10, TimeUnit.SECONDS)).isTrue();
        }

        assertThat(unexpected).isEmpty();
        assertThat(openedIds).hasSize(REQUEST_COUNT);
        assertThat(openedIds.stream().distinct()).hasSize(1);
        assertThat(studyRecordRepository.findAll())
            .filteredOn(StudyRecord::isInProgress)
            .hasSize(1);
    }

    @Covers("163:AC-5")
    @Test
    void 다른_회원의_회차의_따라_쓰기는_열지_못하고_판을_만들지_않는다() {
        Section othersSection = sectionOf(OTHER_MEMBER_ID);

        assertThatThrownBy(() -> studyService.open(MEMBER_ID, OpenStudy.of(othersSection.getId(), Activity.TYPING)))
            .isInstanceOfSatisfying(
                CustomException.class,
                ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_NOT_FOUND)
            );
        assertThat(studyRecordRepository.count()).isZero();
    }

    @Covers("163:AC-7")
    @Test
    void 칸_수를_남기면_판의_문장_기록으로_센_진행_값을_돌려준다() {
        Section section = sectionOf(MEMBER_ID);
        List<Sentence> sentences = List.of(
            sentenceOf(section, 1),
            sentenceOf(section, 2),
            sentenceOf(section, 3)
        );
        OpenedStudy opened = studyService.open(MEMBER_ID, OpenStudy.of(section.getId(), Activity.TYPING));
        Long studyRecordId = opened.studyRecord().getId();
        sentenceRecordRepository.save(
            SentenceRecordFixture.sentenceRecord()
                .studyRecordId(studyRecordId)
                .sentenceId(sentences.get(1).getId())
                .detail(
                    SentenceRecordDetail.builder()
                        .cellCount(25)
                        .firstCorrectCount(23)
                        .build()
                )
                .create()
        );
        RecordCellCounts recordCellCounts = RecordCellCounts.of(
            studyRecordId,
            List.of(
                CellCountInput.of(sentences.get(0).getId(), 0),
                CellCountInput.of(sentences.get(1).getId(), 25),
                CellCountInput.of(sentences.get(2).getId(), 17)
            )
        );

        StudyResult result = studyService.recordCellCounts(MEMBER_ID, recordCellCounts);

        assertThat(result.completed()).isFalse();
        assertThat(result.writtenCharCount()).isNull();
        assertThat(result.progress().accuracyPercent()).isNotNull();
        assertThat(result.progress().remainingSentenceCount()).isEqualTo(1);
    }

    private Section sectionOf(Long memberId) {
        Material material = materialRepository.save(
            MaterialFixture.material()
                .memberId(memberId)
                .create()
        );
        DraftSection draftSection = DraftSection.adjusted("구석기 시대", List.of("도구"), "구석기 시대에는 도구를 썼다.");

        return sectionRepository.save(Section.confirm(material.getId(), 1, draftSection));
    }

    private Sentence sentenceOf(Section section, int seq) {
        return sentenceRepository.save(
            SentenceFixture.sentence()
                .sectionId(section.getId())
                .seq(seq)
                .create()
        );
    }

}
