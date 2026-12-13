package com.ttadak.section.external;

import com.anthropic.models.messages.OutputConfig;
import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.anthropic.AnthropicChatOptions;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Claude의 ChatModel. Claude에만 있는 설정은 여기에만 둔다. 다시 요청하는 일은 DraftMaker가 맡으므로, 재시도를 끄고 요청 한 번의 최대 시간을 둔다.
 * 생각의 강도가 높으면 글을 옮기는 데 2분을 넘기므로 설정으로 낮춘다.
 */
@ConditionalOnProperty(prefix = "ttadak.ai", name = "enabled", matchIfMissing = true)
@EnableConfigurationProperties(ClaudeProperties.class)
@Configuration(proxyBeanMethods = false)
class ClaudeConfig {

    private static final int NO_RETRY = 0;

    @Bean
    ChatModel claudeChatModel(ClaudeProperties properties) {
        AnthropicChatOptions options = AnthropicChatOptions.builder()
            .baseUrl(properties.baseUrl())
            .apiKey(properties.apiKey())
            .model(properties.model())
            .maxTokens(properties.maxTokens())
            .effort(OutputConfig.Effort.of(properties.effort()))
            .timeout(properties.timeout())
            .maxRetries(NO_RETRY)
            .build();

        return AnthropicChatModel.builder()
            .options(options)
            .build();
    }

}
