package com.ttadak.member.presentation;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import com.ttadak.auth.implement.IssuedTokens;
import com.ttadak.member.application.MemberService;
import com.ttadak.member.application.dto.NewConsent;
import com.ttadak.member.application.dto.NewMemberProfile;
import com.ttadak.member.application.dto.NewSocialAccount;
import com.ttadak.member.application.dto.UpdateNickname;
import com.ttadak.member.domain.Member;
import com.ttadak.member.domain.SocialProvider;
import com.ttadak.member.domain.TermsType;
import com.ttadak.member.fixture.MemberFixture;
import com.ttadak.shared.ControllerSliceTest;
import com.ttadak.shared.Covers;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.time.LocalDateTime;
import java.util.EnumSet;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

@RequiredArgsConstructor
@ControllerSliceTest(MemberController.class)
class MemberControllerTest {

    private static final String ALL_CONSENTS = """
        ["AGE_14_OR_OVER", "TERMS_OF_SERVICE", "PRIVACY_COLLECTION"]""";

    private final MockMvcTester mvcTester;

    @MockitoBean
    private MemberService memberService;

    @Covers("41:AC-1")
    @Test
    void 가입하면_액세스_토큰과_리프레시_토큰을_받는다() {
        given(memberService.signUp(any(), any(), any())).willReturn(new IssuedTokens("access-token", "refresh-token"));

        signUp("GOOGLE", "google-id-token", "따닥이", ALL_CONSENTS)
            .assertThat()
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .hasPathSatisfying("$.result", v -> v.assertThat().isEqualTo("SUCCESS"))
            .hasPathSatisfying("$.data.accessToken", v -> v.assertThat().isEqualTo("access-token"))
            .hasPathSatisfying("$.data.refreshToken", v -> v.assertThat().isEqualTo("refresh-token"));
    }

    @Covers("41:AC-1")
    @Test
    void 가입_요청의_값을_소셜_계정_회원_정보_가입_동의로_나눠_넘긴다() {
        given(memberService.signUp(any(), any(), any())).willReturn(new IssuedTokens("access-token", "refresh-token"));

        signUp("GOOGLE", "google-id-token", "따닥이", ALL_CONSENTS);

        then(memberService).should()
            .signUp(
                NewSocialAccount.of(SocialProvider.GOOGLE, "google-id-token"),
                NewMemberProfile.from("따닥이"),
                NewConsent.from(EnumSet.allOf(TermsType.class))
            );
    }

    @Covers({"41:AC-7", "R-MEMBER-1"})
    @ParameterizedTest
    @ValueSource(strings = {"따닥", "따닥이Tta12가나"})
    void 닉네임이_2자나_10자면_가입_요청을_받는다(String nickname) {
        given(memberService.signUp(any(), any(), any())).willReturn(new IssuedTokens("access-token", "refresh-token"));

        signUp("GOOGLE", "google-id-token", nickname, ALL_CONSENTS)
            .assertThat()
            .hasStatus(HttpStatus.OK);
    }

    @Covers({"41:AC-7", "R-MEMBER-1"})
    @ParameterizedTest
    @ValueSource(strings = {"따", "따닥이따닥이따닥이따닥", "ㄸㄷ", "따닥ㅇ", "따 닥", "따닥!"})
    void 닉네임이_규칙에_맞지_않으면_닉네임_필드와_사유로_거절된다(String nickname) {
        signUp("GOOGLE", "google-id-token", nickname, ALL_CONSENTS)
            .assertThat()
            .hasStatus(HttpStatus.BAD_REQUEST)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_VALIDATION_FAILED"))
            .hasPathSatisfying("$.error.data[0].field", v -> v.assertThat().isEqualTo("nickname"))
            .hasPathSatisfying(
                "$.error.data[0].reason",
                v -> v.assertThat().isEqualTo("닉네임은 한글, 영문, 숫자로 2~10자까지 쓸 수 있어요.")
            );
        then(memberService).shouldHaveNoInteractions();
    }

    @Covers({"41:AC-8", "R-MEMBER-4"})
    @ParameterizedTest
    @EnumSource(TermsType.class)
    void 필수_약관_하나라도_빠지면_약관_동의_필드와_사유로_거절된다(TermsType missing) {
        String consents = EnumSet.complementOf(EnumSet.of(missing))
            .stream()
            .map(terms -> "\"" + terms.name() + "\"")
            .toList()
            .toString();

        signUp("GOOGLE", "google-id-token", "따닥이", consents)
            .assertThat()
            .hasStatus(HttpStatus.BAD_REQUEST)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_VALIDATION_FAILED"))
            .hasPathSatisfying("$.error.data[0].field", v -> v.assertThat().isEqualTo("consents"))
            .hasPathSatisfying("$.error.data[0].reason", v -> v.assertThat().isEqualTo("필수 약관에 모두 동의해 주세요."));
        then(memberService).shouldHaveNoInteractions();
    }

    @Test
    void Google이_아닌_로그인_종류는_로그인_종류_필드로_거절된다() {
        signUp("KAKAO", "kakao-id-token", "따닥이", ALL_CONSENTS)
            .assertThat()
            .hasStatus(HttpStatus.BAD_REQUEST)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_VALIDATION_FAILED"))
            .hasPathSatisfying("$.error.data[0].field", v -> v.assertThat().isEqualTo("provider"));
    }

    @Test
    void 약관_종류가_아닌_값은_약관_동의_필드로_거절된다() {
        signUp("GOOGLE", "google-id-token", "따닥이", """
            ["AGE_14_OR_OVER", "TERMS_OF_SERVICE", "PRIVACY_COLLECTION", "MARKETING"]""")
            .assertThat()
            .hasStatus(HttpStatus.BAD_REQUEST)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_VALIDATION_FAILED"))
            .hasPathSatisfying("$.error.data[0].field", v -> v.assertThat().isEqualTo("consents"));
    }

    @Covers({"41:AC-4", "41:AC-5", "41:AC-9"})
    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
        AUTH_INVALID_SOCIAL_TOKEN  | 401 | 로그인 정보를 확인하지 못했습니다. 다시 로그인해 주세요.
        MEMBER_ALREADY_REGISTERED  | 409 | 이미 가입한 Google 계정입니다.
        DEFAULT_CONFLICT           | 409 | 요청이 현재 상태와 충돌합니다.
        """)
    void 가입이_거절되면_오류_코드의_상태와_메시지로_응답한다(ErrorCode errorCode, int status, String message) {
        given(memberService.signUp(any(), any(), any())).willThrow(new CustomException(errorCode));

        signUp("GOOGLE", "google-id-token", "따닥이", ALL_CONSENTS)
            .assertThat()
            .hasStatus(status)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo(errorCode.name()))
            .hasPathSatisfying("$.error.message", v -> v.assertThat().isEqualTo(message));
    }

    @Covers("73:AC-1")
    @Test
    void 내_정보를_조회하면_회원_id_닉네임_이메일_로그인_종류_가입한_시각을_받는다() {
        Member member = MemberFixture.member()
            .nickname("따닥이")
            .create();
        ReflectionTestUtils.setField(member, "id", 7L);
        ReflectionTestUtils.setField(member, "createdAt", LocalDateTime.of(2026, 12, 7, 10, 30, 15, 123_456_000));
        given(memberService.findProfile(7L)).willReturn(member);

        mvcTester.get()
            .uri("/api/members/me")
            .with(jwt().jwt(jwt -> jwt.subject("7")))
            .assertThat()
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .hasPathSatisfying("$.result", v -> v.assertThat().isEqualTo("SUCCESS"))
            .hasPathSatisfying("$.data.memberId", v -> v.assertThat().isEqualTo(7))
            .hasPathSatisfying("$.data.nickname", v -> v.assertThat().isEqualTo("따닥이"))
            .hasPathSatisfying("$.data.email", v -> v.assertThat().isEqualTo("ttadak@gmail.com"))
            .hasPathSatisfying("$.data.provider", v -> v.assertThat().isEqualTo("GOOGLE"))
            .hasPathSatisfying("$.data.createdAt", v -> v.assertThat().isEqualTo("2026-12-07T10:30:15"));
    }

    @Covers("73:AC-2")
    @Test
    void 인증_정보_없이_내_정보를_조회하면_로그인이_필요하다는_이유로_거절된다() {
        mvcTester.get()
            .uri("/api/members/me")
            .assertThat()
            .hasStatus(HttpStatus.UNAUTHORIZED)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_UNAUTHENTICATED"));
        then(memberService).shouldHaveNoInteractions();
    }

    @Covers("74:AC-1")
    @Test
    void 닉네임을_바꾸면_인증한_회원의_닉네임이_바뀌고_바뀐_닉네임을_받는다() {
        Member member = MemberFixture.member().nickname("새따닥이").create();
        given(memberService.changeNickname(7L, UpdateNickname.from("새따닥이"))).willReturn(member);

        changeNickname(7L, "새따닥이")
            .assertThat()
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .hasPathSatisfying("$.result", v -> v.assertThat().isEqualTo("SUCCESS"))
            .hasPathSatisfying("$.data.nickname", v -> v.assertThat().isEqualTo("새따닥이"));
    }

    @Covers({"74:AC-2", "R-MEMBER-1"})
    @Test
    void 바꿀_닉네임이_규칙에_맞지_않으면_닉네임_필드와_사유로_거절된다() {
        changeNickname(1L, "따닥이따닥이따닥이따닥")
            .assertThat()
            .hasStatus(HttpStatus.BAD_REQUEST)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_VALIDATION_FAILED"))
            .hasPathSatisfying("$.error.data[0].field", v -> v.assertThat().isEqualTo("nickname"))
            .hasPathSatisfying(
                "$.error.data[0].reason",
                v -> v.assertThat().isEqualTo("닉네임은 한글, 영문, 숫자로 2~10자까지 쓸 수 있어요.")
            );
        then(memberService).shouldHaveNoInteractions();
    }

    private MvcTestResult changeNickname(Long memberId, String nickname) {
        return mvcTester.patch()
            .uri("/api/members/me/nickname")
            .with(jwt().jwt(token -> token.subject(String.valueOf(memberId))))
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "nickname": "%s"
                }
                """.formatted(nickname))
            .exchange();
    }

    private MvcTestResult signUp(String provider, String idToken, String nickname, String consents) {
        return mvcTester.post()
            .uri("/api/members")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "provider": "%s",
                  "idToken": "%s",
                  "nickname": "%s",
                  "consents": %s
                }
                """.formatted(provider, idToken, nickname, consents))
            .exchange();
    }

}
