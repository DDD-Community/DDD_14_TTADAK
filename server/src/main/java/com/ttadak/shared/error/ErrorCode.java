package com.ttadak.shared.error;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.logging.LogLevel;
import org.springframework.http.HttpStatus;

/**
 * 서버의 모든 오류 코드. 응답의 {@code code}는 {@link #name()}이다. 기능의 오류 코드는 {@code <기능>_<사유>}로 이름 짓고 기능별로 묶어 아래에 더한다.
 */
@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // @formatter:off
    // DEFAULT
    DEFAULT_MALFORMED_REQUEST     (HttpStatus.BAD_REQUEST, "요청 형식이 올바르지 않습니다.", LogLevel.INFO),
    DEFAULT_VALIDATION_FAILED     (HttpStatus.BAD_REQUEST, "요청 값이 올바르지 않습니다.", LogLevel.INFO),
    DEFAULT_UNAUTHENTICATED       (HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.", LogLevel.WARN),
    DEFAULT_FORBIDDEN             (HttpStatus.FORBIDDEN, "권한이 없습니다.", LogLevel.WARN),
    DEFAULT_NOT_FOUND             (HttpStatus.NOT_FOUND, "요청한 리소스를 찾을 수 없습니다.", LogLevel.INFO),
    DEFAULT_METHOD_NOT_ALLOWED    (HttpStatus.METHOD_NOT_ALLOWED, "지원하지 않는 요청 방식입니다.", LogLevel.INFO),
    DEFAULT_CONFLICT              (HttpStatus.CONFLICT, "요청이 현재 상태와 충돌합니다.", LogLevel.INFO),
    DEFAULT_UNSUPPORTED_MEDIA_TYPE(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "지원하지 않는 요청 본문 형식입니다.", LogLevel.INFO),
    DEFAULT_PAYLOAD_TOO_LARGE     (HttpStatus.CONTENT_TOO_LARGE, "요청 본문이 너무 큽니다.", LogLevel.INFO),
    DEFAULT_TOO_MANY_REQUESTS     (HttpStatus.TOO_MANY_REQUESTS, "요청이 너무 많습니다. 잠시 뒤 다시 시도해 주세요.", LogLevel.INFO),
    DEFAULT_INTERNAL_ERROR        (HttpStatus.INTERNAL_SERVER_ERROR, "서버 내부 오류가 발생했습니다.", LogLevel.ERROR),
    DEFAULT_SERVICE_UNAVAILABLE   (HttpStatus.SERVICE_UNAVAILABLE, "지금은 서비스를 이용할 수 없습니다. 잠시 뒤 다시 시도해 주세요.", LogLevel.ERROR),

    // AUTH
    AUTH_INVALID_SOCIAL_TOKEN     (HttpStatus.UNAUTHORIZED, "로그인 정보를 확인하지 못했습니다. 다시 로그인해 주세요.", LogLevel.WARN),
    AUTH_INVALID_REFRESH_TOKEN    (HttpStatus.UNAUTHORIZED, "로그인이 만료되었습니다. 다시 로그인해 주세요.", LogLevel.WARN),

    // MEMBER

    // MATERIAL
    MATERIAL_INVALID_FILE_TYPE    (HttpStatus.BAD_REQUEST, "지원하지 않는 파일 형식입니다.", LogLevel.INFO),
    MATERIAL_FILE_TOO_LARGE       (HttpStatus.BAD_REQUEST, "파일 크기가 제한을 초과했습니다.", LogLevel.INFO),
    MATERIAL_TOO_MANY_FILES       (HttpStatus.BAD_REQUEST, "파일 개수가 제한을 초과했습니다.", LogLevel.INFO),
    MATERIAL_TEXT_TOO_SHORT       (HttpStatus.BAD_REQUEST, "글이 너무 짧습니다. 30자 이상 넣어 주세요.", LogLevel.INFO),
    MATERIAL_TEXT_TOO_LONG        (HttpStatus.BAD_REQUEST, "글이 너무 깁니다. 100,000자 이하로 넣어 주세요.", LogLevel.INFO),
    MATERIAL_DRAFT_NOT_READY      (HttpStatus.CONFLICT, "아직 회차 초안이 만들어지지 않았습니다.", LogLevel.INFO),
    MATERIAL_NOT_SPLITTABLE       (HttpStatus.CONFLICT, "다시 나눌 수 없는 자료입니다.", LogLevel.INFO),
    MATERIAL_NOT_DRAFT            (HttpStatus.CONFLICT, "확정할 수 없는 자료입니다.", LogLevel.INFO),
    MATERIAL_NOT_CONFIRMED        (HttpStatus.CONFLICT, "아직 회차를 확정하지 않은 자료입니다.", LogLevel.INFO),
    MATERIAL_PROCESSING           (HttpStatus.CONFLICT, "처리 중인 자료입니다.", LogLevel.INFO),

    // STUDY
    STUDY_ACTIVITY_NOT_AVAILABLE  (HttpStatus.BAD_REQUEST, "지금은 따라 쓰기만 열 수 있습니다.", LogLevel.INFO),
    STUDY_RECORD_NOT_IN_PROGRESS  (HttpStatus.CONFLICT, "이미 끝난 학습입니다.", LogLevel.INFO),
    STUDY_CELL_COUNTS_NOT_RECORDED (HttpStatus.CONFLICT, "칸 수를 먼저 남겨야 합니다.", LogLevel.INFO),
    STUDY_RECORD_BUSY             (HttpStatus.CONFLICT, "기록을 저장하는 요청이 많습니다. 잠시 뒤 다시 보내 주세요.", LogLevel.INFO),
    // @formatter:on

    ;

    private final HttpStatus status;
    private final String message;
    private final LogLevel logLevel;

}
