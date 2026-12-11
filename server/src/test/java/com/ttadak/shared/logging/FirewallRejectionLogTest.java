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

/** 표현 계층 테스트의 MockMvc에는 서블릿 컨테이너가 오류를 {@code /error}로 다시 보내는 단계가 없어, 실제 서버로 확인한다. */
@ExtendWith(OutputCaptureExtension.class)
@E2ETest
class FirewallRejectionLogTest {

    private static final String TRACE_ID_HEADER = "X-Trace-Id";

    private final RestClient client;

    FirewallRejectionLogTest(@LocalServerPort int port) {
        this.client = RestClient.create("http://localhost:" + port);
    }

    // 서버는 응답을 보낸 뒤에 요청 로그를 남겨서, 로그 줄을 기다린다.
    @Covers({"134:AC-1", "134:AC-2"})
    @Test
    void 방화벽이_거절한_요청의_응답과_요청_로그의_상태가_같다(CapturedOutput output) {
        ResponseEntity<Void> response = client.get()
            .uri("/api/members;x=1/me")
            .exchange(
                (request, clientResponse) -> ResponseEntity.status(clientResponse.getStatusCode())
                    .headers(clientResponse.getHeaders())
                    .build()
            );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        String traceId = response.getHeaders().getFirst(TRACE_ID_HEADER);
        await().atMost(Duration.ofSeconds(5))
            .untilAsserted(
                () -> assertThat(logLines(output, "[" + traceId + "]")).filteredOn(line -> line.contains("[HTTP]"))
                    .singleElement()
                    .asString()
                    .containsPattern("\\[HTTP] GET /api/members;x=1/me → 400 \\(\\d+ms\\)")
            );
    }

    private List<String> logLines(CapturedOutput output, String message) {
        return output.getAll().lines().filter(line -> line.contains(message)).toList();
    }

}
