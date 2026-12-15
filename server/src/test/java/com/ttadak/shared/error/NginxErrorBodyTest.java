package com.ttadak.shared.error;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.shared.Covers;
import com.ttadak.shared.response.ApiResponse;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class NginxErrorBodyTest {

    private static final Path NGINX_CONFIG = Path.of("infra/nginx/conf.d/default.conf");
    private static final Pattern ERROR_RETURN = Pattern.compile("return (\\d{3}) '(.+)';");

    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    @Covers("262:AC-8")
    @Test
    void Nginx가_만드는_오류의_상태와_본문은_앱이_같은_오류_코드로_만드는_것과_같다() throws IOException {
        Map<Integer, JsonNode> expected = Stream.of(
            ErrorCode.DEFAULT_NOT_FOUND,
            ErrorCode.DEFAULT_PAYLOAD_TOO_LARGE,
            ErrorCode.DEFAULT_TOO_MANY_REQUESTS,
            ErrorCode.DEFAULT_SERVICE_UNAVAILABLE
        )
            .collect(Collectors.toMap(errorCode -> errorCode.getStatus().value(), this::appErrorBody));

        Map<Integer, JsonNode> nginxErrors = nginxErrorBodies();

        assertThat(nginxErrors).isEqualTo(expected);
    }

    private JsonNode appErrorBody(ErrorCode errorCode) {
        return jsonMapper.readTree(jsonMapper.writeValueAsString(ApiResponse.error(errorCode)));
    }

    private Map<Integer, JsonNode> nginxErrorBodies() throws IOException {
        String config = Files.readString(NGINX_CONFIG);

        return ERROR_RETURN.matcher(config)
            .results()
            .collect(Collectors.toMap(this::status, this::body));
    }

    private int status(MatchResult errorReturn) {
        return Integer.parseInt(errorReturn.group(1));
    }

    private JsonNode body(MatchResult errorReturn) {
        return jsonMapper.readTree(errorReturn.group(2));
    }

}
