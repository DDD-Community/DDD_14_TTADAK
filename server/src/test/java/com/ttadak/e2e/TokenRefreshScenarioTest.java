package com.ttadak.e2e;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.auth.infrastructure.RefreshTokenRepository;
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
class TokenRefreshScenarioTest {

    private final RestClient client;
    private final RefreshTokenRepository refreshTokenRepository;

    TokenRefreshScenarioTest(@LocalServerPort int port, RefreshTokenRepository refreshTokenRepository) {
        this.client = RestClient.create("http://localhost:" + port);
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Covers({"43:AC-1", "43:AC-2", "43:AC-3"})
    @Test
    void 가입한_회원이_재발급하면_새_토큰으로_다시_재발급할_수_있고_이전_토큰은_거절된다() {
        JsonNode signedUp = signUp(FakeSocialAuthClient.idToken("google-subject-1"));
        String firstRefreshToken = signedUp.path("data").path("refreshToken").asString();

        JsonNode first = reissueTokens(firstRefreshToken);
        String secondRefreshToken = first.path("data").path("refreshToken").asString();
        JsonNode second = reissueTokens(secondRefreshToken);
        JsonNode reusedOld = reissueTokens(firstRefreshToken);

        assertThat(first.path("result").asString()).isEqualTo("SUCCESS");
        assertThat(secondRefreshToken).isNotEqualTo(firstRefreshToken);
        assertThat(second.path("result").asString()).isEqualTo("SUCCESS");
        assertThat(reusedOld.path("error").path("code").asString()).isEqualTo("AUTH_INVALID_REFRESH_TOKEN");
    }

    @Covers({"43:AC-8", "43:AC-9", "43:AC-10"})
    @Test
    void 로그아웃하면_받은_리프레시_토큰이_거절되고_다시_로그인하면_재발급할_수_있다() {
        String idToken = FakeSocialAuthClient.idToken("google-subject-1");
        JsonNode signedUp = signUp(idToken);

        JsonNode logout = logout(signedUp.path("data").path("accessToken").asString());
        JsonNode afterLogout = reissueTokens(signedUp.path("data").path("refreshToken").asString());
        JsonNode loggedIn = login(idToken);
        JsonNode afterLogin = reissueTokens(loggedIn.path("data").path("refreshToken").asString());

        assertThat(logout.path("result").asString()).isEqualTo("SUCCESS");
        assertThat(afterLogout.path("error").path("code").asString()).isEqualTo("AUTH_INVALID_REFRESH_TOKEN");
        assertThat(afterLogin.path("result").asString()).isEqualTo("SUCCESS");
        assertThat(refreshTokenRepository.count()).isEqualTo(1);
    }

    @Covers("43:AC-11")
    @Test
    void 액세스_토큰이_맞지_않는_로그아웃은_거절되고_리프레시_토큰으로_재발급할_수_있다() {
        JsonNode signedUp = signUp(FakeSocialAuthClient.idToken("google-subject-1"));

        JsonNode withoutToken = rejectedLogout(null);
        JsonNode withNonToken = rejectedLogout("not-a-token");
        JsonNode reissued = reissueTokens(signedUp.path("data").path("refreshToken").asString());

        assertThat(withoutToken.path("error").path("code").asString()).isEqualTo("DEFAULT_UNAUTHENTICATED");
        assertThat(withNonToken.path("error").path("code").asString()).isEqualTo("DEFAULT_UNAUTHENTICATED");
        assertThat(reissued.path("result").asString()).isEqualTo("SUCCESS");
    }

    @Covers("43:AC-12")
    @Test
    void 재발급하고_로그아웃해도_액세스_토큰과_리프레시_토큰이_로그에_남지_않는다(CapturedOutput output) {
        JsonNode signedUp = signUp(FakeSocialAuthClient.idToken("google-subject-1"));
        String oldRefreshToken = signedUp.path("data").path("refreshToken").asString();

        JsonNode reissued = reissueTokens(oldRefreshToken);
        String newAccessToken = reissued.path("data").path("accessToken").asString();
        String newRefreshToken = reissued.path("data").path("refreshToken").asString();
        logout(newAccessToken);

        assertThat(output.getAll())
            .contains("[AuthManager] 토큰 재발급")
            .contains("[AuthService] 로그아웃")
            .doesNotContain(oldRefreshToken)
            .doesNotContain(newAccessToken)
            .doesNotContain(newRefreshToken);
    }

    private JsonNode signUp(String idToken) {
        return client.post()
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
            .body(JsonNode.class);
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

    private JsonNode reissueTokens(String refreshToken) {
        return client.post()
            .uri("/api/auth/refresh")
            .contentType(MediaType.APPLICATION_JSON)
            .body("""
                {
                  "refreshToken": "%s"
                }
                """.formatted(refreshToken))
            .exchange((request, response) -> response.bodyTo(JsonNode.class));
    }

    private JsonNode rejectedLogout(String accessToken) {
        return client.post()
            .uri("/api/auth/logout")
            .headers(headers -> {
                if (accessToken != null) {
                    headers.set(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken);
                }
            })
            .exchange((request, response) -> response.bodyTo(JsonNode.class));
    }

    private JsonNode logout(String accessToken) {
        return client.post()
            .uri("/api/auth/logout")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
            .retrieve()
            .body(JsonNode.class);
    }

}
