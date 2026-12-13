package com.ttadak.section.domain;

import static java.util.Objects.requireNonNull;

import com.ttadak.material.domain.Material;

/**
 * 내 자료 화면의 자료 하나. 회차 수는 확정한 자료는 확정한 회차로, 초안인 자료는 초안으로 구한 값이다.
 * 학습을 시작했는지는 학습 도메인이 알려 준 값이다.
 */
public record MaterialCard(
    Material material,
    int sectionCount,
    int sectionCharacterCount,
    boolean studyStarted
) {

    public MaterialCard {
        requireNonNull(material, "material");
    }

    /** 확정한 자료는 회차 글자 수의 합이고, 확정하기 전의 자료는 원문의 글자 수다. */
    public int characterCount() {
        if (material.isConfirmed()) {
            return sectionCharacterCount;
        }
        return material.getCharacterCount();
    }

    /** 1사이클에는 회차를 완료하는 단계가 없다. */
    public int completedSectionCount() {
        return 0;
    }

    public ButtonState buttonState() {
        return switch (material.getProcessingStatus()) {
            case CONFIRMED -> confirmedButtonState();
            case DRAFT -> ButtonState.CONFIRM;
            case FAILED -> ButtonState.VIEW_DETAIL;
            case EXTRACTING, SPLITTING, REFINING -> ButtonState.PROCESSING;
        };
    }

    private ButtonState confirmedButtonState() {
        if (studyStarted) {
            return ButtonState.CONTINUE;
        }
        return ButtonState.START;
    }

}
