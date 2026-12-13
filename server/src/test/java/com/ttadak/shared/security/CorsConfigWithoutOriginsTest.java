package com.ttadak.shared.security;

import com.ttadak.shared.Covers;
import com.ttadak.shared.response.ApiResponse;
import com.ttadak.shared.web.AuthMember;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** 허용 출처 설정(`ttadak.cors.allowed-origins`)을 두지 않은 서버를 확인한다. 기본 프로파일(local)은 출처를 등록해서 test 프로파일을 쓴다. */
@WebMvcTest(CorsConfigWithoutOriginsTest.CorsProbeController.class)
@Import({SecurityConfig.class, JwtConfig.class, CorsConfigWithoutOriginsTest.CorsProbeController.class})
@ActiveProfiles("test")
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@RequiredArgsConstructor
class CorsConfigWithoutOriginsTest {

    private final MockMvcTester mvcTester;

    @Covers("141:AC-5")
    @Test
    void 허용_출처를_설정하지_않으면_어떤_출처의_사전_요청도_거절되고_허용_출처를_받지_못한다() {
        mvcTester.options()
            .uri("/api/probe/secured")
            .header(HttpHeaders.ORIGIN, "http://localhost:5173")
            .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET")
            .assertThat()
            .hasStatus(HttpStatus.FORBIDDEN)
            .headers()
            .doesNotContainHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN);
    }

    @RestController
    static class CorsProbeController {

        @GetMapping("/probe/secured")
        ApiResponse<Long> secured(@AuthMember Long memberId) {
            return ApiResponse.success(memberId);
        }

    }

}
