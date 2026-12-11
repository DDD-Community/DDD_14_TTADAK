package com.ttadak.section.external;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("ttadak.ai.claude")
record ClaudeProperties(
    String apiKey,
    String model,
    int maxTokens,
    String effort,
    Duration timeout,
    String baseUrl
) {

    /** 설정 바인딩은 풀지 못한 자리표시자를 그대로 넣어서, API 키의 환경 변수는 비어 있는 기본값을 두고 여기서 막는다. */
    ClaudeProperties {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("Claude API 키(ANTHROPIC_API_KEY)가 없습니다.");
        }
    }

}
