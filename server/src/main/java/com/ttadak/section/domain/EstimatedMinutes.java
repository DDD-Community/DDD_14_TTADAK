package com.ttadak.section.domain;

/**
 * 예상 시간(분). 회차를 따라 쓰는 데 걸릴 시간을 글자 수로 어림잡아 계산한 값이다. estimated는 "어림잡아 계산한"이라는 뜻이다.
 * <p>
 * 글자 수 ÷ 100을 한 번 반올림한다. 반올림하기 전의 값이 60분 미만이면 1분, 600분 미만이면 10분, 그 밖에는 60분 단위다. 1분보다 작으면 1분이다.
 */
public final class EstimatedMinutes {

    private static final int CHARACTERS_PER_MINUTE = 100;
    private static final int MINUTE_UNIT_LIMIT = 60;
    private static final int TEN_MINUTES_UNIT_LIMIT = 600;
    private static final int MIN_MINUTES = 1;

    private EstimatedMinutes() {
    }

    public static int of(int characterCount) {
        int unit = unitOf(characterCount);
        int charactersPerUnit = CHARACTERS_PER_MINUTE * unit;
        int rounded = (characterCount + charactersPerUnit / 2) / charactersPerUnit * unit;

        return Math.max(rounded, MIN_MINUTES);
    }

    private static int unitOf(int characterCount) {
        if (characterCount < MINUTE_UNIT_LIMIT * CHARACTERS_PER_MINUTE) {
            return 1;
        }
        if (characterCount < TEN_MINUTES_UNIT_LIMIT * CHARACTERS_PER_MINUTE) {
            return 10;
        }
        return 60;
    }

}
