package com.ttadak.member.infrastructure;

import com.ttadak.member.domain.Member;
import com.ttadak.member.domain.SocialAccount;
import com.ttadak.shared.entity.EntityStatus;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long> {

    boolean existsBySocialAccountAndStatus(SocialAccount socialAccount, EntityStatus status);

    Optional<Member> findBySocialAccountAndStatus(SocialAccount socialAccount, EntityStatus status);

    Optional<Member> findByIdAndStatus(Long id, EntityStatus status);

}
