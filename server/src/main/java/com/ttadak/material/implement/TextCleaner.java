package com.ttadak.material.implement;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class TextCleaner {

    private static final char LINE_BREAK = '\n';
    private static final char TAB = '\t';
    // 제로폭 공백·비결합자·결합자, 단어 결합자, BOM, 소프트 하이픈
    private static final String REMOVABLE_CHARACTERS = "​‌‍⁠﻿­";
    private static final char NO_BREAK_SPACE = ' ';
    private static final char IDEOGRAPHIC_SPACE = '　';
    private static final int FULL_WIDTH_OFFSET = 'Ａ' - 'A';
    private static final Pattern REPEATED_SPACES = Pattern.compile(" {2,}");
    private static final Pattern SPACE_BEFORE_CLOSING = Pattern.compile(" ([.,!?)\\]}」』》〉”’])");
    private static final Pattern SPACE_AFTER_OPENING = Pattern.compile("([(\\[{「『《〈“‘]) ");

    public String clean(String text) {
        String normalized = Normalizer.normalize(text, Normalizer.Form.NFC);
        String unifiedLineBreaks = normalized.replace("\r\n", "\n").replace('\r', '\n');
        String cleanedCharacters = cleanCharacters(unifiedLineBreaks);
        return cleanSpaces(cleanedCharacters);
    }

    private String cleanSpaces(String text) {
        return Arrays.stream(text.split(String.valueOf(LINE_BREAK), -1))
            .map(this::cleanLineSpaces)
            .collect(Collectors.joining(String.valueOf(LINE_BREAK)));
    }

    private String cleanLineSpaces(String line) {
        String collapsed = REPEATED_SPACES.matcher(line.strip()).replaceAll(" ");
        String closed = SPACE_BEFORE_CLOSING.matcher(collapsed).replaceAll("$1");
        return SPACE_AFTER_OPENING.matcher(closed).replaceAll("$1");
    }

    private String cleanCharacters(String text) {
        StringBuilder result = new StringBuilder(text.length());
        for (char c : text.toCharArray()) {
            char replaced = toHalfWidth(toSpaceIfBlank(c));
            if (!isRemovable(replaced)) {
                result.append(replaced);
            }
        }
        return result.toString();
    }

    private boolean isRemovable(char c) {
        if (c == LINE_BREAK) {
            return false;
        }
        return REMOVABLE_CHARACTERS.indexOf(c) >= 0 || Character.getType(c) == Character.CONTROL;
    }

    private char toHalfWidth(char c) {
        if (isFullWidthAlphanumeric(c)) {
            return (char) (c - FULL_WIDTH_OFFSET);
        }
        return c;
    }

    private boolean isFullWidthAlphanumeric(char c) {
        return (c >= '０' && c <= '９') || (c >= 'Ａ' && c <= 'Ｚ') || (c >= 'ａ' && c <= 'ｚ');
    }

    private char toSpaceIfBlank(char c) {
        if (c == TAB || c == NO_BREAK_SPACE || c == IDEOGRAPHIC_SPACE) {
            return ' ';
        }
        return c;
    }

}
