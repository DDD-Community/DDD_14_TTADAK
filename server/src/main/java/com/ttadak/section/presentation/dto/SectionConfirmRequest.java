package com.ttadak.section.presentation.dto;

import com.ttadak.section.application.dto.ConfirmDraft;
import com.ttadak.section.application.dto.ConfirmDraft.ConfirmSection;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record SectionConfirmRequest(
    @Schema(description = "최종 회차 목록. 배열의 순서가 회차의 순서다. 회차는 1개 이상이고, 회차 글자 수의 합은 100,000자 이하다")
    @NotNull(message = "회차 목록은 비어 있을 수 없습니다.")
    @Valid
    List<@NotNull(message = "회차는 비어 있을 수 없습니다.") SectionRequest> sections
) {

    public ConfirmDraft toConfirmDraft(Long materialId) {
        List<ConfirmSection> confirmSections = sections.stream()
            .map(section -> ConfirmSection.of(section.title(), section.keywords(), section.content()))
            .toList();

        return ConfirmDraft.of(materialId, confirmSections);
    }

    public record SectionRequest(
        @Schema(description = "회차 제목. 앞뒤 공백을 지운 뒤 1자 이상 30자 이하이고 줄바꿈이 없다", example = "선사 시대부터 고조선")
        @NotNull(message = "회차 제목은 비어 있을 수 없습니다.")
        String title,

        @ArraySchema(arraySchema = @Schema(description = "키워드. 1개 이상 3개 이하다. 한 회차에 같은 키워드는 하나만 보낸다"), schema = @Schema(description = "키워드 하나. 앞뒤 공백을 지운 뒤 1자 이상 12자 이하이고, 그 회차의 글에 그대로 있어야 한다", example = "고인돌"))
        @NotNull(message = "키워드는 비어 있을 수 없습니다.")
        List<@NotNull(message = "키워드는 비어 있을 수 없습니다.") String> keywords,

        @Schema(description = "회차의 글. 받은 그대로 저장한다. 회차가 2개 이상이면 600자 이상 1,800자 이하다. 회차가 1개이면 길이를 검사하지 않는다. 글자 수는 공백을 세고 줄바꿈을 세지 않는다", example = "구석기 시대 사람들은 뗀석기를 쓰며...")
        @NotNull(message = "회차의 글은 비어 있을 수 없습니다.")
        String content
    ) {

    }

}
