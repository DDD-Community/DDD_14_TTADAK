package com.ttadak.shared.logging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.ttadak.shared.Covers;
import com.ttadak.shared.E2ETest;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

/** 표현 계층 테스트의 MockMvc는 인증의 필터 체인을 다른 필터 뒤에 두어 실제 서버와 순서가 달라서, 실제 서버로 확인한다. */
@ExtendWith(OutputCaptureExtension.class)
@E2ETest
class FilterOrderTest {

    private static final String TRACE_ID_HEADER = "X-Trace-Id";
    private static final String REJECTION_LOG = "[SecurityConfig] 예외 응답 - code=DEFAULT_UNAUTHENTICATED";

    private final RestClient client;

    FilterOrderTest(@LocalServerPort int port) {
        this.client = RestClient.create("http://localhost:" + port);
    }

    @Covers("126:AC-3")
    @Test
    void 인증_없는_요청을_거절한_응답과_거절_로그_줄에_같은_요청_식별자가_있다(CapturedOutput output) {
        ResponseEntity<Void> response = getWithoutAuthentication("/api/members/me");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        String traceId = response.getHeaders().getFirst(TRACE_ID_HEADER);
        assertThat(traceId).matches("[0-9a-f]{16}");
        assertThat(logLines(output, REJECTION_LOG)).singleElement().asString().contains("[" + traceId + "]");
    }

    // 서버는 응답을 보낸 뒤에 요청 로그를 남겨서, 로그 줄을 기다린다. 앞 테스트의 늦은 요청 로그와 섞이지 않게 이 응답의 요청 식별자로 줄을 고른다.
    @Covers({"126:AC-2", "126:AC-10"})
    @Test
    void 인증_없는_요청을_거절한_요청의_요청_로그에_오류_응답의_상태와_요청_식별자가_있다(CapturedOutput output) {
        ResponseEntity<Void> response = getWithoutAuthentication("/api/members/me");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        String traceId = response.getHeaders().getFirst(TRACE_ID_HEADER);
        await().atMost(Duration.ofSeconds(5))
            .untilAsserted(
                () -> assertThat(logLines(output, "[" + traceId + "]")).filteredOn(line -> line.contains("[HTTP]"))
                    .singleElement()
                    .asString()
                    .containsPattern("\\[HTTP] GET /api/members/me → 401 \\(\\d+ms\\)")
            );
    }

    private ResponseEntity<Void> getWithoutAuthentication(String uri) {
        return client.get()
            .uri(uri)
            .exchange(
                (request, response) -> ResponseEntity.status(response.getStatusCode())
                    .headers(response.getHeaders())
                    .build()
            );
    }

    private List<String> logLines(CapturedOutput output, String message) {
        return output.getAll().lines().filter(line -> line.contains(message)).toList();
    }

}
