package com.ttadak.auth.application;

import com.ttadak.auth.application.dto.LoginSocialAccount;
import com.ttadak.auth.application.dto.ReissueTokens;
import com.ttadak.auth.implement.AuthManager;
import com.ttadak.auth.implement.IssuedTokens;
import com.ttadak.auth.implement.SocialIdentity;
import com.ttadak.auth.implement.SocialIdentityReader;
import com.ttadak.member.domain.Member;
import com.ttadak.member.implement.MemberManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class AuthService {

    private final SocialIdentityReader socialIdentityReader;
    private final MemberManager memberManager;
    private final AuthManager authManager;

    /** Google 확인이 외부 호출이라 트랜잭션을 열지 않는다. */
    public IssuedTokens login(LoginSocialAccount socialAccount) {
        SocialIdentity identity = socialIdentityReader.find(socialAccount.provider(), socialAccount.idToken());
        Member member = memberManager.findOrSignUp(identity);
        IssuedTokens tokens = authManager.issueTokens(member.getId());

        log.info("[AuthService] 로그인 - memberId={}", member.getId());

        return tokens;
    }

    /** 구현 계층의 호출이 하나라 트랜잭션은 AuthManager가 연다. */
    public IssuedTokens reissueTokens(ReissueTokens reissueTokens) {
        return authManager.reissueTokens(reissueTokens.refreshToken());
    }

    /** 구현 계층의 호출이 하나라 트랜잭션은 AuthManager가 연다. */
    public void logout(Long memberId) {
        authManager.expireRefreshToken(memberId);

        log.info("[AuthService] 로그아웃 - memberId={}", memberId);
    }

}
