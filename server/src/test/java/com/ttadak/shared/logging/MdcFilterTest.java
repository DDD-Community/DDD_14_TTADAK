package com.ttadak.shared.logging;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.shared.ControllerSliceTest;
import com.ttadak.shared.Covers;
import com.ttadak.shared.response.ApiResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.MDC;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RequiredArgsConstructor
@ExtendWith(OutputCaptureExtension.class)
@ControllerSliceTest(MdcFilterTest.TraceProbeController.class)
@Import(MdcFilterTest.TraceProbeController.class)
class MdcFilterTest {

    private static final String TRACE_ID_HEADER = "X-Trace-Id";
    private static final String PROBE_LOG = "[TraceProbeController] 요청 처리 중";
    private static final String OUTSIDE_LOG = "[MdcFilterTest] 요청 밖의 로그";

    private final MockMvcTester mvcTester;

    @Covers("126:AC-1")
    @Test
    void 요청마다_다른_요청_식별자를_응답_헤더로_받는다() {
        var first = mvcTester.get().uri("/api/trace-probe").exchange();
        var second = mvcTester.get().uri("/api/trace-probe").exchange();

        assertThat(first).hasStatus(HttpStatus.OK);
        String firstTraceId = first.getResponse().getHeader(TRACE_ID_HEADER);
        String secondTraceId = second.getResponse().getHeader(TRACE_ID_HEADER);
        assertThat(firstTraceId).matches("[0-9a-f]{16}");
        assertThat(secondTraceId).matches("[0-9a-f]{16}").isNotEqualTo(firstTraceId);
    }

    @Covers("126:AC-2")
    @Test
    void 요청을_처리하며_남긴_로그_줄에_응답의_요청_식별자가_있다(CapturedOutput output) {
        var result = mvcTester.get().uri("/api/trace-probe").exchange();

        String traceId = result.getResponse().getHeader(TRACE_ID_HEADER);
        assertThat(logLines(output, PROBE_LOG)).singleElement().asString().contains("[" + traceId + "]");
    }

    @Covers("126:AC-4")
    @Test
    void 요청이_끝나면_요청을_처리한_스레드에_요청_식별자가_남지_않는다() {
        mvcTester.get().uri("/api/trace-probe").exchange();

        assertThat(MDC.get("traceId")).isNull();
    }

    @Covers("126:AC-7")
    @Test
    void 요청_밖에서_남긴_로그_줄에는_요청_식별자_대신_SYSTEM이_있다(CapturedOutput output) {
        log.info(OUTSIDE_LOG);

        assertThat(logLines(output, OUTSIDE_LOG)).singleElement().asString().contains("[SYSTEM]");
    }

    private List<String> logLines(CapturedOutput output, String message) {
        return output.getAll().lines().filter(line -> line.contains(message)).toList();
    }

    @Slf4j
    @RestController
    static class TraceProbeController {

        @GetMapping("/trace-probe")
        ApiResponse<Void> probe() {
            log.info(PROBE_LOG);

            return ApiResponse.success();
        }

    }

}
