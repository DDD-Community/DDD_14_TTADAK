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
    DEFAULT_INTERNAL_ERROR        (HttpStatus.INTERNAL_SERVER_ERROR, "서버 내부 오류가 발생했습니다.", LogLevel.ERROR),

    // AUTH
    AUTH_INVALID_SOCIAL_TOKEN     (HttpStatus.UNAUTHORIZED, "로그인 정보를 확인하지 못했습니다. 다시 로그인해 주세요.", LogLevel.WARN),
    AUTH_INVALID_REFRESH_TOKEN    (HttpStatus.UNAUTHORIZED, "로그인이 만료되었습니다. 다시 로그인해 주세요.", LogLevel.WARN),

    // MEMBER
    MEMBER_ALREADY_REGISTERED     (HttpStatus.CONFLICT, "이미 가입한 Google 계정입니다.", LogLevel.INFO),
    MEMBER_NOT_REGISTERED         (HttpStatus.NOT_FOUND, "가입하지 않은 Google 계정입니다. 가입이 필요합니다.", LogLevel.INFO),

    // MATERIAL
    MATERIAL_INVALID_FILE_TYPE    (HttpStatus.BAD_REQUEST, "지원하지 않는 파일 형식입니다.", LogLevel.INFO),
    MATERIAL_FILE_TOO_LARGE       (HttpStatus.BAD_REQUEST, "파일 크기가 제한을 초과했습니다.", LogLevel.INFO),
    MATERIAL_EMPTY_FILE           (HttpStatus.BAD_REQUEST, "빈 파일은 올릴 수 없습니다.", LogLevel.INFO),
    MATERIAL_TOO_MANY_FILES       (HttpStatus.BAD_REQUEST, "파일 개수가 제한을 초과했습니다.", LogLevel.INFO),
    MATERIAL_INVALID_SIGNATURE    (HttpStatus.BAD_REQUEST, "파일 내용이 확장자와 맞지 않습니다.", LogLevel.INFO),
    MATERIAL_UPLOAD_BUSY          (HttpStatus.SERVICE_UNAVAILABLE, "지금 올린 자료가 많아요. 잠시 뒤 다시 올려 주세요.", LogLevel.WARN),
    // @formatter:on

    ;

    private final HttpStatus status;
    private final String message;
    private final LogLevel logLevel;

}
