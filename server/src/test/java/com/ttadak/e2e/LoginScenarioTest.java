package com.ttadak.e2e;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.auth.domain.RefreshToken;
import com.ttadak.auth.infrastructure.RefreshTokenRepository;
import com.ttadak.member.domain.Member;
import com.ttadak.member.domain.SocialAccount;
import com.ttadak.member.domain.SocialProvider;
import com.ttadak.member.infrastructure.MemberRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.E2ETest;
import com.ttadak.shared.FakeSocialAuthClient;
import com.ttadak.shared.security.JwtProperties;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

@E2ETest
@ExtendWith(OutputCaptureExtension.class)
class LoginScenarioTest {

    private final RestClient client;
    private final MemberRepository memberRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JdbcTemplate jdbcTemplate;
    private final JwtProperties jwtProperties;

    LoginScenarioTest(
        @LocalServerPort int port,
        MemberRepository memberRepository,
        RefreshTokenRepository refreshTokenRepository,
        JdbcTemplate jdbcTemplate,
        JwtProperties jwtProperties
    ) {
        this.jwtProperties = jwtProperties;
        this.client = RestClient.create("http://localhost:" + port);
        this.memberRepository = memberRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Covers({"138:AC-1", "42:AC-4", "137:AC-2"})
    @Test
    void 처음_온_사람이_로그인해_받은_액세스_토큰으로_내_정보를_조회하면_로그인한_Google_계정으로_가입한_정보를_받는다() {
        JsonNode login = login(FakeSocialAuthClient.idToken("google-subject-1"));

        JsonNode response = client.get()
            .uri("/api/members/me")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + login.path("data").path("accessToken").asString())
            .retrieve()
            .body(JsonNode.class);

        Member member = memberRepository.findAll().getFirst();
        assertThat(member.getSocialAccount()).isEqualTo(new SocialAccount(SocialProvider.GOOGLE, "google-subject-1"));
        JsonNode data = response.path("data");
        assertThat(data.path("memberId").asLong()).isEqualTo(member.getId());
        assertThat(data.path("email").asString()).isEqualTo(FakeSocialAuthClient.emailOf("google-subject-1"));
        assertThat(data.path("provider").asString()).isEqualTo("GOOGLE");
        assertThat(data.path("createdAt").asString()).isNotBlank();
    }

    @Covers({"138:AC-2", "42:AC-1", "R-AUTH-1"})
    @Test
    void 가입한_회원이_다시_로그인해도_회원은_하나이고_리프레시_토큰도_하나다() {
        String idToken = FakeSocialAuthClient.idToken("google-subject-1");
        login(idToken);

        login(idToken);

        Member member = memberRepository.findAll().getFirst();
        assertThat(memberRepository.count()).isEqualTo(1);
        assertThat(refreshTokenRepository.findAll()).singleElement()
            .extracting(RefreshToken::getMemberId)
            .isEqualTo(member.getId());
    }

    @Covers("41:AC-3")
    @Test
    void 로그인으로_받은_리프레시_토큰의_원문은_DB에_없다() {
        JsonNode response = login(FakeSocialAuthClient.idToken("google-subject-1"));
        String refreshToken = response.path("data").path("refreshToken").asString();

        List<Map<String, Object>> rows = jdbcTemplate.queryForList("SELECT * FROM refresh_token");

        assertThat(rows).singleElement()
            .satisfies(
                row -> assertThat(row.values()).noneMatch(value -> String.valueOf(value).contains(refreshToken))
            );
    }

    @Covers({"42:AC-7", "41:AC-11"})
    @Test
    void 처음_온_사람이_로그인하면_ID_토큰과_액세스_토큰과_리프레시_토큰이_로그에_남지_않는다(CapturedOutput output) {
        String idToken = FakeSocialAuthClient.idToken("google-subject-1");

        JsonNode response = login(idToken);

        assertThat(output.getAll())
            .contains("[MemberManager] 가입")
            .contains("[AuthService] 로그인")
            .doesNotContain(idToken)
            .doesNotContain(response.path("data").path("accessToken").asString())
            .doesNotContain(response.path("data").path("refreshToken").asString());
    }

    @Covers("208:AC-9")
    @Test
    void 로그인하고_로그아웃해도_JWT_비밀_값이_로그에_남지_않는다(CapturedOutput output) {
        JsonNode response = login(FakeSocialAuthClient.idToken("google-subject-1"));
        String accessToken = response.path("data").path("accessToken").asString();

        client.post()
            .uri("/api/auth/logout")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
            .retrieve()
            .toBodilessEntity();

        assertThat(output.getAll()).contains("[AuthService] 로그인").doesNotContain(jwtProperties.secret());
    }

    private JsonNode login(String idToken) {
        return client.post()
            .uri("/api/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .body("""
                {
                  "provider": "GOOGLE",
                  "idToken": "%s"
                }
                """.formatted(idToken))
            .retrieve()
            .body(JsonNode.class);
    }

}
