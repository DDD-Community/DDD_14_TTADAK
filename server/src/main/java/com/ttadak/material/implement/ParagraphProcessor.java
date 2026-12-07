package com.ttadak.material.implement;

import com.ttadak.material.domain.Paragraph;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * txt의 정리한 글을 문단으로 나눈다. 줄 하나가 문단 하나다.
 */
@Component
public class ParagraphProcessor {

    // 긴 문단: 1,500자를 넘으면 문장 끝에서 나눔 (LOG-408 긴 문단)
    private static final int MAX_PARAGRAPH_LENGTH = 1_500;
    private static final Pattern SENTENCE_END = Pattern.compile("[.!?](?= )");
    // 목록: 글머리 기호나 번호 뒤에 공백 (LOG-402 목록)
    private static final Pattern BULLET = Pattern.compile("^[-•○●◦▪■□◆◇▶▷*·] ");
    private static final Pattern NUMBER = Pattern.compile("^(\\d+[.)]|\\(\\d+\\)|[①-⑳]|[가나다라마바사아자차카타파하][.)]) ");
    // 한글·영문·숫자·한자 (LOG-407 빈 문단)
    private static final Pattern CONTENT_CHARACTER = Pattern.compile("[가-힣ㄱ-ㅎㅏ-ㅣA-Za-z0-9\\p{IsHan}]");

    public List<Paragraph> process(String text) {
        return text.lines()
            .flatMap(line -> splitLong(line).stream())
            .filter(this::hasContent)
            .map(this::toParagraph)
            .toList();
    }

    /**
     * 긴 문단을 문장 끝에서 나눈다. 조각 수는 최대 글자 수로 나눈 값을 올림한 것이고, 나누는 자리는 고르게 나눈 위치에 가장 가까운 문장 끝이다.
     */
    private List<String> splitLong(String paragraphText) {
        int length = paragraphText.length();
        int pieces = (length + MAX_PARAGRAPH_LENGTH - 1) / MAX_PARAGRAPH_LENGTH;
        if (pieces <= 1) {
            return List.of(paragraphText);
        }
        List<Integer> sentenceEnds = findSentenceEnds(paragraphText);
        List<String> result = new ArrayList<>();
        int start = 0;
        for (int piece = 1; piece < pieces; piece++) {
            int target = length * piece / pieces;
            int previousStart = start;
            Integer cut = sentenceEnds.stream()
                .filter(end -> end > previousStart)
                .min(Comparator.comparingInt(end -> Math.abs(end - target)))
                .orElse(null);
            if (cut == null) {
                break;
            }
            result.add(paragraphText.substring(start, cut).strip());
            start = cut;
        }
        result.add(paragraphText.substring(start).strip());
        return result;
    }

    private List<Integer> findSentenceEnds(String paragraphText) {
        List<Integer> ends = new ArrayList<>();
        Matcher matcher = SENTENCE_END.matcher(paragraphText);
        while (matcher.find()) {
            ends.add(matcher.end());
        }
        return ends;
    }

    private boolean hasContent(String paragraphText) {
        return CONTENT_CHARACTER.matcher(paragraphText).find();
    }

    private Paragraph toParagraph(String paragraphText) {
        if (BULLET.matcher(paragraphText).lookingAt()) {
            return Paragraph.list(BULLET.matcher(paragraphText).replaceFirst(""));
        }
        if (NUMBER.matcher(paragraphText).lookingAt()) {
            return Paragraph.list(paragraphText);
        }
        return Paragraph.body(paragraphText);
    }

}
