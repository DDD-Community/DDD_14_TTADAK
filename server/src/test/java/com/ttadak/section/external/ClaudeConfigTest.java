package com.ttadak.section.external;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import com.ttadak.shared.Covers;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Claude에만 있는 것을 확인한다: 모델, 출력 토큰의 한도, 생각의 강도, 응답 스키마의 자리, 요청의 최대 시간, 다시 보내지 않기. */
class ClaudeConfigTest {

    private static final String MODEL = "claude-haiku-5-5";
    private static final int MAX_TOKENS = 32_000;
    private static final String SOURCE_TEXT = "람다식은 쓴다.";

    private FakeClaudeServer claudeServer;
    private AiSectionSplitter splitter;

    @BeforeEach
    void startClaudeServer() throws IOException {
        claudeServer = new FakeClaudeServer();
        ClaudeProperties properties = new ClaudeProperties(
            "test-api-key",
            MODEL,
            MAX_TOKENS,
            "low",
            Duration.ofSeconds(1),
            claudeServer.baseUrl()
        );
        splitter = new AiSectionSplitter(new ClaudeConfig().claudeChatModel(properties));
    }

    @AfterEach
    void stopClaudeServer() {
        claudeServer.close();
    }

    @Covers("145:AC-6")
    @Test
    void 나누기는_설정한_모델과_출력_한도와_생각의_강도에_회차_목록의_응답_스키마로_요청한다() {
        Map<String, Object> section = Map.of("title", "람다식", "keywords", List.of("람다식"), "content", SOURCE_TEXT);
        claudeServer.willAnswer(Map.of("sections", List.of(section)));

        splitter.split(SOURCE_TEXT);

        FakeClaudeServer.Request request = claudeServer.onlyRequest();
        assertThat(request.path()).endsWith("/v1/messages");
        assertThat(request.model()).isEqualTo(MODEL);
        assertThat(request.maxTokens()).isEqualTo(MAX_TOKENS);
        assertThat(request.effort()).isEqualTo("low");
        assertThat(request.responseSchema().at("/properties/sections/items/properties").propertyNames())
            .containsExactlyInAnyOrder("title", "keywords", "content");
    }

    @Covers("145:AC-7")
    @Test
    void 정제는_설정한_모델에_회차_하나의_응답_스키마로_요청한다() {
        claudeServer.willAnswer(Map.of("title", "람다식", "keywords", List.of("람다식"), "content", SOURCE_TEXT));

        splitter.refine(SOURCE_TEXT);

        FakeClaudeServer.Request request = claudeServer.onlyRequest();
        assertThat(request.model()).isEqualTo(MODEL);
        assertThat(request.responseSchema().at("/properties").propertyNames())
            .containsExactlyInAnyOrder("title", "keywords", "content");
    }

    @Covers("145:AC-8")
    @Test
    void Claude가_최대_시간_안에_응답하지_않으면_요청이_실패한다() {
        claudeServer.willNotAnswer();

        assertTimeoutPreemptively(
            Duration.ofSeconds(10),
            () -> assertThatThrownBy(() -> splitter.split(SOURCE_TEXT)).isInstanceOf(RuntimeException.class)
        );
    }

    @Covers("145:AC-9")
    @Test
    void Claude가_오류로_응답하면_한_번만_보내고_요청이_실패한다() {
        claudeServer.willFail();

        assertThatThrownBy(() -> splitter.split(SOURCE_TEXT)).isInstanceOf(RuntimeException.class);
        assertThat(claudeServer.requests()).hasSize(1);
    }

}
