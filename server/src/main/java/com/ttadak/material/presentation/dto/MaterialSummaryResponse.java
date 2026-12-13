package com.ttadak.material.presentation.dto;

import com.ttadak.material.domain.ButtonState;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.MaterialCard;
import com.ttadak.material.domain.ProcessingStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record MaterialSummaryResponse(
    @Schema(description = "자료 id", example = "12")
    Long materialId,

    @Schema(description = "자료 이름", example = "한국사_핵심정리")
    String title,

    @Schema(description = "자료의 처리 상태", example = "CONFIRMED")
    ProcessingStatus status,

    @Schema(description = "회차 수. CONFIRMED이면 확정한 회차 수다. DRAFT이면 초안의 회차 수이고 초안 조회(GET /materials/{materialId}/draft)의 sectionCount와 같다. 그 밖에는 0", example = "3")
    int sectionCount,

    @Schema(description = "총 분량(글자 수). CONFIRMED이면 회차 글자 수의 합이고, 그 전에는 원문의 글자 수다", example = "3600")
    int charCount,

    @Schema(description = "완료한 회차 수. 1사이클에는 늘 0이다", example = "0")
    int completedSectionCount,

    @Schema(description = "카드의 버튼 이름", example = "CONTINUE")
    ButtonState buttonState,

    @Schema(description = "최근 학습 시각. 마지막으로 문장을 마친 시각이다. 필사한 적이 없으면 null", example = "2026-12-11T09:00:00", nullable = true)
    LocalDateTime lastStudiedAt,

    @Schema(description = "자료를 넣은 시각", example = "2026-12-01T08:30:00")
    LocalDateTime createdAt
) {

    public static MaterialSummaryResponse from(MaterialCard card) {
        Material material = card.material();

        return MaterialSummaryResponse.builder()
            .materialId(material.getId())
            .title(material.getTitle())
            .status(material.getProcessingStatus())
            .sectionCount(card.sectionCount())
            .charCount(card.characterCount())
            .completedSectionCount(card.completedSectionCount())
            .buttonState(card.buttonState())
            .lastStudiedAt(material.getLastStudiedAt())
            .createdAt(material.getCreatedAt())
            .build();
    }

}
