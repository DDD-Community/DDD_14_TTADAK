package com.ttadak.e2e;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.material.infrastructure.MaterialContentRepository;
import com.ttadak.material.infrastructure.MaterialRepository;
import com.ttadak.material.scheduler.MaterialPurgeScheduler;
import com.ttadak.section.implement.SplitSection;
import com.ttadak.section.infrastructure.SectionRepository;
import com.ttadak.section.infrastructure.SentenceRepository;
import com.ttadak.section.presentation.dto.SectionConfirmRequest;
import com.ttadak.section.presentation.dto.SectionConfirmRequest.SectionRequest;
import com.ttadak.shared.Covers;
import com.ttadak.shared.E2ETest;
import com.ttadak.shared.FakeSectionSplitter;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.JsonNode;

@E2ETest
class MaterialDeletionScenarioTest {

    private static final String TEXT = "고구려는 광개토대왕 때 영토를 크게 넓혔습니다. 통일신라는 불교 문화를 꽃피웠습니다.";

    private final ApiClient api;
    private final FakeSectionSplitter fakeSectionSplitter;
    private final MaterialPurgeScheduler materialPurgeScheduler;
    private final MaterialRepository materialRepository;
    private final MaterialContentRepository materialContentRepository;
    private final SectionRepository sectionRepository;
    private final SentenceRepository sentenceRepository;
    private final JdbcTemplate jdbcTemplate;
    private final Duration retention;

    MaterialDeletionScenarioTest(
        @LocalServerPort int port,
        FakeSectionSplitter fakeSectionSplitter,
        MaterialPurgeScheduler materialPurgeScheduler,
        MaterialRepository materialRepository,
        MaterialContentRepository materialContentRepository,
        SectionRepository sectionRepository,
        SentenceRepository sentenceRepository,
        JdbcTemplate jdbcTemplate,
        @Value("${ttadak.material.purge.retention}") Duration retention
    ) {
        this.api = new ApiClient(port);
        this.fakeSectionSplitter = fakeSectionSplitter;
        this.materialPurgeScheduler = materialPurgeScheduler;
        this.materialRepository = materialRepository;
        this.materialContentRepository = materialContentRepository;
        this.sectionRepository = sectionRepository;
        this.sentenceRepository = sentenceRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.retention = retention;
    }

    @BeforeEach
    void setUp() {
        fakeSectionSplitter.clear();
    }

    @Covers("R-MAT-12")
    @Test
    void 확정한_자료를_삭제하면_목록과_조회에서_사라지고_보관_기간이_지나_정리하면_DB에서도_사라진다() {
        fakeSectionSplitter.willAnswer(List.of(new SplitSection("삼국과 남북국", List.of("광개토대왕"), TEXT)));
        String accessToken = api.loginAndGetAccessToken("google-subject-1");
        JsonNode pasted = api.uploadText(accessToken, "지울 자료", TEXT);
        long materialId = pasted.path("data").path("materialId").asLong();
        api.awaitStatus(accessToken, materialId, "DRAFT");
        api.confirm(
            accessToken,
            materialId,
            new SectionConfirmRequest(List.of(new SectionRequest("삼국과 남북국", List.of("광개토대왕"), TEXT)))
        );
        JsonNode listBefore = api.materials(accessToken);

        JsonNode deleted = api.delete(accessToken, materialId);
        JsonNode listAfter = api.materials(accessToken);
        JsonNode status = api.status(accessToken, materialId);
        JsonNode draft = api.draft(accessToken, materialId);
        JsonNode sections = api.sections(accessToken, materialId);
        materialPurgeScheduler.purgeDeletedMaterials();
        long materialsBeforeRetention = materialRepository.count();
        LocalDateTime pastRetention = LocalDateTime.now().minus(retention).minusDays(1);
        jdbcTemplate.update("UPDATE material SET deleted_at = ?", pastRetention);
        materialPurgeScheduler.purgeDeletedMaterials();

        assertThat(listBefore.path("data").path("content")).hasSize(1);
        assertThat(listBefore.path("data").path("content").get(0).path("status").asString()).isEqualTo("CONFIRMED");
        assertThat(deleted.path("result").asString()).isEqualTo("SUCCESS");
        assertThat(listAfter.path("result").asString()).isEqualTo("SUCCESS");
        assertThat(listAfter.path("data").path("content")).isEmpty();
        assertThat(List.of(status, draft, sections))
            .allSatisfy(
                response -> assertThat(response.path("error").path("code").asString()).isEqualTo("DEFAULT_NOT_FOUND")
            );
        assertThat(materialsBeforeRetention).isEqualTo(1);
        assertThat(materialRepository.count()).isZero();
        assertThat(materialContentRepository.count()).isZero();
        assertThat(sectionRepository.count()).isZero();
        assertThat(sentenceRepository.count()).isZero();
    }

}
