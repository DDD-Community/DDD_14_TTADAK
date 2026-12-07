package com.ttadak.material.domain;

import static java.util.Objects.requireNonNull;

/**
 * 뽑기와 정리를 거친 원문의 가장 작은 단위. DB에 저장하지 않는다.
 *
 * @param headingLevel
 *            제목 문단일 때 1, 2, 3. 제목이 아니면 null
 */
public record Paragraph(
    ParagraphKind kind,
    Integer headingLevel,
    String text
) {

    public Paragraph {
        requireNonNull(kind, "kind");
        requireNonNull(text, "text");
    }

    public static Paragraph body(String text) {
        return new Paragraph(ParagraphKind.BODY, null, text);
    }

    public static Paragraph list(String text) {
        return new Paragraph(ParagraphKind.LIST, null, text);
    }

    public static Paragraph heading(int level, String text) {
        return new Paragraph(ParagraphKind.HEADING, level, text);
    }

}
