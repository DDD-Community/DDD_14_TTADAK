package com.ttadak.section.presentation.dto;

import com.ttadak.section.application.dto.MaterialDraft;
import com.ttadak.section.domain.Draft;
import com.ttadak.section.domain.DraftSection;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.stream.IntStream;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record DraftResponse(
    @Schema(description = "자료 이름", example = "한국사 요약")
    String materialTitle,

    @Schema(description = "전체 회차 수", example = "2")
    int sectionCount,

    @Schema(description = "총 분량. 회차 글자 수의 합", example = "2420")
    int charCount,

    @Schema(description = "예상 시간(분). 회차 글자 수의 합으로 회차의 estimatedMinutes와 같은 식을 쓴다. 회차의 예상 시간을 더한 값이 아니다", example = "24")
    int estimatedMinutes,

    @Schema(description = "초안의 회차 목록. 목록의 차례가 회차의 순서다")
    List<DraftSectionResponse> sections
) {

    public static DraftResponse from(MaterialDraft materialDraft) {
        Draft draft = materialDraft.draft();
        List<DraftSection> sections = draft.sections();

        List<DraftSectionResponse> sectionResponses = IntStream.range(0, sections.size())
            .mapToObj(index -> DraftSectionResponse.of(index + 1, sections.get(index)))
            .toList();

        return DraftResponse.builder()
            .materialTitle(materialDraft.materialTitle())
            .sectionCount(sections.size())
            .charCount(draft.characterCount())
            .estimatedMinutes(draft.estimatedMinutes())
            .sections(sectionResponses)
            .build();
    }

    @Builder(access = AccessLevel.PRIVATE)
    public record DraftSectionResponse(
        @Schema(description = "초안 안에서 회차의 차례. 1부터 센다", example = "1")
        int sectionOrder,

        @Schema(description = "회차 제목", example = "선사 시대부터 고조선")
        String title,

        @ArraySchema(arraySchema = @Schema(description = "키워드. 1개 이상 3개 이하"), schema = @Schema(description = "키워드 하나", example = "고인돌"))
        List<String> keywords,

        @Schema(description = "회차의 글자 수. 공백은 세고 줄바꿈은 세지 않는다", example = "1180")
        int charCount,

        @Schema(description = "예상 시간(분). 글자 수 ÷ 100을 한 번 반올림한다. 60분 미만은 1분 단위이고 1분보다 작으면 1분, 600분 미만은 10분 단위, 그 밖에는 60분 단위다", example = "12")
        int estimatedMinutes,

        @Schema(description = "회차의 글", example = "구석기 시대 사람들은 뗀석기를 쓰며...")
        String content
    ) {

        public static DraftSectionResponse of(int sectionOrder, DraftSection section) {
            return DraftSectionResponse.builder()
                .sectionOrder(sectionOrder)
                .title(section.title())
                .keywords(section.keywords())
                .charCount(section.characterCount())
                .estimatedMinutes(section.estimatedMinutes())
                .content(section.content())
                .build();
        }

    }

}
