package com.ttadak.study.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import com.ttadak.section.domain.DraftSection;
import com.ttadak.section.domain.Section;
import com.ttadak.section.domain.Sentence;
import com.ttadak.section.fixture.SentenceFixture;
import com.ttadak.shared.ControllerSliceTest;
import com.ttadak.shared.Covers;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import com.ttadak.study.application.StudyService;
import com.ttadak.study.application.dto.NewSentenceRecord;
import com.ttadak.study.application.dto.OpenSentence;
import com.ttadak.study.application.dto.OpenStudy;
import com.ttadak.study.application.dto.OpenedStudy;
import com.ttadak.study.application.dto.RecordCellCounts;
import com.ttadak.study.application.dto.RecordCellCounts.CellCountInput;
import com.ttadak.study.application.dto.StudyResult;
import com.ttadak.study.domain.Activity;
import com.ttadak.study.domain.SentenceCellCount;
import com.ttadak.study.domain.SentenceRecordDetail;
import com.ttadak.study.domain.SentenceRecords;
import com.ttadak.study.domain.StudyRecord;
import com.ttadak.study.fixture.SentenceRecordFixture;
import com.ttadak.study.fixture.StudyRecordFixture;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@RequiredArgsConstructor
@ControllerSliceTest(StudyController.class)
class StudyControllerTest {

    private static final long MEMBER_ID = 7L;
    private static final long SECTION_ID = 10L;
    private static final long STUDY_RECORD_ID = 501L;

    private final MockMvcTester mvcTester;

    @MockitoBean
    private StudyService studyService;

    @Covers({"163:AC-1", "163:AC-2"})
    @Test
    void 따라_쓰기를_열면_판과_회차와_문장마다의_씀_여부를_받는다() {
        given(studyService.open(eq(MEMBER_ID), any())).willReturn(openedStudy());

        open("TYPING")
            .assertThat()
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .hasPathSatisfying("$.result", v -> v.assertThat().isEqualTo("SUCCESS"))
            .hasPathSatisfying("$.data.studyRecordId", v -> v.assertThat().isEqualTo(501))
            .hasPathSatisfying("$.data.activity", v -> v.assertThat().isEqualTo("TYPING"))
            .hasPathSatisfying("$.data.sectionOrder", v -> v.assertThat().isEqualTo(1))
            .hasPathSatisfying("$.data.sectionTitle", v -> v.assertThat().isEqualTo("선사 시대부터 고조선"))
            .hasPathSatisfying("$.data.lastOpenedSeq", v -> v.assertThat().isEqualTo(0))
            .hasPathSatisfying("$.data.sentences[0].sentenceId", v -> v.assertThat().isEqualTo(9001))
            .hasPathSatisfying("$.data.sentences[0].seq", v -> v.assertThat().isEqualTo(1))
            .hasPathSatisfying("$.data.sentences[0].paragraphSeq", v -> v.assertThat().isEqualTo(1))
            .hasPathSatisfying("$.data.sentences[0].text", v -> v.assertThat().isEqualTo("첫 문장이다."))
            .hasPathSatisfying("$.data.sentences[0].written", v -> v.assertThat().isEqualTo(false))
            .hasPathSatisfying("$.data.sentences[1].sentenceId", v -> v.assertThat().isEqualTo(9002))
            .hasPathSatisfying("$.data.sentences[1].written", v -> v.assertThat().isEqualTo(true));
    }

    @Covers("163:AC-1")
    @Test
    void 따라_쓰기_열기에_인증한_회원의_id와_경로의_회차_id와_요청의_단계를_넘긴다() {
        given(studyService.open(eq(MEMBER_ID), any())).willReturn(openedStudy());

        open("TYPING").exchange();

        ArgumentCaptor<OpenStudy> captor = ArgumentCaptor.forClass(OpenStudy.class);
        then(studyService).should().open(eq(MEMBER_ID), captor.capture());
        assertThat(captor.getValue()).isEqualTo(OpenStudy.of(SECTION_ID, Activity.TYPING));
    }

    @Covers("163:AC-4")
    @Test
    void 따라_쓰기가_아닌_단계를_열면_단계와_함께_거절된다() {
        given(studyService.open(eq(MEMBER_ID), any()))
            .willThrow(CustomException.validation(ErrorCode.STUDY_ACTIVITY_NOT_AVAILABLE, "activity"));

        open("BLANKS")
            .assertThat()
            .hasStatus(HttpStatus.BAD_REQUEST)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("STUDY_ACTIVITY_NOT_AVAILABLE"))
            .hasPathSatisfying("$.error.message", v -> v.assertThat().isEqualTo("지금은 따라 쓰기만 열 수 있습니다."))
            .hasPathSatisfying("$.error.data[0].field", v -> v.assertThat().isEqualTo("activity"));
    }

    @Covers("163:AC-7")
    @Test
    void 칸_수를_남기면_판이_끝났는지와_쓴_글자_수와_진행_값을_받는다() {
        given(studyService.recordCellCounts(eq(MEMBER_ID), any())).willReturn(studyResult());

        recordCellCounts()
            .assertThat()
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .hasPathSatisfying("$.result", v -> v.assertThat().isEqualTo("SUCCESS"))
            .hasPathSatisfying("$.data.completed", v -> v.assertThat().isEqualTo(false))
            .hasPathSatisfying("$.data.writtenCharCount", v -> v.assertThat().isNull())
            .hasPathSatisfying("$.data.progress.progressPercent", v -> v.assertThat().isEqualTo(59))
            .hasPathSatisfying("$.data.progress.remainingSentenceCount", v -> v.assertThat().isEqualTo(1))
            .hasPathSatisfying("$.data.progress.accuracyPercent", v -> v.assertThat().isEqualTo(92))
            .hasPathSatisfying("$.data.progress.resumeSeq", v -> v.assertThat().isEqualTo(3));
    }

    @Covers("163:AC-7")
    @Test
    void 칸_수_남기기에_인증한_회원의_id와_경로의_판_id와_요청의_문장마다의_칸_수를_넘긴다() {
        given(studyService.recordCellCounts(eq(MEMBER_ID), any())).willReturn(studyResult());

        recordCellCounts().exchange();

        ArgumentCaptor<RecordCellCounts> captor = ArgumentCaptor.forClass(RecordCellCounts.class);
        then(studyService).should().recordCellCounts(eq(MEMBER_ID), captor.capture());
        assertThat(captor.getValue()).isEqualTo(
            RecordCellCounts.of(
                STUDY_RECORD_ID,
                List.of(
                    CellCountInput.of(9001L, 0),
                    CellCountInput.of(9002L, 25),
                    CellCountInput.of(9003L, 17)
                )
            )
        );
    }

    @Covers("163:AC-11")
    @Test
    void 끝난_판에_칸_수를_보내면_거절된다() {
        given(studyService.recordCellCounts(eq(MEMBER_ID), any()))
            .willThrow(new CustomException(ErrorCode.STUDY_RECORD_NOT_IN_PROGRESS));

        recordCellCounts()
            .assertThat()
            .hasStatus(HttpStatus.CONFLICT)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("STUDY_RECORD_NOT_IN_PROGRESS"))
            .hasPathSatisfying("$.error.message", v -> v.assertThat().isEqualTo("이미 끝난 학습입니다."));
    }

    @Covers("164:AC-1")
    @Test
    void 문장_기록을_남기면_판이_끝났는지와_쓴_글자_수와_진행_값을_받는다() {
        given(studyService.writeSentenceRecord(eq(MEMBER_ID), any())).willReturn(studyResult());

        writeSentenceRecord()
            .assertThat()
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .hasPathSatisfying("$.result", v -> v.assertThat().isEqualTo("SUCCESS"))
            .hasPathSatisfying("$.data.completed", v -> v.assertThat().isEqualTo(false))
            .hasPathSatisfying("$.data.writtenCharCount", v -> v.assertThat().isNull())
            .hasPathSatisfying("$.data.progress.progressPercent", v -> v.assertThat().isEqualTo(59))
            .hasPathSatisfying("$.data.progress.remainingSentenceCount", v -> v.assertThat().isEqualTo(1))
            .hasPathSatisfying("$.data.progress.accuracyPercent", v -> v.assertThat().isEqualTo(92))
            .hasPathSatisfying("$.data.progress.resumeSeq", v -> v.assertThat().isEqualTo(3));
    }

    @Covers("164:AC-1")
    @Test
    void 문장_기록_남기기에_인증한_회원의_id와_경로의_판_id와_요청의_문장_결과를_넘긴다() {
        given(studyService.writeSentenceRecord(eq(MEMBER_ID), any())).willReturn(studyResult());

        writeSentenceRecord().exchange();

        ArgumentCaptor<NewSentenceRecord> captor = ArgumentCaptor.forClass(NewSentenceRecord.class);
        then(studyService).should().writeSentenceRecord(eq(MEMBER_ID), captor.capture());
        assertThat(captor.getValue()).isEqualTo(
            NewSentenceRecord.of(STUDY_RECORD_ID, 9003L, 15, 12, LocalDateTime.of(2026, 12, 11, 21, 30, 5))
        );
    }

    @Covers("164:AC-6")
    @Test
    void 칸_수를_남기지_않은_판에_문장_기록을_보내면_거절된다() {
        given(studyService.writeSentenceRecord(eq(MEMBER_ID), any()))
            .willThrow(new CustomException(ErrorCode.STUDY_CELL_COUNTS_NOT_RECORDED));

        writeSentenceRecord()
            .assertThat()
            .hasStatus(HttpStatus.CONFLICT)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("STUDY_CELL_COUNTS_NOT_RECORDED"))
            .hasPathSatisfying("$.error.message", v -> v.assertThat().isEqualTo("칸 수를 먼저 남겨야 합니다."));
    }

    @Test
    void 처음에_맞은_칸_수가_없는_문장_기록은_거절된다() {
        assertThat(
            mvcTester.post()
                .uri("/api/study-records/{studyRecordId}/sentence-records", STUDY_RECORD_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"sentenceId": 9003, "durationSec": 12, "completedAt": "2026-12-11T21:30:05"}
                    """)
                .with(jwt().jwt(token -> token.subject(String.valueOf(MEMBER_ID))))
        )
            .hasStatus(HttpStatus.BAD_REQUEST)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_VALIDATION_FAILED"))
            .hasPathSatisfying("$.error.data[0].field", v -> v.assertThat().isEqualTo("firstCorrectCount"));
    }

    @Covers("165:AC-1")
    @Test
    void 이어_하기_위치를_남기면_빈_값을_받는다() {
        updateLastOpenedSeq()
            .assertThat()
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .hasPathSatisfying("$.result", v -> v.assertThat().isEqualTo("SUCCESS"))
            .hasPathSatisfying("$.data", v -> v.assertThat().isNull());
    }

    @Covers("165:AC-1")
    @Test
    void 이어_하기_위치_저장에_인증한_회원의_id와_경로의_판_id와_요청의_위치를_넘긴다() {
        updateLastOpenedSeq().exchange();

        then(studyService).should().updateLastOpenedSeq(MEMBER_ID, OpenSentence.of(STUDY_RECORD_ID, 3));
    }

    @Covers({"165:AC-3", "R-STUDY-5"})
    @Test
    void 끝난_판에_이어_하기_위치를_보내면_거절된다() {
        willThrow(new CustomException(ErrorCode.STUDY_RECORD_NOT_IN_PROGRESS))
            .given(studyService)
            .updateLastOpenedSeq(eq(MEMBER_ID), any());

        updateLastOpenedSeq()
            .assertThat()
            .hasStatus(HttpStatus.CONFLICT)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("STUDY_RECORD_NOT_IN_PROGRESS"));
    }

    @Test
    void 이어_하기_위치가_없는_요청은_거절된다() {
        assertThat(
            mvcTester.patch()
                .uri("/api/study-records/{studyRecordId}", STUDY_RECORD_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {}
                    """)
                .with(jwt().jwt(token -> token.subject(String.valueOf(MEMBER_ID))))
        )
            .hasStatus(HttpStatus.BAD_REQUEST)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_VALIDATION_FAILED"))
            .hasPathSatisfying("$.error.data[0].field", v -> v.assertThat().isEqualTo("lastOpenedSeq"));
    }

    private MockMvcTester.MockMvcRequestBuilder open(String activity) {
        return mvcTester.post()
            .uri("/api/sections/{sectionId}/study-records", SECTION_ID)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"activity": "%s"}
                """.formatted(activity))
            .with(jwt().jwt(token -> token.subject(String.valueOf(MEMBER_ID))));
    }

    private MockMvcTester.MockMvcRequestBuilder recordCellCounts() {
        return mvcTester.put()
            .uri("/api/study-records/{studyRecordId}/cell-counts", STUDY_RECORD_ID)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"cellCounts": [
                  {"sentenceId": 9001, "cellCount": 0},
                  {"sentenceId": 9002, "cellCount": 25},
                  {"sentenceId": 9003, "cellCount": 17}
                ]}
                """)
            .with(jwt().jwt(token -> token.subject(String.valueOf(MEMBER_ID))));
    }

    private MockMvcTester.MockMvcRequestBuilder writeSentenceRecord() {
        return mvcTester.post()
            .uri("/api/study-records/{studyRecordId}/sentence-records", STUDY_RECORD_ID)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"sentenceId": 9003, "firstCorrectCount": 15, "durationSec": 12, "completedAt": "2026-12-11T21:30:05"}
                """)
            .with(jwt().jwt(token -> token.subject(String.valueOf(MEMBER_ID))));
    }

    private MockMvcTester.MockMvcRequestBuilder updateLastOpenedSeq() {
        return mvcTester.patch()
            .uri("/api/study-records/{studyRecordId}", STUDY_RECORD_ID)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"lastOpenedSeq": 3}
                """)
            .with(jwt().jwt(token -> token.subject(String.valueOf(MEMBER_ID))));
    }

    private static OpenedStudy openedStudy() {
        StudyRecord studyRecord = StudyRecordFixture.studyRecord()
            .sectionId(SECTION_ID)
            .create();
        ReflectionTestUtils.setField(studyRecord, "id", STUDY_RECORD_ID);
        Section section = Section.confirm(
            1L,
            1,
            DraftSection.adjusted("선사 시대부터 고조선", List.of("고조선"), "첫 문장이다. 고조선 문장이다.")
        );
        List<Sentence> sentences = List.of(sentence(9001L, 1, "첫 문장이다."), sentence(9002L, 2, "고조선 문장이다."));
        SentenceRecords sentenceRecords = new SentenceRecords(
            List.of(
                SentenceRecordFixture.sentenceRecord()
                    .studyRecordId(STUDY_RECORD_ID)
                    .sentenceId(9002L)
                    .create()
            )
        );

        return OpenedStudy.of(studyRecord, section, sentences, sentenceRecords);
    }

    private static Sentence sentence(Long id, int seq, String text) {
        Sentence sentence = SentenceFixture.sentence()
            .sectionId(SECTION_ID)
            .seq(seq)
            .text(text)
            .create();
        ReflectionTestUtils.setField(sentence, "id", id);
        return sentence;
    }

    private static StudyResult studyResult() {
        StudyRecord studyRecord = StudyRecordFixture.studyRecord()
            .sectionId(SECTION_ID)
            .create();
        SentenceRecords sentenceRecords = new SentenceRecords(
            List.of(
                SentenceRecordFixture.sentenceRecord()
                    .sentenceId(9002L)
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
            List.of(
                new SentenceCellCount(9001L, 0),
                new SentenceCellCount(9002L, 25),
                new SentenceCellCount(9003L, 17)
            ),
            Map.of(9001L, 1, 9002L, 2, 9003L, 3),
            sentenceRecords,
            LocalDateTime.of(2026, 12, 12, 10, 0)
        );

        return StudyResult.of(studyRecord, sentenceRecords);
    }

}
