package com.ttadak.shared.logging;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.shared.Covers;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

class MdcTaskDecoratorTest {

    private static final String TRACE_ID = "traceId";

    private final MdcTaskDecorator mdcTaskDecorator = new MdcTaskDecorator();
    private final ExecutorService worker = Executors.newSingleThreadExecutor();

    @AfterEach
    void cleanUp() {
        MDC.clear();
        worker.shutdownNow();
    }

    @Test
    void 꾸민_작업을_다른_스레드에서_실행하면_꾸민_스레드의_요청_식별자를_본다() throws ExecutionException, InterruptedException {
        var seenTraceId = new AtomicReference<String>();
        MDC.put(TRACE_ID, "caller-trace-id");

        Runnable decorated = mdcTaskDecorator.decorate(() -> seenTraceId.set(MDC.get(TRACE_ID)));
        worker.submit(decorated).get();

        assertThat(seenTraceId).hasValue("caller-trace-id");
    }

    @Covers("126:AC-6")
    @Test
    void MDC가_비어_있던_스레드는_꾸민_작업을_실행한_뒤에도_비어_있다() throws ExecutionException, InterruptedException {
        MDC.put(TRACE_ID, "caller-trace-id");
        Runnable decorated = mdcTaskDecorator.decorate(() -> {
        });

        worker.submit(decorated).get();

        String traceIdAfterTask = worker.submit(() -> MDC.get(TRACE_ID)).get();
        assertThat(traceIdAfterTask).isNull();
    }

    @Covers("126:AC-6")
    @Test
    void MDC에_값이_있던_스레드는_꾸민_작업을_실행한_뒤에_그_값이_남는다() throws ExecutionException, InterruptedException {
        worker.submit(() -> MDC.put(TRACE_ID, "worker-trace-id")).get();
        MDC.put(TRACE_ID, "caller-trace-id");
        Runnable decorated = mdcTaskDecorator.decorate(() -> {
        });

        worker.submit(decorated).get();

        String traceIdAfterTask = worker.submit(() -> MDC.get(TRACE_ID)).get();
        assertThat(traceIdAfterTask).isEqualTo("worker-trace-id");
    }

}
