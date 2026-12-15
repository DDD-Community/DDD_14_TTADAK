package com.ttadak.section.domain;

import static java.util.Objects.requireNonNull;

import com.ttadak.shared.entity.BaseEntity;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
public class Section extends BaseEntity {

    static final int MAX_TITLE_LENGTH = 30;
    static final int MAX_KEYWORD_LENGTH = 12;
    static final int MAX_KEYWORD_COUNT = 3;
    private static final Pattern LINE_BREAK = Pattern.compile("\\R");

    @Column(nullable = false)
    private Long materialId;

    @Column(nullable = false)
    private int sectionOrder;

    @Column(nullable = false)
    private String title;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private List<String> keywords;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private List<SectionText> content;

    @Column(name = "char_count", nullable = false)
    private int characterCount;

    /** 회원이 조정한 회차 하나의 규칙을 검사하고 회차를 만든다. 오류의 field는 요청의 목록에서 0부터 센 자리로 가리킨다. */
    public static Section confirm(Long materialId, int sectionOrder, DraftSection draftSection) {
        requireNonNull(draftSection, "draftSection");
        String field = "sections[" + (sectionOrder - 1) + "]";
        validateTitle(draftSection.title(), field + ".title");
        // 빈 글에는 어떤 키워드도 없으므로, 글을 키워드보다 먼저 본다.
        validateContent(draftSection.content(), field + ".content");
        validateReceivedKeywords(draftSection.keywords(), field + ".keywords");
        List<String> keywords = draftSection.keywordsInContent();
        validateKeptKeywords(keywords, field + ".keywords");

        Section section = new Section();

        section.materialId = requireNonNull(materialId, "materialId");
        section.sectionOrder = sectionOrder;
        section.title = draftSection.title();
        section.keywords = keywords;
        section.content = List.of(new SectionText(draftSection.content()));
        section.characterCount = draftSection.characterCount();

        return section;
    }

    /** 글을 문단마다 문장으로 나누고 결과를 검사한다. 글의 줄 하나가 문단 하나이고, 공백뿐인 줄은 건너뛴다. */
    public List<Sentence> splitSentences() {
        List<Sentence> sentences = new ArrayList<>();
        int paragraphSeq = 0;
        for (String paragraph : contentText().lines().toList()) {
            if (paragraph.isBlank()) {
                continue;
            }
            paragraphSeq++;
            for (String text : SentenceSplitter.split(paragraph)) {
                // 빈칸 위치는 2사이클에서 정한다. 지금은 빈 목록으로 만든다.
                sentences.add(Sentence.confirm(getId(), sentences.size() + 1, paragraphSeq, text, List.of()));
            }
        }
        verifySentences(sentences);

        return sentences;
    }

    /** 문장이 1개 이상이고, 문장의 글을 이은 글이 공백과 줄바꿈을 빼면 회차의 글과 같다 (R-SECTION-13, R-SECTION-14). 빈 문장은 문장이 거절한다. */
    void verifySentences(List<Sentence> sentences) {
        String joined = sentences.stream()
            .map(Sentence::getText)
            .collect(Collectors.joining());
        boolean isSameAsContent = withoutWhitespace(joined).equals(withoutWhitespace(contentText()));

        if (sentences.isEmpty() || !isSameAsContent) {
            throw new CustomException(ErrorCode.DEFAULT_INTERNAL_ERROR, "문장 결과 검사 실패 - sectionId=" + getId());
        }
    }

    private String contentText() {
        return content.stream()
            .map(SectionText::text)
            .collect(Collectors.joining("\n"));
    }

    private static String withoutWhitespace(String text) {
        return text.codePoints()
            .filter(codePoint -> !Character.isWhitespace(codePoint))
            .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
            .toString();
    }

    /** 회차의 제목은 1자 이상 30자 이하이고 줄바꿈이 없다 (R-SECTION-4, R-SECTION-5). */
    private static void validateTitle(String title, String field) {
        boolean hasLineBreak = LINE_BREAK.matcher(title).find();

        if (title.isBlank() || CharacterCount.of(title) > MAX_TITLE_LENGTH || hasLineBreak) {
            throw CustomException.validation(field, "회차 제목은 1자 이상 30자 이하이고 줄바꿈이 없어야 합니다.");
        }
    }

    /** 회차의 글은 비어 있지 않다 (R-SECTION-4). */
    private static void validateContent(String content, String field) {
        if (content.isBlank()) {
            throw CustomException.validation(field, "회차의 글은 비어 있을 수 없습니다.");
        }
    }

    /** 받은 키워드는 3개 이하이고, 하나는 1자 이상 12자 이하다 (R-SECTION-6). 긴 키워드를 글에서 찾지 않도록 글과 견주기 전에 검사한다. */
    private static void validateReceivedKeywords(List<String> keywords, String field) {
        if (keywords.size() > MAX_KEYWORD_COUNT) {
            throw CustomException.validation(field, "키워드는 3개 이하여야 합니다.");
        }

        boolean hasInvalidLength = keywords.stream()
            .anyMatch(keyword -> keyword.isBlank() || CharacterCount.of(keyword) > MAX_KEYWORD_LENGTH);
        if (hasInvalidLength) {
            throw CustomException.validation(field, "키워드는 1자 이상 12자 이하여야 합니다.");
        }
    }

    /** 저장하는 키워드는 비어 있지 않고 서로 다르다 (R-SECTION-6). 첫 낱말이 없는 글은 빈 키워드가 된다. */
    private static void validateKeptKeywords(List<String> keywords, String field) {
        boolean hasBlank = keywords.stream().anyMatch(String::isBlank);
        if (hasBlank) {
            throw CustomException.validation(field, "키워드는 1자 이상 12자 이하여야 합니다.");
        }

        long distinctCount = keywords.stream()
            .map(keyword -> Normalizer.normalize(keyword, Normalizer.Form.NFC))
            .distinct()
            .count();
        if (distinctCount < keywords.size()) {
            throw CustomException.validation(field, "한 회차에 같은 키워드를 넣을 수 없습니다.");
        }
    }

}
