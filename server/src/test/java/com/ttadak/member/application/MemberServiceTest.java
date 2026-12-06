package com.ttadak.member.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.nimbusds.jwt.SignedJWT;
import com.ttadak.auth.domain.RefreshToken;
import com.ttadak.auth.implement.IssuedTokens;
import com.ttadak.auth.infrastructure.RefreshTokenRepository;
import com.ttadak.member.application.dto.NewConsent;
import com.ttadak.member.application.dto.NewMemberProfile;
import com.ttadak.member.application.dto.NewSocialAccount;
import com.ttadak.member.domain.Member;
import com.ttadak.member.domain.SocialProvider;
import com.ttadak.member.domain.TermsType;
import com.ttadak.member.fixture.MemberFixture;
import com.ttadak.member.infrastructure.ConsentRepository;
import com.ttadak.member.infrastructure.MemberRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.FakeSocialAuthClient;
import com.ttadak.shared.IntegrationTest;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.text.ParseException;
import java.util.EnumSet;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;

@RequiredArgsConstructor
@IntegrationTest
class MemberServiceTest {

    private final MemberService memberService;
    private final MemberRepository memberRepository;
    private final ConsentRepository consentRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    @Covers({"41:AC-1", "41:AC-2"})
    @Test
    void 가입하면_가입한_회원의_id로_액세스_토큰과_리프레시_토큰이_발급된다() throws ParseException {
        Member other = memberRepository.save(
            MemberFixture.member()
                .subject("google-subject-other")
                .nickname("먼저온회원")
                .create()
        );
        var socialAccount = NewSocialAccount
            .of(SocialProvider.GOOGLE, FakeSocialAuthClient.idToken("google-subject-1"));
        var profile = NewMemberProfile.from("따닥이");
        var consent = NewConsent.from(EnumSet.allOf(TermsType.class));

        IssuedTokens tokens = memberService.signUp(socialAccount, profile, consent);

        Long memberId = memberRepository.findAll()
            .stream()
            .filter(member -> !member.equals(other))
            .findFirst()
            .orElseThrow()
            .getId();
        assertThat(SignedJWT.parse(tokens.accessToken()).getJWTClaimsSet().getSubject())
            .isEqualTo(String.valueOf(memberId));
        assertThat(refreshTokenRepository.findAll()).singleElement()
            .extracting(RefreshToken::getMemberId)
            .isEqualTo(memberId);
    }

    @Covers("41:AC-4")
    @Test
    void ID_토큰을_확인하지_못하면_가입이_거절되고_아무것도_저장되지_않는다() {
        var socialAccount = NewSocialAccount.of(SocialProvider.GOOGLE, "forged-id-token");
        var profile = NewMemberProfile.from("따닥이");
        var consent = NewConsent.from(EnumSet.allOf(TermsType.class));

        assertThatThrownBy(() -> memberService.signUp(socialAccount, profile, consent))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.AUTH_INVALID_SOCIAL_TOKEN);

        assertThat(memberRepository.count()).isZero();
        assertThat(consentRepository.count()).isZero();
        assertThat(refreshTokenRepository.count()).isZero();
    }

}
