package com.ttadak.shared.error;

import com.ttadak.shared.ControllerSliceTest;
import com.ttadak.shared.Covers;
import com.ttadak.shared.response.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@ControllerSliceTest(ErrorResponseTest.ErrorProbeController.class)
@Import(ErrorResponseTest.ErrorProbeController.class)
class ErrorResponseTest {

    private final MockMvcTester mvcTester;

    ErrorResponseTest(MockMvcTester mvcTester) {
        this.mvcTester = mvcTester;
    }

    @Test
    void 성공하면_result가_SUCCESS이고_data에_값이_담긴다() {
        mvcTester.get()
            .uri("/api/probe/ok")
            .assertThat()
            .hasStatus(HttpStatus.OK)
            .hasContentTypeCompatibleWith(MediaType.APPLICATION_JSON)
            .bodyJson()
            .hasPathSatisfying("$.result", v -> v.assertThat().isEqualTo("SUCCESS"))
            .hasPathSatisfying("$.data", v -> v.assertThat().isEqualTo("값"))
            .hasPathSatisfying("$.error", v -> v.assertThat().isNull());
    }

    @Test
    void 돌려줄_값이_없는_성공은_data가_비어_있다() {
        mvcTester.get()
            .uri("/api/probe/empty")
            .assertThat()
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .hasPathSatisfying("$.result", v -> v.assertThat().isEqualTo("SUCCESS"))
            .hasPathSatisfying("$.data", v -> v.assertThat().isNull());
    }

    @ParameterizedTest
    @EnumSource(ErrorCode.class)
    void 업무_오류를_던지면_오류_코드의_상태와_error로_내려간다(ErrorCode errorCode) {
        mvcTester.get()
            .uri("/api/probe/error/" + errorCode.name())
            .assertThat()
            .hasStatus(errorCode.getStatus())
            .hasContentTypeCompatibleWith(MediaType.APPLICATION_JSON)
            .bodyJson()
            .hasPathSatisfying("$.result", v -> v.assertThat().isEqualTo("ERROR"))
            .hasPathSatisfying("$.data", v -> v.assertThat().isNull())
            .hasPathSatisfying("$.error.status", v -> v.assertThat().isEqualTo(errorCode.getStatus().value()))
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo(errorCode.name()))
            .hasPathSatisfying("$.error.message", v -> v.assertThat().isEqualTo(errorCode.getMessage()));
    }

    @Test
    void 업무_오류_응답의_error_data는_비어_있다() {
        mvcTester.get()
            .uri("/api/probe/error/DEFAULT_FORBIDDEN")
            .assertThat()
            .bodyJson()
            .hasPathSatisfying("$.error.data", v -> v.assertThat().isNull());
    }

    @Test
    void 필드와_사유를_가진_검증_오류를_던지면_error_data에_담긴다() {
        mvcTester.get()
            .uri("/api/probe/field-error")
            .assertThat()
            .hasStatus(HttpStatus.BAD_REQUEST)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_VALIDATION_FAILED"))
            .hasPathSatisfying("$.error.data[0].field", v -> v.assertThat().isEqualTo("closesAt"))
            .hasPathSatisfying("$.error.data[0].reason", v -> v.assertThat().isEqualTo("마감 시각은 현재보다 뒤여야 합니다."));
    }

    @Test
    void 요청_값이_검증을_통과하지_못하면_필드마다_error_data에_담긴다() {
        mvcTester.post()
            .uri("/api/probe/validate")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"title": "", "options": ["하나"]}
                """)
            .assertThat()
            .hasStatus(HttpStatus.BAD_REQUEST)
            .hasContentTypeCompatibleWith(MediaType.APPLICATION_JSON)
            .bodyJson()
            .hasPathSatisfying("$.result", v -> v.assertThat().isEqualTo("ERROR"))
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_VALIDATION_FAILED"))
            .hasPathSatisfying("$.error.data", v -> v.assertThat().asList().hasSize(2))
            .hasPathSatisfying(
                "$.error.data[*].field",
                v -> v.assertThat().asList().containsExactlyInAnyOrder("title", "options")
            );
    }

    @Test
    void 요청_값이_검증을_통과하면_오류_응답이_아니다() {
        mvcTester.post()
            .uri("/api/probe/validate")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"title": "질문", "options": ["하나", "둘"]}
                """)
            .assertThat()
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .hasPathSatisfying("$.result", v -> v.assertThat().isEqualTo("SUCCESS"));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', textBlock = """
        없는 상수 | {"title": "질문", "kind": "UNKNOWN"}
        소문자    | {"title": "질문", "kind": "first"}
        숫자      | {"title": "질문", "kind": 0}
        빈 문자열 | {"title": "질문", "kind": ""}
        """)
    void enum_필드에_상수가_아닌_값이_오면_그_필드로_검증_실패를_응답한다(String description, String body) {
        mvcTester.post()
            .uri("/api/probe/kinds")
            .contentType(MediaType.APPLICATION_JSON)
            .content(body)
            .assertThat()
            .hasStatus(HttpStatus.BAD_REQUEST)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_VALIDATION_FAILED"))
            .hasPathSatisfying(
                "$.error.data",
                v -> v.assertThat().asList().containsExactly(Map.of("field", "kind", "reason", "허용하지 않는 값입니다."))
            );
    }

    @Test
    void enum_필드와_다른_필드가_함께_틀리면_enum_필드_하나만_응답한다() {
        mvcTester.post()
            .uri("/api/probe/kinds")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"title": "", "kind": "UNKNOWN"}
                """)
            .assertThat()
            .hasStatus(HttpStatus.BAD_REQUEST)
            .bodyJson()
            .hasPathSatisfying(
                "$.error.data[*].field",
                v -> v.assertThat().asList().containsExactly("kind")
            );
    }

    @Test
    void 깨진_JSON_본문은_400_DEFAULT_MALFORMED_REQUEST다() {
        mvcTester.post()
            .uri("/api/probe/validate")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"title\": ")
            .assertThat()
            .hasStatus(HttpStatus.BAD_REQUEST)
            .bodyJson()
            .hasPathSatisfying("$.result", v -> v.assertThat().isEqualTo("ERROR"))
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_MALFORMED_REQUEST"))
            .hasPathSatisfying("$.error.status", v -> v.assertThat().isEqualTo(400));
    }

    @Test
    void 경로_변수의_타입이_맞지_않으면_400_DEFAULT_MALFORMED_REQUEST다() {
        mvcTester.get()
            .uri("/api/probe/number/abc")
            .assertThat()
            .hasStatus(HttpStatus.BAD_REQUEST)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_MALFORMED_REQUEST"));
    }

    @Test
    void 필수_요청_파라미터가_없으면_400_DEFAULT_MALFORMED_REQUEST다() {
        mvcTester.get()
            .uri("/api/probe/param")
            .assertThat()
            .hasStatus(HttpStatus.BAD_REQUEST)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_MALFORMED_REQUEST"));
    }

    @Covers("172:AC-13")
    @Test
    void 요청_파라미터가_검증을_통과하지_못하면_그_파라미터로_검증_실패를_응답한다() {
        mvcTester.get()
            .uri("/api/probe/param?size=0")
            .assertThat()
            .hasStatus(HttpStatus.BAD_REQUEST)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_VALIDATION_FAILED"))
            .hasPathSatisfying(
                "$.error.data",
                v -> v.assertThat().asList().containsExactly(Map.of("field", "size", "reason", "1 이상이어야 합니다."))
            );
    }

    @Covers("172:AC-13")
    @Test
    void 요청_파라미터의_enum에_상수가_아닌_값이_오면_그_파라미터로_검증_실패를_응답한다() {
        mvcTester.get()
            .uri("/api/probe/param-kind?kind=THIRD")
            .assertThat()
            .hasStatus(HttpStatus.BAD_REQUEST)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_VALIDATION_FAILED"))
            .hasPathSatisfying(
                "$.error.data",
                v -> v.assertThat().asList().containsExactly(Map.of("field", "kind", "reason", "허용하지 않는 값입니다."))
            );
    }

    @Covers("172:AC-13")
    @Test
    void 요청_파라미터에_숫자가_아닌_값이_오면_형식이_맞지_않다는_이유로_검증_실패를_응답한다() {
        mvcTester.get()
            .uri("/api/probe/param?size=abc")
            .assertThat()
            .hasStatus(HttpStatus.BAD_REQUEST)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_VALIDATION_FAILED"))
            .hasPathSatisfying(
                "$.error.data",
                v -> v.assertThat().asList().containsExactly(Map.of("field", "size", "reason", "올바른 형식이 아닙니다."))
            );
    }

    @Test
    void 존재하지_않는_경로를_요청하면_404_DEFAULT_NOT_FOUND다() {
        mvcTester.get()
            .uri("/api/probe/does-not-exist")
            .assertThat()
            .hasStatus(HttpStatus.NOT_FOUND)
            .hasContentTypeCompatibleWith(MediaType.APPLICATION_JSON)
            .bodyJson()
            .hasPathSatisfying("$.result", v -> v.assertThat().isEqualTo("ERROR"))
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_NOT_FOUND"));
    }

    @Test
    void 지원하지_않는_메서드로_요청하면_405_DEFAULT_METHOD_NOT_ALLOWED다() {
        mvcTester.post()
            .uri("/api/probe/number/1")
            .assertThat()
            .hasStatus(HttpStatus.METHOD_NOT_ALLOWED)
            .bodyJson()
            .hasPathSatisfying("$.result", v -> v.assertThat().isEqualTo("ERROR"))
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_METHOD_NOT_ALLOWED"));
    }

    @Test
    void 지원하지_않는_본문_형식으로_요청하면_415_DEFAULT_UNSUPPORTED_MEDIA_TYPE이다() {
        mvcTester.post()
            .uri("/api/probe/validate")
            .contentType(MediaType.TEXT_PLAIN)
            .content("텍스트")
            .assertThat()
            .hasStatus(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
            .bodyJson()
            .hasPathSatisfying("$.result", v -> v.assertThat().isEqualTo("ERROR"))
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_UNSUPPORTED_MEDIA_TYPE"));
    }

    @Covers("152:AC-1")
    @Test
    void 본문_길이가_1MB를_넘는_JSON_요청은_413_DEFAULT_PAYLOAD_TOO_LARGE다() {
        mvcTester.post()
            .uri("/api/probe/validate")
            .contentType(MediaType.APPLICATION_JSON)
            .content(new byte[1_048_577])
            .assertThat()
            .hasStatus(HttpStatus.CONTENT_TOO_LARGE)
            .bodyJson()
            .hasPathSatisfying("$.result", v -> v.assertThat().isEqualTo("ERROR"))
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_PAYLOAD_TOO_LARGE"));
    }

    @Test
    void 폼으로_보낸_값이_검증을_통과하지_못하면_그_필드로_검증_실패를_응답한다() {
        mvcTester.post()
            .uri("/api/probe/form")
            .multipart()
            .param("title", "")
            .param("kind", "FIRST")
            .assertThat()
            .hasStatus(HttpStatus.BAD_REQUEST)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_VALIDATION_FAILED"))
            .hasPathSatisfying(
                "$.error.data",
                v -> v.assertThat().asList().containsExactly(Map.of("field", "title", "reason", "제목은 필수입니다."))
            );
    }

    @Test
    void 폼의_enum_필드에_상수가_아닌_값이_오면_그_필드로_검증_실패를_응답한다() {
        mvcTester.post()
            .uri("/api/probe/form")
            .multipart()
            .param("title", "질문")
            .param("kind", "UNKNOWN")
            .assertThat()
            .hasStatus(HttpStatus.BAD_REQUEST)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_VALIDATION_FAILED"))
            .hasPathSatisfying(
                "$.error.data",
                v -> v.assertThat().asList().containsExactly(Map.of("field", "kind", "reason", "허용하지 않는 값입니다."))
            );
    }

    @Test
    void 객체로_묶은_요청_파라미터가_검증을_통과하지_못하면_400_DEFAULT_MALFORMED_REQUEST다() {
        mvcTester.get()
            .uri("/api/probe/query?title=")
            .assertThat()
            .hasStatus(HttpStatus.BAD_REQUEST)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_MALFORMED_REQUEST"));
    }

    @Test
    void 올린_파일이_업로드_한도를_넘으면_파일_크기_초과로_응답한다() {
        mvcTester.post()
            .uri("/api/probe/too-large")
            .assertThat()
            .hasStatus(HttpStatus.BAD_REQUEST)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("MATERIAL_FILE_TOO_LARGE"))
            .hasPathSatisfying(
                "$.error.message",
                v -> v.assertThat().isEqualTo(ErrorCode.MATERIAL_FILE_TOO_LARGE.getMessage())
            );
    }

    @Test
    void 처리하지_못한_예외는_500_DEFAULT_INTERNAL_ERROR로_내려간다() {
        mvcTester.get()
            .uri("/api/probe/unexpected")
            .assertThat()
            .hasStatus(HttpStatus.INTERNAL_SERVER_ERROR)
            .hasContentTypeCompatibleWith(MediaType.APPLICATION_JSON)
            .bodyJson()
            .hasPathSatisfying("$.result", v -> v.assertThat().isEqualTo("ERROR"))
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_INTERNAL_ERROR"))
            .hasPathSatisfying(
                "$.error.message",
                v -> v.assertThat().isEqualTo(ErrorCode.DEFAULT_INTERNAL_ERROR.getMessage())
            );
    }

    @Test
    void 처리하지_못한_예외의_응답에는_예외_메시지와_클래스_이름이_없다() {
        mvcTester.get()
            .uri("/api/probe/unexpected")
            .assertThat()
            .bodyText()
            .doesNotContain("SECRET-DB-PASSWORD")
            .doesNotContain("IllegalStateException")
            .doesNotContain("ErrorResponseTest")
            .doesNotContain("trace");
    }

    @Covers("82:AC-16")
    @Test
    void 버그의_공통_예외의_응답에는_상세_메시지가_없고_오류_코드의_메시지가_있다() {
        mvcTester.get()
            .uri("/api/probe/bug")
            .assertThat()
            .hasStatus(HttpStatus.INTERNAL_SERVER_ERROR)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_INTERNAL_ERROR"))
            .hasPathSatisfying(
                "$.error.message",
                v -> v.assertThat().isEqualTo(ErrorCode.DEFAULT_INTERNAL_ERROR.getMessage())
            );
        mvcTester.get()
            .uri("/api/probe/bug")
            .assertThat()
            .bodyText()
            .doesNotContain("materialId=3");
    }

    @RestController
    static class ErrorProbeController {

        @GetMapping("/probe/ok")
        ApiResponse<String> ok() {
            return ApiResponse.success("값");
        }

        @GetMapping("/probe/empty")
        ApiResponse<Void> empty() {
            return ApiResponse.success();
        }

        @GetMapping("/probe/error/{code}")
        ApiResponse<String> throwError(@PathVariable String code) {
            throw new CustomException(ErrorCode.valueOf(code));
        }

        @GetMapping("/probe/field-error")
        ApiResponse<String> throwFieldError() {
            throw CustomException.validation("closesAt", "마감 시각은 현재보다 뒤여야 합니다.");
        }

        @GetMapping("/probe/number/{id}")
        ApiResponse<Long> number(@PathVariable long id) {
            return ApiResponse.success(id);
        }

        @GetMapping("/probe/param")
        ApiResponse<Integer> param(@RequestParam @Min(value = 1, message = "1 이상이어야 합니다.") int size) {
            return ApiResponse.success(size);
        }

        @GetMapping("/probe/param-kind")
        ApiResponse<ProbeKind> paramKind(@RequestParam ProbeKind kind) {
            return ApiResponse.success(kind);
        }

        @GetMapping("/probe/bug")
        ApiResponse<String> bug() {
            throw new CustomException(ErrorCode.DEFAULT_INTERNAL_ERROR, "자료 본문 없음 - materialId=3");
        }

        @GetMapping("/probe/unexpected")
        ApiResponse<String> unexpected() {
            throw new IllegalStateException("SECRET-DB-PASSWORD");
        }

        @PostMapping("/probe/validate")
        ApiResponse<Void> validate(@Valid @RequestBody ProbeRequest request) {
            return ApiResponse.success();
        }

        @PostMapping("/probe/kinds")
        ApiResponse<Void> kinds(@Valid @RequestBody ProbeKindRequest request) {
            return ApiResponse.success();
        }

        @PostMapping(value = "/probe/form", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
        ApiResponse<Void> form(@Valid @ModelAttribute ProbeKindRequest request) {
            return ApiResponse.success();
        }

        @GetMapping("/probe/query")
        ApiResponse<Void> query(@Valid @ModelAttribute ProbeKindRequest request) {
            return ApiResponse.success();
        }

        /** 서블릿 컨테이너가 업로드 한도를 넘은 요청을 거절하는 경우를 흉내 낸다. 테스트의 MockMvc는 한도를 검사하지 않는다. */
        @PostMapping("/probe/too-large")
        ApiResponse<Void> tooLarge() {
            throw new MaxUploadSizeExceededException(20L * 1024 * 1024);
        }

    }

    record ProbeRequest(
        @NotBlank(message = "제목은 필수입니다.")
        String title,

        @Size(min = 2, max = 5, message = "선택지는 2~5개여야 합니다.")
        List<String> options
    ) {

    }

    enum ProbeKind {
        FIRST,
        SECOND
    }

    record ProbeKindRequest(
        @NotBlank(message = "제목은 필수입니다.")
        String title,

        ProbeKind kind
    ) {

    }

}
