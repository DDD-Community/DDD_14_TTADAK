package com.ttadak.shared.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.shared.Covers;
import com.ttadak.shared.E2ETest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

/** 표현 계층 테스트에는 actuator가 없어서, 실제 서버로 확인한다. */
@E2ETest
class HealthCheckAccessTest {

    private final RestClient client;

    HealthCheckAccessTest(@LocalServerPort int port) {
        this.client = RestClient.builder()
            .baseUrl("http://localhost:" + port)
            .defaultStatusHandler(status -> true, (request, response) -> {
            })
            .build();
    }

    @Covers("213:AC-1")
    @Test
    void 헬스_경로는_인증_없이_부르면_서버의_전체_상태를_알려준다() {
        ResponseEntity<JsonNode> response = client.get().uri("/actuator/health").retrieve().toEntity(JsonNode.class);

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody().toString()).isEqualTo("""
            {"status":"UP"}""");
    }

    @Covers("213:AC-2")
    @Test
    void 헬스_경로가_아닌_actuator_경로는_토큰_없이_부르면_거절된다() {
        ResponseEntity<JsonNode> response = client.get().uri("/actuator/env").retrieve().toEntity(JsonNode.class);

        assertThat(response.getStatusCode().value()).isEqualTo(401);
        assertThat(response.getBody().path("error").path("code").asString()).isEqualTo("DEFAULT_UNAUTHENTICATED");
    }

}
