package com.ttadak.shared.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.shared.E2ETest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.client.RestClient;

/** 표현 계층 테스트에는 API 문서(springdoc)가 없어서, 실제 서버로 확인한다. */
@E2ETest
class ApiDocsAccessTest {

    private final RestClient client;

    ApiDocsAccessTest(@LocalServerPort int port) {
        this.client = RestClient.create("http://localhost:" + port);
    }

    @Test
    void API_문서는_인증_없이_부를_수_있다() {
        HttpStatusCode status = client.get()
            .uri("/v3/api-docs")
            .retrieve()
            .toBodilessEntity()
            .getStatusCode();

        assertThat(status.value()).isEqualTo(200);
    }

}
