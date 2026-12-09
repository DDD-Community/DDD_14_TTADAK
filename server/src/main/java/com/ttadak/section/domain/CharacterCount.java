package com.ttadak.section.domain;

import java.text.Normalizer;

/** 글자 수. NFC로 합친 문자 하나를 한 글자로 세고, 공백은 세고 줄바꿈은 세지 않는다. */
public final class CharacterCount {

    private CharacterCount() {
    }

    public static int of(String text) {
        return (int) Normalizer.normalize(text, Normalizer.Form.NFC)
            .codePoints()
            .filter(codePoint -> !isLineBreak(codePoint))
            .count();
    }

    /** NFC로 합친 글의 앞에서 {@code limit}자까지 남긴다. 줄바꿈이 없는 글에 쓴다. */
    public static String keepFirst(String text, int limit) {
        String normalized = Normalizer.normalize(text, Normalizer.Form.NFC);
        int count = normalized.codePointCount(0, normalized.length());
        if (count <= limit) {
            return normalized;
        }

        int end = normalized.offsetByCodePoints(0, limit);
        return normalized.substring(0, end);
    }

    private static boolean isLineBreak(int codePoint) {
        return codePoint == '\n' || codePoint == '\r';
    }

}
