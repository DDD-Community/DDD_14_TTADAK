package com.ttadak.member.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.member.application.dto.NewConsent;
import com.ttadak.member.application.dto.NewMemberProfile;
import com.ttadak.member.application.dto.NewSocialAccount;
import com.ttadak.member.domain.SocialProvider;
import com.ttadak.member.domain.TermsType;
import com.ttadak.member.infrastructure.MemberRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.FakeSocialAuthClient;
import com.ttadak.shared.IntegrationTest;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.util.EnumSet;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.IntFunction;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;

@RequiredArgsConstructor
@IntegrationTest
class MemberServiceConcurrencyTest {

    private static final int REQUEST_COUNT = 5;
    private static final NewConsent ALL_TERMS = NewConsent.from(EnumSet.allOf(TermsType.class));

    private final MemberService memberService;
    private final MemberRepository memberRepository;

    @Covers({"41:AC-9", "R-MEMBER-3"})
    @Test
    void 같은_Google_계정으로_동시에_가입하면_한_요청만_가입되고_나머지는_거절된다() throws InterruptedException {
        var socialAccount = NewSocialAccount
            .of(SocialProvider.GOOGLE, FakeSocialAuthClient.idToken("google-subject-1"));

        List<ErrorCode> failures = signUpAtOnce(
            i -> () -> memberService.signUp(
                socialAccount,
                NewMemberProfile.from("따닥이" + i),
                ALL_TERMS
            )
        );

        assertThat(memberRepository.count()).isEqualTo(1);
        assertThat(failures).hasSize(REQUEST_COUNT - 1)
            .isSubsetOf(ErrorCode.MEMBER_ALREADY_REGISTERED, ErrorCode.DEFAULT_CONFLICT);
    }

    @Covers({"41:AC-9", "R-MEMBER-2"})
    @Test
    void 같은_닉네임으로_동시에_가입하면_한_요청만_가입되고_나머지는_거절된다() throws InterruptedException {
        var profile = NewMemberProfile.from("따닥이");

        List<ErrorCode> failures = signUpAtOnce(
            i -> () -> memberService.signUp(
                NewSocialAccount.of(SocialProvider.GOOGLE, FakeSocialAuthClient.idToken("google-subject-" + i)),
                profile,
                ALL_TERMS
            )
        );

        assertThat(memberRepository.count()).isEqualTo(1);
        assertThat(failures).hasSize(REQUEST_COUNT - 1)
            .isSubsetOf(ErrorCode.MEMBER_NICKNAME_DUPLICATED, ErrorCode.DEFAULT_CONFLICT);
    }

    /** 요청을 동시에 시작하고, 거절된 요청의 오류 코드를 모은다. 오류 코드가 없는 실패는 그대로 실패로 남긴다. */
    private List<ErrorCode> signUpAtOnce(IntFunction<Runnable> requestOf) throws InterruptedException {
        var start = new CountDownLatch(1);
        var done = new CountDownLatch(REQUEST_COUNT);
        Queue<ErrorCode> failures = new ConcurrentLinkedQueue<>();
        Queue<Throwable> unexpected = new ConcurrentLinkedQueue<>();

        try (ExecutorService executor = Executors.newFixedThreadPool(REQUEST_COUNT)) {
            for (int i = 0; i < REQUEST_COUNT; i++) {
                Runnable request = requestOf.apply(i);
                executor.submit(() -> {
                    try {
                        start.await();
                        request.run();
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

        assertThat(unexpected).isEmpty();
        return List.copyOf(failures);
    }

}
