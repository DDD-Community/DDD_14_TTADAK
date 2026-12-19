package com.ttadak.section.domain;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/** 원문의 앞부분. AI가 빠뜨리거나 다르게 옮긴 줄을 글의 맨 앞에 되돌린다. 줄은 글자와 숫자만 견준다. */
record SourceOpening(
    List<Line> lines
) {

    private static final int MAX_LINE_NUMBER = 10;
    private static final String FRONT_MATTER_FENCE = "---";
    private static final Pattern TABLE_DELIMITER = Pattern.compile("[|:\\- \\t]+");

    static SourceOpening of(String sourceText) {
        List<String> sourceLines = sourceText.strip().lines().toList();
        List<String> bodyLines = sourceLines.subList(frontMatterLineCount(sourceLines), sourceLines.size());
        Set<Integer> tableLines = tableLineIndexes(bodyLines);
        List<Line> lines = IntStream.range(0, bodyLines.size())
            .mapToObj(index -> Line.of(bodyLines.get(index), tableLines.contains(index)))
            .filter(Line::hasLetters)
            .limit(MAX_LINE_NUMBER)
            .toList();

        return new SourceOpening(lines);
    }

    /**
     * 글이 원문의 앞에서 10번째 줄까지의 어느 줄부터 시작하면, 그 앞의 줄을 글의 맨 앞에 넣어 돌려준다. 그 줄의 앞에 다르게 옮긴 글이 있으면 원문의 줄로 바꾼다. 다르게 옮긴 글의 글자와 숫자가
     * 되돌릴 줄보다 많으면 바꾸지 않는다. 지울 마크다운 문법이나 HTML 태그가 있는 줄은 되돌리지 않는다. 원문의 줄을 그대로 옮기거나 끊긴 줄을 이어 옮긴 글은 지우지 않는다.
     */
    String restore(String content) {
        String contentLetters = lettersAndDigits(content);
        if (startsWithFirstLine(contentLetters)) {
            return content;
        }
        List<String> contentLines = content.lines().toList();
        Optional<Resume> resume = findCopiedLine(contentLines)
            .or(() -> findResume(contentLines, contentLetters));
        if (resume.isEmpty() || losesMarkedLine(contentLines, resume.get())) {
            return content;
        }
        String restored = lines.subList(0, resume.get().lineIndex())
            .stream()
            .filter(Line::isRestorable)
            .map(Line::text)
            .collect(Collectors.joining("\n"));
        if (restored.isEmpty()) {
            return content;
        }
        List<String> remainingLines = contentLines.subList(resume.get().contentLineIndex(), contentLines.size());

        return restored + "\n" + String.join("\n", remainingLines);
    }

    private boolean startsWithFirstLine(String contentLetters) {
        return lines.stream()
            .filter(Line::isShown)
            .findFirst()
            .map(line -> contentLetters.startsWith(line.letters()))
            .orElse(true);
    }

    /**
     * 글에서 원문의 줄을 그대로 옮긴 첫 줄. 지우면 다시 만들 수 없는 것만 본다. 문법을 지우고 옮긴 줄은 원문에서 되돌리지 않고, 끊긴 줄을 이어 옮긴 글은 원문의 줄로 되돌리면 다시 끊긴다.
     */
    private Optional<Resume> findCopiedLine(List<String> contentLines) {
        int skippedCount = 0;
        for (int contentLineIndex = 0; contentLineIndex < contentLines.size(); contentLineIndex++) {
            String contentLine = lettersAndDigits(contentLines.get(contentLineIndex));
            int restorableCount = 0;
            for (int lineIndex = 0; lineIndex < lines.size(); lineIndex++) {
                if (skippedCount <= restorableCount && isCopiedFrom(contentLine, lineIndex)) {
                    return Optional.of(new Resume(contentLineIndex, lineIndex, contentLine.length()));
                }
                restorableCount += lines.get(lineIndex).restorableLength();
            }
            skippedCount += contentLine.length();
        }
        return Optional.empty();
    }

    /** 글의 줄이 문법을 지우고 옮긴 줄 하나이거나, 원문의 이어지는 줄 둘 이상을 이은 것이다. */
    private boolean isCopiedFrom(String contentLine, int from) {
        Line first = lines.get(from);
        if (!first.isShown() || !contentLine.startsWith(first.letters())) {
            return false;
        }
        if (contentLine.equals(first.letters())) {
            return !first.isRestorable();
        }
        StringBuilder joined = new StringBuilder(first.letters());
        for (int index = from + 1; index < lines.size() && joined.length() < contentLine.length(); index++) {
            joined.append(lines.get(index).letters());
        }
        return contentLine.contentEquals(joined);
    }

    /** 바꿀 글이 있고 그 앞에 되돌리지 않는 줄이 있으면, 바꿀 글이 그 줄을 옮긴 것인지 알 수 없어 지우지 않는다. */
    private boolean losesMarkedLine(List<String> contentLines, Resume resume) {
        boolean hasSkippedText = contentLines.subList(0, resume.contentLineIndex())
            .stream()
            .anyMatch(line -> !lettersAndDigits(line).isEmpty());
        boolean hasMarkedLine = lines.subList(0, resume.lineIndex())
            .stream()
            .anyMatch(line -> line.isShown() && !line.isRestorable());

        return hasSkippedText && hasMarkedLine;
    }

    /** 글이 원문의 줄과 다시 맞는 곳. 여러 곳이면 이어지는 글이 가장 길게 맞는 곳이다. */
    private Optional<Resume> findResume(List<String> contentLines, String contentLetters) {
        String sourceLetters = lines.stream()
            .map(Line::letters)
            .collect(Collectors.joining());
        Optional<Resume> longest = Optional.empty();
        int skippedCount = 0;
        for (int contentLineIndex = 0; contentLineIndex < contentLines.size(); contentLineIndex++) {
            int sourceOffset = 0;
            int restorableCount = 0;
            for (int lineIndex = 0; lineIndex < lines.size(); lineIndex++) {
                Line line = lines.get(lineIndex);
                if (line.isShown() && skippedCount <= restorableCount) {
                    int matchedLength = commonPrefixLength(contentLetters, skippedCount, sourceLetters, sourceOffset);
                    boolean isWholeLineMatched = matchedLength >= line.letters().length();
                    if (isWholeLineMatched && matchedLength > longest.map(Resume::matchedLength).orElse(0)) {
                        longest = Optional.of(new Resume(contentLineIndex, lineIndex, matchedLength));
                    }
                }
                sourceOffset += line.letters().length();
                restorableCount += line.restorableLength();
            }
            skippedCount += lettersAndDigits(contentLines.get(contentLineIndex)).length();
        }
        return longest;
    }

    /** 맨 앞의 설정({@code ---} 사이의 글)의 줄 수. 닫는 줄이 없으면 설정이 아니다. */
    private static int frontMatterLineCount(List<String> sourceLines) {
        if (sourceLines.isEmpty() || !sourceLines.getFirst().strip().equals(FRONT_MATTER_FENCE)) {
            return 0;
        }
        for (int index = 1; index < sourceLines.size(); index++) {
            if (sourceLines.get(index).strip().equals(FRONT_MATTER_FENCE)) {
                return index + 1;
            }
        }
        return 0;
    }

    /** 파이프 표의 줄. 구분 줄의 바로 앞줄부터 {@code |}가 없는 줄 앞까지다. */
    private static Set<Integer> tableLineIndexes(List<String> bodyLines) {
        Set<Integer> indexes = new HashSet<>();
        for (int index = 1; index < bodyLines.size() && indexes.size() < MAX_LINE_NUMBER; index++) {
            if (!isTableDelimiter(bodyLines.get(index)) || !bodyLines.get(index - 1).contains("|")) {
                continue;
            }
            indexes.add(index - 1);
            for (int row = index + 1; row < bodyLines.size() && bodyLines.get(row).contains("|"); row++) {
                indexes.add(row);
            }
        }
        return indexes;
    }

    private static boolean isTableDelimiter(String line) {
        return line.contains("|") && line.contains("-") && TABLE_DELIMITER.matcher(line).matches();
    }

    private static int commonPrefixLength(String first, int firstFrom, String second, int secondFrom) {
        int limit = Math.min(first.length() - firstFrom, second.length() - secondFrom);
        int length = 0;
        while (length < limit && first.charAt(firstFrom + length) == second.charAt(secondFrom + length)) {
            length++;
        }
        return length;
    }

    private static String lettersAndDigits(String text) {
        return text.codePoints()
            .filter(Character::isLetterOrDigit)
            .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
            .toString();
    }

    private record Resume(
        int contentLineIndex,
        int lineIndex,
        int matchedLength
    ) {

    }

    /** 원문의 한 줄. {@code letters}는 AI가 마크다운 문법을 지우고 옮겼을 때 남는 글자와 숫자다. */
    private record Line(
        String text,
        String letters,
        boolean isRestorable
    ) {

        private static final Pattern LEADING_MARK = Pattern.compile("#{1,6}[ \\t]+|[-*+][ \\t]+|>[ \\t]*");
        private static final Pattern BLOCK_MARK = Pattern.compile("^(?:```|~~~|:::)");
        // 원문의 한 줄은 10만 자까지 온다. 반복하는 글자에서 여는 기호를 빼, 닫히지 않는 기호가 이어져도 줄의 길이에 비례해 끝난다.
        private static final Pattern REMOVED = Pattern.compile(
            "!\\[[^\\[\\]]*\\](?:\\([^)\\[]*\\)|\\[[^\\[\\]]*\\])|<!--[^<]*-->|\\{#[^{}]*\\}"
                + "|^\\[[^\\[\\]]+\\]:[ \\t]*<?(?:https?:|mailto:|/|#).*$"
                + "|<(?:https?:|mailto:)[^<>\\s]*>"
                // 한 글자 태그의 대문자는 속성이 있을 때만 태그로 본다. {@code Comparable<A>} 같은 글은 태그가 아니다.
                + "|</?(?:[abiusp](?=[\\s/>])|[ABIUSP](?=\\s+[\\w-]+=)"
                + "|(?i:br|hr|em|strong|del|ins|mark|small|sub|sup|kbd|code|pre|span|div|font|center"
                + "|blockquote|details|summary|figure|figcaption|picture|source|section|article|header|footer|nav|aside"
                + "|img|video|iframe|h[1-6]|ul|ol|li|dl|dt|dd|table|thead|tbody|tr|th|td)(?=[\\s/>]))[^<>]*>"
        );
        private static final Pattern LINK = Pattern.compile(
            "\\[([^\\[\\]]*)\\]\\([^)\\[]*\\)|(?<![\\p{L}\\p{N}_\\]])\\[([^\\[\\]]*)\\]\\[[^\\[\\]]*\\]"
        );
        private static final Pattern KEPT_TEXT_MARK = Pattern
            .compile("\\*\\*|__(?=\\S)|~~|`|\\*[^*\\s][^*]*\\*|(?<![\\p{L}\\p{N}])_(?=\\S)[^_]+_|^\\|");

        static Line of(String sourceLine, boolean isTableLine) {
            String text = withoutLeadingMarks(sourceLine.strip());
            if (BLOCK_MARK.matcher(text).find()) {
                return new Line(text, "", false);
            }
            String withoutRemoved = REMOVED.matcher(text).replaceAll("");
            String shown = LINK.matcher(withoutRemoved).replaceAll("$1$2");
            boolean isRestorable = !isTableLine && shown.equals(text) && !text.contains("<!--")
                && !KEPT_TEXT_MARK.matcher(text).find();

            return new Line(text, lettersAndDigits(shown), isRestorable);
        }

        /** 줄 맨 앞의 표시를 하나씩 지운다. 정규식 하나로 반복하면 표시가 수천 개일 때 스택이 넘친다. */
        private static String withoutLeadingMarks(String line) {
            Matcher matcher = LEADING_MARK.matcher(line);
            int start = 0;
            while (matcher.region(start, line.length()).lookingAt()) {
                start = matcher.end();
            }
            return line.substring(start);
        }

        int restorableLength() {
            return isRestorable ? letters.length() : 0;
        }

        /** 글자나 숫자가 있는 줄이다. AI가 줄째 지우는 줄도 센다. */
        boolean hasLetters() {
            return !lettersAndDigits(text).isEmpty();
        }

        /** AI가 옮긴 글에 남는 줄이다. */
        boolean isShown() {
            return !letters.isEmpty();
        }

    }

}
