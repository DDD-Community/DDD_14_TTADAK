package com.ttadak.shared.web;

import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import com.ttadak.shared.error.FieldViolation;
import com.ttadak.shared.response.ApiResponse;
import com.ttadak.shared.response.ErrorMessage;
import com.ttadak.shared.response.ResultType;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.TypeMismatchException;
import org.springframework.boot.logging.LogLevel;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.validation.method.ParameterErrors;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.exc.MismatchedInputException;

@Slf4j
@RestControllerAdvice
class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String ENUM_REASON = "허용하지 않는 값입니다.";
    private static final String FORMAT_REASON = "올바른 형식이 아닙니다.";

    @ExceptionHandler(CustomException.class)
    ResponseEntity<ApiResponse<Void>> handleCustomException(CustomException ex) {
        ErrorCode errorCode = ex.getErrorCode();
        logByLevel(
            errorCode.getLogLevel(),
            "[GlobalExceptionHandler] 예외 응답 - code=%s, message=%s"
                .formatted(errorCode.name(), ex.getMessage()),
            ex
        );

        return ResponseEntity.status(errorCode.getStatus())
            .body(
                ex.getErrors().isEmpty()
                    ? ApiResponse.error(errorCode)
                    : ApiResponse.error(errorCode, ex.getErrors())
            );
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiResponse<Void>> handleUnexpected(Exception ex) {
        ErrorCode errorCode = ErrorCode.DEFAULT_INTERNAL_ERROR;
        logByLevel(errorCode.getLogLevel(), "[GlobalExceptionHandler] 처리되지 않은 예외", ex);

        return ResponseEntity.status(errorCode.getStatus()).body(ApiResponse.error(errorCode));
    }

    /**
     * 객체로 묶은 요청 파라미터의 검증 실패도 같은 예외로 온다. JSON 본문과 multipart 폼이 아니면 부모의 흐름에 맡겨 형식 오류로 응답한다. 폼의 값을 타입으로 바꾸지
     * 못한 필드(enum의 상수가 아닌 값 등)는 허용하지 않는 값으로 응답한다.
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
        MethodArgumentNotValidException ex,
        @NonNull HttpHeaders headers,
        @NonNull HttpStatusCode status,
        @NonNull WebRequest request
    ) {
        if (!ex.getParameter().hasParameterAnnotation(RequestBody.class) && !isMultipart(request)) {
            return handleExceptionInternal(ex, null, headers, status, request);
        }

        List<FieldError> fieldErrors = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(
                error -> error.isBindingFailure()
                    ? new FieldError(error.getObjectName(), error.getField(), ENUM_REASON)
                    : error
            )
            .toList();

        return handleFieldViolations(ex, fieldErrors, headers, request);
    }

    /** 서블릿 컨테이너가 업로드 한도(`spring.servlet.multipart`)를 넘은 요청을 거절하면 파일 크기 초과로 응답한다. */
    @Override
    protected @Nullable ResponseEntity<Object> handleMaxUploadSizeExceededException(
        @NonNull MaxUploadSizeExceededException ex,
        @NonNull HttpHeaders headers,
        @NonNull HttpStatusCode status,
        @NonNull WebRequest request
    ) {
        ErrorCode errorCode = ErrorCode.MATERIAL_FILE_TOO_LARGE;
        logByLevel(
            errorCode.getLogLevel(),
            "[GlobalExceptionHandler] 업로드 한도 초과 - code=%s, maxUploadSize=%d"
                .formatted(errorCode.name(), ex.getMaxUploadSize()),
            null
        );

        return super.handleExceptionInternal(ex, ApiResponse.error(errorCode), headers, errorCode.getStatus(), request);
    }

    /** 요청 본문과 요청 파라미터의 검증 실패가 이 예외로 온다. 요청 파라미터는 파라미터의 이름을 필드로 응답한다. */
    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
        HandlerMethodValidationException ex,
        @NonNull HttpHeaders headers,
        @NonNull HttpStatusCode status,
        @NonNull WebRequest request
    ) {
        List<ParameterValidationResult> bodyResults = ex.getParameterValidationResults()
            .stream()
            .filter(result -> result.getMethodParameter().hasParameterAnnotation(RequestBody.class))
            .toList();
        List<ParameterValidationResult> paramResults = ex.getParameterValidationResults()
            .stream()
            .filter(result -> result.getMethodParameter().hasParameterAnnotation(RequestParam.class))
            .toList();

        if (bodyResults.isEmpty() && paramResults.isEmpty()) {
            return handleExceptionInternal(ex, null, headers, status, request);
        }

        // 목록 본문의 제약처럼 필드가 없는 실패도 본문의 검증 실패다. 목록에는 필드 오류만 담는다.
        List<FieldError> bodyErrors = bodyResults.stream()
            .filter(ParameterErrors.class::isInstance)
            .map(ParameterErrors.class::cast)
            .map(ParameterErrors::getFieldErrors)
            .flatMap(List::stream)
            .toList();
        List<FieldError> paramErrors = paramResults.stream()
            .flatMap(
                result -> result.getResolvableErrors()
                    .stream()
                    .map(
                        error -> new FieldError(
                            "request",
                            result.getMethodParameter().getParameterName(),
                            error.getDefaultMessage()
                        )
                    )
            )
            .toList();
        List<FieldError> fieldErrors = Stream.concat(bodyErrors.stream(), paramErrors.stream()).toList();

        return handleFieldViolations(ex, fieldErrors, headers, request);
    }

    /** 요청 파라미터의 값을 그 타입으로 바꾸지 못하면(enum의 상수가 아닌 값, 숫자가 아닌 값 등) 그 파라미터로 검증 실패를 응답한다. 경로 변수의 타입 불일치는 형식 오류다. */
    @Override
    protected @Nullable ResponseEntity<Object> handleTypeMismatch(
        @NonNull TypeMismatchException ex,
        @NonNull HttpHeaders headers,
        @NonNull HttpStatusCode status,
        @NonNull WebRequest request
    ) {
        if (ex instanceof MethodArgumentTypeMismatchException mismatch
            && mismatch.getParameter().hasParameterAnnotation(RequestParam.class)) {
            String reason = mismatch.getRequiredType() != null && mismatch.getRequiredType().isEnum()
                ? ENUM_REASON
                : FORMAT_REASON;
            FieldError error = new FieldError("request", mismatch.getName(), reason);
            return handleFieldViolations(ex, List.of(error), headers, request);
        }

        return super.handleTypeMismatch(ex, headers, status, request);
    }

    /**
     * 본문을 읽는 중에 우리 코드가 거절하면(본문 크기 한도 등) 그 오류 코드로 응답한다. 요청 본문의 enum 필드에 상수가 아닌 값이 오면 그 필드 하나로 검증 실패를 응답한다. 본문을
     * 읽지 못해 다른 필드의 검증은 실행되지 않는다. 그 밖의 읽기 실패는 형식 오류다.
     */
    @Override
    protected @Nullable ResponseEntity<Object> handleHttpMessageNotReadable(
        @NonNull HttpMessageNotReadableException ex,
        @NonNull HttpHeaders headers,
        @NonNull HttpStatusCode status,
        @NonNull WebRequest request
    ) {
        Optional<CustomException> rejection = customCauseOf(ex);
        if (rejection.isPresent()) {
            ErrorCode errorCode = rejection.get().getErrorCode();
            logByLevel(
                errorCode.getLogLevel(),
                "[GlobalExceptionHandler] 본문 읽기 거절 - code=%s".formatted(errorCode.name()),
                null
            );

            return super.handleExceptionInternal(
                ex,
                ApiResponse.error(errorCode),
                headers,
                errorCode.getStatus(),
                request
            );
        }

        if (ex.getCause() instanceof MismatchedInputException cause
            && cause.getTargetType() != null
            && cause.getTargetType().isEnum()) {
            FieldError error = new FieldError("request", fieldOf(cause), ENUM_REASON);
            return handleFieldViolations(ex, List.of(error), headers, request);
        }

        return handleExceptionInternal(ex, null, headers, status, request);
    }

    /**
     * 부모가 만든 표준 예외의 응답(깨진 본문, 타입 불일치, 없는 경로, 지원하지 않는 메서드 등)의 본문을 {@link ApiResponse}로 바꾼다. 상태에 맞는
     * 공통 오류 코드가 없으면 400대는
     * {@code DEFAULT_MALFORMED_REQUEST}, 그 밖은 {@code DEFAULT_INTERNAL_ERROR}의 코드를 붙이고 상태는 그대로 둔다.
     */
    @Override
    protected @Nullable ResponseEntity<Object> handleExceptionInternal(
        @NonNull Exception ex,
        @Nullable Object body,
        @NonNull HttpHeaders headers,
        @NonNull HttpStatusCode statusCode,
        @NonNull WebRequest request
    ) {
        ErrorCode errorCode = codeOf(statusCode);
        logByLevel(
            errorCode.getLogLevel(),
            "[GlobalExceptionHandler] 예외 응답 - type=%s, status=%d, code=%s"
                .formatted(ex.getClass().getSimpleName(), statusCode.value(), errorCode.name()),
            // 프레임워크 예외의 메시지에는 요청이 보낸 값이 들어 있다. 원인을 찾아야 하는 서버 오류에만 예외를 남긴다.
            statusCode.is5xxServerError() ? ex : null
        );
        ApiResponse<Void> response = new ApiResponse<>(
            ResultType.ERROR,
            null,
            new ErrorMessage(statusCode.value(), errorCode.name(), errorCode.getMessage(), null)
        );

        return super.handleExceptionInternal(ex, response, headers, statusCode, request);
    }

    private ResponseEntity<Object> handleFieldViolations(
        Exception ex,
        List<FieldError> fieldErrors,
        HttpHeaders headers,
        WebRequest request
    ) {
        List<FieldViolation> violations = fieldErrors.stream()
            .map(error -> new FieldViolation(error.getField(), error.getDefaultMessage()))
            .toList();
        ErrorCode errorCode = ErrorCode.DEFAULT_VALIDATION_FAILED;
        // 거절한 값은 개인정보일 수 있어 필드 이름만 남긴다.
        logByLevel(
            errorCode.getLogLevel(),
            "[GlobalExceptionHandler] 입력 검증 실패 - code=%s, fields=%s"
                .formatted(errorCode.name(), violations.stream().map(FieldViolation::field).toList()),
            null
        );

        return super.handleExceptionInternal(
            ex,
            ApiResponse.error(errorCode, violations),
            headers,
            errorCode.getStatus(),
            request
        );
    }

    /** 중첩된 필드는 점으로 잇는다. 목록의 순번은 이름이 없어 뺀다. */
    private static String fieldOf(MismatchedInputException cause) {
        return cause.getPath()
            .stream()
            .map(JacksonException.Reference::getPropertyName)
            .filter(name -> name != null)
            .collect(Collectors.joining("."));
    }

    private static Optional<CustomException> customCauseOf(Exception ex) {
        Throwable cause = ex.getCause();
        while (cause != null) {
            if (cause instanceof CustomException customException) {
                return Optional.of(customException);
            }
            cause = cause.getCause();
        }

        return Optional.empty();
    }

    private static boolean isMultipart(WebRequest request) {
        String contentType = request.getHeader(HttpHeaders.CONTENT_TYPE);
        return contentType != null
            && contentType.toLowerCase(Locale.ROOT).startsWith(MediaType.MULTIPART_FORM_DATA_VALUE);
    }

    private ErrorCode codeOf(HttpStatusCode status) {
        return switch (status.value()) {
            case 404 -> ErrorCode.DEFAULT_NOT_FOUND;
            case 405 -> ErrorCode.DEFAULT_METHOD_NOT_ALLOWED;
            case 415 -> ErrorCode.DEFAULT_UNSUPPORTED_MEDIA_TYPE;
            default -> status.is5xxServerError()
                ? ErrorCode.DEFAULT_INTERNAL_ERROR
                : ErrorCode.DEFAULT_MALFORMED_REQUEST;
        };
    }

    private void logByLevel(LogLevel level, String message, @Nullable Exception ex) {
        switch (level) {
            case ERROR -> log.error(message, ex);
            case WARN -> log.warn(message, ex);
            default -> log.info(message, ex);
        }
    }

}
