package com.ttadak.section.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** 문단 하나를 문장의 글로 나눈다(LOG-603~606). 문장의 글은 문단의 글을 그대로 자르고 앞뒤 공백만 지운 글이다. 위치와 길이는 코드 포인트로 센다. */
public final class SentenceSplitter {

    private static final String END_MARKS = ".?!。…";
    private static final String OPENERS = "“‘([「『";
    private static final String CLOSERS = "”’)]」』";
    private static final int MAX_ENCLOSED_LENGTH = 200;
    private static final int MAX_SENTENCE_LENGTH = 90;
    private static final int MAX_COMMA_DISTANCE = 20;
    private static final int COMMA = ',';
    private static final int MIN_LETTER_COUNT = 4;
    private static final int STRAIGHT_QUOTE = '"';
    private static final int PERIOD = '.';
    private static final int OPEN_PAREN = '(';
    private static final Pattern LEADING_NUMBER = Pattern.compile("\\s*(\\d+|[가-힣]|[a-zA-Z]|[Ⅰ-Ⅻⅰ-ⅻ]+)");
    private static final Pattern INITIAL = Pattern.compile("[A-Z]\\.");
    private static final Set<String> ABBREVIATIONS = Set.of(
        "e.g.",
        "i.e.",
        "etc.",
        "vs.",
        "cf.",
        "Dr.",
        "Mr.",
        "Mrs.",
        "Ms.",
        "Prof.",
        "p.",
        "pp."
    );

    private final String paragraph;
    private final int[] codePoints;
    private final int[] offsets;
    private final boolean[] closingStraightQuotes;
    private final boolean[] enclosed;

    private SentenceSplitter(String paragraph) {
        this.paragraph = paragraph;
        this.codePoints = paragraph.codePoints().toArray();
        this.offsets = new int[codePoints.length + 1];
        for (int i = 0; i < codePoints.length; i++) {
            offsets[i + 1] = offsets[i] + Character.charCount(codePoints[i]);
        }
        this.closingStraightQuotes = findClosingStraightQuotes(codePoints);
        this.enclosed = findEnclosed();
    }

    public static List<String> split(String paragraph) {
        SentenceSplitter splitter = new SentenceSplitter(paragraph);
        List<Span> endMarkSentences = splitter.splitAtEndMarks();
        List<Span> evenSentences = splitter.splitLongSentences(endMarkSentences);
        List<Span> sentences = splitter.mergeShortSentences(evenSentences);

        return sentences.stream()
            .map(splitter::textOf)
            .toList();
    }

    /** 곧은 따옴표는 문단에서 차례로 둘씩 짝이다. 짝의 둘째가 닫는 따옴표다. */
    private static boolean[] findClosingStraightQuotes(int[] codePoints) {
        boolean[] closing = new boolean[codePoints.length];
        boolean isOpen = false;
        for (int i = 0; i < codePoints.length; i++) {
            if (codePoints[i] == STRAIGHT_QUOTE) {
                closing[i] = isOpen;
                isOpen = !isOpen;
            }
        }

        return closing;
    }

    /** 여는 괄호나 따옴표부터 같은 문단 안의 닫는 짝까지 200자 이하이면 그 사이를 둘러싸인 자리로 본다. */
    private boolean[] findEnclosed() {
        boolean[] result = new boolean[codePoints.length];
        for (int open = 0; open < codePoints.length; open++) {
            int close = findClose(open);
            if (close < 0) {
                continue;
            }
            for (int i = open + 1; i < close; i++) {
                result[i] = true;
            }
        }

        return result;
    }

    /** 여는 것의 닫는 짝의 자리. 여는 것이 아니거나 200자 안에 짝이 없으면 -1이다. */
    private int findClose(int open) {
        int opener = codePoints[open];
        if (opener == STRAIGHT_QUOTE) {
            return findNextClosingStraightQuote(open);
        }

        int kind = OPENERS.indexOf(opener);
        if (kind < 0) {
            return -1;
        }

        int closer = CLOSERS.codePointAt(kind);
        int depth = 0;
        for (int i = open; i < enclosureLimit(open); i++) {
            if (codePoints[i] == opener) {
                depth++;
            } else if (codePoints[i] == closer) {
                depth--;
                if (depth == 0) {
                    return i;
                }
            }
        }

        return -1;
    }

    private int findNextClosingStraightQuote(int open) {
        if (closingStraightQuotes[open]) {
            return -1;
        }
        for (int i = open + 1; i < enclosureLimit(open); i++) {
            if (codePoints[i] == STRAIGHT_QUOTE) {
                return i;
            }
        }

        return -1;
    }

    private int enclosureLimit(int open) {
        return Math.min(codePoints.length, open + MAX_ENCLOSED_LENGTH);
    }

    private List<Span> splitAtEndMarks() {
        List<Span> sentences = new ArrayList<>();
        int start = 0;
        int i = 0;
        while (i < codePoints.length) {
            if (!isEndMark(codePoints[i])) {
                i++;
                continue;
            }

            int end = i;
            while (end < codePoints.length && isEndMark(codePoints[end])) {
                end++;
            }
            boolean isSinglePeriod = end - i == 1 && codePoints[i] == PERIOD;
            while (end < codePoints.length && isCloser(end)) {
                end++;
            }
            boolean isInsideEnclosure = enclosed[i] && enclosed[end - 1];
            boolean isKept = isInsideEnclosure || (isSinglePeriod && isKeptPeriod(i)) || isBeforeParenSupplement(end);
            if (isSentenceEnd(i, end) && !isKept) {
                addTrimmed(sentences, start, end);
                start = end;
            }
            i = end;
        }
        addTrimmed(sentences, start, codePoints.length);

        return sentences;
    }

    /** 끝 부호부터 닫는 부호까지의 뒤가 공백이거나 문단 끝이다. 한글과 한글 사이이면 공백이 없어도 문장의 끝이다. */
    private boolean isSentenceEnd(int markStart, int end) {
        if (end == codePoints.length || isSpace(codePoints[end])) {
            return true;
        }

        return markStart > 0 && isHangul(codePoints[markStart - 1]) && isHangul(codePoints[end]);
    }

    /** 끝 부호 뒤에 공백을 두고 소괄호 묶음 하나만 남아 문단이 끝나면 괄호 보충이다. 괄호 보충은 앞 문장의 글이다. */
    private boolean isBeforeParenSupplement(int end) {
        int open = skipSpaces(end);
        if (open == end || open == codePoints.length || codePoints[open] != OPEN_PAREN) {
            return false;
        }

        int close = findClose(open);

        return close >= 0 && skipSpaces(close + 1) == codePoints.length;
    }

    private int skipSpaces(int from) {
        int index = from;
        while (index < codePoints.length && isSpace(codePoints[index])) {
            index++;
        }

        return index;
    }

    /** 문단 맨 앞의 번호, 숫자 사이, 영어 약어와 이니셜의 점에서는 끊지 않는다(LOG-604). */
    private boolean isKeptPeriod(int period) {
        return isLeadingNumber(period) || isBetweenNumbers(period) || isAbbreviation(period);
    }

    private boolean isLeadingNumber(int period) {
        return LEADING_NUMBER.matcher(paragraph)
            .region(0, offsets[period])
            .matches();
    }

    private boolean isBetweenNumbers(int period) {
        if (period == 0 || !Character.isDigit(codePoints[period - 1])) {
            return false;
        }

        int next = skipSpaces(period + 1);

        return next < codePoints.length && Character.isDigit(codePoints[next]);
    }

    private boolean isAbbreviation(int period) {
        int start = period;
        while (start > 0 && isAbbreviationPart(codePoints[start - 1])) {
            start--;
        }
        String word = paragraph.substring(offsets[start], offsets[period + 1]);

        return ABBREVIATIONS.contains(word) || INITIAL.matcher(word).matches();
    }

    private static boolean isAbbreviationPart(int codePoint) {
        return codePoint == PERIOD || (codePoint < 128 && Character.isLetter(codePoint));
    }

    private boolean isCloser(int index) {
        int codePoint = codePoints[index];
        if (codePoint == STRAIGHT_QUOTE) {
            return closingStraightQuotes[index];
        }

        return CLOSERS.indexOf(codePoint) >= 0;
    }

    /** 90자가 넘는 문장을 올림(글자 수 ÷ 90)개로 고르게 나눈다(LOG-605). 공백이 없는 문장은 나누지 않는다. */
    private List<Span> splitLongSentences(List<Span> sentences) {
        List<Span> result = new ArrayList<>();
        for (Span sentence : sentences) {
            if (sentence.length() <= MAX_SENTENCE_LENGTH || !hasSpace(sentence)) {
                result.add(sentence);
                continue;
            }

            int pieceCount = Math.ceilDiv(sentence.length(), MAX_SENTENCE_LENGTH);
            int pieceStart = sentence.start();
            for (int i = 1; i < pieceCount; i++) {
                int target = sentence.start() + sentence.length() * i / pieceCount;
                Span cut = findCut(pieceStart, sentence.end(), target);
                if (cut == null) {
                    continue;
                }
                addTrimmed(result, pieceStart, cut.start());
                pieceStart = cut.end();
            }
            addTrimmed(result, pieceStart, sentence.end());
        }

        return result;
    }

    private boolean hasSpace(Span sentence) {
        for (int i = sentence.start(); i < sentence.end(); i++) {
            if (isSpace(codePoints[i])) {
                return true;
            }
        }

        return false;
    }

    /**
     * 자를 자리에서 20자 안의 가장 가까운 쉼표 뒤, 없으면 가장 가까운 공백. 돌려주는 자리의 시작은 앞 조각의 끝, 끝은 뒤 조각의 시작이다. 둘 다 없으면 null이다. 쉼표의 거리는 쉼표
     * 뒤의 자리부터 센다. 숫자 안의 쉼표에서는 자르지 않는다.
     */
    private Span findCut(int pieceStart, int end, int target) {
        for (int distance = 0; distance <= MAX_COMMA_DISTANCE; distance++) {
            for (int cut : new int[]{target - distance, target + distance}) {
                if (cut > pieceStart && cut < end && codePoints[cut - 1] == COMMA && !isBetweenDigits(cut - 1)) {
                    return new Span(cut, cut);
                }
            }
        }

        int maxDistance = Math.max(target - pieceStart, end - target);
        for (int distance = 0; distance <= maxDistance; distance++) {
            for (int space : new int[]{target - distance, target + distance}) {
                if (space > pieceStart && space < end && isSpace(codePoints[space])) {
                    return new Span(space, space + 1);
                }
            }
        }

        return null;
    }

    private boolean isBetweenDigits(int comma) {
        return comma > 0
            && comma + 1 < codePoints.length
            && Character.isDigit(codePoints[comma - 1])
            && Character.isDigit(codePoints[comma + 1]);
    }

    /**
     * 글자와 숫자가 4자보다 적은 문장을 다음 문장과 합친다. 다음 문장이 없거나 합치면 90자를 넘으면 앞 문장과 합치고, 앞과도 합칠 수 없으면 그대로 둔다(LOG-606). 합친 문장은 두 문장 사이의
     * 글도 갖는다.
     */
    private List<Span> mergeShortSentences(List<Span> sentences) {
        List<Span> result = new ArrayList<>(sentences);
        int i = 0;
        while (i < result.size()) {
            Span sentence = result.get(i);
            if (result.size() == 1 || countLetters(sentence) >= MIN_LETTER_COUNT) {
                i++;
                continue;
            }

            if (i + 1 < result.size()) {
                Span withNext = new Span(sentence.start(), result.get(i + 1).end());
                if (withNext.length() <= MAX_SENTENCE_LENGTH) {
                    result.set(i, withNext);
                    result.remove(i + 1);
                    continue;
                }
            }
            if (i > 0) {
                Span withPrevious = new Span(result.get(i - 1).start(), sentence.end());
                if (withPrevious.length() <= MAX_SENTENCE_LENGTH) {
                    result.set(i - 1, withPrevious);
                    result.remove(i);
                    continue;
                }
            }
            i++;
        }

        return result;
    }

    private int countLetters(Span sentence) {
        int count = 0;
        for (int i = sentence.start(); i < sentence.end(); i++) {
            if (Character.isLetterOrDigit(codePoints[i])) {
                count++;
            }
        }

        return count;
    }

    private void addTrimmed(List<Span> sentences, int start, int end) {
        int trimmedStart = start;
        int trimmedEnd = end;
        while (trimmedStart < trimmedEnd && isSpace(codePoints[trimmedStart])) {
            trimmedStart++;
        }
        while (trimmedEnd > trimmedStart && isSpace(codePoints[trimmedEnd - 1])) {
            trimmedEnd--;
        }
        if (trimmedStart < trimmedEnd) {
            sentences.add(new Span(trimmedStart, trimmedEnd));
        }
    }

    private String textOf(Span span) {
        return paragraph.substring(offsets[span.start()], offsets[span.end()]);
    }

    private static boolean isEndMark(int codePoint) {
        return END_MARKS.indexOf(codePoint) >= 0;
    }

    private static boolean isHangul(int codePoint) {
        return Character.UnicodeScript.of(codePoint) == Character.UnicodeScript.HANGUL;
    }

    private static boolean isSpace(int codePoint) {
        return Character.isWhitespace(codePoint);
    }

    /** 문단에서 문장이 차지하는 자리. 시작은 포함하고 끝은 포함하지 않는다. */
    private record Span(
        int start,
        int end
    ) {

        int length() {
            return end - start;
        }

    }

}
