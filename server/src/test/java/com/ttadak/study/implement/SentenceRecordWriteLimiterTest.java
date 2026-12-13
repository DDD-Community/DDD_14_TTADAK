package com.ttadak.study.implement;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.shared.Covers;
import org.junit.jupiter.api.Test;

class SentenceRecordWriteLimiterTest {

    private static final Long MEMBER_ID = 1L;

    private final SentenceRecordWriteLimiter limiter = new SentenceRecordWriteLimiter();

    @Covers("164:AC-17")
    @Test
    void 한_회원은_자리를_3개까지_얻고_4번째는_얻지_못한다() {
        limiter.tryAcquire(MEMBER_ID);
        limiter.tryAcquire(MEMBER_ID);

        boolean third = limiter.tryAcquire(MEMBER_ID);
        boolean fourth = limiter.tryAcquire(MEMBER_ID);

        assertThat(third).isTrue();
        assertThat(fourth).isFalse();
    }

    @Covers("164:AC-17")
    @Test
    void 한_회원의_자리가_다_차도_다른_회원은_자리를_얻는다() {
        limiter.tryAcquire(MEMBER_ID);
        limiter.tryAcquire(MEMBER_ID);
        limiter.tryAcquire(MEMBER_ID);

        boolean acquired = limiter.tryAcquire(2L);

        assertThat(acquired).isTrue();
    }

    @Covers("164:AC-18")
    @Test
    void 서버_전체로_자리를_5개까지_얻고_6번째는_얻지_못한다() {
        limiter.tryAcquire(1L);
        limiter.tryAcquire(2L);
        limiter.tryAcquire(3L);
        limiter.tryAcquire(4L);

        boolean fifth = limiter.tryAcquire(5L);
        boolean sixth = limiter.tryAcquire(6L);

        assertThat(fifth).isTrue();
        assertThat(sixth).isFalse();
    }

    @Covers("164:AC-18")
    @Test
    void 회원의_자리를_얻지_못한_요청은_서버_전체의_자리를_쓰지_않는다() {
        limiter.tryAcquire(MEMBER_ID);
        limiter.tryAcquire(MEMBER_ID);
        limiter.tryAcquire(MEMBER_ID);
        limiter.tryAcquire(MEMBER_ID);
        limiter.tryAcquire(2L);

        boolean fifth = limiter.tryAcquire(3L);

        assertThat(fifth).isTrue();
    }

    @Test
    void 돌려준_자리는_다시_얻는다() {
        limiter.tryAcquire(MEMBER_ID);
        limiter.tryAcquire(MEMBER_ID);
        limiter.tryAcquire(MEMBER_ID);

        limiter.release(MEMBER_ID);

        assertThat(limiter.tryAcquire(MEMBER_ID)).isTrue();
    }

}
