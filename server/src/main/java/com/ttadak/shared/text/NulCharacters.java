package com.ttadak.shared.text;

/** NUL 문자(U+0000). DB가 저장하지 못해서 저장하는 글에서 지운다. */
public final class NulCharacters {

    private NulCharacters() {
    }

    public static String remove(String text) {
        return text.replace("\0", "");
    }

}
