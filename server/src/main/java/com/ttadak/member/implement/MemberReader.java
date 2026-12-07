package com.ttadak.member.implement;

import com.ttadak.auth.implement.SocialIdentity;
import com.ttadak.member.domain.Member;
import com.ttadak.member.domain.SocialAccount;
import com.ttadak.member.infrastructure.MemberRepository;
import com.ttadak.shared.entity.EntityStatus;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class MemberReader {

    private final MemberRepository memberRepository;

    public Member findForLogin(SocialIdentity identity) {
        SocialAccount socialAccount = new SocialAccount(identity.provider(), identity.subject());

        return memberRepository.findBySocialAccountAndStatus(socialAccount, EntityStatus.ACTIVE)
            .orElseThrow(() -> new CustomException(ErrorCode.MEMBER_NOT_REGISTERED));
    }

    public Member find(Long memberId) {
        return memberRepository.findByIdAndStatus(memberId, EntityStatus.ACTIVE)
            .orElseThrow(() -> new CustomException(ErrorCode.DEFAULT_NOT_FOUND));
    }

}
