package com.ttadak.study.presentation.dto;

import com.ttadak.study.application.dto.StudyResult;
import com.ttadak.study.domain.StudyProgress;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record StudyResultResponse(
    @Schema(description = "판이 끝났으면 true다", example = "false")
    boolean completed,

    @Schema(description = "판의 모든 문장의 칸 수 합. completed가 false이면 null이다", example = "null", nullable = true)
    Integer writtenCharCount,

    @Schema(description = "남긴 칸 수로 센 진행 값")
    StudyProgressResponse progress
) {

    public static StudyResultResponse from(StudyResult studyResult) {
        return StudyResultResponse.builder()
            .completed(studyResult.completed())
            .writtenCharCount(studyResult.writtenCharCount())
            .progress(StudyProgressResponse.from(studyResult.progress()))
            .build();
    }

    @Builder(access = AccessLevel.PRIVATE)
    public record StudyProgressResponse(
        @Schema(description = "진행률. 씀인 문장의 칸 수 합 ÷ 모든 문장의 칸 수 합을 정수 %로 내림한다. 모두 씀일 때만 100이다. 모든 문장의 칸 수 합이 0이면 100이다", example = "59")
        int progressPercent,

        @Schema(description = "안 씀인 문장의 수", example = "1")
        int remainingSentenceCount,

        @Schema(description = "정확도. 판의 문장 기록의 처음에 맞힌 칸 수 합 ÷ 그 문장 기록의 칸 수 합을 정수 %로 내림한다. 그 칸 수 합이 0이면 null이다", example = "92", nullable = true)
        Integer accuracyPercent,

        @Schema(description = "이어 열 문장의 순번. 이어 하기 위치의 문장이 안 씀이면 그 문장, 씀이면 그 뒤의 첫 안 씀 문장, 그 뒤에 없으면 앞에서부터 첫 안 씀 문장이다. 안 씀 문장이 없으면 null이다", example = "3", nullable = true)
        Integer resumeSeq
    ) {

        public static StudyProgressResponse from(StudyProgress progress) {
            return StudyProgressResponse.builder()
                .progressPercent(progress.progressPercent())
                .remainingSentenceCount(progress.remainingSentenceCount())
                .accuracyPercent(progress.accuracyPercent())
                .resumeSeq(progress.resumeSeq())
                .build();
        }

    }

}
