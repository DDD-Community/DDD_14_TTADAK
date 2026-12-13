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
import com.ttadak.study.application.dto.NewSentenceRecord;
import com.ttadak.study.application.dto.OpenSentence;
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
import java.time.LocalDateTime;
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

    @Covers("164:AC-10")
    @Test
    void 새_문장_기록을_남기면_자료의_최근_학습_시각이_요청을_처리한_시각이_된다() {
        Section section = sectionOf(MEMBER_ID);
        List<Sentence> sentences = List.of(sentenceOf(section, 1), sentenceOf(section, 2));
        Long studyRecordId = cellCountsRecorded(section, sentences);
        LocalDateTime before = LocalDateTime.now();

        studyService.writeSentenceRecord(MEMBER_ID, newSentenceRecord(studyRecordId, sentences.get(0)));

        LocalDateTime after = LocalDateTime.now();
        assertThat(materialRepository.findById(section.getMaterialId()).orElseThrow().getLastStudiedAt())
            .isBetween(before, after);
    }

    @Covers("164:AC-10")
    @Test
    void 이미_있는_문장_기록을_다시_보내면_자료의_최근_학습_시각이_바뀌지_않는다() {
        Section section = sectionOf(MEMBER_ID);
        List<Sentence> sentences = List.of(sentenceOf(section, 1), sentenceOf(section, 2));
        Long studyRecordId = cellCountsRecorded(section, sentences);
        studyService.writeSentenceRecord(MEMBER_ID, newSentenceRecord(studyRecordId, sentences.get(0)));
        LocalDateTime firstStudiedAt = materialRepository.findById(section.getMaterialId())
            .orElseThrow()
            .getLastStudiedAt();

        studyService.writeSentenceRecord(MEMBER_ID, newSentenceRecord(studyRecordId, sentences.get(0)));

        assertThat(materialRepository.findById(section.getMaterialId()).orElseThrow().getLastStudiedAt())
            .isEqualTo(firstStudiedAt);
    }

    @Covers({"164:AC-12", "R-STUDY-6"})
    @Test
    void 남은_두_문장의_기록이_동시에_오면_둘_다_남고_판이_끝난다() throws InterruptedException {
        Section section = sectionOf(MEMBER_ID);
        List<Sentence> sentences = List.of(sentenceOf(section, 1), sentenceOf(section, 2));
        Long studyRecordId = cellCountsRecorded(section, sentences);

        Queue<Throwable> unexpected = writeAtOnce(
            List.of(
                newSentenceRecord(studyRecordId, sentences.get(0)),
                newSentenceRecord(studyRecordId, sentences.get(1))
            )
        );

        assertThat(unexpected).isEmpty();
        assertThat(sentenceRecordRepository.count()).isEqualTo(2);
        assertThat(studyRecordRepository.findById(studyRecordId).orElseThrow().isInProgress()).isFalse();
    }

    @Covers({"164:AC-13", "R-STUDY-2"})
    @Test
    void 같은_문장의_기록이_동시에_오면_둘_다_성공하고_문장_기록은_하나다() throws InterruptedException {
        Section section = sectionOf(MEMBER_ID);
        List<Sentence> sentences = List.of(sentenceOf(section, 1), sentenceOf(section, 2));
        Long studyRecordId = cellCountsRecorded(section, sentences);

        Queue<Throwable> unexpected = writeAtOnce(
            List.of(
                newSentenceRecord(studyRecordId, sentences.get(0)),
                newSentenceRecord(studyRecordId, sentences.get(0))
            )
        );

        assertThat(unexpected).isEmpty();
        assertThat(sentenceRecordRepository.count()).isEqualTo(1);
    }

    /** 요청을 한꺼번에 시작하고, 예외가 난 요청의 예외를 모은다. */
    private Queue<Throwable> writeAtOnce(List<NewSentenceRecord> requests) throws InterruptedException {
        var start = new CountDownLatch(1);
        var done = new CountDownLatch(requests.size());
        Queue<Throwable> unexpected = new ConcurrentLinkedQueue<>();

        try (ExecutorService executor = Executors.newFixedThreadPool(requests.size())) {
            for (NewSentenceRecord request : requests) {
                executor.submit(() -> {
                    try {
                        start.await();
                        studyService.writeSentenceRecord(MEMBER_ID, request);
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

        return unexpected;
    }

    @Covers("165:AC-1")
    @Test
    void 칸_수를_남기기_전의_판에_회차의_마지막_문장을_위치로_남기면_그_위치가_남는다() {
        Section section = sectionOf(MEMBER_ID);
        sentenceOf(section, 1);
        sentenceOf(section, 2);
        OpenedStudy opened = studyService.open(MEMBER_ID, OpenStudy.of(section.getId(), Activity.TYPING));
        Long studyRecordId = opened.studyRecord().getId();

        studyService.updateLastOpenedSeq(MEMBER_ID, OpenSentence.of(studyRecordId, 2));

        assertThat(studyRecordRepository.findById(studyRecordId).orElseThrow().getLastOpenedSeq()).isEqualTo(2);
    }

    @Covers("165:AC-4")
    @Test
    void 다른_회원의_판에는_이어_하기_위치를_남기지_못하고_위치는_그대로다() {
        Section othersSection = sectionOf(OTHER_MEMBER_ID);
        sentenceOf(othersSection, 1);
        OpenedStudy othersOpened = studyService.open(
            OTHER_MEMBER_ID,
            OpenStudy.of(othersSection.getId(), Activity.TYPING)
        );
        Long othersStudyRecordId = othersOpened.studyRecord().getId();

        assertThatThrownBy(() -> studyService.updateLastOpenedSeq(MEMBER_ID, OpenSentence.of(othersStudyRecordId, 1)))
            .isInstanceOfSatisfying(
                CustomException.class,
                ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_NOT_FOUND)
            );
        assertThat(studyRecordRepository.findById(othersStudyRecordId).orElseThrow().getLastOpenedSeq()).isZero();
    }

    /** 따라 쓰기를 열고 문장마다 칸 수 10을 남긴 판의 id. */
    private Long cellCountsRecorded(Section section, List<Sentence> sentences) {
        OpenedStudy opened = studyService.open(MEMBER_ID, OpenStudy.of(section.getId(), Activity.TYPING));
        Long studyRecordId = opened.studyRecord().getId();
        List<CellCountInput> cellCounts = sentences.stream()
            .map(sentence -> CellCountInput.of(sentence.getId(), 10))
            .toList();
        studyService.recordCellCounts(MEMBER_ID, RecordCellCounts.of(studyRecordId, cellCounts));

        return studyRecordId;
    }

    private static NewSentenceRecord newSentenceRecord(Long studyRecordId, Sentence sentence) {
        return NewSentenceRecord.of(studyRecordId, sentence.getId(), 8, 12, LocalDateTime.of(2026, 12, 12, 9, 30));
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
