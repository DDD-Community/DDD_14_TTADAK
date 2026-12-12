package com.ttadak.study.domain;

/** 칸 수를 남긴 판의 진행 값. 정확도는 문장 기록이 없으면 null이고, 이어 열 문장은 안 씀 문장이 없으면 null이다. */
public record StudyProgress(
    int progressPercent,
    int remainingSentenceCount,
    Integer accuracyPercent,
    Integer resumeSeq
) {

}
