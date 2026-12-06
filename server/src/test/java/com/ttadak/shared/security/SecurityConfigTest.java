package com.ttadak.shared.security;

import com.ttadak.shared.Covers;
import com.ttadak.shared.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestConstructor;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/** 표현 계층 테스트의 공통 설정(SecurityTestConfig)은 모든 요청을 허용해서, 여기서는 실제 보안 설정을 쓴다. */
@WebMvcTest(SecurityConfigTest.SecurityProbeController.class)
@Import({SecurityConfig.class, SecurityConfigTest.SecurityProbeController.class})
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
class SecurityConfigTest {

    private final MockMvcTester mvcTester;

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

    @RestController
    static class SecurityProbeController {

        @GetMapping("/probe/secured")
        ApiResponse<Void> secured() {
            return ApiResponse.success();
        }

        @PostMapping("/members")
        ApiResponse<Void> signUp() {
            return ApiResponse.success();
        }

    }

}
