package com.ttadak.material.implement;

import com.ttadak.shared.text.NulCharacters;

/**
 * 원문으로 저장할 글을 정리한다. NUL 문자를 지운 뒤에, 공백뿐인 글은 빈 글로 바꿔 분량 검사가 거르게 하고, 그 밖의 글은 그대로 둔다. 공백 문자는 탭, 줄바꿈(\n, \r), 유니코드의
 * 공백 구분자다. 줄 바꿈 없는 공백(U+00A0, U+2007, U+202F)은 공백 문자가 아니다.
 */
public final class TextCleaner {

    private TextCleaner() {
    }

    public static String clean(String text) {
        String removed = NulCharacters.remove(text);
        if (removed.codePoints().allMatch(TextCleaner::isWhitespace)) {
            return "";
        }
        return removed;
    }

    private static boolean isWhitespace(int codePoint) {
        if (codePoint == '\t' || codePoint == '\n' || codePoint == '\r') {
            return true;
        }
        return Character.getType(codePoint) == Character.SPACE_SEPARATOR && !isNoBreakSpace(codePoint);
    }

    private static boolean isNoBreakSpace(int codePoint) {
        return codePoint == 0x00A0 || codePoint == 0x2007 || codePoint == 0x202F;
    }

}
