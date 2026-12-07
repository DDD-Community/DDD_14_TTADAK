package com.ttadak.material.presentation.dto;

import com.ttadak.material.domain.FailureReason;
import com.ttadak.material.domain.InputType;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.ProcessingStatus;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record MaterialDetailResponse(
    @Schema(description = "자료 id", example = "1")
    Long materialId,

    @Schema(description = "자료 이름", example = "토익 기출 문제")
    String title,

    @Schema(description = "입력 방식", example = "FILE")
    InputType inputType,

    @Schema(description = "처리 상태", example = "SPLITTING")
    ProcessingStatus status,

    @Schema(description = "나누기 방식. 정하기 전에는 null이다", example = "AUTO", nullable = true)
    String splitMethod,

    @Schema(description = "글자 수. 뽑기를 마치기 전에는 0이다", example = "1234")
    int charCount,

    @Schema(description = "실패 사유. 처리 상태가 FAILED일 때만 있고 나머지는 null이다", example = "ENCODING_FAILED", nullable = true)
    FailureReason failureReason,

    @Schema(description = "PDF 전체 쪽 수. PDF가 아니면 null이다", example = "null", nullable = true)
    Integer totalPages,

    @ArraySchema(arraySchema = @Schema(description = "원본 파일 목록. 파일 이름의 자연 정렬 순서다"))
    List<SourceFileResponse> sourceFiles,

    @ArraySchema(arraySchema = @Schema(description = "회차 목록. 나누기 전이라 지금은 빈 목록이다", example = "[]"))
    List<Object> sessions,

    @Schema(description = "진행 상태. 학습 전이라 지금은 null이다", example = "null", nullable = true)
    Object progress,

    @Schema(description = "최근 학습 시각 (KST). 학습 전에는 null이다", example = "2026-12-07T11:00:00", nullable = true)
    LocalDateTime lastStudiedAt,

    @Schema(description = "올린 시각 (KST)", example = "2026-12-07T10:30:00")
    LocalDateTime createdAt
) {

    public static MaterialDetailResponse from(Material material) {
        return MaterialDetailResponse.builder()
            .materialId(material.getId())
            .title(material.getName().value())
            .inputType(material.getInputType())
            .status(material.getProcessingStatus())
            .splitMethod(material.getSplitMethod())
            .charCount(material.getCharacterCount())
            .failureReason(material.getFailureReason())
            .totalPages(null)
            .sourceFiles(material.getSourceFiles().stream().map(SourceFileResponse::from).toList())
            .sessions(List.of())
            .progress(null)
            .lastStudiedAt(material.getLastStudiedAt())
            .createdAt(material.getCreatedAt())
            .build();
    }

}
