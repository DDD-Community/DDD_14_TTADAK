package com.ttadak.auth.implement;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.member.domain.SocialProvider;
import com.ttadak.shared.Covers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class SocialIdentityTest {

    @Covers("75:AC-1")
    @Test
    void 이메일이_있으면_이메일이_있다고_답한다() {
        var identity = new SocialIdentity(SocialProvider.GOOGLE, "google-subject-1", "ttadak@gmail.com");

        assertThat(identity.hasEmail()).isTrue();
    }

    @Covers("75:AC-1")
    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " ", "\t"})
    void 이메일이_없거나_비어_있으면_이메일이_없다고_답한다(String email) {
        var identity = new SocialIdentity(SocialProvider.GOOGLE, "google-subject-1", email);

        assertThat(identity.hasEmail()).isFalse();
    }

}
