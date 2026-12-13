package com.ttadak.shared.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.shared.Covers;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.scheduling.annotation.Async;

class AsyncConfigTest {

    private static final String TRACE_ID = "traceId";

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
        .withUserConfiguration(AsyncConfig.class, AsyncProbe.class);

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    @Covers("126:AC-5")
    @Test
    void 요청_식별자가_있는_스레드가_부른_비동기_작업은_같은_요청_식별자를_본다() {
        contextRunner.run(context -> {
            AsyncProbe asyncProbe = context.getBean(AsyncProbe.class);
            MDC.put(TRACE_ID, "caller-trace-id");

            CompletableFuture<String> seenTraceId = asyncProbe.findTraceId();

            assertThat(seenTraceId.get(5, TimeUnit.SECONDS)).isEqualTo("caller-trace-id");
        });
    }

    static class AsyncProbe {

        @Async
        CompletableFuture<String> findTraceId() {
            String traceId = MDC.get(TRACE_ID);

            return CompletableFuture.completedFuture(traceId);
        }

    }

}
