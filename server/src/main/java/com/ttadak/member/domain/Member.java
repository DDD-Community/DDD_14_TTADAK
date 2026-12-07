package com.ttadak.member.domain;

import static java.util.Objects.requireNonNull;

import com.ttadak.shared.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "member", uniqueConstraints = {
    @UniqueConstraint(name = "uk_member_social_account", columnNames = {"social_provider", "social_id"})
})
@Entity
public class Member extends BaseEntity {

    @Embedded
    private Nickname nickname;

    @Embedded
    private SocialAccount socialAccount;

    @Column(nullable = false)
    private String email;

    public static Member signUp(Nickname nickname, SocialAccount socialAccount, String email) {
        Member member = new Member();

        member.nickname = requireNonNull(nickname, "nickname");
        member.socialAccount = requireNonNull(socialAccount, "socialAccount");
        member.email = requireNonBlank(requireNonNull(email, "email"));

        return member;
    }

    public void changeNickname(Nickname nickname) {
        this.nickname = requireNonNull(nickname, "nickname");
    }

    private static String requireNonBlank(String email) {
        if (email.isBlank()) {
            throw new IllegalArgumentException("email");
        }

        return email;
    }

}
