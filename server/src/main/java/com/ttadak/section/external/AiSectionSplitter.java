package com.ttadak.section.external;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.ttadak.section.domain.CharacterCount;
import com.ttadak.section.implement.SectionSplitter;
import com.ttadak.section.implement.SplitSection;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.AdvisorParams;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ResponseEntity;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * AI가 원문을 회차로 나누고, 회차의 글을 정제하고, 제목과 키워드를 붙인다. Spring AI의 ChatModel만 알고 어느 AI인지는 모른다. AI를 바꿀 때는 그 AI의
 * ChatModel을 만드는 설정 클래스만 더한다. 원문은 지시와 나눠 사용자 메시지로만 보낸다.
 */
@Slf4j
@ConditionalOnProperty(prefix = "ttadak.ai", name = "enabled", matchIfMissing = true)
@Component
class AiSectionSplitter implements SectionSplitter {

    private final ChatClient chatClient;

    AiSectionSplitter(ChatModel chatModel) {
        this.chatClient = ChatClient.create(chatModel);
    }

    @Override
    public List<SplitSection> split(String sourceText) {
        long startedAt = System.currentTimeMillis();
        int sourceLength = CharacterCount.of(sourceText);
        String instruction = SectionInstruction.SPLIT.text(sourceLength);
        ResponseEntity<ChatResponse, SplitResponse> answer = ask(instruction, sourceText, SplitResponse.class);

        List<SplitSection> sections = answer.entity().toSplitSections();
        List<Integer> sectionLengths = sections.stream()
            .map(section -> CharacterCount.of(section.content()))
            .toList();
        ChatResponse response = answer.response();
        log.info(
            "[AiSectionSplitter] 나누기 응답 - sourceLength={}, sectionLengths={}, outputTokens={}, finishReason={}, elapsedMs={}",
            sourceLength,
            sectionLengths,
            response.getMetadata().getUsage().getCompletionTokens(),
            response.getResult().getMetadata().getFinishReason(),
            System.currentTimeMillis() - startedAt
        );
        return sections;
    }

    @Override
    public SplitSection refine(String sourceText) {
        long startedAt = System.currentTimeMillis();
        int sourceLength = CharacterCount.of(sourceText);
        String instruction = SectionInstruction.REFINE.text(sourceLength);
        ResponseEntity<ChatResponse, SectionResponse> answer = ask(instruction, sourceText, SectionResponse.class);

        SplitSection section = answer.entity().toSplitSection();
        ChatResponse response = answer.response();
        log.info(
            "[AiSectionSplitter] 정제 응답 - sourceLength={}, sectionLength={}, outputTokens={}, finishReason={}, elapsedMs={}",
            sourceLength,
            CharacterCount.of(section.content()),
            response.getMetadata().getUsage().getCompletionTokens(),
            response.getResult().getMetadata().getFinishReason(),
            System.currentTimeMillis() - startedAt
        );
        return section;
    }

    /**
     * 응답의 스키마를 AI의 구조화 출력으로 보내, AI가 그 스키마에 맞는 JSON만 만들게 한다. 지시와 원문은 템플릿으로 읽히지 않게 메시지로 넘긴다. 실패의 원인을
     * 로그로 알 수 있게 응답의 출력 토큰 수와 끝난 이유도 함께 돌려준다.
     */
    private <T> ResponseEntity<ChatResponse, T> ask(String instruction, String sourceText, Class<T> responseType) {
        Prompt prompt = new Prompt(List.of(new SystemMessage(instruction), new UserMessage(sourceText)));
        ResponseEntity<ChatResponse, T> answer = chatClient.prompt(prompt)
            .advisors(AdvisorParams.ENABLE_NATIVE_STRUCTURED_OUTPUT)
            .call()
            .responseEntity(responseType);
        if (answer.entity() == null) {
            throw new IllegalStateException("AI 응답에 결과 없음");
        }

        return answer;
    }

    private record SplitResponse(
        List<SectionResponse> sections
    ) {

        List<SplitSection> toSplitSections() {
            if (sections == null) {
                throw new IllegalStateException("AI 응답에 회차 목록 없음");
            }
            return sections.stream()
                .map(SectionResponse::toSplitSection)
                .toList();
        }

    }

    /** 스키마의 필드는 이 순서로 나간다. 글을 먼저 쓰게 하면 AI가 첫 줄만 옮기고 끝내는 응답이 잦았다(2026-12-11 실측). */
    @JsonPropertyOrder({"title", "keywords", "content"})
    private record SectionResponse(
        String title,
        List<String> keywords,
        String content
    ) {

        SplitSection toSplitSection() {
            if (title == null || keywords == null || keywords.contains(null) || content == null) {
                throw new IllegalStateException("AI 응답의 회차에 제목, 키워드, 글 중 빈 값 있음");
            }
            return new SplitSection(title, keywords, content);
        }

    }

}
