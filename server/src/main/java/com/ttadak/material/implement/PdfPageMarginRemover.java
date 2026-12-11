package com.ttadak.material.implement;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * 쪽들의 줄에서 머리말·꼬리말과 쪽 번호를 지운다.
 * <ul>
 * <li>후보는 쪽마다 위치로 맨 위 2줄과 맨 아래 2줄이다.
 * <li>후보가 쪽 번호 꼴이면 그 쪽에서 지운다.
 * <li>3쪽 이상이면 숫자를 {@code #}으로 바꿔 후보를 견준다. 같은 줄이 3쪽 이상이고 전체 쪽의 50% 이상에 있으면 모든 쪽에서 지운다. 쪽 번호 꼴은 견주지 않는다.
 * </ul>
 */
@Component
class PdfPageMarginRemover {

    private static final int CANDIDATES_AT_EACH_END = 2;
    private static final int MIN_REPEATED_PAGES = 3;
    private static final int MIN_REPEATED_PERCENT = 50;
    // 3, - 3 -, (3), [3], 3 / 18, p. 3, page 3, 3쪽
    private static final Pattern PAGE_NUMBER = Pattern.compile(
        "-\\s*\\d+\\s*-|\\(\\d+\\)|\\[\\d+]|\\d+\\s*/\\s*\\d+|(?:p\\.|page)\\s*\\d+|\\d+\\s*쪽|\\d+",
        Pattern.CASE_INSENSITIVE
    );
    private static final Pattern NUMBER = Pattern.compile("\\d+");

    List<PdfPage> remove(List<PdfPage> pages) {
        Set<String> repeated = repeatedCandidates(pages);
        List<PdfPage> removed = new ArrayList<>();
        for (PdfPage page : pages) {
            Set<PdfLine> candidates = candidates(page);
            List<PdfLine> lines = page.lines()
                .stream()
                .filter(line -> !(candidates.contains(line) && isPageNumber(line)))
                .filter(line -> !repeated.contains(withoutNumbers(line)))
                .toList();
            removed.add(page.withLines(lines));
        }
        return removed;
    }

    /** 2쪽 이하이면 비교할 쪽이 모자라 반복 줄을 찾지 않는다. */
    private Set<String> repeatedCandidates(List<PdfPage> pages) {
        if (pages.size() < MIN_REPEATED_PAGES) {
            return Set.of();
        }
        Map<String, Integer> pageCounts = new HashMap<>();
        for (PdfPage page : pages) {
            Set<String> keys = new HashSet<>();
            // 쪽 번호 꼴을 반복 줄로 보면, 본문에서 숫자만 있는 줄(표의 값, 보기 번호)까지 지워진다
            candidates(page).stream()
                .filter(line -> !isPageNumber(line))
                .forEach(line -> keys.add(withoutNumbers(line)));
            keys.forEach(key -> pageCounts.merge(key, 1, Integer::sum));
        }
        Set<String> repeated = new HashSet<>();
        pageCounts.forEach((key, count) -> {
            if (count >= MIN_REPEATED_PAGES && count * 100 >= pages.size() * MIN_REPEATED_PERCENT) {
                repeated.add(key);
            }
        });
        return repeated;
    }

    /** 위치로 맨 위 2줄과 맨 아래 2줄이다. 줄이 4줄 이하이면 모든 줄이 후보다. */
    private Set<PdfLine> candidates(PdfPage page) {
        List<PdfLine> byPosition = page.lines().stream().sorted(Comparator.comparingDouble(PdfLine::y)).toList();
        int count = byPosition.size();
        Set<PdfLine> candidates = new LinkedHashSet<>(byPosition.subList(0, Math.min(CANDIDATES_AT_EACH_END, count)));
        candidates.addAll(byPosition.subList(Math.max(0, count - CANDIDATES_AT_EACH_END), count));
        return candidates;
    }

    private boolean isPageNumber(PdfLine line) {
        return PAGE_NUMBER.matcher(line.text().strip()).matches();
    }

    private String withoutNumbers(PdfLine line) {
        return NUMBER.matcher(line.text().strip()).replaceAll("#");
    }

}
