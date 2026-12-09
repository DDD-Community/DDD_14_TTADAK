package com.ttadak.shared.error;

import java.lang.reflect.Method;
import java.util.Arrays;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;

/** 비동기 작업에서 빠져나온 예외는 요청의 전역 예외 처리기로 가지 않아 여기서 남긴다. 인자는 가리지 않고 그대로 남긴다. */
@Slf4j
public class AsyncExceptionHandler implements AsyncUncaughtExceptionHandler {

    @Override
    public void handleUncaughtException(Throwable ex, Method method, Object... params) {
        String target = method.getDeclaringClass().getSimpleName() + "." + method.getName();
        String arguments = Arrays.toString(params);

        if (ex instanceof CustomException customException) {
            ErrorCode errorCode = customException.getErrorCode();
            String message = "[AsyncExceptionHandler] 비동기 작업 실패 - code=%s, message=%s, method=%s, params=%s"
                .formatted(errorCode.name(), ex.getMessage(), target, arguments);
            switch (errorCode.getLogLevel()) {
                case ERROR -> log.error(message, ex);
                case WARN -> log.warn(message, ex);
                default -> log.info(message, ex);
            }
            return;
        }

        log.error("[AsyncExceptionHandler] 처리되지 않은 비동기 예외 - method={}, params={}", target, arguments, ex);
    }

}
