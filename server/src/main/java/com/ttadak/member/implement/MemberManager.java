package com.ttadak.member.implement;

import com.ttadak.auth.implement.SocialIdentity;
import com.ttadak.member.domain.Consent;
import com.ttadak.member.domain.Member;
import com.ttadak.member.domain.Nickname;
import com.ttadak.member.domain.SocialAccount;
import com.ttadak.member.domain.TermsType;
import com.ttadak.member.infrastructure.ConsentRepository;
import com.ttadak.member.infrastructure.MemberRepository;
import com.ttadak.shared.entity.EntityStatus;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.time.LocalDateTime;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@RequiredArgsConstructor
@Component
public class MemberManager {

    private final MemberRepository memberRepository;
    private final ConsentRepository consentRepository;

    @Transactional
    public Member signUp(SocialIdentity identity, String nickname, Set<TermsType> terms) {
        SocialAccount socialAccount = new SocialAccount(identity.provider(), identity.subject());
        Nickname memberNickname = new Nickname(nickname);

        Consent.validateRequired(terms);
        if (!identity.hasEmail()) {
            throw new CustomException(ErrorCode.AUTH_INVALID_SOCIAL_TOKEN);
        }
        if (memberRepository.existsBySocialAccountAndStatus(socialAccount, EntityStatus.ACTIVE)) {
            throw new CustomException(ErrorCode.MEMBER_ALREADY_REGISTERED);
        }

        Member member = save(Member.signUp(memberNickname, socialAccount, identity.email()));
        consentRepository.saveAll(Consent.agree(member.getId(), terms, LocalDateTime.now()));

        log.info("[MemberManager] 가입 - memberId={}", member.getId());

        return member;
    }

    @Transactional
    public Member changeNickname(Long memberId, String nickname) {
        Member member = memberRepository.findByIdAndStatus(memberId, EntityStatus.ACTIVE)
            .orElseThrow(() -> new CustomException(ErrorCode.DEFAULT_NOT_FOUND));
        member.changeNickname(new Nickname(nickname));

        log.info("[MemberManager] 닉네임 변경 - memberId={}", memberId);

        return member;
    }

    /** 확인한 뒤에 동시에 들어온 가입은 DB의 유일 제약이 막는다. 제약 위반의 메시지에 로그인 계정이 있어 원인을 붙이지 않는다. */
    private Member save(Member member) {
        try {
            return memberRepository.saveAndFlush(member);
        } catch (DataIntegrityViolationException ex) {
            throw new CustomException(ErrorCode.DEFAULT_CONFLICT);
        }
    }

}
