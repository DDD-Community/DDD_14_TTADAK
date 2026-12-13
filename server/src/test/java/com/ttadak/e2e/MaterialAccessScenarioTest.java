package com.ttadak.e2e;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.section.domain.SplitMethod;
import com.ttadak.section.implement.SplitSection;
import com.ttadak.section.presentation.dto.SectionConfirmRequest;
import com.ttadak.section.presentation.dto.SectionConfirmRequest.SectionRequest;
import com.ttadak.shared.Covers;
import com.ttadak.shared.E2ETest;
import com.ttadak.shared.FakeSectionSplitter;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import tools.jackson.databind.JsonNode;

@E2ETest
class MaterialAccessScenarioTest {

    private static final String OTHER_SECRET = "other-jwt-secret-at-least-32-bytes-long";
    private static final String SHORT_TEXT = "고구려는 광개토대왕 때 영토를 크게 넓혔습니다. 통일신라는 불교 문화를 꽃피웠습니다.";

    private final ApiClient api;
    private final FakeSectionSplitter fakeSectionSplitter;
    private final String jwtSecret;

    MaterialAccessScenarioTest(
        @LocalServerPort int port,
        FakeSectionSplitter fakeSectionSplitter,
        @Value("${ttadak.auth.jwt.secret}") String jwtSecret
    ) {
        this.api = new ApiClient(port);
        this.fakeSectionSplitter = fakeSectionSplitter;
        this.jwtSecret = jwtSecret;
    }

    @BeforeEach
    void setUp() {
        fakeSectionSplitter.clear();
    }

    @Covers("42:AC-5")
    @Test
    void 인증이_없거나_만료됐거나_위조한_토큰으로_자료와_회차_API를_보내면_API마다_같은_응답을_받는다() {
        Map<String, String> tokens = new LinkedHashMap<>();
        tokens.put("없음", null);
        tokens.put("만료", accessToken(jwtSecret, Instant.now().minus(Duration.ofHours(2))));
        tokens.put("위조", accessToken(OTHER_SECRET, Instant.now()));
        Map<String, JsonNode> responses = new LinkedHashMap<>();

        SectionConfirmRequest confirmRequest = new SectionConfirmRequest(
            List.of(new SectionRequest("삼국과 남북국", List.of("광개토대왕"), SHORT_TEXT))
        );
        byte[] file = SHORT_TEXT.getBytes(StandardCharsets.UTF_8);

        for (Map.Entry<String, String> entry : tokens.entrySet()) {
            String kind = entry.getKey();
            String token = entry.getValue();
            responses.put("자료 올리기, " + kind, api.uploadFile(token, "자료", "history.txt", file));
            responses.put("자료 이름 바꾸기, " + kind, api.rename(token, 1L, "이름"));
            responses.put("상태 조회, " + kind, api.status(token, 1L));
            responses.put("초안 조회, " + kind, api.draft(token, 1L));
            responses.put("다시 나누기, " + kind, api.resplit(token, 1L, SplitMethod.AUTO));
            responses.put("확정, " + kind, api.confirm(token, 1L, confirmRequest));
            responses.put("회차 목록 조회, " + kind, api.sections(token, 1L));
            responses.put("자료 목록 조회, " + kind, api.materials(token));
            responses.put("자료 삭제, " + kind, api.delete(token, 1L));
        }

        JsonNode expected = responses.values().iterator().next();
        assertThat(expected.path("error").path("code").asString()).isEqualTo("DEFAULT_UNAUTHENTICATED");
        assertThat(expected.path("error").path("status").asInt()).isEqualTo(401);
        responses.forEach((name, response) -> assertThat(response).as(name).isEqualTo(expected));
    }

    @Test
    void 다른_회원의_자료를_조회하거나_나누거나_확정하거나_이름을_바꾸거나_삭제하면_없는_자료와_같은_응답을_받는다() {
        fakeSectionSplitter.willAnswer(List.of(new SplitSection("삼국과 남북국", List.of("광개토대왕"), SHORT_TEXT)));
        String ownerToken = api.loginAndGetAccessToken("google-subject-owner");
        String otherToken = api.loginAndGetAccessToken("google-subject-other");
        JsonNode uploaded = api.uploadText(ownerToken, "내 자료", SHORT_TEXT);
        long materialId = uploaded.path("data").path("materialId").asLong();
        api.awaitStatus(ownerToken, materialId, "DRAFT");
        long missingId = materialId + 1000;
        SectionConfirmRequest confirmRequest = new SectionConfirmRequest(
            List.of(new SectionRequest("삼국과 남북국", List.of("광개토대왕"), SHORT_TEXT))
        );

        Map<String, JsonNode> others = new LinkedHashMap<>();
        others.put("상태 조회", api.status(otherToken, materialId));
        others.put("초안 조회", api.draft(otherToken, materialId));
        others.put("다시 나누기", api.resplit(otherToken, materialId, SplitMethod.AUTO));
        others.put("확정", api.confirm(otherToken, materialId, confirmRequest));
        others.put("회차 목록 조회", api.sections(otherToken, materialId));
        others.put("이름 바꾸기", api.rename(otherToken, materialId, "남의 이름"));
        others.put("삭제", api.delete(otherToken, materialId));
        Map<String, JsonNode> missings = new LinkedHashMap<>();
        missings.put("상태 조회", api.status(otherToken, missingId));
        missings.put("초안 조회", api.draft(otherToken, missingId));
        missings.put("다시 나누기", api.resplit(otherToken, missingId, SplitMethod.AUTO));
        missings.put("확정", api.confirm(otherToken, missingId, confirmRequest));
        missings.put("회차 목록 조회", api.sections(otherToken, missingId));
        missings.put("이름 바꾸기", api.rename(otherToken, missingId, "남의 이름"));
        missings.put("삭제", api.delete(otherToken, missingId));
        JsonNode otherList = api.materials(otherToken);

        others.forEach((name, response) -> {
            assertThat(response.path("error").path("code").asString()).as(name).isEqualTo("DEFAULT_NOT_FOUND");
            assertThat(response).as(name).isEqualTo(missings.get(name));
        });
        assertThat(otherList.path("result").asString()).isEqualTo("SUCCESS");
        assertThat(otherList.path("data").path("content")).isEmpty();
        JsonNode ownerStatus = api.status(ownerToken, materialId);
        assertThat(ownerStatus.path("data").path("status").asString()).isEqualTo("DRAFT");
    }

    private String accessToken(String signingSecret, Instant issuedAt) {
        NimbusJwtEncoder encoder = NimbusJwtEncoder
            .withSecretKey(new SecretKeySpec(signingSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"))
            .build();
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .subject("1")
            .issuedAt(issuedAt)
            .expiresAt(issuedAt.plus(Duration.ofMinutes(30)))
            .build();

        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
            .getTokenValue();
    }

}
