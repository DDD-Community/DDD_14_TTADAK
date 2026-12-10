package com.ttadak.section.domain;

import java.text.Normalizer;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 초안의 회차. 나눈 초안의 글은 원문에서 그 범위를 복사한 것이고, 회원이 조정한 초안의 글은 회원이 고친 글이다. */
public record DraftSection(
    String title,
    List<String> keywords,
    String content
) {

    private static final Pattern WORD = Pattern.compile("(?U)\\S+");

    public DraftSection {
        keywords = List.copyOf(keywords);
    }

    /** AI가 붙인 제목과 키워드를 회차의 제목과 키워드의 규칙에 맞게 고친다. 고친 뒤에 제목이 비거나 키워드가 없으면 결과 검사가 거른다. */
    public static DraftSection fromAi(String title, List<String> keywords, String content) {
        String fixedTitle = fixTitle(title);
        List<String> fixedKeywords = fixKeywords(keywords, content);

        return new DraftSection(fixedTitle, fixedKeywords, content);
    }

    /** 회원이 조정한 회차. 제목과 키워드의 앞뒤 공백만 지우고, 규칙은 확정할 때 검사한다. */
    public static DraftSection fromMember(String title, List<String> keywords, String content) {
        String strippedTitle = title.strip();
        List<String> strippedKeywords = keywords.stream()
            .map(String::strip)
            .toList();

        return new DraftSection(strippedTitle, strippedKeywords, content);
    }

    /** AI 없이 원문으로 만든 회차. 글은 원문 전체, 제목은 자료의 이름, 키워드는 원문의 첫 낱말 하나다. */
    static DraftSection fromSourceText(String materialTitle, String sourceText) {
        String firstWord = firstWord(sourceText);
        String keyword = CharacterCount.keepFirst(firstWord, Section.MAX_KEYWORD_LENGTH);

        return fromAi(materialTitle, List.of(keyword), sourceText);
    }

    /** 제목과 글이 비어 있지 않고 키워드가 1개 이상이다. */
    public boolean isComplete() {
        return !title.isBlank() && !content.isBlank() && !keywords.isEmpty();
    }

    public int characterCount() {
        return CharacterCount.of(content);
    }

    public int estimatedMinutes() {
        return EstimatedMinutes.of(characterCount());
    }

    /** 공백(유니코드 공백 포함)이 아닌 글자가 처음으로 이어진 덩어리. 없으면 빈 값이다. */
    private static String firstWord(String text) {
        Matcher matcher = WORD.matcher(text);
        if (!matcher.find()) {
            return "";
        }
        return matcher.group();
    }

    private static String fixTitle(String title) {
        String oneLine = title.replaceAll("\\R", " ").strip();
        return CharacterCount.keepFirst(oneLine, Section.MAX_TITLE_LENGTH);
    }

    private static List<String> fixKeywords(List<String> keywords, String content) {
        String normalizedContent = Normalizer.normalize(content, Normalizer.Form.NFC);

        return keywords.stream()
            .map(String::strip)
            .map(keyword -> Normalizer.normalize(keyword, Normalizer.Form.NFC))
            .filter(keyword -> !keyword.isEmpty())
            .filter(keyword -> CharacterCount.of(keyword) <= Section.MAX_KEYWORD_LENGTH)
            .filter(normalizedContent::contains)
            .distinct()
            .limit(Section.MAX_KEYWORD_COUNT)
            .toList();
    }

}
