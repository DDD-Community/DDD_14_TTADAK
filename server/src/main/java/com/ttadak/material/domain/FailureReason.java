package com.ttadak.material.domain;

/**
 * 자료 처리가 실패한 사유.
 */
public enum FailureReason {

    /** 정리한 글이 30자 미만 (LOG-411 분량) */
    TOO_SHORT,
    /** 정리한 글이 100,000자 초과 (LOG-411 분량) */
    TOO_LONG,
    /** 글자 인코딩을 판별하지 못함 (LOG-202 인코딩) */
    ENCODING_FAILED,
    /** 서버 오류로 다시 시도해도 뽑지 못함 (LOG-208 실패) */
    EXTRACTION_FAILED

}
