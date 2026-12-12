package com.ttadak.shared.logging;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.ttadak.shared.ControllerSliceTest;
import com.ttadak.shared.Covers;
import com.ttadak.shared.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@ControllerSliceTest(RequestLogFilterTest.RequestLogProbeController.class)
@Import(RequestLogFilterTest.RequestLogProbeController.class)
class RequestLogFilterTest {

    private static final String SENT_VALUE = "010-1234-5678";

    private final MockMvcTester mvcTester;
    private final Logger filterLogger = (Logger) LoggerFactory.getLogger(RequestLogFilter.class);
    private final ListAppender<ILoggingEvent> requestLogs = new ListAppender<>();

    @BeforeEach
    void captureRequestLogs() {
        requestLogs.start();
        filterLogger.addAppender(requestLogs);
    }

    @AfterEach
    void releaseRequestLogs() {
        filterLogger.detachAppender(requestLogs);
    }

    @Covers("126:AC-8")
    @Test
    void 요청이_끝나면_메서드와_경로와_상태와_걸린_시간을_담은_요청_로그를_한_줄_남긴다() {
        mvcTester.get().uri("/api/request-log-probe").exchange();

        assertThat(requestLogs.list).singleElement().satisfies(event -> {
            assertThat(event.getLevel()).isEqualTo(Level.INFO);
            assertThat(event.getFormattedMessage()).matches("\\[HTTP] GET /api/request-log-probe → 200 \\(\\d+ms\\)");
        });
    }

    @Covers("126:AC-9")
    @Test
    void 요청_로그에_쿼리_문자열이_없다() {
        mvcTester.get().uri("/api/request-log-probe?memo={memo}", SENT_VALUE).exchange();

        assertThat(requestLogs.list).singleElement().satisfies(event -> {
            assertThat(event.getFormattedMessage()).startsWith("[HTTP] GET /api/request-log-probe → 200");
            assertThat(event.getFormattedMessage()).doesNotContain("memo", SENT_VALUE);
        });
    }

    @Covers("126:AC-10")
    @Test
    void 처리하지_못한_예외로_끝난_요청의_요청_로그에_오류_응답의_상태가_있다() {
        var result = mvcTester.get().uri("/api/request-log-probe/crash").exchange();

        assertThat(result).hasStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(requestLogs.list).singleElement().satisfies(event -> {
            assertThat(event.getLevel()).isEqualTo(Level.INFO);
            assertThat(event.getFormattedMessage()).startsWith("[HTTP] GET /api/request-log-probe/crash → 500");
        });
    }

    @Covers("126:AC-11")
    @ParameterizedTest
    @ValueSource(strings = {"/v3/api-docs", "/v3/api-docs/swagger-config"})
    void API_문서의_요청은_요청_로그를_남기지_않는다(String uri) {
        mvcTester.get().uri(uri).exchange();

        assertThat(requestLogs.list).isEmpty();
    }

    @Covers("213:AC-6")
    @Test
    void 헬스_경로의_요청은_요청_로그를_남기지_않는다() {
        mvcTester.get().uri("/actuator/health").exchange();

        assertThat(requestLogs.list).isEmpty();
    }

    @RestController
    static class RequestLogProbeController {

        @GetMapping("/request-log-probe")
        ApiResponse<Void> probe() {
            return ApiResponse.success();
        }

        @GetMapping("/request-log-probe/crash")
        ApiResponse<Void> crash() {
            throw new IllegalStateException("원인");
        }

    }

}
