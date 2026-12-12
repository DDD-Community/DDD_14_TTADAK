package com.ttadak.section.external;

import com.ttadak.section.domain.CharacterCount;
import com.ttadak.section.implement.SectionSplitter;
import com.ttadak.section.implement.SplitSection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 실제 AI 모델 대신 쓰는 가짜 AI. 원문을 빈 줄로 나눈 문단의 경계에서 회차의 글자 수를 목표 분량에 가깝게 자르고, 제목은 순서, 키워드는 회차의 첫 낱말로
 * 붙인다. 정제할 때는 원문을 고치지 않고 회차 하나로 돌려준다.
 */
@ConditionalOnProperty(prefix = "ttadak.ai.stub", name = "enabled", matchIfMissing = true)
@Component
class StubSectionSplitter implements SectionSplitter {

    private static final int TARGET_LENGTH = 1_200;
    private static final int MAX_KEYWORD_LENGTH = 12;
    private static final String PARAGRAPH_BREAK = "\n\n";

    @Override
    public List<SplitSection> split(String sourceText) {
        List<String> paragraphs = paragraphs(sourceText);
        List<List<String>> groups = groupParagraphs(paragraphs);

        List<SplitSection> sections = new ArrayList<>();
        for (int i = 0; i < groups.size(); i++) {
            String content = String.join(PARAGRAPH_BREAK, groups.get(i));
            String title = (i + 1) + "회차";
            String keyword = firstWord(content);
            sections.add(new SplitSection(title, List.of(keyword), content));
        }
        return sections;
    }

    @Override
    public SplitSection refine(String sourceText) {
        String keyword = firstWord(sourceText);

        return new SplitSection("1회차", List.of(keyword), sourceText);
    }

    private static List<String> paragraphs(String sourceText) {
        String[] blocks = sourceText.split("\\R\\s*\\R");

        return Arrays.stream(blocks)
            .map(String::strip)
            .filter(paragraph -> !paragraph.isEmpty())
            .toList();
    }

    private static List<List<String>> groupParagraphs(List<String> paragraphs) {
        List<List<String>> groups = new ArrayList<>();
        List<String> current = new ArrayList<>();
        int currentLength = 0;
        for (String paragraph : paragraphs) {
            int length = CharacterCount.of(paragraph);
            if (!current.isEmpty() && isFartherFromTarget(currentLength + length, currentLength)) {
                groups.add(current);
                current = new ArrayList<>();
                currentLength = 0;
            }
            current.add(paragraph);
            currentLength += length;
        }
        if (!current.isEmpty()) {
            groups.add(current);
        }
        return groups;
    }

    private static boolean isFartherFromTarget(int withNext, int withoutNext) {
        return Math.abs(withNext - TARGET_LENGTH) > Math.abs(withoutNext - TARGET_LENGTH);
    }

    private static String firstWord(String content) {
        String firstWord = content.strip().split("\\s+", 2)[0];

        return CharacterCount.keepFirst(firstWord, MAX_KEYWORD_LENGTH);
    }

}
