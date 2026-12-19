package com.ttadak.material.implement;

import com.ttadak.material.domain.FileFormat;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Semaphore;
import java.util.function.LongSupplier;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * PDF에서 쪽 순서대로 글을 뽑는다. 쪽마다 줄을 읽고, 깨진 글자를 지우고, 스캔 PDF를 거르고, 머리말과 쪽 번호를 지운 뒤 줄을
 * {@code \n}으로 잇는다. 글자가 없는 쪽은 건너뛴다.
 */
@Slf4j
@Component
public class PdfExtractor implements FileTextExtractor {

    private static final byte[] SIGNATURE = "%PDF-".getBytes(StandardCharsets.US_ASCII);
    // 깨진 글자가 공백을 뺀 글자의 이 비율(%) 이상이면 받지 않는다
    private static final int MAX_BROKEN_PERCENT = 5;
    // 공백을 뺀 글자 수가 쪽당 평균 이 값 미만이면 스캔 PDF다
    private static final int MIN_LETTERS_PER_PAGE = 50;
    // 그림이 쪽 넓이의 이 비율(%) 이상인 쪽을 로그에 남긴다 (56 AC-17)
    private static final int MIN_LOGGED_IMAGE_PERCENT = 30;
    // 함께 도는 PDF 글 뽑기의 수 (2026-12-11 사용자 결정). 하나가 쪽 내용 100MB, 글꼴 30MB, 구조 스트림 10MB까지 쓴다
    private static final int MAX_CONCURRENT_EXTRACTIONS = 2;

    private final PdfStructureCounter pdfStructureCounter;
    private final PdfPageCounter pdfPageCounter;
    private final PdfSizeCounter pdfSizeCounter;
    private final PdfPageParser pdfPageParser;
    private final PdfPageMarginRemover pdfPageMarginRemover;
    // 빈이 하나라서 서버 하나의 PDF 글 뽑기를 함께 묶는다
    private final Semaphore permits = new Semaphore(MAX_CONCURRENT_EXTRACTIONS);
    private final LongSupplier nanoTime;

    @Autowired
    public PdfExtractor(
        PdfStructureCounter pdfStructureCounter,
        PdfPageCounter pdfPageCounter,
        PdfSizeCounter pdfSizeCounter,
        PdfPageParser pdfPageParser,
        PdfPageMarginRemover pdfPageMarginRemover
    ) {
        this(
            pdfStructureCounter,
            pdfPageCounter,
            pdfSizeCounter,
            pdfPageParser,
            pdfPageMarginRemover,
            System::nanoTime
        );
    }

    PdfExtractor(
        PdfStructureCounter pdfStructureCounter,
        PdfPageCounter pdfPageCounter,
        PdfSizeCounter pdfSizeCounter,
        PdfPageParser pdfPageParser,
        PdfPageMarginRemover pdfPageMarginRemover,
        LongSupplier nanoTime
    ) {
        this.pdfStructureCounter = pdfStructureCounter;
        this.pdfPageCounter = pdfPageCounter;
        this.pdfSizeCounter = pdfSizeCounter;
        this.pdfPageParser = pdfPageParser;
        this.pdfPageMarginRemover = pdfPageMarginRemover;
        this.nanoTime = nanoTime;
    }

    @Override
    public Set<FileFormat> formats() {
        return Set.of(FileFormat.PDF);
    }

    /**
     * 파일의 문제로 글을 뽑지 못하면 {@link UnextractableFileException}을 던진다. 실패 이유는 열지 못하거나 쪽이 깨졌거나 글자가 깨졌거나 구조
     * 스트림에 그림 압축 필터가 있으면 {@code EXTRACTION_FAILED}, 여는 데 암호가 필요하면 {@code ENCRYPTED_PDF}, 쪽 수, 글자 수, 풀어 읽는 양이 한도를 넘으면
     * {@code CONTENT_TOO_LARGE}, 스캔 PDF면 {@code SCANNED_PDF}다. 쪽을 읽는 동안 60초를 넘으면
     * {@link PdfReadTimeoutException}을 던진다. PDF 글 뽑기는 서버 하나에서 동시에 둘까지 돌고, 셋째부터는 앞의 것이 끝나기를
     * 기다린다
     */
    @Override
    public String extract(byte[] content) {
        // 기다리는 동안 끼어들기를 받지 않는다. 받으면 글 뽑기가 파일의 문제가 아닌 이유로 실패한다
        permits.acquireUninterruptibly();
        try {
            return extractText(content);
        } finally {
            permits.release();
        }
    }

    private String extractText(byte[] content) {
        // 동시 실행 순서를 받은 뒤에 만들어, 기다린 시간은 세지 않는다 (288 AC-9)
        PdfReadBudget budget = new PdfReadBudget(nanoTime);
        validateSignature(content);
        // 여는 단계에서 PDFBox가 푸는 스트림은 열기 전에 센다
        pdfStructureCounter.validate(content);
        try (PDDocument document = open(content)) {
            // 쪽을 읽다 실패해도 읽은 쪽까지의 판정을 남긴다 (56 AC-17)
            List<PdfPage> pages = new ArrayList<>();
            try {
                pdfPageCounter.validate(document);
                pdfSizeCounter.validate(document);
                readPages(document, budget, pages);
                return joinPages(pages);
            } finally {
                logVerdict(document.getNumberOfPages(), pages);
            }
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    private String joinPages(List<PdfPage> pages) {
        List<PdfPage> readable = removeBrokenLetters(pages);
        validateNotScanned(readable);
        List<PdfPage> pagesWithText = readable.stream().filter(page -> !page.isEmpty()).toList();
        List<PdfPage> cleaned = pdfPageMarginRemover.remove(pagesWithText);
        return String.join("\n", cleaned.stream().flatMap(page -> page.lines().stream()).map(PdfLine::text).toList());
    }

    /** 쪽 판정을 로그 한 줄로 남긴다. 쪽 번호는 1부터 센다. 파일 이름과 글은 남기지 않는다 (56 AC-17). */
    private void logVerdict(int pageCount, List<PdfPage> pages) {
        List<Integer> columnPages = new ArrayList<>();
        List<Integer> shortColumnPages = new ArrayList<>();
        List<Integer> emptyPages = new ArrayList<>();
        List<String> imagePages = new ArrayList<>();
        for (int index = 0; index < pages.size(); index++) {
            PdfPage page = pages.get(index);
            int pageNumber = index + 1;
            if (page.layout() == PdfPage.Layout.COLUMNS) {
                columnPages.add(pageNumber);
            }
            if (page.layout() == PdfPage.Layout.SHORT_COLUMNS) {
                shortColumnPages.add(pageNumber);
            }
            if (page.isEmpty()) {
                emptyPages.add(pageNumber);
            }
            if (page.imageRatio() * 100 >= MIN_LOGGED_IMAGE_PERCENT) {
                imagePages.add(pageNumber + "(" + Math.round(page.imageRatio() * 100) + "%)");
            }
        }
        log.info(
            "[PdfExtractor] PDF 쪽 판정 - pages={}, readPages={}, columnPages={}, shortColumnPages={}, emptyPages={}, "
                + "imagePages={}",
            pageCount,
            pages.size(),
            columnPages,
            shortColumnPages,
            emptyPages,
            imagePages
        );
    }

    /** 읽은 쪽을 {@code pages}에 차례로 더한다. 줄은 NFC로 맞춘다. */
    private void readPages(PDDocument document, PdfReadBudget budget, List<PdfPage> pages) {
        pdfPageParser.parse(document, budget, page -> pages.add(page.normalized()));
    }

    /** 공백을 뺀 글자 수가 쪽당 평균 50자 미만이면 스캔 PDF다. 쪽이 없는 PDF도 그렇다. */
    private void validateNotScanned(List<PdfPage> pages) {
        long letters = pages.stream().mapToLong(PdfPage::letterCount).sum();
        if (pages.isEmpty() || letters < (long) MIN_LETTERS_PER_PAGE * pages.size()) {
            throw UnextractableFileException.scannedPdf("letters=" + letters + ", pages=" + pages.size());
        }
    }

    /**
     * 깨진 글자(U+FFFD, {@code (cid:숫자)})가 공백을 뺀 글자의 5% 이상이면 파일을 받지 않고, 미만이면 깨진 글자만 지운다. {@code (cid:숫자)} 하나는 한
     * 글자로 센다. 지워서 빈 줄은 버린다.
     */
    private List<PdfPage> removeBrokenLetters(List<PdfPage> pages) {
        long broken = pages.stream().mapToLong(PdfPage::brokenLetterCount).sum();
        long letters = pages.stream().mapToLong(PdfPage::letterCount).sum();
        if (broken > 0 && broken * 100 >= letters * MAX_BROKEN_PERCENT) {
            throw UnextractableFileException.notReadable("깨진 글자 - broken=" + broken + ", letters=" + letters);
        }
        return pages.stream().map(PdfPage::withoutBrokenLetters).toList();
    }

    private void validateSignature(byte[] content) {
        boolean signed = content.length >= SIGNATURE.length
            && Arrays.equals(content, 0, SIGNATURE.length, SIGNATURE, 0, SIGNATURE.length);
        if (!signed) {
            throw UnextractableFileException.notReadable("PDF 시그니처가 아님");
        }
    }

    /** 여는 데 암호가 필요 없는 PDF는 빈 암호로 열린다. 권한만 제한한 PDF도 그렇게 열어 글을 뽑는다. */
    private PDDocument open(byte[] content) {
        try {
            return Loader.loadPDF(content);
        } catch (InvalidPasswordException ex) {
            throw UnextractableFileException.encryptedPdf(ex);
        } catch (IOException ex) {
            throw UnextractableFileException.notReadable(ex);
        }
    }

}
