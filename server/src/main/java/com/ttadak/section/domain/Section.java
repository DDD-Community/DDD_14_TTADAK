package com.ttadak.section.domain;

import static java.util.Objects.requireNonNull;

import com.ttadak.shared.entity.BaseEntity;
import com.ttadak.shared.error.CustomException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import java.text.Normalizer;
import java.util.List;
import java.util.regex.Pattern;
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
        validateKeywords(draftSection.keywords(), draftSection.content(), field + ".keywords");

        Section section = new Section();

        section.materialId = requireNonNull(materialId, "materialId");
        section.sectionOrder = sectionOrder;
        section.title = draftSection.title();
        section.keywords = draftSection.keywords();
        section.content = List.of(new SectionText(draftSection.content()));
        section.characterCount = draftSection.characterCount();

        return section;
    }

    public int estimatedMinutes() {
        return EstimatedMinutes.of(characterCount);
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

    /** 키워드는 1개 이상 3개 이하이고, 하나는 1자 이상 12자 이하다. 같은 키워드가 없고, 그 회차의 글에 그대로 있다 (R-SECTION-6). 글자는 NFC로 합쳐 견준다. */
    private static void validateKeywords(List<String> keywords, String content, String field) {
        if (keywords.isEmpty() || keywords.size() > MAX_KEYWORD_COUNT) {
            throw CustomException.validation(field, "키워드는 1개 이상 3개 이하여야 합니다.");
        }

        List<String> normalizedKeywords = keywords.stream()
            .map(keyword -> Normalizer.normalize(keyword, Normalizer.Form.NFC))
            .toList();
        boolean hasInvalidLength = normalizedKeywords.stream()
            .anyMatch(keyword -> keyword.isBlank() || CharacterCount.of(keyword) > MAX_KEYWORD_LENGTH);
        if (hasInvalidLength) {
            throw CustomException.validation(field, "키워드는 1자 이상 12자 이하여야 합니다.");
        }

        boolean hasDuplicate = normalizedKeywords.stream().distinct().count() < normalizedKeywords.size();
        if (hasDuplicate) {
            throw CustomException.validation(field, "한 회차에 같은 키워드를 넣을 수 없습니다.");
        }

        String normalizedContent = Normalizer.normalize(content, Normalizer.Form.NFC);
        boolean isInContent = normalizedKeywords.stream().allMatch(normalizedContent::contains);
        if (!isInContent) {
            throw CustomException.validation(field, "키워드는 그 회차의 글에 있는 낱말이어야 합니다.");
        }
    }

}
