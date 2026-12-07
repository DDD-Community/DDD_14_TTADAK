package com.ttadak.member.application;

import com.ttadak.auth.implement.AuthManager;
import com.ttadak.auth.implement.IssuedTokens;
import com.ttadak.auth.implement.SocialIdentity;
import com.ttadak.auth.implement.SocialIdentityReader;
import com.ttadak.member.application.dto.NewConsent;
import com.ttadak.member.application.dto.NewMemberProfile;
import com.ttadak.member.application.dto.NewSocialAccount;
import com.ttadak.member.application.dto.UpdateNickname;
import com.ttadak.member.domain.Member;
import com.ttadak.member.implement.MemberManager;
import com.ttadak.member.implement.MemberReader;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class MemberService {

    private final SocialIdentityReader socialIdentityReader;
    private final MemberManager memberManager;
    private final MemberReader memberReader;
    private final AuthManager authManager;

    /** Google 확인이 외부 호출이라 트랜잭션을 열지 않는다. 회원과 토큰은 각자의 트랜잭션에 저장된다. */
    public IssuedTokens signUp(NewSocialAccount socialAccount, NewMemberProfile profile, NewConsent consent) {
        SocialIdentity identity = socialIdentityReader.find(socialAccount.provider(), socialAccount.idToken());
        Member member = memberManager.signUp(identity, profile.nickname(), consent.terms());

        return authManager.issueTokens(member.getId());
    }

    public Member findProfile(Long memberId) {
        return memberReader.find(memberId);
    }

    public Member changeNickname(Long memberId, UpdateNickname updateNickname) {
        return memberManager.changeNickname(memberId, updateNickname.nickname());
    }

}
