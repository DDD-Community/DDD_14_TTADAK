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
 * 문서 하나의 번호 정의와 스타일을 읽고, 문단을 문서 안의 순서대로 받아 Word 화면에 보이는 자동 번호의 글자를 만든다 (LOG-204 docx). 목록(`num`)마다, 단계마다
 * 따로 센다. 다시 세기 단계(`lvlRestart`), 법률 번호(`isLgl`), 숨긴 번호, 번호 정의 하나를 가리키는 목록 여럿을 이어서 세기는 다루지 않는다.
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

    private final XWPFNumbering numbering;
    private final XWPFStyles styles;
    // 목록마다 단계별로 센 수. 아직 나오지 않은 단계는 키가 없다
    private final Map<String, Map<Integer, Integer>> counts = new HashMap<>();

    DocxNumbering(XWPFDocument document) {
        this.numbering = document.getNumbering();
        this.styles = document.getStyles();
    }

    /**
     * 문단에 걸린 번호를 세고, 그 번호의 글자를 돌려준다. 번호는 문단에 걸렸거나, 문단의 스타일이나 그 스타일이 물려받은 스타일에 걸렸다. 번호가 없거나 글머리 기호나 모양 없는
     * 번호이면 빈 글이다. 윗단계의 문단이 나오면 아래 단계는 시작 번호부터 다시 센다. 번호 정의의 값이 숫자가 아니거나 단계가 범위 밖이면 번호가 없는 것으로 본다(2026-12-09
     * 사용자 결정).
     */
    String next(Node paragraph) {
        List<Node> numberingProperties = numberingProperties(paragraph);
        Optional<String> numId = firstValue(numberingProperties, "numId");
        Optional<Map<Integer, Level>> levels = numId.flatMap(this::levels);
        if (levels.isEmpty()) {
            return "";
        }
        Optional<Integer> ilvl = firstValue(numberingProperties, "ilvl").map(DocxNumbering::levelIndex)
            .orElse(Optional.of(0));
        if (ilvl.isEmpty() || !levels.get().containsKey(ilvl.get())) {
            return "";
        }

        int level = ilvl.get();
        Map<Integer, Integer> count = counts.computeIfAbsent(numId.get(), id -> new HashMap<>());
        count.merge(level, levels.get().get(level).start(), (counted, start) -> counted + 1);
        count.keySet().removeIf(index -> index > level);
        return label(levels.get(), level, count);
    }

    /** 문단의 번호 속성(`w:numPr`)과 스타일, 물려받은 스타일의 번호 속성. 앞의 것이 먼저다. */
    private List<Node> numberingProperties(Node paragraph) {
        List<Node> properties = new ArrayList<>();
        Optional<Node> paragraphProperties = WordXml.child(paragraph, "pPr");
        paragraphProperties.flatMap(pPr -> WordXml.child(pPr, "numPr")).ifPresent(properties::add);

        Optional<String> styleId = paragraphProperties.flatMap(pPr -> WordXml.childValue(pPr, "pStyle"));
        Set<String> visited = new HashSet<>();
        while (styleId.isPresent() && styles != null && visited.add(styleId.get())) {
            XWPFStyle style = styles.getStyle(styleId.get());
            if (style == null) {
                break;
            }
            Node styleNode = style.getCTStyle().getDomNode();
            WordXml.child(styleNode, "pPr").flatMap(pPr -> WordXml.child(pPr, "numPr")).ifPresent(properties::add);
            styleId = WordXml.childValue(styleNode, "basedOn");
        }
        return properties;
    }

    private Optional<String> firstValue(List<Node> numberingProperties, String localName) {
        return numberingProperties.stream()
            .map(numPr -> WordXml.childValue(numPr, localName))
            .flatMap(Optional::stream)
            .findFirst();
    }

    /** 목록의 단계별 정의. 정의가 없는 단계는 키가 없다. 목록이 단계를 바꿔 정의(`w:lvlOverride`)했으면 그것을 쓴다. numId 0은 번호를 뗀 문단이다. */
    private Optional<Map<Integer, Level>> levels(String numId) {
        Optional<Integer> id = number(numId);
        if (numbering == null || id.isEmpty() || id.get() == 0) {
            return Optional.empty();
        }
        // POI의 getNum, getAbstractNum과 XmlBeans의 getVal()은 정의 하나의 번호라도 숫자가 아니면 예외를 던져, 번호를 글로 읽어 찾는다
        List<Node> nums = numbering.getNums().stream().map(num -> num.getCTNum().getDomNode()).toList();
        List<Node> abstractNums = numbering.getAbstractNums()
            .stream()
            .map(abstractNum -> abstractNum.getCTAbstractNum().getDomNode())
            .toList();
        Optional<Node> num = definition(nums, "numId", id.get());
        Optional<Integer> abstractNumId = num.flatMap(node -> WordXml.childValue(node, "abstractNumId"))
            .flatMap(DocxNumbering::number);
        Optional<Node> abstractNum = abstractNumId
            .flatMap(abstractId -> definition(abstractNums, "abstractNumId", abstractId));
        if (num.isEmpty() || abstractNum.isEmpty()) {
            return Optional.empty();
        }

        Map<Integer, Level> levels = new HashMap<>();
        for (Node lvl : WordXml.children(abstractNum.get(), "lvl")) {
            putLevel(levels, lvl);
        }
        for (Node override : WordXml.children(num.get(), "lvlOverride")) {
            WordXml.child(override, "lvl").ifPresent(lvl -> putLevel(levels, lvl));
            Optional<Integer> ilvl = ilvlAttribute(override);
            Optional<String> startOverride = WordXml.childValue(override, "startOverride");
            if (ilvl.isPresent() && startOverride.isPresent() && levels.containsKey(ilvl.get())) {
                overrideStart(levels, ilvl.get(), startOverride.get());
            }
        }
        return Optional.of(levels);
    }

    /** 번호 속성이 id인 첫 정의. 번호가 숫자가 아닌 정의는 건너뛴다. */
    private static Optional<Node> definition(List<Node> definitions, String idAttribute, int id) {
        return definitions.stream()
            .filter(node -> WordXml.attribute(node, idAttribute).flatMap(DocxNumbering::number).equals(Optional.of(id)))
            .findFirst();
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
        }
        matcher.appendTail(label);
        return label.toString().strip();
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
        return Optional.of(String.valueOf(letter).repeat((number - 1) / 26 + 1));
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
