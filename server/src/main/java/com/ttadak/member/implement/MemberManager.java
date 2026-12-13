package com.ttadak.member.implement;

import com.ttadak.auth.implement.SocialIdentity;
import com.ttadak.member.domain.Member;
import com.ttadak.member.domain.SocialAccount;
import com.ttadak.member.infrastructure.MemberRepository;
import com.ttadak.shared.entity.EntityStatus;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
public class MemberManager {

    private final MemberRepository memberRepository;

    /**
     * 겹친 첫 로그인에서 저장에 진 요청은 먼저 저장된 회원으로 로그인한다. PostgreSQL은 제약을 위반한 트랜잭션에서 다음 쿼리를 받지 않아, 다시 찾는
     * 조회가 저장과 다른 트랜잭션이 되도록 트랜잭션을 열지 않는다.
     */
    public Member findOrSignUp(SocialIdentity identity) {
        SocialAccount socialAccount = new SocialAccount(identity.provider(), identity.subject());

        Optional<Member> registered = memberRepository.findBySocialAccountAndStatus(socialAccount, EntityStatus.ACTIVE);
        if (registered.isPresent()) {
            return registered.get();
        }
        if (!identity.hasEmail()) {
            throw new CustomException(ErrorCode.AUTH_INVALID_SOCIAL_TOKEN);
        }

        try {
            Member member = memberRepository.saveAndFlush(Member.signUp(socialAccount, identity.email()));

            log.info("[MemberManager] 가입 - memberId={}", member.getId());

            return member;
        } catch (DataIntegrityViolationException ex) {
            // 삭제 상태인 회원의 로그인 계정도 유일 제약에 걸리고, 그때는 다시 찾아도 회원이 없다.
            return memberRepository.findBySocialAccountAndStatus(socialAccount, EntityStatus.ACTIVE)
                .orElseThrow(() -> new CustomException(ErrorCode.DEFAULT_CONFLICT));
        }
    }

}
