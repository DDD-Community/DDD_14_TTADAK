package com.ttadak.material.implement;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.material.domain.FailureReason;
import com.ttadak.shared.Covers;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PdfReadBudgetTest {

    private final AtomicLong clock = new AtomicLong();
    private final PdfReadBudget budget = new PdfReadBudget(clock::get);

    @Covers("288:AC-5")
    @Test
    void 글자가_2000000개까지는_읽는다() {
        countLettersOverPages(1_999_999);

        assertThatCode(budget::countLetter).doesNotThrowAnyException();
    }

    @Covers("288:AC-6")
    @Test
    void 글자가_2000000개를_넘으면_너무_큰_파일이다() {
        countLettersOverPages(2_000_000);
        budget.startPage();

        assertThatThrownBy(budget::countLetter).isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.CONTENT_TOO_LARGE);
    }

    @Covers("288:AC-10")
    @Test
    void 한_쪽의_글자가_100000개까지는_읽는다() {
        countLetters(99_999);

        assertThatCode(budget::countLetter).doesNotThrowAnyException();
    }

    @Covers("288:AC-11")
    @Test
    void 한_쪽의_글자가_100000개를_넘으면_너무_큰_파일이다() {
        countLetters(100_000);

        assertThatThrownBy(budget::countLetter).isInstanceOf(UnextractableFileException.class)
            .hasFieldOrPropertyWithValue("reason", FailureReason.CONTENT_TOO_LARGE);
    }

    @Covers("288:AC-10")
    @Test
    void 쪽이_바뀌면_한_쪽의_글자는_처음부터_센다() {
        countLetters(100_000);

        budget.startPage();

        assertThatCode(budget::countLetter).doesNotThrowAnyException();
    }

    @Covers("288:AC-7")
    @ParameterizedTest
    @ValueSource(strings = {"PT59.999S", "PT60S"})
    void 읽는_시간이_60초까지는_읽는다(Duration elapsed) {
        clock.set(elapsed.toNanos());

        assertThatCode(budget::checkTime).doesNotThrowAnyException();
    }

    @Covers("288:AC-8")
    @Test
    void 읽는_시간이_60초를_넘으면_읽기를_멈춘다() {
        clock.set(Duration.ofMillis(60_001).toNanos());

        assertThatThrownBy(budget::checkTime).isInstanceOf(PdfReadTimeoutException.class);
    }

    /** 한 쪽의 한도에 걸리지 않게 100,000개마다 쪽을 바꾸며 센다. */
    private void countLettersOverPages(int count) {
        for (int letter = 0; letter < count; letter++) {
            if (letter % 100_000 == 0) {
                budget.startPage();
            }
            budget.countLetter();
        }
    }

    private void countLetters(int count) {
        for (int letter = 0; letter < count; letter++) {
            budget.countLetter();
        }
    }

}
