package com.ttadak.shared.error;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.shared.Covers;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.boot.logging.LogLevel;

class ErrorCodeTest {

    @Covers("208:AC-5")
    @ParameterizedTest
    @EnumSource(ErrorCode.class)
    void 서버의_잘못인_오류_코드만_ERROR_수준으로_남는다(ErrorCode errorCode) {
        boolean isServerError = errorCode.getStatus().is5xxServerError();

        assertThat(errorCode.getLogLevel() == LogLevel.ERROR).isEqualTo(isServerError);
    }

}
