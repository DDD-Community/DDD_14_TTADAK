package com.ttadak.shared.security;

import com.ttadak.shared.Covers;
import com.ttadak.shared.response.ApiResponse;
import com.ttadak.shared.web.AuthMember;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.context.TestConstructor;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/** 표현 계층 테스트의 공통 설정(SecurityTestConfig)은 모든 요청을 허용해서, 여기서는 실제 보안 설정을 쓴다. */
@WebMvcTest(SecurityConfigTest.SecurityProbeController.class)
@Import({SecurityConfig.class, JwtConfig.class, SecurityConfigTest.SecurityProbeController.class})
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
class SecurityConfigTest {

    private static final String OTHER_SECRET = "other-jwt-secret-at-least-32-bytes-long";

    private final MockMvcTester mvcTester;
    private final String secret;

    SecurityConfigTest(MockMvcTester mvcTester, @Value("${ttadak.auth.jwt.secret}") String secret) {
        this.mvcTester = mvcTester;
        this.secret = secret;
    }

    @Covers("41:AC-10")
    @Test
    void 인증이_필요한_경로를_인증_없이_부르면_로그인이_필요하다는_오류_응답을_받는다() {
        mvcTester.get()
            .uri("/api/probe/secured")
            .assertThat()
            .hasStatus(HttpStatus.UNAUTHORIZED)
            .hasContentTypeCompatibleWith(MediaType.APPLICATION_JSON)
            .bodyJson()
            .hasPathSatisfying("$.result", v -> v.assertThat().isEqualTo("ERROR"))
            .hasPathSatisfying("$.data", v -> v.assertThat().isNull())
            .hasPathSatisfying("$.error.status", v -> v.assertThat().isEqualTo(401))
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_UNAUTHENTICATED"))
            .hasPathSatisfying("$.error.message", v -> v.assertThat().isEqualTo("로그인이 필요합니다."));
    }

    @Covers("42:AC-4")
    @Test
    void 서버의_키로_서명한_액세스_토큰이면_통과하고_인증한_회원의_id를_컨트롤러가_받는다() {
        String accessToken = accessToken(secret, "7", Instant.now(), Duration.ofMinutes(30));

        mvcTester.get()
            .uri("/api/probe/secured")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
            .assertThat()
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .hasPathSatisfying("$.data", v -> v.assertThat().isEqualTo(7));
    }

    @Covers("42:AC-5")
    @Test
    void 다른_키로_서명한_액세스_토큰이면_로그인이_필요하다는_오류_응답을_받는다() {
        String accessToken = accessToken(OTHER_SECRET, "7", Instant.now(), Duration.ofMinutes(30));

        mvcTester.get()
            .uri("/api/probe/secured")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
            .assertThat()
            .hasStatus(HttpStatus.UNAUTHORIZED)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_UNAUTHENTICATED"));
    }

    @Covers({"42:AC-5", "73:AC-2"})
    @Test
    void 만료된_액세스_토큰이면_로그인이_필요하다는_오류_응답을_받는다() {
        String expired = accessToken(secret, "7", Instant.now().minus(Duration.ofHours(2)), Duration.ofMinutes(30));

        mvcTester.get()
            .uri("/api/probe/secured")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + expired)
            .assertThat()
            .hasStatus(HttpStatus.UNAUTHORIZED)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_UNAUTHENTICATED"));
    }

    @Test
    void 가입_API는_인증_없이_부를_수_있다() {
        mvcTester.post()
            .uri("/api/members")
            .assertThat()
            .hasStatus(HttpStatus.OK);
    }

    @Covers("41:AC-10")
    @Test
    void 가입_API_경로라도_가입이_아닌_요청은_인증_없이_부를_수_없다() {
        mvcTester.get()
            .uri("/api/members")
            .assertThat()
            .hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Covers("42:AC-6")
    @Test
    void 로그인_API는_인증_없이_부를_수_있다() {
        mvcTester.post()
            .uri("/api/auth/login")
            .assertThat()
            .hasStatus(HttpStatus.OK);
    }

    @Covers("42:AC-6")
    @Test
    void 로그인_API는_만료된_액세스_토큰이_붙어도_통과한다() {
        String expired = accessToken(secret, "7", Instant.now().minus(Duration.ofHours(2)), Duration.ofMinutes(30));

        mvcTester.post()
            .uri("/api/auth/login")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + expired)
            .assertThat()
            .hasStatus(HttpStatus.OK);
    }

    @Covers("42:AC-6")
    @Test
    void 로그인_API는_다른_키로_서명한_액세스_토큰이_붙어도_통과한다() {
        String foreign = accessToken(OTHER_SECRET, "7", Instant.now(), Duration.ofMinutes(30));

        mvcTester.post()
            .uri("/api/auth/login")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + foreign)
            .assertThat()
            .hasStatus(HttpStatus.OK);
    }

    @Covers("43:AC-7")
    @Test
    void 재발급_API는_인증_없이_부를_수_있다() {
        mvcTester.post()
            .uri("/api/auth/reissue")
            .assertThat()
            .hasStatus(HttpStatus.OK);
    }

    @Covers("43:AC-7")
    @Test
    void 재발급_API는_만료된_액세스_토큰이_붙어도_통과한다() {
        String expired = accessToken(secret, "7", Instant.now().minus(Duration.ofHours(2)), Duration.ofMinutes(30));

        mvcTester.post()
            .uri("/api/auth/reissue")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + expired)
            .assertThat()
            .hasStatus(HttpStatus.OK);
    }

    @Covers("43:AC-7")
    @Test
    void 재발급_API는_다른_키로_서명한_액세스_토큰이_붙어도_통과한다() {
        String foreign = accessToken(OTHER_SECRET, "7", Instant.now(), Duration.ofMinutes(30));

        mvcTester.post()
            .uri("/api/auth/reissue")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + foreign)
            .assertThat()
            .hasStatus(HttpStatus.OK);
    }

    @Covers("43:AC-11")
    @Test
    void 로그아웃_API는_액세스_토큰_없이_부르면_로그인이_필요하다는_오류_응답을_받는다() {
        mvcTester.post()
            .uri("/api/auth/logout")
            .assertThat()
            .hasStatus(HttpStatus.UNAUTHORIZED)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_UNAUTHENTICATED"));
    }

    @Covers("43:AC-11")
    @Test
    void 로그아웃_API는_만료된_액세스_토큰이면_로그인이_필요하다는_오류_응답을_받는다() {
        String expired = accessToken(secret, "7", Instant.now().minus(Duration.ofHours(2)), Duration.ofMinutes(30));

        mvcTester.post()
            .uri("/api/auth/logout")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + expired)
            .assertThat()
            .hasStatus(HttpStatus.UNAUTHORIZED)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_UNAUTHENTICATED"));
    }

    @Covers("43:AC-11")
    @Test
    void 로그아웃_API는_다른_키로_서명한_액세스_토큰이면_로그인이_필요하다는_오류_응답을_받는다() {
        String foreign = accessToken(OTHER_SECRET, "7", Instant.now(), Duration.ofMinutes(30));

        mvcTester.post()
            .uri("/api/auth/logout")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + foreign)
            .assertThat()
            .hasStatus(HttpStatus.UNAUTHORIZED)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_UNAUTHENTICATED"));
    }

    @Covers("43:AC-11")
    @Test
    void 로그아웃_API는_토큰이_아닌_값이_붙으면_로그인이_필요하다는_오류_응답을_받는다() {
        mvcTester.post()
            .uri("/api/auth/logout")
            .header(HttpHeaders.AUTHORIZATION, "Bearer not-a-token")
            .assertThat()
            .hasStatus(HttpStatus.UNAUTHORIZED)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_UNAUTHENTICATED"));
    }

    @Test
    void 로그아웃_API는_서버의_키로_서명한_액세스_토큰이면_통과한다() {
        String accessToken = accessToken(secret, "7", Instant.now(), Duration.ofMinutes(30));

        mvcTester.post()
            .uri("/api/auth/logout")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
            .assertThat()
            .hasStatus(HttpStatus.OK);
    }

    private String accessToken(String signingSecret, String subject, Instant issuedAt, Duration validity) {
        JwtEncoder encoder = NimbusJwtEncoder
            .withSecretKey(new SecretKeySpec(signingSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"))
            .build();
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .subject(subject)
            .issuedAt(issuedAt)
            .expiresAt(issuedAt.plus(validity))
            .build();

        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
            .getTokenValue();
    }

    @RestController
    static class SecurityProbeController {

        @GetMapping("/probe/secured")
        ApiResponse<Long> secured(@AuthMember Long memberId) {
            return ApiResponse.success(memberId);
        }

        @PostMapping("/members")
        ApiResponse<Void> signUp() {
            return ApiResponse.success();
        }

        @PostMapping("/auth/login")
        ApiResponse<Void> login() {
            return ApiResponse.success();
        }

        @PostMapping("/auth/reissue")
        ApiResponse<Void> reissueTokens() {
            return ApiResponse.success();
        }

        @PostMapping("/auth/logout")
        ApiResponse<Void> logout() {
            return ApiResponse.success();
        }

    }

}
