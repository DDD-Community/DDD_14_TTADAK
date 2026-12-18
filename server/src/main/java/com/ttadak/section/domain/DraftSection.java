package com.ttadak.section.domain;

import com.ttadak.shared.text.NulCharacters;
import java.text.Normalizer;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/** 초안의 회차. 나눈 초안의 글은 AI가 원문의 그 범위를 정제해 돌려준 것이고, 회원이 조정한 초안의 글은 회원이 확정하려고 보낸 글이다. */
public record DraftSection(
    String title,
    List<String> keywords,
    String content
) {

    private static final Pattern WORD = Pattern.compile("(?U)\\S+");
    private static final Pattern LINE_MARK = Pattern
        .compile("(?m)^(?:#{1,6}[ \\t]+|[-*+>][ \\t]+)");
    private static final int MIN_LENGTH = 600;
    private static final int MAX_LENGTH = 1_800;
    private static final String PARAGRAPH_BREAK = "\n\n";

    public DraftSection {
        keywords = List.copyOf(keywords);
    }

    /**
     * AI가 돌려준 회차를 고친다. 글은 줄 맨 앞의 마크다운 표시를 지우고 목록의 번호는 남기며, 제목과 키워드는 회차의 제목과 키워드의 규칙에 맞게 고친다. 키워드가 모두 빠지면 글의 첫 낱말을
     * 키워드로 한다. 고친 뒤에 제목이 비거나 키워드가 없으면 결과 검사가 거른다.
     */
    public static DraftSection fromAi(String title, List<String> keywords, String content) {
        String fixedContent = LINE_MARK.matcher(content).replaceAll("");
        String fixedTitle = fixTitle(title);
        List<String> fixedKeywords = fixKeywords(keywords, fixedContent);
        if (fixedKeywords.isEmpty()) {
            fixedKeywords = fixKeywords(List.of(firstWordKeyword(fixedContent)), fixedContent);
        }

        return new DraftSection(fixedTitle, fixedKeywords, fixedContent);
    }

    /** 회원이 조정한 회차. NUL 문자와 제목·키워드의 앞뒤 공백만 지우고, 규칙은 확정할 때 검사한다. */
    public static DraftSection adjusted(String title, List<String> keywords, String content) {
        String cleanedTitle = NulCharacters.remove(title).strip();
        List<String> cleanedKeywords = keywords.stream()
            .map(NulCharacters::remove)
            .map(String::strip)
            .toList();
        String cleanedContent = NulCharacters.remove(content);

        return new DraftSection(cleanedTitle, cleanedKeywords, cleanedContent);
    }

    /** AI 없이 원문으로 만든 회차. 글은 원문 전체, 제목은 자료의 이름, 키워드는 원문의 첫 낱말 하나다. */
    static DraftSection fromSourceText(String materialTitle, String sourceText) {
        String keyword = firstWordKeyword(sourceText);

        return new DraftSection(fixTitle(materialTitle), fixKeywords(List.of(keyword), sourceText), sourceText);
    }

    /** 제목과 글이 비어 있지 않고 키워드가 1개 이상이다. */
    public boolean isComplete() {
        return !title.isBlank() && !content.isBlank() && !keywords.isEmpty();
    }

    /** 키워드 가운데 글에 있는 것. 하나도 없으면 글의 첫 낱말 하나다. 글자는 NFC로 합쳐 견준다. */
    List<String> keywordsInContent() {
        String normalizedContent = Normalizer.normalize(content, Normalizer.Form.NFC);
        List<String> keptKeywords = keywords.stream()
            .filter(keyword -> normalizedContent.contains(Normalizer.normalize(keyword, Normalizer.Form.NFC)))
            .toList();
        if (keptKeywords.isEmpty()) {
            return List.of(firstWordKeyword(content));
        }
        return keptKeywords;
    }

    /** 원문의 앞부분을 글에 되돌린 회차. 되돌린 글에 없는 키워드는 뺀다. */
    DraftSection restoredBy(SourceOpening opening) {
        String restoredContent = opening.restore(content);
        if (restoredContent.equals(content)) {
            return this;
        }
        DraftSection restored = new DraftSection(title, keywords, restoredContent);
        List<String> restoredKeywords = restored.keywordsInContent();

        return new DraftSection(title, restoredKeywords, restoredContent);
    }

    public int characterCount() {
        return CharacterCount.of(content);
    }

    public int estimatedMinutes() {
        return EstimatedMinutes.of(characterCount());
    }

    /** 글의 첫 낱말의 앞 12자. 첫 낱말이 없으면 빈 값이다. */
    private static String firstWordKeyword(String text) {
        String firstWord = firstWord(text);

        return CharacterCount.keepFirst(firstWord, Section.MAX_KEYWORD_LENGTH);
    }

    /** 공백(유니코드 공백 포함)이 아닌 글자가 처음으로 이어진 덩어리. 없으면 빈 값이다. */
    private static String firstWord(String text) {
        Matcher matcher = WORD.matcher(text);
        if (!matcher.find()) {
            return "";
        }
        return matcher.group();
    }

    /** 알맞은 범위(600자 이상)보다 짧다. */
    boolean isShort() {
        return characterCount() < MIN_LENGTH;
    }

    /** 합친 글이 알맞은 범위(1,800자 이하)를 넘지 않는다. */
    boolean canMergeWith(DraftSection other) {
        return characterCount() + other.characterCount() <= MAX_LENGTH;
    }

    /** 이 회차 뒤에 다음 회차를 이은 회차. 제목은 글이 더 긴 회차의 것이고, 키워드는 그 회차의 것부터 3개까지다. */
    DraftSection mergedWith(DraftSection next) {
        boolean isNextLonger = next.characterCount() > characterCount();
        DraftSection longer = isNextLonger ? next : this;
        DraftSection shorter = isNextLonger ? this : next;
        List<String> mergedKeywords = Stream.concat(longer.keywords.stream(), shorter.keywords.stream())
            .distinct()
            .limit(Section.MAX_KEYWORD_COUNT)
            .toList();

        return new DraftSection(longer.title, mergedKeywords, content + PARAGRAPH_BREAK + next.content);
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
