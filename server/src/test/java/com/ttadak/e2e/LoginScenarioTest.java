package com.ttadak.e2e;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.auth.domain.RefreshToken;
import com.ttadak.auth.infrastructure.RefreshTokenRepository;
import com.ttadak.member.domain.Member;
import com.ttadak.member.infrastructure.MemberRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.E2ETest;
import com.ttadak.shared.FakeSocialAuthClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

@E2ETest
@ExtendWith(OutputCaptureExtension.class)
class LoginScenarioTest {

    private final RestClient client;
    private final MemberRepository memberRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    LoginScenarioTest(
        @LocalServerPort int port,
        MemberRepository memberRepository,
        RefreshTokenRepository refreshTokenRepository
    ) {
        this.client = RestClient.create("http://localhost:" + port);
        this.memberRepository = memberRepository;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Covers({"42:AC-4", "73:AC-1"})
    @Test
    void 가입한_회원이_로그인해_받은_액세스_토큰으로_내_정보를_조회하면_가입한_정보를_받는다() {
        String idToken = FakeSocialAuthClient.idToken("google-subject-1");
        signUp(idToken);
        JsonNode login = login(idToken);

        JsonNode response = client.get()
            .uri("/api/members/me")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + login.path("data").path("accessToken").asString())
            .retrieve()
            .body(JsonNode.class);

        Member member = memberRepository.findAll().getFirst();
        JsonNode data = response.path("data");
        assertThat(data.path("memberId").asLong()).isEqualTo(member.getId());
        assertThat(data.path("nickname").asString()).isEqualTo("따닥이");
        assertThat(data.path("email").asString()).isEqualTo(FakeSocialAuthClient.emailOf("google-subject-1"));
        assertThat(data.path("provider").asString()).isEqualTo("GOOGLE");
        assertThat(data.path("createdAt").asString()).isNotBlank();
    }

    @Covers({"42:AC-1", "R-AUTH-1"})
    @Test
    void 가입한_회원이_로그인해도_회원은_하나이고_리프레시_토큰도_하나다() {
        String idToken = FakeSocialAuthClient.idToken("google-subject-1");
        signUp(idToken);

        login(idToken);

        Member member = memberRepository.findAll().getFirst();
        assertThat(memberRepository.count()).isEqualTo(1);
        assertThat(refreshTokenRepository.findAll()).singleElement()
            .extracting(RefreshToken::getMemberId)
            .isEqualTo(member.getId());
    }

    @Covers("42:AC-7")
    @Test
    void 로그인하면_ID_토큰과_액세스_토큰과_리프레시_토큰이_로그에_남지_않는다(CapturedOutput output) {
        String idToken = FakeSocialAuthClient.idToken("google-subject-1");
        signUp(idToken);

        JsonNode response = login(idToken);

        assertThat(output.getAll())
            .contains("[AuthService] 로그인")
            .doesNotContain(idToken)
            .doesNotContain(response.path("data").path("accessToken").asString())
            .doesNotContain(response.path("data").path("refreshToken").asString());
    }

    private void signUp(String idToken) {
        client.post()
            .uri("/api/members")
            .contentType(MediaType.APPLICATION_JSON)
            .body("""
                {
                  "provider": "GOOGLE",
                  "idToken": "%s",
                  "nickname": "따닥이",
                  "consents": ["AGE_14_OR_OVER", "TERMS_OF_SERVICE", "PRIVACY_COLLECTION"]
                }
                """.formatted(idToken))
            .retrieve()
            .toBodilessEntity();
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
