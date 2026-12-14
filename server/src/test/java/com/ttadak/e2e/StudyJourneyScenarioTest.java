package com.ttadak.e2e;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.section.implement.SplitSection;
import com.ttadak.section.presentation.dto.SectionConfirmRequest;
import com.ttadak.section.presentation.dto.SectionConfirmRequest.SectionRequest;
import com.ttadak.shared.Covers;
import com.ttadak.shared.E2ETest;
import com.ttadak.shared.FakeSectionSplitter;
import com.ttadak.study.domain.Activity;
import com.ttadak.study.presentation.dto.StudyCellCountsRecordRequest;
import com.ttadak.study.presentation.dto.StudyCellCountsRecordRequest.CellCountRequest;
import com.ttadak.study.presentation.dto.StudyLastOpenedSeqUpdateRequest;
import com.ttadak.study.presentation.dto.StudyOpenRequest;
import com.ttadak.study.presentation.dto.StudySentenceRecordWriteRequest;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpMethod;
import tools.jackson.databind.JsonNode;

@E2ETest
class StudyJourneyScenarioTest {

    private static final String TEXT = "고구려는 광개토대왕 때 영토를 크게 넓혔습니다. 통일신라는 불교 문화를 꽃피웠습니다.";
    private static final String FOUR_SENTENCES_TEXT = "고구려는 광개토대왕 때 영토를 크게 넓혔습니다. 백제는 근초고왕 때 전성기를 맞았습니다. "
        + "신라는 진흥왕 때 한강 유역을 차지했습니다. 통일신라는 불교 문화를 꽃피웠습니다.";
    private static final int CELL_COUNT = 10;

    private final ApiClient api;
    private final FakeSectionSplitter fakeSectionSplitter;

    StudyJourneyScenarioTest(@LocalServerPort int port, FakeSectionSplitter fakeSectionSplitter) {
        this.api = new ApiClient(port);
        this.fakeSectionSplitter = fakeSectionSplitter;
    }

    @BeforeEach
    void setUp() {
        fakeSectionSplitter.clear();
    }

    @Covers({"164:AC-15", "R-STUDY-3", "R-STUDY-4"})
    @Test
    void 따라_쓰기를_열어_모든_문장을_쓰면_판이_끝나고_다시_열면_모든_문장이_안_씀인_새_판이_시작된다() {
        String accessToken = api.loginAndGetAccessToken("google-subject-1");
        long sectionId = confirmedSectionId(accessToken, TEXT);

        JsonNode opened = open(accessToken, sectionId);
        long studyRecordId = opened.path("data").path("studyRecordId").asLong();
        List<Long> sentenceIds = sentenceIds(opened);
        recordCellCounts(accessToken, studyRecordId, sentenceIds);
        List<JsonNode> written = new ArrayList<>();
        for (Long sentenceId : sentenceIds) {
            written.add(
                api.send(
                    HttpMethod.POST,
                    "/api/study-records/" + studyRecordId + "/sentence-records",
                    accessToken,
                    new StudySentenceRecordWriteRequest(sentenceId, 9, 12, LocalDateTime.of(2026, 12, 12, 9, 30))
                )
            );
        }
        JsonNode reopened = open(accessToken, sectionId);

        assertThat(sentenceIds).hasSizeGreaterThan(1);
        assertThat(written.getFirst().path("data").path("completed").asBoolean()).isFalse();
        JsonNode last = written.getLast().path("data");
        assertThat(last.path("completed").asBoolean()).isTrue();
        assertThat(last.path("writtenCharCount").asInt()).isEqualTo(CELL_COUNT * sentenceIds.size());
        assertThat(reopened.path("data").path("studyRecordId").asLong()).isNotEqualTo(studyRecordId);
        assertThat(
            reopened.path("data")
                .path("sentences")
                .valueStream()
                .map(sentence -> sentence.path("written").asBoolean())
        ).containsOnly(false);
    }

    @Covers({"165:AC-5", "R-STUDY-7"})
    @Test
    void 이어_하기_위치를_남기고_나갔다_다시_열면_그_문장부터_이어서_쓴다() {
        String accessToken = api.loginAndGetAccessToken("google-subject-1");
        long sectionId = confirmedSectionId(accessToken, FOUR_SENTENCES_TEXT);
        JsonNode opened = open(accessToken, sectionId);
        long studyRecordId = opened.path("data").path("studyRecordId").asLong();
        List<Long> sentenceIds = sentenceIds(opened);
        recordCellCounts(accessToken, studyRecordId, sentenceIds);

        JsonNode saved = api.send(
            HttpMethod.PATCH,
            "/api/study-records/" + studyRecordId,
            accessToken,
            new StudyLastOpenedSeqUpdateRequest(3)
        );
        JsonNode reopened = open(accessToken, sectionId);
        JsonNode resumed = recordCellCounts(accessToken, studyRecordId, sentenceIds);
        api.send(
            HttpMethod.POST,
            "/api/study-records/" + studyRecordId + "/sentence-records",
            accessToken,
            new StudySentenceRecordWriteRequest(sentenceIds.get(2), 9, 12, LocalDateTime.of(2026, 12, 12, 9, 30))
        );
        open(accessToken, sectionId);
        JsonNode afterWriting = recordCellCounts(accessToken, studyRecordId, sentenceIds);

        assertThat(sentenceIds).hasSize(4);
        assertThat(saved.path("result").asString()).isEqualTo("SUCCESS");
        assertThat(reopened.path("data").path("studyRecordId").asLong()).isEqualTo(studyRecordId);
        assertThat(reopened.path("data").path("lastOpenedSeq").asInt()).isEqualTo(3);
        assertThat(resumed.path("data").path("progress").path("resumeSeq").asInt()).isEqualTo(3);
        assertThat(afterWriting.path("data").path("progress").path("resumeSeq").asInt()).isEqualTo(4);
    }

    @Covers("166:AC-7")
    @Test
    void 따라_쓰기를_열고_회차_목록을_보면_진행_중이고_모든_문장을_쓴_뒤에_보면_완료다() {
        String accessToken = api.loginAndGetAccessToken("google-subject-1");
        long materialId = confirmedMaterialId(accessToken, TEXT);
        long sectionId = firstSectionId(accessToken, materialId);

        JsonNode opened = open(accessToken, sectionId);
        long studyRecordId = opened.path("data").path("studyRecordId").asLong();
        List<Long> sentenceIds = sentenceIds(opened);
        JsonNode beforeWriting = api.sections(accessToken, materialId);
        recordCellCounts(accessToken, studyRecordId, sentenceIds);
        for (Long sentenceId : sentenceIds) {
            api.send(
                HttpMethod.POST,
                "/api/study-records/" + studyRecordId + "/sentence-records",
                accessToken,
                new StudySentenceRecordWriteRequest(sentenceId, 9, 12, LocalDateTime.of(2026, 12, 12, 9, 30))
            );
        }
        JsonNode afterWriting = api.sections(accessToken, materialId);

        assertThat(typingStatus(beforeWriting)).isEqualTo("IN_PROGRESS");
        assertThat(typingStatus(afterWriting)).isEqualTo("COMPLETED");
    }

    private JsonNode open(String accessToken, long sectionId) {
        return api.send(
            HttpMethod.POST,
            "/api/sections/" + sectionId + "/study-records",
            accessToken,
            new StudyOpenRequest(Activity.TYPING)
        );
    }

    private JsonNode recordCellCounts(String accessToken, long studyRecordId, List<Long> sentenceIds) {
        return api.send(
            HttpMethod.PUT,
            "/api/study-records/" + studyRecordId + "/cell-counts",
            accessToken,
            new StudyCellCountsRecordRequest(
                sentenceIds.stream()
                    .map(sentenceId -> new CellCountRequest(sentenceId, CELL_COUNT))
                    .toList()
            )
        );
    }

    private static List<Long> sentenceIds(JsonNode opened) {
        return opened.path("data")
            .path("sentences")
            .valueStream()
            .map(sentence -> sentence.path("sentenceId").asLong())
            .toList();
    }

    /** 회차 목록의 첫 회차의 따라 쓰기 상태. */
    private static String typingStatus(JsonNode sections) {
        JsonNode typing = sections.path("data").path("sections").get(0).path("steps").get(0);
        assertThat(typing.path("activity").asString()).isEqualTo("TYPING");

        return typing.path("status").asString();
    }

    /** 글을 붙여넣어 회차 하나로 확정한 자료의 첫 회차 id. */
    private long confirmedSectionId(String accessToken, String text) {
        long materialId = confirmedMaterialId(accessToken, text);

        return firstSectionId(accessToken, materialId);
    }

    /** 글을 붙여넣어 회차 하나로 확정한 자료의 id. */
    private long confirmedMaterialId(String accessToken, String text) {
        fakeSectionSplitter.willAnswer(List.of(new SplitSection("삼국과 남북국", List.of("광개토대왕"), text)));
        JsonNode pasted = api.uploadText(accessToken, "한국사", text);
        long materialId = pasted.path("data").path("materialId").asLong();
        api.awaitStatus(accessToken, materialId, "DRAFT");
        api.confirm(
            accessToken,
            materialId,
            new SectionConfirmRequest(List.of(new SectionRequest("삼국과 남북국", List.of("광개토대왕"), text)))
        );

        return materialId;
    }

    private long firstSectionId(String accessToken, long materialId) {
        JsonNode sections = api.sections(accessToken, materialId);

        return sections.path("data").path("sections").get(0).path("sectionId").asLong();
    }

}
