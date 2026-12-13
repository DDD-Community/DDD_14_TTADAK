package com.ttadak.shared.logging;

import java.util.Map;
import org.slf4j.MDC;
import org.springframework.core.task.TaskDecorator;

/** 작업을 맡긴 스레드의 MDC를 작업을 실행하는 스레드에 넘긴다. 요청이 시작한 비동기 작업의 로그에 요청 식별자가 붙는다. */
public class MdcTaskDecorator implements TaskDecorator {

    @Override
    public Runnable decorate(Runnable runnable) {
        Map<String, String> callerContext = MDC.getCopyOfContextMap();

        return () -> {
            Map<String, String> workerContext = MDC.getCopyOfContextMap();
            replaceContext(callerContext);

            try {
                runnable.run();
            } finally {
                replaceContext(workerContext);
            }
        };
    }

    // 값을 넣은 적이 없는 스레드의 MDC는 null이다.
    private void replaceContext(Map<String, String> context) {
        if (context == null) {
            MDC.clear();
            return;
        }

        MDC.setContextMap(context);
    }

}
