package com.ttadak.material.implement;

import com.ttadak.material.domain.Paragraph;
import com.ttadak.material.domain.ParagraphKind;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * 파일 하나의 문단에서 제목을 알아본다.
 */
@Component
public class HeadingDetector {

    // 번호 꼴 제목은 30자 이하 (LOG-404 번호 꼴 제목)
    private static final int MAX_NUMBERED_HEADING_LENGTH = 30;
    private static final Pattern END_MARK = Pattern.compile("[.!?。]$");
    // 약한 제목: 20자 이하, 다음 문단이 40자 넘는 본문이면 3단계 (LOG-406 약한 제목)
    private static final int MAX_WEAK_HEADING_LENGTH = 20;
    private static final int MIN_BODY_LENGTH_AFTER_WEAK_HEADING = 40;
    private static final int WEAK_HEADING_LEVEL = 3;

    public List<Paragraph> detect(List<Paragraph> paragraphs) {
        List<Paragraph> numbered = detectNumbered(paragraphs);
        boolean hasHeading = numbered.stream().anyMatch(paragraph -> paragraph.kind() == ParagraphKind.HEADING);
        if (hasHeading) {
            return numbered;
        }
        return detectWeak(numbered);
    }

    /**
     * 제목을 하나도 못 찾은 파일에서만 쓴다. 제목이 있는 파일에서 쓰면 짧은 본문 줄까지 제목으로 잡는다 (LOG-406 약한 제목).
     */
    private List<Paragraph> detectWeak(List<Paragraph> paragraphs) {
        List<Paragraph> result = new ArrayList<>(paragraphs.size());
        for (int i = 0; i < paragraphs.size(); i++) {
            Paragraph paragraph = paragraphs.get(i);
            Paragraph next = i < paragraphs.size() - 1 ? paragraphs.get(i + 1) : null;
            if (isWeakHeading(paragraph, next)) {
                result.add(Paragraph.heading(WEAK_HEADING_LEVEL, paragraph.text()));
            } else {
                result.add(paragraph);
            }
        }
        return result;
    }

    private boolean isWeakHeading(Paragraph paragraph, Paragraph next) {
        return paragraph.kind() == ParagraphKind.BODY
            && paragraph.text().length() <= MAX_WEAK_HEADING_LENGTH
            && !END_MARK.matcher(paragraph.text()).find()
            && next != null
            && next.kind() == ParagraphKind.BODY
            && next.text().length() > MIN_BODY_LENGTH_AFTER_WEAK_HEADING;
    }

    private List<Paragraph> detectNumbered(List<Paragraph> paragraphs) {
        List<Paragraph> result = new ArrayList<>(paragraphs.size());
        for (int i = 0; i < paragraphs.size(); i++) {
            Paragraph paragraph = paragraphs.get(i);
            Optional<NumberedForm> form = findNumberedForm(paragraph);
            if (form.isPresent() && isHeadingShape(paragraph) && !hasSameFormNextTo(paragraphs, i, form.get())) {
                result.add(Paragraph.heading(form.get().level(), paragraph.text()));
            } else {
                result.add(paragraph);
            }
        }
        return result;
    }

    private boolean isHeadingShape(Paragraph paragraph) {
        String text = paragraph.text();
        return text.length() <= MAX_NUMBERED_HEADING_LENGTH && !END_MARK.matcher(text).find();
    }

    /**
     * 바로 앞이나 뒤 문단이 같은 꼴이면 본문 없이 이어지는 개조식 목록이다.
     */
    private boolean hasSameFormNextTo(List<Paragraph> paragraphs, int index, NumberedForm form) {
        boolean previous = index > 0 && form.matches(paragraphs.get(index - 1).text());
        boolean next = index < paragraphs.size() - 1 && form.matches(paragraphs.get(index + 1).text());
        return previous || next;
    }

    private Optional<NumberedForm> findNumberedForm(Paragraph paragraph) {
        return NumberedForm.FORMS.stream()
            .filter(form -> form.matches(paragraph.text()))
            .findFirst();
    }

    /**
     * 번호 꼴 제목의 꼴과 단계 (LOG-404 번호 꼴 제목).
     */
    private record NumberedForm(
        Pattern pattern,
        int level
    ) {

        private static final String END_OF_NUMBER = "(?= |$)";

        private static final List<NumberedForm> FORMS = List.of(
            of("제\\d+장", 1),
            of("\\d+장", 1),
            of("\\d+주차", 1),
            of("\\d+강", 1),
            of("(?i)chapter \\d+", 1),
            of("(?i)unit \\d+", 1),
            of("[ⅠⅡⅢⅣⅤⅥⅦⅧⅨⅩⅪⅫ]+\\.", 1),
            of("제\\d+절", 2),
            of("\\d+절", 2),
            of("\\d+\\.", 2),
            of("\\d+\\.\\d+", 3),
            of("\\d+-\\d+", 3),
            of("\\d+\\)", 3),
            of("\\(\\d+\\)", 3),
            of("[가나다라마바사아자차카타파하]\\.", 3),
            of("[가나다라마바사아자차카타파하]\\)", 3)
        );

        private static NumberedForm of(String regex, int level) {
            return new NumberedForm(Pattern.compile("^" + regex + END_OF_NUMBER), level);
        }

        boolean matches(String text) {
            return pattern.matcher(text).lookingAt();
        }

    }

}
