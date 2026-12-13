package com.ttadak.e2e;

import static org.awaitility.Awaitility.await;

import com.ttadak.material.presentation.dto.MaterialRenameRequest;
import com.ttadak.section.domain.SplitMethod;
import com.ttadak.section.presentation.dto.SectionConfirmRequest;
import com.ttadak.section.presentation.dto.SectionResplitRequest;
import com.ttadak.shared.FakeSocialAuthClient;
import java.time.Duration;
import java.util.Map;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

/** E2E 테스트의 HTTP 호출 도우미. 어느 상태 코드의 응답이든 본문을 그대로 돌려준다. 결과를 좌우하는 값은 테스트가 정한다. */
final class ApiClient {

    private final RestClient client;

    ApiClient(int port) {
        this.client = RestClient.create("http://localhost:" + port);
    }

    JsonNode login(String subject) {
        return client.post()
            .uri("/api/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .body("""
                {
                  "provider": "GOOGLE",
                  "idToken": "%s"
                }
                """.formatted(FakeSocialAuthClient.idToken(subject)))
            .retrieve()
            .body(JsonNode.class);
    }

    String loginAndGetAccessToken(String subject) {
        JsonNode login = login(subject);

        return login.path("data").path("accessToken").asString();
    }

    JsonNode logout(String accessToken) {
        return send(HttpMethod.POST, "/api/auth/logout", accessToken, null);
    }

    JsonNode uploadFile(String accessToken, String title, String fileName, byte[] content) {
        return uploadFiles(accessToken, title, Map.of(fileName, content));
    }

    /** 파일 이름과 내용의 쌍을 받은 순서대로 보낸다. */
    JsonNode uploadFiles(String accessToken, String title, Map<String, byte[]> files) {
        MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
        form.add("title", title);
        form.add("inputType", "FILE");
        files.forEach((fileName, content) -> form.add("files", new ByteArrayResource(content) {

            @Override
            public String getFilename() {
                return fileName;
            }

        }));

        return upload(accessToken, form);
    }

    JsonNode uploadText(String accessToken, String title, String text) {
        MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
        form.add("title", title);
        form.add("inputType", "TEXT");
        form.add("text", text);

        return upload(accessToken, form);
    }

    JsonNode materials(String accessToken) {
        return send(HttpMethod.GET, "/api/materials", accessToken, null);
    }

    JsonNode delete(String accessToken, long materialId) {
        return send(HttpMethod.DELETE, "/api/materials/" + materialId, accessToken, null);
    }

    JsonNode status(String accessToken, long materialId) {
        return send(HttpMethod.GET, "/api/materials/" + materialId + "/status", accessToken, null);
    }

    /** 처리가 끝나 {@code expectedStatus}가 될 때까지 처리 상태 조회를 되풀이한다. 화면이 2초마다 부르는 것과 같은 호출이다. */
    JsonNode awaitStatus(String accessToken, long materialId, String expectedStatus) {
        return await().atMost(Duration.ofSeconds(10))
            .pollInterval(Duration.ofMillis(50))
            .until(
                () -> status(accessToken, materialId),
                body -> expectedStatus.equals(body.path("data").path("status").asString())
            );
    }

    JsonNode draft(String accessToken, long materialId) {
        return send(HttpMethod.GET, "/api/materials/" + materialId + "/draft", accessToken, null);
    }

    JsonNode resplit(String accessToken, long materialId, SplitMethod splitMethod) {
        return send(
            HttpMethod.POST,
            "/api/materials/" + materialId + "/splits",
            accessToken,
            new SectionResplitRequest(splitMethod)
        );
    }

    JsonNode confirm(String accessToken, long materialId, SectionConfirmRequest request) {
        return send(HttpMethod.POST, "/api/materials/" + materialId + "/confirmation", accessToken, request);
    }

    JsonNode sections(String accessToken, long materialId) {
        return send(HttpMethod.GET, "/api/materials/" + materialId + "/sections", accessToken, null);
    }

    JsonNode rename(String accessToken, long materialId, String title) {
        return send(
            HttpMethod.PATCH,
            "/api/materials/" + materialId,
            accessToken,
            new MaterialRenameRequest(title)
        );
    }

    /** 액세스 토큰이 없으면 인증 헤더를 붙이지 않는다. */
    JsonNode send(HttpMethod method, String uri, String accessToken, Object body) {
        RestClient.RequestBodySpec request = client.method(method)
            .uri(uri)
            .headers(headers -> {
                if (accessToken != null) {
                    headers.set(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken);
                }
            });
        if (body != null) {
            request.contentType(MediaType.APPLICATION_JSON).body(body);
        }

        return request.exchange((req, response) -> response.bodyTo(JsonNode.class));
    }

    private JsonNode upload(String accessToken, MultiValueMap<String, Object> form) {
        return client.post()
            .uri("/api/materials")
            .headers(headers -> {
                if (accessToken != null) {
                    headers.set(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken);
                }
            })
            .contentType(MediaType.MULTIPART_FORM_DATA)
            .body(form)
            .exchange((req, response) -> response.bodyTo(JsonNode.class));
    }

}
