package com.ttadak.material.implement;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFNumbering;
import org.apache.poi.xwpf.usermodel.XWPFStyle;
import org.apache.poi.xwpf.usermodel.XWPFStyles;
import org.w3c.dom.Node;

/**
 * 문서 하나의 번호 정의와 스타일을 읽고, 문단을 문서 안의 순서대로 받아 Word 화면에 보이는 자동 번호의 글자를 만든다. 목록(`num`)마다, 단계마다
 * 따로 센다. 번호 글자 하나가 100자를 넘으면 {@code CONTENT_TOO_LARGE}의 {@link UnextractableFileException}을 던진다. 다시 세기
 * 단계(`lvlRestart`), 법률 번호(`isLgl`), 숨긴 번호, 번호 정의 하나를 가리키는 목록 여럿을 이어서 세기는 다루지 않는다.
 */
final class DocxNumbering {

    private static final int LEVEL_COUNT = 9;
    private static final Pattern LEVEL_PLACEHOLDER = Pattern.compile("%([1-9])");
    // 동그라미 숫자 같은 둘러싼 숫자는 유니코드에 20까지 있다. 그 뒤는 숫자로 붙인다 (55 AC-8, 2026-12-09 사용자 결정)
    private static final int MAX_ENCLOSED = 20;
    private static final String GANADA = "가나다라마바사아자차카타파하";
    private static final String CHOSUNG = "ㄱㄴㄷㄹㅁㅂㅅㅇㅈㅊㅋㅌㅍㅎ";
    private static final int[] ROMAN_VALUES = {1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
    private static final String[] ROMAN_SYMBOLS = {"M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV",
        "I"};
    private static final int MAX_ROMAN = 3999;
    // 번호 글자 하나의 코드 포인트 수의 상한 (288 AC-2, 2026-12-18 사용자 결정)
    private static final int MAX_LABEL_LENGTH = 100;

    // 문단마다 정의를 훑으면 정의 수와 문단 수의 곱만큼 걸려, 번호 정의와 스타일은 번호로 찾게 두고 한 번만 읽는다
    private final Map<Integer, Node> nums = new HashMap<>();
    private final Map<Integer, Node> abstractNums = new HashMap<>();
    private final Map<String, Node> styleNodes = new HashMap<>();
    private final Map<Integer, Map<Integer, Level>> abstractLevels = new HashMap<>();
    private final Map<Integer, Map<Integer, Level>> numLevels = new HashMap<>();
    // 스타일마다 그 스타일과 물려받은 스타일이 정하는 번호 속성. 속성이 없으면 키가 없다
    private final Map<String, Map<String, String>> styleProperties = new HashMap<>();
    // 목록마다 단계별로 센 수. 아직 나오지 않은 단계는 키가 없다
    private final Map<String, Map<Integer, Integer>> counts = new HashMap<>();

    DocxNumbering(XWPFDocument document) {
        indexNumbering(document.getNumbering());
        indexStyles(document.getStyles());
    }

    /**
     * 문단에 걸린 번호를 세고, 그 번호의 글자를 돌려준다. 번호는 문단에 걸렸거나, 문단의 스타일이나 그 스타일이 물려받은 스타일에 걸렸다. 번호가 없거나 글머리 기호나 모양 없는
     * 번호이면 빈 글이다. 윗단계의 문단이 나오면 아래 단계는 시작 번호부터 다시 센다. 번호 정의의 값이 숫자가 아니거나 단계가 범위 밖이면 번호가 없는 것으로 본다(2026-12-09
     * 사용자 결정).
     */
    String next(Node paragraph) {
        Map<String, String> properties = numberingProperties(paragraph);
        String numId = properties.getOrDefault("numId", "");
        Map<Integer, Level> levels = levels(numId);
        Optional<Integer> ilvl = Optional.ofNullable(properties.get("ilvl"))
            .map(DocxNumbering::levelIndex)
            .orElse(Optional.of(0));
        if (ilvl.isEmpty() || !levels.containsKey(ilvl.get())) {
            return "";
        }

        int level = ilvl.get();
        Map<Integer, Integer> count = counts.computeIfAbsent(numId, id -> new HashMap<>());
        count.merge(level, levels.get(level).start(), (counted, start) -> counted + 1);
        count.keySet().removeIf(index -> index > level);
        return label(levels, level, count);
    }

    // POI의 getNum, getAbstractNum과 XmlBeans의 getVal()은 정의 하나의 번호라도 숫자가 아니면 예외를 던져, 번호를 글로 읽어 찾는다
    private void indexNumbering(XWPFNumbering numbering) {
        if (numbering == null) {
            return;
        }
        numbering.getNums().forEach(num -> index(nums, num.getCTNum().getDomNode(), "numId"));
        numbering.getAbstractNums()
            .forEach(
                abstractNum -> index(abstractNums, abstractNum.getCTAbstractNum().getDomNode(), "abstractNumId")
            );
    }

    /** 번호가 같은 정의가 여럿이면 첫 정의를 쓴다. 번호가 숫자가 아닌 정의는 건너뛴다. */
    private static void index(Map<Integer, Node> definitions, Node definition, String idAttribute) {
        WordXml.attribute(definition, idAttribute)
            .flatMap(DocxNumbering::number)
            .ifPresent(id -> definitions.putIfAbsent(id, definition));
    }

    private void indexStyles(XWPFStyles styles) {
        if (styles == null) {
            return;
        }
        for (XWPFStyle style : styles.getStyles()) {
            if (style.getStyleId() != null) {
                styleNodes.putIfAbsent(style.getStyleId(), style.getCTStyle().getDomNode());
            }
        }
    }

    /** 문단의 번호 속성(`numId`, `ilvl`). 문단에 걸린 값이 스타일과 물려받은 스타일의 값보다 먼저다. */
    private Map<String, String> numberingProperties(Node paragraph) {
        Optional<String> styleId = WordXml.child(paragraph, "pPr")
            .flatMap(pPr -> WordXml.childValue(pPr, "pStyle"));
        Map<String, String> inherited = styleId.map(this::styleProperties).orElse(Map.of());
        return overlaid(ownProperties(paragraph), inherited);
    }

    /** 스타일과 그 스타일이 물려받은 스타일의 번호 속성. 가까운 스타일의 값이 먼저다. */
    private Map<String, String> styleProperties(String styleId) {
        List<String> path = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        Optional<String> next = Optional.of(styleId);
        while (next.isPresent() && !styleProperties.containsKey(next.get()) && styleNodes.containsKey(next.get())
            && visited.add(next.get())) {
            path.add(next.get());
            next = WordXml.childValue(styleNodes.get(next.get()), "basedOn");
        }

        Map<String, String> inherited = next.map(styleProperties::get).orElse(Map.of());
        int cycleStart = next.map(path::indexOf).orElse(-1);
        if (cycleStart >= 0) {
            // 서로 물려받는 스타일은 한 바퀴를 먼저 모아, 어느 스타일도 자기 값부터 한 바퀴의 값을 갖게 한다
            for (int i = path.size() - 1; i >= cycleStart; i--) {
                inherited = overlaid(ownProperties(styleNodes.get(path.get(i))), inherited);
            }
        }
        for (int i = path.size() - 1; i >= 0; i--) {
            inherited = overlaid(ownProperties(styleNodes.get(path.get(i))), inherited);
            styleProperties.put(path.get(i), inherited);
        }
        return styleProperties.getOrDefault(styleId, Map.of());
    }

    /** 문단이나 스타일에 바로 걸린 번호 속성(`w:pPr/w:numPr`) */
    private static Map<String, String> ownProperties(Node owner) {
        Map<String, String> properties = new HashMap<>();
        Optional<Node> numPr = WordXml.child(owner, "pPr").flatMap(pPr -> WordXml.child(pPr, "numPr"));
        if (numPr.isPresent()) {
            for (String name : List.of("numId", "ilvl")) {
                WordXml.childValue(numPr.get(), name).ifPresent(value -> properties.put(name, value));
            }
        }
        return properties;
    }

    private static Map<String, String> overlaid(Map<String, String> own, Map<String, String> inherited) {
        if (own.isEmpty()) {
            return inherited;
        }
        Map<String, String> merged = new HashMap<>(inherited);
        merged.putAll(own);
        return merged;
    }

    /** 목록의 단계별 정의. 정의가 없는 단계는 키가 없다. */
    private Map<Integer, Level> levels(String numId) {
        // 글이 아니라 수로 기억한다. `1`, `01`처럼 다르게 적은 문단마다 정의를 다시 읽지 않는다
        Optional<Integer> id = number(numId).filter(value -> value != 0);
        if (id.isEmpty()) {
            return Map.of();
        }
        return numLevels.computeIfAbsent(id.get(), this::readLevels);
    }

    /** 목록이 단계를 바꿔 정의(`w:lvlOverride`)했으면 그것을 쓴다. numId 0은 번호를 뗀 문단이다. */
    private Map<Integer, Level> readLevels(int numId) {
        Optional<Node> num = Optional.ofNullable(nums.get(numId));
        Optional<Integer> abstractNumId = num.flatMap(node -> WordXml.childValue(node, "abstractNumId"))
            .flatMap(DocxNumbering::number)
            .filter(abstractNums::containsKey);
        if (num.isEmpty() || abstractNumId.isEmpty()) {
            return Map.of();
        }

        Map<Integer, Level> levels = new HashMap<>(
            abstractLevels.computeIfAbsent(abstractNumId.get(), this::readAbstractLevels)
        );
        for (Node override : WordXml.children(num.get(), "lvlOverride")) {
            WordXml.child(override, "lvl").ifPresent(lvl -> putLevel(levels, lvl));
            Optional<Integer> ilvl = ilvlAttribute(override);
            Optional<String> startOverride = WordXml.childValue(override, "startOverride");
            if (ilvl.isPresent() && startOverride.isPresent() && levels.containsKey(ilvl.get())) {
                overrideStart(levels, ilvl.get(), startOverride.get());
            }
        }
        return levels;
    }

    private Map<Integer, Level> readAbstractLevels(int abstractNumId) {
        Map<Integer, Level> levels = new HashMap<>();
        for (Node lvl : WordXml.children(abstractNums.get(abstractNumId), "lvl")) {
            putLevel(levels, lvl);
        }
        return levels;
    }

    /** 시작 번호를 바꾼다. 바꾼 시작 번호가 깨졌으면 그 단계의 정의를 빼, 그 단계의 문단은 번호가 없다. */
    private static void overrideStart(Map<Integer, Level> levels, int level, String startOverride) {
        Optional<Integer> start = number(startOverride);
        if (start.isEmpty()) {
            levels.remove(level);
            return;
        }
        levels.put(level, levels.get(level).startingAt(start.get()));
    }

    /** 단계나 시작 번호가 깨진 정의는 넣지 않아, 그 단계의 문단은 번호가 없다. */
    private void putLevel(Map<Integer, Level> levels, Node lvl) {
        Optional<Integer> ilvl = ilvlAttribute(lvl);
        Optional<Integer> start = WordXml.childValue(lvl, "start").map(DocxNumbering::number).orElse(Optional.of(0));
        if (ilvl.isEmpty() || start.isEmpty()) {
            return;
        }
        levels.put(
            ilvl.get(),
            new Level(
                start.get(),
                WordXml.childValue(lvl, "numFmt").orElse("decimal"),
                WordXml.childValue(lvl, "lvlText").orElse("")
            )
        );
    }

    private static Optional<Integer> ilvlAttribute(Node node) {
        return WordXml.attribute(node, "ilvl").map(DocxNumbering::levelIndex).orElse(Optional.of(0));
    }

    /** 단계는 0부터 8까지다. */
    private static Optional<Integer> levelIndex(String value) {
        return number(value).filter(level -> level >= 0 && level < LEVEL_COUNT);
    }

    private static Optional<Integer> number(String value) {
        try {
            return Optional.of(Integer.parseInt(value));
        } catch (NumberFormatException ex) {
            return Optional.empty();
        }
    }

    /** 번호 정의의 모양(`w:lvlText`)의 `%1`~`%9`에 각 단계의 수를 그 단계의 형식으로 넣는다. 예: `%1.%2` → `1.2` */
    private String label(Map<Integer, Level> levels, int level, Map<Integer, Integer> count) {
        String numFmt = levels.get(level).numFmt();
        if ("bullet".equals(numFmt) || "none".equals(numFmt)) {
            return "";
        }
        Matcher matcher = LEVEL_PLACEHOLDER.matcher(levels.get(level).lvlText());
        StringBuilder label = new StringBuilder();
        while (matcher.find()) {
            int index = Integer.parseInt(matcher.group(1)) - 1;
            // 정의가 없는 단계는 지금 단계의 형식을, 아직 세지 않은 단계는 시작 번호를 쓴다
            Level placeholderLevel = levels.getOrDefault(index, levels.get(level));
            int number = count.getOrDefault(index, placeholderLevel.start());
            matcher.appendReplacement(label, Matcher.quoteReplacement(format(placeholderLevel.numFmt(), number)));
            // 자리마다 확인한다. 다 만든 뒤에 확인하면 자리가 많은 모양이 힙을 먼저 바닥낸다
            validateLabelLength(label.codePointCount(0, label.length()));
        }
        matcher.appendTail(label);
        validateLabelLength(label.codePointCount(0, label.length()));
        return label.toString().strip();
    }

    private static void validateLabelLength(int length) {
        if (length > MAX_LABEL_LENGTH) {
            throw UnextractableFileException.contentTooLarge("번호 글자의 길이 초과");
        }
    }

    /** 수를 번호 형식의 모양으로 바꾼다. 다루지 않는 형식과 모양이 없는 수는 숫자다 (55 AC-8, 2026-12-09 사용자 결정). */
    private static String format(String numFmt, int number) {
        return switch (numFmt) {
            case "decimalZero" -> number < 10 ? "0" + number : String.valueOf(number);
            case "lowerLetter" -> letter(number).orElse(String.valueOf(number));
            case "upperLetter" -> letter(number).map(String::toUpperCase).orElse(String.valueOf(number));
            case "lowerRoman" -> roman(number).map(String::toLowerCase).orElse(String.valueOf(number));
            case "upperRoman" -> roman(number).orElse(String.valueOf(number));
            case "ganada" -> cycle(GANADA, number).orElse(String.valueOf(number));
            case "chosung" -> cycle(CHOSUNG, number).orElse(String.valueOf(number));
            case "decimalEnclosedCircle" -> enclosed('①', number);
            case "decimalEnclosedParen" -> enclosed('⑴', number);
            case "decimalEnclosedFullstop" -> enclosed('⒈', number);
            case "decimalFullWidth" -> fullWidth(number);
            default -> String.valueOf(number);
        };
    }

    /** Word처럼 26을 넘으면 같은 글자를 겹쳐 쓴다. 예: 27 → aa */
    private static Optional<String> letter(int number) {
        if (number < 1) {
            return Optional.empty();
        }
        char letter = (char) ('a' + (number - 1) % 26);
        int repeat = (number - 1) / 26 + 1;
        // 시작 번호가 크면 겹쳐 쓴 글자만으로 힙이 바닥나, 만들기 전에 확인한다
        validateLabelLength(repeat);
        return Optional.of(String.valueOf(letter).repeat(repeat));
    }

    private static Optional<String> roman(int number) {
        if (number < 1 || number > MAX_ROMAN) {
            return Optional.empty();
        }
        StringBuilder roman = new StringBuilder();
        int rest = number;
        for (int i = 0; i < ROMAN_VALUES.length; i++) {
            while (rest >= ROMAN_VALUES[i]) {
                roman.append(ROMAN_SYMBOLS[i]);
                rest -= ROMAN_VALUES[i];
            }
        }
        return Optional.of(roman.toString());
    }

    /** 글자를 다 쓰면 처음 글자부터 다시 쓴다. 예: 15 → 가 */
    private static Optional<String> cycle(String letters, int number) {
        if (number < 1) {
            return Optional.empty();
        }
        return Optional.of(String.valueOf(letters.charAt((number - 1) % letters.length())));
    }

    private static String enclosed(char first, int number) {
        if (number < 1 || number > MAX_ENCLOSED) {
            return String.valueOf(number);
        }
        return String.valueOf((char) (first + number - 1));
    }

    private static String fullWidth(int number) {
        StringBuilder fullWidth = new StringBuilder();
        String.valueOf(number).chars().forEach(digit -> fullWidth.append((char) ('０' + digit - '0')));
        return fullWidth.toString();
    }

    private record Level(
        int start,
        String numFmt,
        String lvlText
    ) {

        Level startingAt(int newStart) {
            return new Level(newStart, numFmt, lvlText);
        }

    }

}
