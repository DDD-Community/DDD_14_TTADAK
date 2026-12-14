package com.ttadak.section.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.shared.Covers;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.util.Set;
import org.junit.jupiter.api.Test;

class TypingSectionIdsTest {

    @Covers({"166:AC-2", "166:AC-5"})
    @Test
    void 따라_쓰기가_진행_중인_회차는_따라_쓰기가_진행_중이고_빈칸과_백지는_시작_전이다() {
        TypingSectionIds typingSectionIds = new TypingSectionIds(Set.of(1L), Set.of());

        assertThat(typingSectionIds.stepsOf(1L)).containsExactly(
            new SectionStep(Activity.TYPING, StepStatus.IN_PROGRESS),
            new SectionStep(Activity.BLANKS, StepStatus.NOT_STARTED),
            new SectionStep(Activity.RECALL, StepStatus.NOT_STARTED)
        );
    }

    @Covers({"166:AC-3", "166:AC-5"})
    @Test
    void 따라_쓰기를_완료한_회차는_따라_쓰기가_완료이고_빈칸과_백지는_시작_전이다() {
        TypingSectionIds typingSectionIds = new TypingSectionIds(Set.of(), Set.of(1L));

        assertThat(typingSectionIds.stepsOf(1L)).containsExactly(
            new SectionStep(Activity.TYPING, StepStatus.COMPLETED),
            new SectionStep(Activity.BLANKS, StepStatus.NOT_STARTED),
            new SectionStep(Activity.RECALL, StepStatus.NOT_STARTED)
        );
    }

    @Covers("166:AC-1")
    @Test
    void 따라_쓰기를_연_적이_없는_회차는_모든_단계가_시작_전이다() {
        TypingSectionIds typingSectionIds = new TypingSectionIds(Set.of(2L), Set.of(3L));

        assertThat(typingSectionIds.stepsOf(1L)).containsExactly(
            new SectionStep(Activity.TYPING, StepStatus.NOT_STARTED),
            new SectionStep(Activity.BLANKS, StepStatus.NOT_STARTED),
            new SectionStep(Activity.RECALL, StepStatus.NOT_STARTED)
        );
    }

    @Test
    void 진행_중인_회차와_완료한_회차가_겹치면_거절한다() {
        assertThatThrownBy(() -> new TypingSectionIds(Set.of(1L, 2L), Set.of(2L)))
            .isInstanceOfSatisfying(CustomException.class, ex -> {
                assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_INTERNAL_ERROR);
                assertThat(ex.getMessage()).contains("2");
            });
    }

}
