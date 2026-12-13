package com.ttadak.section.external;

import static org.assertj.core.api.Assertions.assertThat;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** JDK HttpServer로 만든 가짜 Claude. 받은 요청을 기록하고, 정해 둔 대로 응답한다. */
class FakeClaudeServer implements AutoCloseable {

    private final JsonMapper jsonMapper = JsonMapper.builder().build();
    private final List<Request> requests = new CopyOnWriteArrayList<>();
    private final CountDownLatch release = new CountDownLatch(1);
    private final HttpServer server;
    private volatile Answer answer = exchange -> send(exchange, 500, "{}");

    FakeClaudeServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/", exchange -> {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            requests.add(new Request(exchange.getRequestURI().getPath(), jsonMapper.readTree(body)));
            answer.respond(exchange);
        });
        server.start();
    }

    String baseUrl() {
        return "http://localhost:" + server.getAddress().getPort();
    }

    /** 모델이 이 값을 JSON으로 돌려준다. */
    void willAnswer(Object modelAnswer) {
        willAnswerText(jsonMapper.writeValueAsString(modelAnswer));
    }

    /** 모델이 이 글을 그대로 돌려준다. */
    void willAnswerText(String modelText) {
        String body = jsonMapper.writeValueAsString(
            Map.of(
                "id",
                "msg_test",
                "type",
                "message",
                "role",
                "assistant",
                "model",
                "claude-haiku-5-5",
                "content",
                List.of(Map.of("type", "text", "text", modelText)),
                "stop_reason",
                "end_turn",
                "usage",
                Map.of("input_tokens", 10, "output_tokens", 10)
            )
        );
        answer = exchange -> send(exchange, 200, body);
    }

    void willFail() {
        answer = exchange -> send(
            exchange,
            500,
            "{\"type\":\"error\",\"error\":{\"type\":\"api_error\",\"message\":\"internal\"}}"
        );
    }

    /** 서버를 닫을 때까지 응답하지 않는다. */
    void willNotAnswer() {
        answer = exchange -> {
            awaitRelease();
            send(exchange, 200, "{}");
        };
    }

    List<Request> requests() {
        return requests;
    }

    Request onlyRequest() {
        assertThat(requests).hasSize(1);

        return requests.getFirst();
    }

    @Override
    public void close() {
        release.countDown();
        server.stop(0);
    }

    private void awaitRelease() {
        try {
            release.await();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    private static void send(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    record Request(
        String path,
        JsonNode body
    ) {

        String systemText() {
            return text(body.at("/system"));
        }

        String userText() {
            return text(body.at("/messages/0/content"));
        }

        String model() {
            return body.at("/model").asString();
        }

        int maxTokens() {
            return body.at("/max_tokens").asInt();
        }

        String effort() {
            return body.at("/output_config/effort").asString();
        }

        JsonNode responseSchema() {
            return body.at("/output_config/format/schema");
        }

        /** Claude는 글을 문자열이나 글 블록의 배열로 받는다. */
        private static String text(JsonNode node) {
            if (node.isArray()) {
                return node.at("/0/text").asString();
            }
            return node.asString();
        }

    }

    @FunctionalInterface
    private interface Answer {

        void respond(HttpExchange exchange) throws IOException;

    }

}
