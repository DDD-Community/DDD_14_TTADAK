package com.ttadak.shared.web;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.shared.Covers;
import jakarta.servlet.FilterChain;
import java.io.IOException;
import java.io.Writer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import tools.jackson.databind.json.JsonMapper;

class RequestBodyLimitFilterTest {

    private static final int LIMIT_BYTES = 1_048_576;

    private final JsonMapper jsonMapper = JsonMapper.builder().build();
    private final RequestBodyLimitFilter filter = new RequestBodyLimitFilter(jsonMapper);

    @Covers("152:AC-1")
    @Test
    void 본문_길이를_한도보다_크게_알린_요청은_본문을_읽기_전에_거절된다() throws Exception {
        var request = requestWithLength(LIMIT_BYTES + 1);
        var response = new MockHttpServletResponse();

        filter.doFilter(request, response, readBody());

        assertThat(response.getStatus()).isEqualTo(413);
        assertThat(errorCodeOf(response)).isEqualTo("DEFAULT_PAYLOAD_TOO_LARGE");
        assertThat(request.getInputStream().readAllBytes()).hasSize(LIMIT_BYTES + 1);
    }

    @Covers("152:AC-2")
    @Test
    void 본문_길이를_알리지_않은_요청은_한도의_다음_바이트를_읽은_때_거절되고_나머지는_읽히지_않는다() throws Exception {
        int bodyBytes = 3 * LIMIT_BYTES;
        var request = requestWithoutLength(bodyBytes);
        var response = new MockHttpServletResponse();

        filter.doFilter(request, response, readBody());

        assertThat(response.getStatus()).isEqualTo(413);
        assertThat(errorCodeOf(response)).isEqualTo("DEFAULT_PAYLOAD_TOO_LARGE");
        assertThat(request.getInputStream().readAllBytes()).hasSize(bodyBytes - (LIMIT_BYTES + 1));
    }

    @Covers("152:AC-2")
    @Test
    void 본문_길이를_알리지_않은_요청을_문자로_읽어도_한도를_넘으면_거절된다() throws Exception {
        var request = requestWithoutLength(LIMIT_BYTES + 1);
        var response = new MockHttpServletResponse();

        filter.doFilter(request, response, (req, res) -> req.getReader().transferTo(Writer.nullWriter()));

        assertThat(response.getStatus()).isEqualTo(413);
        assertThat(errorCodeOf(response)).isEqualTo("DEFAULT_PAYLOAD_TOO_LARGE");
    }

    @Covers("152:AC-3")
    @ParameterizedTest
    @ValueSource(ints = {LIMIT_BYTES - 1, LIMIT_BYTES})
    void 본문_길이를_알린_요청의_본문이_한도_이하이면_끝까지_읽힌다(int bodyBytes) throws Exception {
        var request = requestWithLength(bodyBytes);
        var readBytes = new int[1];

        filter.doFilter(
            request,
            new MockHttpServletResponse(),
            (req, res) -> readBytes[0] = req.getInputStream().readAllBytes().length
        );

        assertThat(readBytes[0]).isEqualTo(bodyBytes);
    }

    @Covers("152:AC-3")
    @ParameterizedTest
    @ValueSource(ints = {LIMIT_BYTES - 1, LIMIT_BYTES})
    void 본문_길이를_알리지_않은_요청의_본문이_한도_이하이면_끝까지_읽힌다(int bodyBytes) throws Exception {
        var request = requestWithoutLength(bodyBytes);
        var readBytes = new int[1];

        filter.doFilter(
            request,
            new MockHttpServletResponse(),
            (req, res) -> readBytes[0] = req.getInputStream().readAllBytes().length
        );

        assertThat(readBytes[0]).isEqualTo(bodyBytes);
    }

    @Covers("152:AC-4")
    @Test
    void 파일을_올리는_요청은_한도를_넘어도_끝까지_읽힌다() throws Exception {
        int bodyBytes = 2 * LIMIT_BYTES;
        var request = requestWithLength(bodyBytes);
        request.setContentType(MediaType.MULTIPART_FORM_DATA_VALUE + "; boundary=probe");
        var readBytes = new int[1];

        filter.doFilter(
            request,
            new MockHttpServletResponse(),
            (req, res) -> readBytes[0] = req.getInputStream().readAllBytes().length
        );

        assertThat(readBytes[0]).isEqualTo(bodyBytes);
    }

    private static MockHttpServletRequest requestWithLength(int bodyBytes) {
        var request = new MockHttpServletRequest("POST", "/api/probe");
        request.setContentType(MediaType.APPLICATION_JSON_VALUE);
        request.setContent(new byte[bodyBytes]);

        return request;
    }

    /** 나눠 보낸(chunked) 요청처럼 본문의 길이를 알리지 않는다. */
    private static MockHttpServletRequest requestWithoutLength(int bodyBytes) {
        var request = new MockHttpServletRequest("POST", "/api/probe") {

            @Override
            public int getContentLength() {
                return -1;
            }

            @Override
            public long getContentLengthLong() {
                return -1;
            }

        };
        request.setContentType(MediaType.APPLICATION_JSON_VALUE);
        request.setContent(new byte[bodyBytes]);

        return request;
    }

    private String errorCodeOf(MockHttpServletResponse response) throws IOException {
        return jsonMapper.readTree(response.getContentAsString()).path("error").path("code").asString();
    }

    private static FilterChain readBody() {
        return (req, res) -> req.getInputStream().readAllBytes();
    }

}
