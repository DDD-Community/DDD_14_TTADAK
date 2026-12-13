package com.ttadak.shared.web;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.shared.Covers;
import com.ttadak.shared.E2ETest;
import com.ttadak.shared.FakeSocialAuthClient;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * MockMvc는 본문의 길이를 알리지 않는(chunked) 요청을 만들지 못하고, 인증의 필터 체인을 다른 필터 뒤에 두어 실제 서버와 필터 순서가 달라서, 실제 서버로 확인한다.
 */
@E2ETest
class RequestBodyLimitTest {

    private final URI loginUri;
    private final URI materialsUri;
    private final URI reissueUri;
    private final URI membersMeUri;
    private final ObjectMapper objectMapper;

    RequestBodyLimitTest(@LocalServerPort int port, ObjectMapper objectMapper) {
        this.loginUri = URI.create("http://localhost:" + port + "/api/auth/login");
        this.materialsUri = URI.create("http://localhost:" + port + "/api/materials");
        this.reissueUri = URI.create("http://localhost:" + port + "/api/auth/reissue");
        this.membersMeUri = URI.create("http://localhost:" + port + "/api/members/me");
        this.objectMapper = objectMapper;
    }

    @Covers("152:AC-2")
    @Test
    void 본문_길이를_알리지_않고_나눠_보낸_2MB_JSON_요청은_413_DEFAULT_PAYLOAD_TOO_LARGE다()
        throws IOException, InterruptedException {
        byte[] body = ("{\"refreshToken\": \"" + "a".repeat(2 * 1024 * 1024) + "\"}").getBytes();
        var request = HttpRequest.newBuilder(reissueUri)
            .version(HttpClient.Version.HTTP_1_1)
            .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            .POST(HttpRequest.BodyPublishers.ofInputStream(() -> new ByteArrayInputStream(body)))
            .build();

        HttpResponse<String> response;
        try (var client = HttpClient.newHttpClient()) {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        }

        assertThat(response.statusCode()).isEqualTo(413);
        JsonNode error = objectMapper.readTree(response.body()).path("error");
        assertThat(error.path("code").asString()).isEqualTo("DEFAULT_PAYLOAD_TOO_LARGE");
    }

    @Covers("152:AC-5")
    @Test
    void 로그인하지_않고_PATCH로_보낸_1MB가_넘는_form_본문은_413_DEFAULT_PAYLOAD_TOO_LARGE다()
        throws IOException, InterruptedException {
        String body = "memo=" + "a".repeat(1_048_577 - "memo=".length());
        var request = HttpRequest.newBuilder(membersMeUri)
            .version(HttpClient.Version.HTTP_1_1)
            .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_FORM_URLENCODED_VALUE)
            .method("PATCH", HttpRequest.BodyPublishers.ofString(body))
            .build();

        HttpResponse<String> response;
        try (var client = HttpClient.newHttpClient()) {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        }

        assertThat(response.statusCode()).isEqualTo(413);
        JsonNode error = objectMapper.readTree(response.body()).path("error");
        assertThat(error.path("code").asString()).isEqualTo("DEFAULT_PAYLOAD_TOO_LARGE");
    }

    @Covers("53:AC-8")
    @Test
    void 업로드_한도를_넘는_30MB_파일을_올리면_연결이_끊기지_않고_파일_크기_초과로_응답한다() throws IOException, InterruptedException {
        String head = """
            --boundary\r
            Content-Disposition: form-data; name="title"\r
            \r
            large\r
            --boundary\r
            Content-Disposition: form-data; name="inputType"\r
            \r
            FILE\r
            --boundary\r
            Content-Disposition: form-data; name="files"; filename="large.txt"\r
            Content-Type: text/plain\r
            \r
            """;
        var body = HttpRequest.BodyPublishers.concat(
            HttpRequest.BodyPublishers.ofString(head),
            HttpRequest.BodyPublishers.ofByteArray(new byte[30 * 1024 * 1024]),
            HttpRequest.BodyPublishers.ofString("\r\n--boundary--\r\n")
        );
        String loginBody = """
            {"provider": "GOOGLE", "idToken": "%s"}
            """.formatted(FakeSocialAuthClient.idToken("google-subject-1"));
        var login = HttpRequest.newBuilder(loginUri)
            .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            .POST(HttpRequest.BodyPublishers.ofString(loginBody))
            .build();

        HttpResponse<String> response;
        try (var client = HttpClient.newHttpClient()) {
            String loginResponse = client.send(login, HttpResponse.BodyHandlers.ofString()).body();
            String accessToken = objectMapper.readTree(loginResponse).path("data").path("accessToken").asString();
            var upload = HttpRequest.newBuilder(materialsUri)
                .version(HttpClient.Version.HTTP_1_1)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .header(HttpHeaders.CONTENT_TYPE, "multipart/form-data; boundary=boundary")
                .POST(body)
                .build();
            response = client.send(upload, HttpResponse.BodyHandlers.ofString());
        }

        assertThat(response.statusCode()).isEqualTo(400);
        JsonNode error = objectMapper.readTree(response.body()).path("error");
        assertThat(error.path("code").asString()).isEqualTo("MATERIAL_FILE_TOO_LARGE");
    }

}
