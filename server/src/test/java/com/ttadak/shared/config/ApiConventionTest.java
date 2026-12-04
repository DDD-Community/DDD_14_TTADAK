package com.ttadak.shared.config;

import com.ttadak.shared.ControllerSliceTest;
import com.ttadak.shared.response.ApiResponse;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@ControllerSliceTest(ApiConventionTest.ConventionController.class)
@Import(ApiConventionTest.ConventionController.class)
class ApiConventionTest {

    private final MockMvcTester mvcTester;

    ApiConventionTest(MockMvcTester mvcTester) {
        this.mvcTester = mvcTester;
    }

    @Test
    void 컨트롤러의_경로는_api를_붙여야_열린다() {
        mvcTester.get().uri("/api/conventions").assertThat().hasStatus(HttpStatus.OK);
        mvcTester.get().uri("/conventions").assertThat().hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void 응답의_값이_없는_필드는_내보내지_않는다() {
        mvcTester.get().uri("/api/conventions").assertThat().bodyJson().isEqualTo("""
            {
              "result": "SUCCESS",
              "data": {"name": "회차", "children": [{"name": "1회차"}]},
              "error": null
            }
            """, JsonCompareMode.STRICT);
    }

    @Test
    void 응답의_Map에서도_값이_없는_항목은_내보내지_않는다() {
        mvcTester.get().uri("/api/conventions/map").assertThat().bodyJson().isEqualTo("""
            {"result": "SUCCESS", "data": {"name": "회차"}, "error": null}
            """, JsonCompareMode.STRICT);
    }

    @ParameterizedTest
    @CsvSource({
        "2026-11-21T08:00:00.999999999, 2026-11-21T08:00:00",
        "2026-11-21T00:00, 2026-11-21T00:00:00"})
    void 응답의_시각은_초까지만_내보낸다(String time, String expected) {
        mvcTester.get()
            .uri("/api/conventions/time?at={at}", time)
            .assertThat()
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .extractingPath("$.data.at")
            .isEqualTo(expected);
    }

    @Test
    void 오프셋이_없는_본문의_시각은_적힌_그대로_받는다() {
        mvcTester.post()
            .uri("/api/conventions/time")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"at": "2026-11-21T08:30:15"}
                """)
            .assertThat()
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .extractingPath("$.data.at")
            .isEqualTo("2026-11-21T08:30:15");
    }

    @ParameterizedTest
    @ValueSource(strings = {"2026-11-21T08:00:00Z", "2026-11-21T08:00:00+09:00"})
    void 오프셋이_붙은_본문의_시각은_거절된다(String time) {
        mvcTester.post()
            .uri("/api/conventions/time")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"at": "%s"}
                """.formatted(time))
            .assertThat()
            .hasStatus(HttpStatus.BAD_REQUEST)
            .bodyJson()
            .extractingPath("$.error.code")
            .isEqualTo("DEFAULT_MALFORMED_REQUEST");
    }

    @RestController
    static class ConventionController {

        @GetMapping("/conventions")
        ApiResponse<Node> find() {
            return ApiResponse.success(new Node("회차", null, List.of(new Node("1회차", null, null))));
        }

        @GetMapping("/conventions/map")
        ApiResponse<Map<String, String>> findMap() {
            Map<String, String> node = new HashMap<>();
            node.put("name", "회차");
            node.put("memo", null);

            return ApiResponse.success(node);
        }

        @GetMapping("/conventions/time")
        ApiResponse<Time> findTime(@RequestParam LocalDateTime at) {
            return ApiResponse.success(new Time(at));
        }

        @PostMapping("/conventions/time")
        ApiResponse<Time> createTime(@RequestBody Time request) {
            return ApiResponse.success(request);
        }

    }

    record Node(
        String name,
        String memo,
        List<Node> children
    ) {
    }

    record Time(LocalDateTime at) {
    }

}
