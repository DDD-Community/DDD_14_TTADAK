package com.ttadak.section.application.dto;

import com.ttadak.section.implement.AdjustedSection;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record ConfirmDraft(
    Long materialId,
    List<ConfirmSection> sections
) {

    public static ConfirmDraft of(Long materialId, List<ConfirmSection> sections) {
        return ConfirmDraft.builder()
            .materialId(materialId)
            .sections(List.copyOf(sections))
            .build();
    }

    public List<AdjustedSection> toAdjustedSections() {
        return sections.stream()
            .map(ConfirmSection::toAdjustedSection)
            .toList();
    }

    @Builder(access = AccessLevel.PRIVATE)
    public record ConfirmSection(
        String title,
        List<String> keywords,
        String content
    ) {

        public static ConfirmSection of(String title, List<String> keywords, String content) {
            return ConfirmSection.builder()
                .title(title)
                .keywords(keywords)
                .content(content)
                .build();
        }

        public AdjustedSection toAdjustedSection() {
            return new AdjustedSection(title, keywords, content);
        }

    }

}
