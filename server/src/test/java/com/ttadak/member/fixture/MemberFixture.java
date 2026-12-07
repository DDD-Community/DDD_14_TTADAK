package com.ttadak.member.fixture;

import com.ttadak.member.domain.Member;
import com.ttadak.member.domain.Nickname;
import com.ttadak.member.domain.SocialAccount;
import com.ttadak.member.domain.SocialProvider;

public final class MemberFixture {

    private String nickname = "따닥이";
    private String subject = "google-subject-1";
    private String email = "ttadak@gmail.com";

    private MemberFixture() {
    }

    public static MemberFixture member() {
        return new MemberFixture();
    }

    public MemberFixture nickname(String nickname) {
        this.nickname = nickname;
        return this;
    }

    public MemberFixture subject(String subject) {
        this.subject = subject;
        return this;
    }

    public MemberFixture email(String email) {
        this.email = email;
        return this;
    }

    public Member create() {
        return Member.signUp(new Nickname(nickname), new SocialAccount(SocialProvider.GOOGLE, subject), email);
    }

}
