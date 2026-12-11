package com.ttadak.shared.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** 인증의 필터 체인보다 먼저 실행해, 인증의 필터 단계가 남기는 로그에도 요청 식별자를 붙인다. */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
class MdcFilter extends OncePerRequestFilter {

    private static final String TRACE_ID = "traceId";
    private static final String TRACE_ID_HEADER = "X-Trace-Id";
    private static final int TRACE_ID_LENGTH = 16;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
        throws ServletException, IOException {
        String traceId = newTraceId();
        // 오류 알림을 넣을 때 알림이 읽는 값을 여기서 더한다.
        MDC.put(TRACE_ID, traceId);
        response.setHeader(TRACE_ID_HEADER, traceId);

        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.clear();
        }
    }

    private String newTraceId() {
        String uuid = UUID.randomUUID().toString().replace("-", "");

        return uuid.substring(0, TRACE_ID_LENGTH);
    }

}
