package com.ttadak.auth.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.auth.application.dto.LoginSocialAccount;
import com.ttadak.auth.domain.RefreshToken;
import com.ttadak.auth.implement.AuthManager;
import com.ttadak.auth.implement.IssuedTokens;
import com.ttadak.auth.infrastructure.RefreshTokenRepository;
import com.ttadak.member.domain.Member;
import com.ttadak.member.domain.SocialProvider;
import com.ttadak.member.fixture.MemberFixture;
import com.ttadak.member.infrastructure.MemberRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.FakeSocialAuthClient;
import com.ttadak.shared.IntegrationTest;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;

@RequiredArgsConstructor
@IntegrationTest
class AuthServiceConcurrencyTest {

    private static final int REQUEST_COUNT = 5;

    private final AuthService authService;
    private final AuthManager authManager;
    private final MemberRepository memberRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    @Covers({"42:AC-8", "R-AUTH-1"})
    @Test
    void 리프레시_토큰이_있는_회원이_동시에_로그인하면_모두_성공하고_리프레시_토큰은_하나만_남는다() throws InterruptedException {
        Member member = saveMember();
        authManager.issueTokens(member.getId());

        Result result = loginConcurrently();

        assertThat(result.unexpected()).isEmpty();
        assertThat(result.failures()).isEmpty();
        assertThat(result.succeeded()).hasSize(REQUEST_COUNT);
        assertThat(refreshTokenRepository.findAll()).singleElement()
            .extracting(RefreshToken::getTokenHash)
            .isIn(result.succeeded().stream().map(tokens -> sha256(tokens.refreshToken())).toList());
    }

    @Covers({"138:AC-4", "R-AUTH-1"})
    @Test
    void 리프레시_토큰이_없는_회원이_동시에_로그인하면_모두_성공하고_리프레시_토큰은_하나만_남는다() throws InterruptedException {
        saveMember();

        Result result = loginConcurrently();

        assertThat(result.unexpected()).isEmpty();
        assertThat(result.failures()).isEmpty();
        assertThat(result.succeeded()).hasSize(REQUEST_COUNT);
        assertThat(refreshTokenRepository.findAll()).singleElement()
            .extracting(RefreshToken::getTokenHash)
            .isIn(result.succeeded().stream().map(tokens -> sha256(tokens.refreshToken())).toList());
    }

    @Covers({"138:AC-3", "R-MEMBER-3", "R-AUTH-1"})
    @Test
    void 처음_온_같은_Google_계정이_동시에_로그인하면_모두_성공하고_회원과_리프레시_토큰은_하나씩_남는다() throws InterruptedException {
        Result result = loginConcurrently();

        assertThat(result.unexpected()).isEmpty();
        assertThat(result.failures()).isEmpty();
        assertThat(result.succeeded()).hasSize(REQUEST_COUNT);
        assertThat(memberRepository.count()).isEqualTo(1);
        assertThat(refreshTokenRepository.findAll()).singleElement()
            .extracting(RefreshToken::getTokenHash)
            .isIn(result.succeeded().stream().map(tokens -> sha256(tokens.refreshToken())).toList());
    }

    private Member saveMember() {
        return memberRepository.save(
            MemberFixture.member()
                .subject("google-subject-1")
                .create()
        );
    }

    private Result loginConcurrently() throws InterruptedException {
        var socialAccount = LoginSocialAccount
            .of(SocialProvider.GOOGLE, FakeSocialAuthClient.idToken("google-subject-1"));
        var start = new CountDownLatch(1);
        var done = new CountDownLatch(REQUEST_COUNT);
        Queue<IssuedTokens> succeeded = new ConcurrentLinkedQueue<>();
        Queue<ErrorCode> failures = new ConcurrentLinkedQueue<>();
        Queue<Throwable> unexpected = new ConcurrentLinkedQueue<>();

        try (ExecutorService executor = Executors.newFixedThreadPool(REQUEST_COUNT)) {
            for (int i = 0; i < REQUEST_COUNT; i++) {
                executor.submit(() -> {
                    try {
                        start.await();
                        succeeded.add(authService.login(socialAccount));
                    } catch (CustomException ex) {
                        failures.add(ex.getErrorCode());
                    } catch (Throwable ex) {
                        unexpected.add(ex);
                    } finally {
                        done.countDown();
                    }
                });
            }
            start.countDown();
            assertThat(done.await(10, TimeUnit.SECONDS)).isTrue();
        }

        return new Result(List.copyOf(succeeded), List.copyOf(failures), List.copyOf(unexpected));
    }

    private String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private record Result(
        List<IssuedTokens> succeeded,
        List<ErrorCode> failures,
        List<Throwable> unexpected
    ) {

    }

}
