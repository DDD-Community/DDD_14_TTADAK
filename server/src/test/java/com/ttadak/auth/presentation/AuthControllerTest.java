package com.ttadak.auth.presentation;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import com.ttadak.auth.application.AuthService;
import com.ttadak.auth.application.dto.LoginSocialAccount;
import com.ttadak.auth.implement.IssuedTokens;
import com.ttadak.member.domain.SocialProvider;
import com.ttadak.shared.ControllerSliceTest;
import com.ttadak.shared.Covers;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

@RequiredArgsConstructor
@ControllerSliceTest(AuthController.class)
class AuthControllerTest {

    private final MockMvcTester mvcTester;

    @MockitoBean
    private AuthService authService;

    @Covers("42:AC-1")
    @Test
    void 로그인하면_액세스_토큰과_리프레시_토큰을_받는다() {
        given(authService.login(any())).willReturn(new IssuedTokens("access-token", "refresh-token"));

        login("GOOGLE", "google-id-token")
            .assertThat()
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .hasPathSatisfying("$.result", v -> v.assertThat().isEqualTo("SUCCESS"))
            .hasPathSatisfying("$.data.accessToken", v -> v.assertThat().isEqualTo("access-token"))
            .hasPathSatisfying("$.data.refreshToken", v -> v.assertThat().isEqualTo("refresh-token"));
    }

    @Covers("42:AC-1")
    @Test
    void 로그인_요청의_값을_소셜_계정으로_묶어_넘긴다() {
        given(authService.login(any())).willReturn(new IssuedTokens("access-token", "refresh-token"));

        login("GOOGLE", "google-id-token");

        then(authService).should().login(LoginSocialAccount.of(SocialProvider.GOOGLE, "google-id-token"));
    }

    @Test
    void Google이_아닌_로그인_종류는_로그인_종류_필드로_거절된다() {
        login("KAKAO", "kakao-id-token")
            .assertThat()
            .hasStatus(HttpStatus.BAD_REQUEST)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_VALIDATION_FAILED"))
            .hasPathSatisfying("$.error.data[0].field", v -> v.assertThat().isEqualTo("provider"));
        then(authService).shouldHaveNoInteractions();
    }

    @Covers({"42:AC-2", "42:AC-3", "42:AC-8"})
    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
        AUTH_INVALID_SOCIAL_TOKEN | 401 | 로그인 정보를 확인하지 못했습니다. 다시 로그인해 주세요.
        MEMBER_NOT_REGISTERED     | 404 | 가입하지 않은 Google 계정입니다. 가입이 필요합니다.
        DEFAULT_CONFLICT          | 409 | 요청이 현재 상태와 충돌합니다.
        """)
    void 로그인이_거절되면_오류_코드의_상태와_메시지로_응답한다(ErrorCode errorCode, int status, String message) {
        given(authService.login(any())).willThrow(new CustomException(errorCode));

        login("GOOGLE", "google-id-token")
            .assertThat()
            .hasStatus(status)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo(errorCode.name()))
            .hasPathSatisfying("$.error.message", v -> v.assertThat().isEqualTo(message));
    }

    private MvcTestResult login(String provider, String idToken) {
        return mvcTester.post()
            .uri("/api/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "provider": "%s",
                  "idToken": "%s"
                }
                """.formatted(provider, idToken))
            .exchange();
    }

}
