package com.ttadak.shared.error;

import java.util.List;
import lombok.Getter;

@Getter
public class CustomException extends RuntimeException {

    private final ErrorCode errorCode;
    private final List<FieldViolation> errors;

    public CustomException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
        this.errors = List.of();
    }

    /** 개발자가 고칠 버그의 예외. 상세 메시지는 로그에만 남고, 응답은 오류 코드의 메시지를 쓴다. */
    public CustomException(ErrorCode errorCode, String detail) {
        super(detail);
        this.errorCode = errorCode;
        this.errors = List.of();
    }

    public CustomException(ErrorCode errorCode, Throwable cause) {
        super(errorCode.getMessage(), cause);
        this.errorCode = errorCode;
        this.errors = List.of();
    }

    private CustomException(ErrorCode errorCode, List<FieldViolation> errors) {
        super(errors.getFirst().reason());
        this.errorCode = errorCode;
        this.errors = errors;
    }

    public static CustomException validation(String field, String reason) {
        return new CustomException(ErrorCode.DEFAULT_VALIDATION_FAILED, List.of(new FieldViolation(field, reason)));
    }

    /** 전용 오류 코드가 있는 사용자 입력의 오류에 그 입력의 필드를 붙인다. 이유는 오류 코드의 메시지다. */
    public static CustomException validation(ErrorCode errorCode, String field) {
        return new CustomException(errorCode, List.of(new FieldViolation(field, errorCode.getMessage())));
    }

}
