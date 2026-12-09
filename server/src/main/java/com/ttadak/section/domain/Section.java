package com.ttadak.section.domain;

import static java.util.Objects.requireNonNull;

import com.ttadak.shared.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
public class Section extends BaseEntity {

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

    public static Section confirm(
        Long materialId,
        int sectionOrder,
        String title,
        List<String> keywords,
        List<SectionText> content,
        int characterCount
    ) {
        Section section = new Section();

        section.materialId = requireNonNull(materialId, "materialId");
        section.sectionOrder = sectionOrder;
        section.title = requireNonNull(title, "title");
        section.keywords = List.copyOf(requireNonNull(keywords, "keywords"));
        section.content = List.copyOf(requireNonNull(content, "content"));
        section.characterCount = characterCount;

        return section;
    }

}
