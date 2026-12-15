package com.ttadak.shared.security;

import com.ttadak.shared.Covers;
import com.ttadak.shared.response.ApiResponse;
import com.ttadak.shared.web.AuthMember;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import javax.crypto.spec.SecretKeySpec;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@WebMvcTest(CorsConfigTest.CorsProbeController.class)
@Import({SecurityConfig.class, JwtConfig.class, CorsConfigTest.CorsProbeController.class})
@TestPropertySource(properties = "ttadak.cors.allowed-origins=http://localhost:5173,https://app.example.com")
@ActiveProfiles("test")
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
class CorsConfigTest {

    private static final String NOT_ALLOWED_ORIGIN = "https://evil.example.com";

    private final MockMvcTester mvcTester;
    private final JwtProperties jwtProperties;

    @Covers({"141:AC-1", "262:AC-12"})
    @ParameterizedTest
    @CsvSource({"http://localhost:5173, PATCH", "https://app.example.com, PUT"})
    void 허용한_출처가_인증_없이_사전_요청을_보내면_그_출처와_허용_메서드와_허용_헤더를_받는다(String origin, String method) {
        mvcTester.options()
            .uri("/api/probe/secured")
            .header(HttpHeaders.ORIGIN, origin)
            .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, method)
            .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "authorization,content-type")
            .assertThat()
            .hasStatus(HttpStatus.OK)
            .headers()
            .hasValue(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, origin)
            .hasValue(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, "GET,POST,PUT,PATCH,DELETE")
            .hasValue(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS, "authorization, content-type")
            .doesNotContainHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS);
    }

    @Covers("141:AC-2")
    @ParameterizedTest
    @ValueSource(strings = {"http://localhost:5173", "https://app.example.com"})
    void 허용한_출처가_액세스_토큰을_붙여_요청하면_API가_처리하고_그_출처를_받는다(String origin) {
        String accessToken = accessToken("7");

        mvcTester.get()
            .uri("/api/probe/secured")
            .header(HttpHeaders.ORIGIN, origin)
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
            .assertThat()
            .hasStatus(HttpStatus.OK)
            .headers()
            .hasValue(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, origin)
            .doesNotContainHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS);
    }

    @Covers("141:AC-3")
    @Test
    void 허용한_출처가_액세스_토큰_없이_인증이_필요한_API를_부르면_로그인이_필요하다는_응답에도_그_출처를_받는다() {
        mvcTester.get()
            .uri("/api/probe/secured")
            .header(HttpHeaders.ORIGIN, "http://localhost:5173")
            .assertThat()
            .hasStatus(HttpStatus.UNAUTHORIZED)
            .headers()
            .hasValue(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:5173");
    }

    @Covers("141:AC-3")
    @Test
    void 허용한_출처가_액세스_토큰_없이_부른_응답의_오류_코드는_로그인이_필요하다는_것이다() {
        mvcTester.get()
            .uri("/api/probe/secured")
            .header(HttpHeaders.ORIGIN, "http://localhost:5173")
            .assertThat()
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_UNAUTHENTICATED"));
    }

    @Covers("208:AC-6")
    @Test
    void 허용한_출처가_액세스_토큰을_붙여_요청하면_프론트가_요청_식별자_헤더를_읽게_노출한다() {
        String accessToken = accessToken("7");

        mvcTester.get()
            .uri("/api/probe/secured")
            .header(HttpHeaders.ORIGIN, "http://localhost:5173")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
            .assertThat()
            .hasStatus(HttpStatus.OK)
            .headers()
            .hasValue(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, "X-Trace-Id");
    }

    @Covers("208:AC-7")
    @Test
    void 허용한_출처가_액세스_토큰_없이_부른_거절_응답도_요청_식별자_헤더를_노출한다() {
        mvcTester.get()
            .uri("/api/probe/secured")
            .header(HttpHeaders.ORIGIN, "http://localhost:5173")
            .assertThat()
            .hasStatus(HttpStatus.UNAUTHORIZED)
            .headers()
            .hasValue(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, "X-Trace-Id");
    }

    @Covers("141:AC-4")
    @Test
    void 허용하지_않은_출처의_사전_요청은_거절되고_허용_출처를_받지_못한다() {
        mvcTester.options()
            .uri("/api/probe/secured")
            .header(HttpHeaders.ORIGIN, NOT_ALLOWED_ORIGIN)
            .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET")
            .assertThat()
            .hasStatus(HttpStatus.FORBIDDEN)
            .headers()
            .doesNotContainHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN);
    }

    @Covers("141:AC-4")
    @Test
    void 허용하지_않은_출처의_본_요청은_거절되고_허용_출처를_받지_못한다() {
        String accessToken = accessToken("7");

        mvcTester.get()
            .uri("/api/probe/secured")
            .header(HttpHeaders.ORIGIN, NOT_ALLOWED_ORIGIN)
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
            .assertThat()
            .hasStatus(HttpStatus.FORBIDDEN)
            .headers()
            .doesNotContainHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN);
    }

    private String accessToken(String subject) {
        JwtEncoder encoder = NimbusJwtEncoder
            .withSecretKey(new SecretKeySpec(jwtProperties.secret().getBytes(StandardCharsets.UTF_8), "HmacSHA256"))
            .build();
        Instant issuedAt = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .subject(subject)
            .issuedAt(issuedAt)
            .expiresAt(issuedAt.plus(Duration.ofMinutes(30)))
            .build();

        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
            .getTokenValue();
    }

    @RestController
    static class CorsProbeController {

        @GetMapping("/probe/secured")
        ApiResponse<Long> secured(@AuthMember Long memberId) {
            return ApiResponse.success(memberId);
        }

    }

}
