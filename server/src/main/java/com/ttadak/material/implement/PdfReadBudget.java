package com.ttadak.material.implement;

import java.time.Duration;
import java.util.function.LongSupplier;

/** PDF 파일 하나를 읽는 데 쓴 양을 세고, 한도를 넘으면 읽기를 멈추게 한다. */
class PdfReadBudget {

    // 겹쳐 그려 원문에 한 번만 남는 글자도 센다 (288 AC-5·6, 2026-12-18 사용자 결정)
    private static final int MAX_LETTERS = 2_000_000;
    // PDFBox가 쪽 하나의 글자를 객체로 쥐고 있어, 힙은 한 쪽의 글자 수를 따라 는다 (288 AC-10·11, 2026-12-18 사용자 결정)
    private static final int MAX_PAGE_LETTERS = 100_000;

    // 파일 하나의 시간 상한 (288 AC-7·8, 2026-12-18 사용자 결정)
    private static final long MAX_NANOS = Duration.ofSeconds(60).toNanos();

    private final LongSupplier nanoTime;
    private final long startedAt;
    private int letters;
    private int pageLetters;

    /** 만든 때부터 시간을 잰다. */
    PdfReadBudget(LongSupplier nanoTime) {
        this.nanoTime = nanoTime;
        this.startedAt = nanoTime.getAsLong();
    }

    /** 쪽을 읽는 동안 부른다. */
    void checkTime() {
        if (nanoTime.getAsLong() - startedAt > MAX_NANOS) {
            throw new PdfReadTimeoutException();
        }
    }

    /** 쪽을 읽기 시작할 때 부른다. */
    void startPage() {
        pageLetters = 0;
    }

    /** 쪽에서 글자 하나를 읽을 때마다 부른다. */
    void countLetter() {
        letters++;
        pageLetters++;
        if (letters > MAX_LETTERS || pageLetters > MAX_PAGE_LETTERS) {
            throw UnextractableFileException.contentTooLarge("PDF 글자 수 초과");
        }
    }

}
