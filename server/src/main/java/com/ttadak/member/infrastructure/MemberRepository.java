package com.ttadak.member.infrastructure;

import com.ttadak.member.domain.Member;
import com.ttadak.member.domain.Nickname;
import com.ttadak.member.domain.SocialAccount;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long> {

    boolean existsBySocialAccount(SocialAccount socialAccount);

    boolean existsByNickname(Nickname nickname);

}
