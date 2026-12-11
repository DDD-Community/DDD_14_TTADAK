package com.ttadak.material.presentation.dto;

import com.ttadak.material.domain.FailureReason;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.ProcessingStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record MaterialStatusResponse(
    @Schema(description = "처리 상태", example = "SPLITTING")
    ProcessingStatus status,

    @Schema(description = "마지막 회차 나누기의 성공 여부. [전체 다시 나누기]가 실패하면 서버는 앞의 초안을 남기고 status를 DRAFT로 되돌리므로, DRAFT인데 false면 다시 나누지 못해 앞의 초안이 남은 것이다. 그 밖에는 status로 정해진다: EXTRACTING·SPLITTING·REFINING은 null, 성공한 DRAFT와 CONFIRMED는 true, FAILED는 false", example = "true", nullable = true)
    Boolean isSplitSucceeded,

    @Schema(description = "status가 FAILED일 때의 이유. FAILED가 아니면 null", example = "SCANNED_PDF", nullable = true)
    FailureReason failureReason,

    @Schema(description = "글 뽑기에 실패한 파일의 이름. 파일 하나를 가리킬 수 없으면 null", example = "2주차.txt", nullable = true)
    String failedFileName
) {

    public static MaterialStatusResponse from(Material material) {
        return MaterialStatusResponse.builder()
            .status(material.getProcessingStatus())
            .isSplitSucceeded(material.isSplitSucceeded())
            .failureReason(material.failureReasonIfFailed())
            .failedFileName(material.failedFileName())
            .build();
    }

}
