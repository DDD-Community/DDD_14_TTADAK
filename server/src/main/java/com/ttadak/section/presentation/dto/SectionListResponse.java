package com.ttadak.section.presentation.dto;

import com.ttadak.section.application.dto.MaterialSections;
import com.ttadak.section.domain.Section;
import com.ttadak.section.domain.Sections;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Arrays;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record SectionListResponse(
    @Schema(description = "자료 이름", example = "한국사 요약")
    String materialTitle,

    @Schema(description = "전체 회차 수", example = "6")
    int sectionCount,

    @Schema(description = "총 분량. 회차 글자 수의 합", example = "6020")
    int charCount,

    @Schema(description = "예상 시간(분). 회차 글자 수의 합으로 회차의 estimatedMinutes와 같은 식을 쓴다. 회차의 예상 시간을 더한 값이 아니다", example = "60")
    int estimatedMinutes,

    @Schema(description = "확정한 회차 목록. 회차의 순서대로다")
    List<SectionSummaryResponse> sections
) {

    public static SectionListResponse from(MaterialSections materialSections) {
        Sections sections = materialSections.sections();

        List<SectionSummaryResponse> sectionResponses = sections.sections()
            .stream()
            .map(SectionSummaryResponse::from)
            .toList();

        return SectionListResponse.builder()
            .materialTitle(materialSections.materialTitle())
            .sectionCount(sectionResponses.size())
            .charCount(sections.characterCount())
            .estimatedMinutes(sections.estimatedMinutes())
            .sections(sectionResponses)
            .build();
    }

    @Builder(access = AccessLevel.PRIVATE)
    public record SectionSummaryResponse(
        @Schema(description = "회차 id", example = "101")
        Long sectionId,

        @Schema(description = "자료 안에서 회차의 차례. 1부터 센다", example = "1")
        int sectionOrder,

        @Schema(description = "회차 제목", example = "선사 시대부터 고조선")
        String title,

        @ArraySchema(arraySchema = @Schema(description = "키워드. 1개 이상 3개 이하"), schema = @Schema(description = "키워드 하나", example = "고인돌"))
        List<String> keywords,

        @Schema(description = "회차의 글자 수. 공백은 세고 줄바꿈은 세지 않는다", example = "1180")
        int charCount,

        @Schema(description = "예상 시간(분). 글자 수 ÷ 100을 한 번 반올림한다. 60분 미만은 1분 단위이고 1분보다 작으면 1분, 600분 미만은 10분 단위, 그 밖에는 60분 단위다", example = "12")
        int estimatedMinutes,

        @ArraySchema(arraySchema = @Schema(description = "단계마다의 상태. TYPING, BLANKS, RECALL의 순서로 셋이다. 지금은 모두 NOT_STARTED다"))
        List<SectionStepResponse> steps
    ) {

        public static SectionSummaryResponse from(Section section) {
            // 학습 기록이 아직 없어 임시로 모든 단계를 NOT_STARTED로 둔다. 필사 기능이 학습 기록으로 상태를 구하면 바꾼다.
            List<SectionStepResponse> steps = Arrays.stream(ActivityType.values())
                .map(activity -> SectionStepResponse.of(activity, StepStatus.NOT_STARTED))
                .toList();

            return SectionSummaryResponse.builder()
                .sectionId(section.getId())
                .sectionOrder(section.getSectionOrder())
                .title(section.getTitle())
                .keywords(section.getKeywords())
                .charCount(section.getCharacterCount())
                .estimatedMinutes(section.estimatedMinutes())
                .steps(steps)
                .build();
        }

    }

    @Builder(access = AccessLevel.PRIVATE)
    public record SectionStepResponse(
        @Schema(description = "단계. TYPING: 따라쓰기, BLANKS: 빈칸 채우기, RECALL: 백지", example = "TYPING")
        ActivityType activity,

        @Schema(description = "단계의 상태. NOT_STARTED: 시작 전, IN_PROGRESS: 시작했고 마치지 않음, COMPLETED: 마침", example = "NOT_STARTED")
        StepStatus status
    ) {

        public static SectionStepResponse of(ActivityType activity, StepStatus status) {
            return SectionStepResponse.builder()
                .activity(activity)
                .status(status)
                .build();
        }

    }

    public enum ActivityType {
        TYPING,
        BLANKS,
        RECALL
    }

    public enum StepStatus {
        NOT_STARTED,
        IN_PROGRESS,
        COMPLETED
    }

}
