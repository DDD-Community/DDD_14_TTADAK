package com.ttadak.material.implement;

import com.ttadak.shared.text.NulCharacters;
import java.text.Normalizer;
import java.util.regex.Pattern;

/** PDF 쪽의 줄 하나. {@code y}는 쪽의 위에서 잰 기준선의 위치다. */
record PdfLine(
    String text,

    float y
) {

    // 깨진 글자: 대체 문자(U+FFFD)와, 글꼴이 유니코드를 주지 않은 글자의 표시 (cid:숫자)
    private static final Pattern BROKEN_LETTER = Pattern.compile("\\uFFFD|\\(cid:\\d+\\)");

    /** 공백을 뺀 글자 수. 한 글자는 코드 포인트 하나이고, 깨진 글자 {@code (cid:숫자)} 하나도 한 글자다. */
    long letterCount() {
        String rest = BROKEN_LETTER.matcher(text).replaceAll("");
        return brokenLetterCount() + rest.codePoints().filter(codePoint -> !Character.isWhitespace(codePoint)).count();
    }

    long brokenLetterCount() {
        return BROKEN_LETTER.matcher(text).results().count();
    }

    PdfLine withoutBrokenLetters() {
        return new PdfLine(BROKEN_LETTER.matcher(text).replaceAll(""), y);
    }

    /** NUL 문자를 지우고 풀어 쓴 자모를 합친 글자로 맞춘다. NUL 문자와 풀어 쓴 자모를 글자로 세지 않기 위해서다. */
    PdfLine normalized() {
        String removed = NulCharacters.remove(text);

        return new PdfLine(Normalizer.normalize(removed, Normalizer.Form.NFC), y);
    }

    boolean isBlank() {
        return text.isBlank();
    }

}
