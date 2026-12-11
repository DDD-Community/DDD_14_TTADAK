package com.ttadak.shared.web;

import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import com.ttadak.shared.response.ApiResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.json.JsonMapper;

/**
 * 파일을 올리는 요청이 아닌 요청의 본문을 1MB까지만 읽게 한다. 거절은 본문을 읽는 때에 일어나, 본문을 읽기 전에 끝나는 요청(인증 거절 등)은 한도와 상관없다. 인증의 필터 체인보다
 * 먼저, {@code RequestLogFilter} 다음에 실행한다.
 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 2)
@RequiredArgsConstructor
class RequestBodyLimitFilter extends OncePerRequestFilter {

    private static final long LIMIT_BYTES = 1024 * 1024;

    private final JsonMapper jsonMapper;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String contentType = request.getContentType();

        return contentType != null
            && contentType.toLowerCase(Locale.ROOT).startsWith(MediaType.MULTIPART_FORM_DATA_VALUE);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
        throws ServletException, IOException {
        try {
            filterChain.doFilter(new LimitedBodyRequest(request), response);
        } catch (CustomException ex) {
            if (ex.getErrorCode() != ErrorCode.DEFAULT_PAYLOAD_TOO_LARGE) {
                throw ex;
            }
            reject(request, response, ex.getErrorCode());
        }
    }

    /** {@code DispatcherServlet} 안의 거절은 전역 예외 처리기가 응답한다. 여기에 닿는 것은 그 밖의 필터(form 본문을 읽는 Spring의 필터 등)가 본문을 읽은 때다. */
    private void reject(HttpServletRequest request, HttpServletResponse response, ErrorCode errorCode)
        throws IOException {
        log.info(
            "[RequestBodyLimitFilter] 예외 응답 - code={}, method={}, path={}",
            errorCode.name(),
            request.getMethod(),
            request.getRequestURI()
        );
        response.setStatus(errorCode.getStatus().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        jsonMapper.writeValue(response.getOutputStream(), ApiResponse.error(errorCode));
    }

    private static final class LimitedBodyRequest extends HttpServletRequestWrapper {

        private LimitedBodyRequest(HttpServletRequest request) {
            super(request);
        }

        @Override
        public ServletInputStream getInputStream() throws IOException {
            if (getContentLengthLong() > LIMIT_BYTES) {
                throw new CustomException(ErrorCode.DEFAULT_PAYLOAD_TOO_LARGE);
            }
            ServletInputStream body = super.getInputStream();

            return new LimitedInputStream(body);
        }

        @Override
        public BufferedReader getReader() throws IOException {
            String encoding = getCharacterEncoding();
            Charset charset = encoding != null ? Charset.forName(encoding) : StandardCharsets.ISO_8859_1;
            ServletInputStream body = getInputStream();

            return new BufferedReader(new InputStreamReader(body, charset));
        }

    }

    /** 한도의 다음 바이트까지만 원래 본문에서 읽는다. 그 바이트를 읽으면 거절한다. */
    private static final class LimitedInputStream extends ServletInputStream {

        private final ServletInputStream body;
        private long readBytes;

        private LimitedInputStream(ServletInputStream body) {
            this.body = body;
        }

        @Override
        public int read() throws IOException {
            int value = body.read();
            if (value != -1) {
                count(1);
            }

            return value;
        }

        @Override
        public int read(byte[] buffer, int offset, int length) throws IOException {
            int allowed = (int) Math.min(length, LIMIT_BYTES + 1 - readBytes);
            int read = body.read(buffer, offset, allowed);
            if (read > 0) {
                count(read);
            }

            return read;
        }

        @Override
        public boolean isFinished() {
            return body.isFinished();
        }

        @Override
        public boolean isReady() {
            return body.isReady();
        }

        @Override
        public void setReadListener(ReadListener readListener) {
            body.setReadListener(readListener);
        }

        private void count(int bytes) {
            readBytes += bytes;
            if (readBytes > LIMIT_BYTES) {
                throw new CustomException(ErrorCode.DEFAULT_PAYLOAD_TOO_LARGE);
            }
        }

    }

}
