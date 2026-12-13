package com.ttadak.e2e;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.section.domain.SplitMethod;
import com.ttadak.section.implement.SplitSection;
import com.ttadak.section.presentation.dto.SectionConfirmRequest;
import com.ttadak.section.presentation.dto.SectionConfirmRequest.SectionRequest;
import com.ttadak.shared.Covers;
import com.ttadak.shared.E2ETest;
import com.ttadak.shared.FakeSectionSplitter;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;
import tools.jackson.databind.JsonNode;

@E2ETest
class MaterialSplitFailureScenarioTest {

    private static final String TEXT = "고구려는 광개토대왕 때 영토를 크게 넓혔습니다. 통일신라는 불교 문화를 꽃피웠습니다.";

    private final ApiClient api;
    private final FakeSectionSplitter fakeSectionSplitter;

    MaterialSplitFailureScenarioTest(@LocalServerPort int port, FakeSectionSplitter fakeSectionSplitter) {
        this.api = new ApiClient(port);
        this.fakeSectionSplitter = fakeSectionSplitter;
    }

    @BeforeEach
    void setUp() {
        fakeSectionSplitter.clear();
    }

    @Covers({"R-MAT-6", "R-MAT-10"})
    @Test
    void 첫_회차_나누기가_실패한_자료를_다시_나누면_초안이_만들어지고_확정된다() {
        // 나누기 요청은 한 번 더 시도하므로 두 번 실패해야 나누기가 실패한다.
        fakeSectionSplitter.willFail();
        fakeSectionSplitter.willFail();
        fakeSectionSplitter.willAnswer(List.of(new SplitSection("삼국과 남북국", List.of("광개토대왕"), TEXT)));
        String accessToken = api.loginAndGetAccessToken("google-subject-1");
        JsonNode pasted = api.uploadText(accessToken, "한국사", TEXT);
        long materialId = pasted.path("data").path("materialId").asLong();

        JsonNode failed = api.awaitStatus(accessToken, materialId, "FAILED");
        api.resplit(accessToken, materialId, SplitMethod.AUTO);
        JsonNode retried = api.awaitStatus(accessToken, materialId, "DRAFT");
        JsonNode confirmed = api.confirm(
            accessToken,
            materialId,
            new SectionConfirmRequest(List.of(new SectionRequest("삼국과 남북국", List.of("광개토대왕"), TEXT)))
        );

        assertThat(failed.path("data").path("isSplitSucceeded").asBoolean()).isFalse();
        assertThat(failed.path("data").path("failureReason").asString()).isEqualTo("SPLIT_FAILED");
        assertThat(retried.path("data").path("isSplitSucceeded").asBoolean()).isTrue();
        assertThat(confirmed.path("data").path("status").asString()).isEqualTo("CONFIRMED");
    }

    @Covers("R-SECTION-7")
    @Test
    void 초안이_있는_자료의_다시_나누기가_실패하면_앞의_초안이_남아_확정된다() {
        fakeSectionSplitter.willAnswer(List.of(new SplitSection("처음 나눈 회차", List.of("광개토대왕"), TEXT)));
        fakeSectionSplitter.willFail();
        fakeSectionSplitter.willFail();
        String accessToken = api.loginAndGetAccessToken("google-subject-1");
        JsonNode pasted = api.uploadText(accessToken, "한국사", TEXT);
        long materialId = pasted.path("data").path("materialId").asLong();
        api.awaitStatus(accessToken, materialId, "DRAFT");
        JsonNode draftBefore = api.draft(accessToken, materialId);

        api.resplit(accessToken, materialId, SplitMethod.AUTO);
        JsonNode afterFailure = api.awaitStatus(accessToken, materialId, "DRAFT");
        JsonNode draftAfter = api.draft(accessToken, materialId);
        JsonNode confirmed = api.confirm(
            accessToken,
            materialId,
            new SectionConfirmRequest(List.of(new SectionRequest("처음 나눈 회차", List.of("광개토대왕"), TEXT)))
        );

        assertThat(afterFailure.path("data").path("isSplitSucceeded").asBoolean()).isFalse();
        assertThat(draftAfter.path("data").path("sections").get(0).path("title").asString()).isEqualTo("처음 나눈 회차");
        assertThat(draftAfter.path("data").path("sections")).isEqualTo(draftBefore.path("data").path("sections"));
        assertThat(confirmed.path("data").path("status").asString()).isEqualTo("CONFIRMED");
    }

}
