package com.ttadak.section.domain;

import static java.util.Objects.requireNonNull;

import com.ttadak.shared.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "sentence", uniqueConstraints = {
    @UniqueConstraint(name = "uk_sentence_section_seq", columnNames = {"section_id", "seq"})
})
@Entity
public class Sentence extends BaseEntity {

    @Column(nullable = false)
    private Long sectionId;

    @Column(nullable = false)
    private int seq;

    @Column(nullable = false, length = 1500)
    private String text;

    @Column(nullable = false, length = 1500)
    private String typingText;

    @Column(name = "char_count", nullable = false)
    private int characterCount;

    @JdbcTypeCode(SqlTypes.JSON)
    private List<ClozeRange> clozeRanges;

    public static Sentence confirm(
        Long sectionId,
        int seq,
        String text,
        String typingText,
        int characterCount,
        List<ClozeRange> clozeRanges
    ) {
        Sentence sentence = new Sentence();

        sentence.sectionId = requireNonNull(sectionId, "sectionId");
        sentence.seq = seq;
        sentence.text = requireNonNull(text, "text");
        sentence.typingText = requireNonNull(typingText, "typingText");
        sentence.characterCount = characterCount;
        sentence.clozeRanges = clozeRanges == null ? null : List.copyOf(clozeRanges);

        return sentence;
    }

}
