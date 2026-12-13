package com.ttadak.shared.security;

import com.ttadak.shared.Covers;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** 방화벽의 거절 처리기는 SecurityConfig에 있어서, 여기서는 실제 보안 설정을 쓴다. */
@RequiredArgsConstructor
@WebMvcTest(FirewallRejectionTest.FirewallProbeController.class)
@Import({SecurityConfig.class, JwtConfig.class, FirewallRejectionTest.FirewallProbeController.class})
@ActiveProfiles("test")
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
class FirewallRejectionTest {

    private final MockMvcTester mvcTester;

    @Covers("134:AC-1")
    @Test
    void 방화벽이_거절한_URL을_인증_없이_부르면_요청_형식이_올바르지_않다는_오류_응답을_받는다() {
        mvcTester.get()
            .uri("/api/members;x=1/me")
            .assertThat()
            .hasStatus(HttpStatus.BAD_REQUEST)
            .hasContentTypeCompatibleWith(MediaType.APPLICATION_JSON)
            .bodyJson()
            .hasPathSatisfying("$.result", v -> v.assertThat().isEqualTo("ERROR"))
            .hasPathSatisfying("$.data", v -> v.assertThat().isNull())
            .hasPathSatisfying("$.error.status", v -> v.assertThat().isEqualTo(400))
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_MALFORMED_REQUEST"))
            .hasPathSatisfying("$.error.message", v -> v.assertThat().isEqualTo("요청 형식이 올바르지 않습니다."));
    }

    @RestController
    static class FirewallProbeController {

        @GetMapping("/members/me")
        void probe() {
        }

    }

}
