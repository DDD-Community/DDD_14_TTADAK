package com.ttadak.auth.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.nimbusds.jwt.SignedJWT;
import com.ttadak.auth.application.dto.LoginSocialAccount;
import com.ttadak.auth.domain.RefreshToken;
import com.ttadak.auth.implement.IssuedTokens;
import com.ttadak.auth.infrastructure.RefreshTokenRepository;
import com.ttadak.member.domain.Member;
import com.ttadak.member.domain.SocialProvider;
import com.ttadak.member.fixture.MemberFixture;
import com.ttadak.member.infrastructure.MemberRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.FakeSocialAuthClient;
import com.ttadak.shared.IntegrationTest;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.text.ParseException;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;

@RequiredArgsConstructor
@IntegrationTest
class AuthServiceTest {

    private final AuthService authService;
    private final MemberRepository memberRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    @Covers("42:AC-1")
    @Test
    void 가입한_회원이_로그인하면_그_회원의_액세스_토큰과_리프레시_토큰을_받고_회원은_늘지_않는다() throws ParseException {
        memberRepository.save(
            MemberFixture.member()
                .subject("google-subject-other")
                .create()
        );
        Member member = memberRepository.save(
            MemberFixture.member()
                .subject("google-subject-1")
                .create()
        );
        var socialAccount = LoginSocialAccount
            .of(SocialProvider.GOOGLE, FakeSocialAuthClient.idToken("google-subject-1"));

        IssuedTokens tokens = authService.login(socialAccount);

        assertThat(SignedJWT.parse(tokens.accessToken()).getJWTClaimsSet().getSubject())
            .isEqualTo(String.valueOf(member.getId()));
        assertThat(refreshTokenRepository.findAll()).singleElement()
            .extracting(RefreshToken::getMemberId)
            .isEqualTo(member.getId());
        assertThat(memberRepository.count()).isEqualTo(2);
    }

    @Covers("138:AC-1")
    @Test
    void 처음_온_Google_계정으로_로그인하면_회원이_생기고_그_회원의_액세스_토큰과_리프레시_토큰을_받는다() throws ParseException {
        var socialAccount = LoginSocialAccount
            .of(SocialProvider.GOOGLE, FakeSocialAuthClient.idToken("google-subject-1"));

        IssuedTokens tokens = authService.login(socialAccount);

        Member member = memberRepository.findAll().getFirst();
        assertThat(memberRepository.count()).isEqualTo(1);
        assertThat(SignedJWT.parse(tokens.accessToken()).getJWTClaimsSet().getSubject())
            .isEqualTo(String.valueOf(member.getId()));
        assertThat(refreshTokenRepository.findAll()).singleElement()
            .extracting(RefreshToken::getMemberId)
            .isEqualTo(member.getId());
    }

    @Covers({"42:AC-2", "138:AC-6"})
    @Test
    void ID_토큰을_확인하지_못하면_처음_온_Google_계정이어도_로그인이_거절되고_회원과_리프레시_토큰이_저장되지_않는다() {
        var socialAccount = LoginSocialAccount.of(SocialProvider.GOOGLE, "forged-id-token");

        assertThatThrownBy(() -> authService.login(socialAccount))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.AUTH_INVALID_SOCIAL_TOKEN);

        assertThat(memberRepository.count()).isZero();
        assertThat(refreshTokenRepository.count()).isZero();
    }

}
