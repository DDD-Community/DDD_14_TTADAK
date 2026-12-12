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
        long sectionId = confirmedSectionId(accessToken);

        JsonNode opened = open(accessToken, sectionId);
        long studyRecordId = opened.path("data").path("studyRecordId").asLong();
        List<Long> sentenceIds = opened.path("data")
            .path("sentences")
            .valueStream()
            .map(sentence -> sentence.path("sentenceId").asLong())
            .toList();
        api.send(
            HttpMethod.PUT,
            "/api/study-records/" + studyRecordId + "/cell-counts",
            accessToken,
            new StudyCellCountsRecordRequest(
                sentenceIds.stream()
                    .map(sentenceId -> new CellCountRequest(sentenceId, CELL_COUNT))
                    .toList()
            )
        );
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

    private JsonNode open(String accessToken, long sectionId) {
        return api.send(
            HttpMethod.POST,
            "/api/sections/" + sectionId + "/study-records",
            accessToken,
            new StudyOpenRequest(Activity.TYPING)
        );
    }

    /** 글을 붙여넣어 회차 하나로 확정한 자료의 첫 회차 id. */
    private long confirmedSectionId(String accessToken) {
        fakeSectionSplitter.willAnswer(List.of(new SplitSection("삼국과 남북국", List.of("광개토대왕"), TEXT)));
        JsonNode pasted = api.uploadText(accessToken, "한국사", TEXT);
        long materialId = pasted.path("data").path("materialId").asLong();
        api.awaitStatus(accessToken, materialId, "DRAFT");
        api.confirm(
            accessToken,
            materialId,
            new SectionConfirmRequest(List.of(new SectionRequest("삼국과 남북국", List.of("광개토대왕"), TEXT)))
        );
        JsonNode sections = api.sections(accessToken, materialId);

        return sections.path("data").path("sections").get(0).path("sectionId").asLong();
    }

}
