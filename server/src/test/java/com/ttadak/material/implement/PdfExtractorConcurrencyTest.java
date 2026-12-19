package com.ttadak.material.implement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.ttadak.material.fixture.PdfFixture;
import com.ttadak.shared.Covers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.LockSupport;
import java.util.function.Consumer;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class PdfExtractorConcurrencyTest {

    private static final String LINE = "Photosynthesis converts light energy into chemical energy in plants.";
    private static final Duration WAIT = Duration.ofSeconds(5);

    private final AtomicLong clock = new AtomicLong();
    private final HoldingPageParser pageParser = new HoldingPageParser();
    private final PdfExtractor pdfExtractor = new PdfExtractor(
        new PdfStructureCounter(),
        new PdfPageCounter(),
        new PdfSizeCounter(),
        pageParser,
        new PdfPageMarginRemover(),
        clock::get
    );
    private final ExecutorService executor = Executors.newFixedThreadPool(3);
    private final byte[] pdf = PdfFixture.pdf()
        .page(page -> page.text(72, 72, LINE))
        .create();

    // 멈춰 둔 글 뽑기를 놓아주고 끝나기를 기다린다. 기다리지 않으면 그 로그가 다음 테스트에 섞인다
    @AfterEach
    void finishExtractions() throws InterruptedException {
        pageParser.releaseAll();
        executor.shutdown();
        assertThat(executor.awaitTermination(WAIT.toSeconds(), TimeUnit.SECONDS)).isTrue();
    }

    @Covers("159:AC-10")
    @Test
    void PDF_셋의_글_뽑기가_한꺼번에_시작되면_둘만_함께_돌고_셋째는_하나가_끝난_뒤_시작한다() throws Exception {
        List<Thread> threads = Collections.synchronizedList(new ArrayList<>());
        CountDownLatch start = new CountDownLatch(1);
        List<Future<String>> results = new ArrayList<>();
        for (int index = 0; index < 3; index++) {
            results.add(executor.submit(() -> {
                threads.add(Thread.currentThread());
                start.await();
                return pdfExtractor.extract(pdf);
            }));
        }

        start.countDown();

        // 둘이 쪽을 읽는 중이고, 셋째는 쪽을 읽기 전에 허가를 기다린다. 허가가 없으면 셋이 모두 쪽을 읽는다
        await().atMost(WAIT)
            .until(
                () -> pageParser.reading.size() == 3
                    || (pageParser.reading.size() == 2 && waitingForPermit(threads).isPresent())
            );
        assertThat(pageParser.reading).hasSize(2);
        Thread third = waitingForPermit(threads).orElseThrow();
        // 하나가 끝나면 셋째가 시작한다
        pageParser.releaseOne();
        await().atMost(WAIT).until(() -> pageParser.reading.contains(third));
        pageParser.releaseAll();
        for (Future<String> result : results) {
            assertThat(result.get(WAIT.toSeconds(), TimeUnit.SECONDS)).isEqualTo(LINE);
        }
        assertThat(pageParser.maxReading).isEqualTo(2);
    }

    @Covers("159:AC-10")
    @Test
    void PDF_둘의_글_뽑기가_도는_동안에도_txt의_글_뽑기는_기다리지_않는다() {
        for (int index = 0; index < 2; index++) {
            executor.submit(() -> pdfExtractor.extract(pdf));
        }
        await().atMost(WAIT).until(() -> pageParser.reading.size() == 2);

        String text = new PlainTextExtractor().extract("첫째".getBytes(StandardCharsets.UTF_8));

        assertThat(text).isEqualTo("첫째");
    }

    /** 앞의 둘은 쪽을 읽기 전에 61초가 지나 시간을 넘는다. 셋째는 그 뒤에 순서를 받아 시간이 0초부터다. */
    @Covers("288:AC-9")
    @Test
    void 동시_실행_순서를_60초_넘게_기다린_PDF도_글을_뽑는다() throws Exception {
        for (int index = 0; index < 2; index++) {
            executor.submit(() -> pdfExtractor.extract(pdf));
        }
        await().atMost(WAIT).until(() -> pageParser.reading.size() == 2);
        List<Thread> threads = Collections.synchronizedList(new ArrayList<>());
        Future<String> third = executor.submit(() -> {
            threads.add(Thread.currentThread());
            return pdfExtractor.extract(pdf);
        });
        await().atMost(WAIT).until(() -> waitingForPermit(threads).isPresent());

        clock.set(Duration.ofSeconds(61).toNanos());
        pageParser.releaseAll();

        assertThat(third.get(WAIT.toSeconds(), TimeUnit.SECONDS)).isEqualTo(LINE);
    }

    /** 쪽을 읽지 않고 허가를 기다리는 스레드. */
    private Optional<Thread> waitingForPermit(List<Thread> threads) {
        synchronized (threads) {
            return threads.stream()
                .filter(thread -> !pageParser.reading.contains(thread))
                .filter(PdfExtractorConcurrencyTest::isWaitingForPermit)
                .findFirst();
        }
    }

    /** {@code thread}가 PDF 글 뽑기의 허가({@link Semaphore})를 기다리며 서 있다. */
    private static boolean isWaitingForPermit(Thread thread) {
        Object blocker = LockSupport.getBlocker(thread);
        return blocker != null && blocker.getClass().getEnclosingClass() == Semaphore.class;
    }

    /** 쪽을 읽기 시작하면 멈춰 서고, 테스트가 놓아줄 때까지 쪽을 읽지 않는다. 함께 쪽을 읽는 스레드를 기록한다. */
    private static final class HoldingPageParser extends PdfPageParser {

        private final Set<Thread> reading = ConcurrentHashMap.newKeySet();
        // 허가의 Semaphore와 구별되게 큐로 멈춘다
        private final BlockingQueue<Object> releases = new LinkedBlockingQueue<>();
        private volatile int maxReading;

        @Override
        void parse(PDDocument document, PdfReadBudget budget, Consumer<PdfPage> pages) {
            reading.add(Thread.currentThread());
            synchronized (this) {
                maxReading = Math.max(maxReading, reading.size());
            }
            try {
                releases.take();
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
            reading.remove(Thread.currentThread());
            super.parse(document, budget, pages);
        }

        private void releaseOne() {
            releases.add(new Object());
        }

        private void releaseAll() {
            for (int index = 0; index < 3; index++) {
                releases.add(new Object());
            }
        }

    }

}
