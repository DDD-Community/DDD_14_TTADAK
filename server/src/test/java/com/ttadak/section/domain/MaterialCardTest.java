package com.ttadak.section.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.material.domain.FailureReason;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.ProcessingStatus;
import com.ttadak.material.fixture.MaterialFixture;
import com.ttadak.shared.Covers;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;

class MaterialCardTest {

    @Covers("172:AC-7")
    @Test
    void 확정한_자료의_카드는_회차_수와_회차_글자_수의_합을_갖고_완료한_회차는_0이다() {
        Material material = MaterialFixture.material()
            .processingStatus(ProcessingStatus.CONFIRMED)
            .characterCount(5000)
            .create();

        MaterialCard card = new MaterialCard(material, 3, 3600);

        assertThat(card.sectionCount()).isEqualTo(3);
        assertThat(card.characterCount()).isEqualTo(3600);
        assertThat(card.completedSectionCount()).isZero();
    }

    @Covers({"172:AC-9", "172:AC-10"})
    @ParameterizedTest(name = "{0}")
    @EnumSource(value = ProcessingStatus.class, names = {"DRAFT", "SPLITTING", "REFINING", "FAILED"})
    void 확정하기_전인_자료의_카드의_총_분량은_원문의_글자_수다(ProcessingStatus processingStatus) {
        Material material = MaterialFixture.material()
            .processingStatus(processingStatus)
            .characterCount(5000)
            .create();

        MaterialCard card = new MaterialCard(material, 0, 0);

        assertThat(card.characterCount()).isEqualTo(5000);
    }

    @Covers("172:AC-8")
    @Test
    void 최근_학습_시각이_있는_확정한_자료의_카드의_버튼은_이어서_하기다() {
        Material material = MaterialFixture.material()
            .processingStatus(ProcessingStatus.CONFIRMED)
            .lastStudiedAt(LocalDateTime.of(2026, 12, 11, 9, 0))
            .create();

        MaterialCard card = new MaterialCard(material, 3, 3600);

        assertThat(card.buttonState()).isEqualTo(ButtonState.CONTINUE);
    }

    @Covers("172:AC-8")
    @Test
    void 최근_학습_시각이_없는_확정한_자료의_카드의_버튼은_시작하기다() {
        Material material = MaterialFixture.material()
            .processingStatus(ProcessingStatus.CONFIRMED)
            .create();

        MaterialCard card = new MaterialCard(material, 3, 3600);

        assertThat(card.buttonState()).isEqualTo(ButtonState.START);
    }

    @Covers("172:AC-9")
    @ParameterizedTest(name = "실패 이유 {0}")
    @NullSource
    @EnumSource(value = FailureReason.class, names = "SPLIT_FAILED")
    void 초안인_자료의_카드의_버튼은_다시_나누기가_실패했어도_확정하기다(FailureReason failureReason) {
        Material material = MaterialFixture.material()
            .processingStatus(ProcessingStatus.DRAFT)
            .failureReason(failureReason)
            .create();

        MaterialCard card = new MaterialCard(material, 0, 0);

        assertThat(card.buttonState()).isEqualTo(ButtonState.CONFIRM);
    }

    @Covers("172:AC-10")
    @ParameterizedTest(name = "{0}")
    @EnumSource(value = ProcessingStatus.class, names = {"SPLITTING", "REFINING"})
    void 회차를_나누는_중인_자료의_카드의_버튼은_나누는_중이다(ProcessingStatus processingStatus) {
        Material material = MaterialFixture.material()
            .processingStatus(processingStatus)
            .create();

        MaterialCard card = new MaterialCard(material, 0, 0);

        assertThat(card.buttonState()).isEqualTo(ButtonState.PROCESSING);
    }

    @Covers("172:AC-10")
    @Test
    void 회차_나누기에_실패한_자료의_카드의_버튼은_자세히_보기다() {
        Material material = MaterialFixture.material()
            .processingStatus(ProcessingStatus.FAILED)
            .failureReason(FailureReason.SPLIT_FAILED)
            .create();

        MaterialCard card = new MaterialCard(material, 0, 0);

        assertThat(card.buttonState()).isEqualTo(ButtonState.VIEW_DETAIL);
    }

}
