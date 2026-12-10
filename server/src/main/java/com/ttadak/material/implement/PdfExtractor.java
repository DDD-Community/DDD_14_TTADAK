package com.ttadak.material.implement;

import com.ttadak.material.domain.FileFormat;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;
import org.springframework.stereotype.Component;

/**
 * PDF에서 쪽 순서대로 글을 뽑는다. 쪽마다 줄을 읽고, 깨진 글자를 지우고, 스캔 PDF를 거르고, 머리말과 쪽 번호를 지운 뒤 줄을
 * {@code \n}으로 잇는다. 글자가 없는 쪽은 건너뛴다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PdfExtractor implements FileTextExtractor {

    private static final byte[] SIGNATURE = "%PDF-".getBytes(StandardCharsets.US_ASCII);
    private static final Pattern BROKEN_LETTER = Pattern.compile("\uFFFD|\\(cid:\\d+\\)");
    // 깨진 글자가 공백을 뺀 글자의 이 비율(%) 이상이면 받지 않는다
    private static final int MAX_BROKEN_PERCENT = 5;
    // 공백을 뺀 글자 수가 쪽당 평균 이 값 미만이면 스캔 PDF다
    private static final int MIN_LETTERS_PER_PAGE = 50;
    // 그림이 쪽 넓이의 이 비율(%) 이상인 쪽을 로그에 남긴다 (56 AC-17)
    private static final int MIN_LOGGED_IMAGE_PERCENT = 30;

    private final PdfSizeCounter pdfSizeCounter;
    private final PdfPageParser pdfPageParser;
    private final PdfPageMarginRemover pdfPageMarginRemover;

    @Override
    public Set<FileFormat> formats() {
        return Set.of(FileFormat.PDF);
    }

    /**
     * 파일의 문제로 글을 뽑지 못하면 {@link UnextractableFileException}을 던진다. 실패 이유는 열지 못하거나 쪽이 깨졌거나 글자가 깨졌으면
     * {@code EXTRACTION_FAILED}, 여는 데 암호가 필요하면 {@code ENCRYPTED_PDF}, 풀어 읽는 양이 한도를 넘으면 {@code CONTENT_TOO_LARGE}, 스캔
     * PDF면 {@code SCANNED_PDF}다
     */
    @Override
    public String extract(byte[] content) {
        validateSignature(content);
        try (PDDocument document = open(content)) {
            // 쪽을 읽다 실패해도 읽은 쪽까지의 판정을 남긴다 (56 AC-17)
            List<PdfPage> pages = new ArrayList<>();
            try {
                pdfSizeCounter.validate(document);
                readPages(document, pages);
                return extractText(pages);
            } finally {
                logVerdict(document.getNumberOfPages(), pages);
            }
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    private String extractText(List<PdfPage> pages) {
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

    /** 읽은 쪽을 {@code pages}에 차례로 더한다. 줄은 NFC로 맞춘다. 풀어 쓴 자모를 여러 글자로 세지 않기 위해서다. */
    private void readPages(PDDocument document, List<PdfPage> pages) {
        for (int pageNumber = 1; pageNumber <= document.getNumberOfPages(); pageNumber++) {
            PdfPage page = pdfPageParser.parse(document, pageNumber);
            List<PdfLine> lines = page.lines()
                .stream()
                .map(line -> line.withText(Normalizer.normalize(line.text(), Normalizer.Form.NFC)))
                .toList();
            pages.add(page.withLines(lines));
        }
    }

    /** 공백을 뺀 글자 수가 쪽당 평균 50자 미만이면 스캔 PDF다. 쪽이 없는 PDF도 그렇다. */
    private void validateNotScanned(List<PdfPage> pages) {
        long letters = pages.stream()
            .flatMap(page -> page.lines().stream())
            .mapToLong(line -> countLetters(line.text()))
            .sum();
        if (pages.isEmpty() || letters < (long) MIN_LETTERS_PER_PAGE * pages.size()) {
            throw UnextractableFileException.scannedPdf(
                "letters=" + letters + ", pages=" + pages.size()
            );
        }
    }

    /**
     * 깨진 글자(U+FFFD, {@code (cid:숫자)})가 공백을 뺀 글자의 5% 이상이면 파일을 받지 않고, 미만이면 깨진 글자만 지운다. {@code (cid:숫자)} 하나는 한
     * 글자로 센다. 지워서 빈 줄은 버린다.
     */
    private List<PdfPage> removeBrokenLetters(List<PdfPage> pages) {
        long broken = 0;
        long letters = 0;
        for (PdfPage page : pages) {
            for (PdfLine line : page.lines()) {
                long brokenInLine = BROKEN_LETTER.matcher(line.text()).results().count();
                String rest = BROKEN_LETTER.matcher(line.text()).replaceAll("");
                broken += brokenInLine;
                letters += brokenInLine + countLetters(rest);
            }
        }
        if (broken > 0 && broken * 100 >= letters * MAX_BROKEN_PERCENT) {
            throw UnextractableFileException.notReadable(
                "깨진 글자 - broken=" + broken + ", letters=" + letters
            );
        }
        return pages.stream().map(this::withoutBrokenLetters).toList();
    }

    private PdfPage withoutBrokenLetters(PdfPage page) {
        List<PdfLine> lines = page.lines()
            .stream()
            .map(line -> line.withText(BROKEN_LETTER.matcher(line.text()).replaceAll("")))
            .filter(line -> !line.text().isBlank())
            .toList();
        return page.withLines(lines);
    }

    /** 공백을 뺀 글자 수. 한 글자는 코드 포인트 하나다. */
    private static long countLetters(String text) {
        return text.codePoints().filter(codePoint -> !Character.isWhitespace(codePoint)).count();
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
