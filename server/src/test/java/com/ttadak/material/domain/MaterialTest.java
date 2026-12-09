package com.ttadak.material.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.material.fixture.MaterialFixture;
import com.ttadak.shared.Covers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class MaterialTest {

    @Covers("92:AC-1")
    @ParameterizedTest
    @EnumSource(value = ProcessingStatus.class, names = {"EXTRACTING", "SPLITTING"})
    void 글을_뽑거나_회차를_나누는_중인_자료는_마지막_나누기_성공_여부가_없다(ProcessingStatus processingStatus) {
        Material material = MaterialFixture.material()
            .processingStatus(processingStatus)
            .create();

        assertThat(material.isSplitSucceeded()).isNull();
    }

    @Covers("92:AC-2")
    @ParameterizedTest
    @EnumSource(value = ProcessingStatus.class, names = {"DRAFT", "CONFIRMED"})
    void 실패_이유가_없는_초안이나_확정한_자료는_마지막_나누기에_성공했다(ProcessingStatus processingStatus) {
        Material material = MaterialFixture.material()
            .processingStatus(processingStatus)
            .create();

        assertThat(material.isSplitSucceeded()).isTrue();
    }

    @Covers({"92:AC-3", "92:AC-4"})
    @ParameterizedTest
    @CsvSource({
        "DRAFT, SPLIT_FAILED",
        "FAILED, SPLIT_FAILED",
        "FAILED, SCANNED_PDF"
    })
    void 다시_나누기가_실패한_초안이나_실패한_자료는_마지막_나누기에_실패했다(
        ProcessingStatus processingStatus,
        FailureReason failureReason
    ) {
        Material material = MaterialFixture.material()
            .processingStatus(processingStatus)
            .failureReason(failureReason)
            .create();

        assertThat(material.isSplitSucceeded()).isFalse();
    }

    @Covers("92:AC-4")
    @Test
    void 실패한_자료는_그_실패_이유를_알린다() {
        Material material = MaterialFixture.material()
            .processingStatus(ProcessingStatus.FAILED)
            .failureReason(FailureReason.SCANNED_PDF)
            .create();

        assertThat(material.failureReasonIfFailed()).isEqualTo(FailureReason.SCANNED_PDF);
    }

    @Covers("92:AC-3")
    @Test
    void 다시_나누기가_실패한_초안은_실패_이유를_알리지_않는다() {
        Material material = MaterialFixture.material()
            .processingStatus(ProcessingStatus.DRAFT)
            .failureReason(FailureReason.SPLIT_FAILED)
            .create();

        assertThat(material.failureReasonIfFailed()).isNull();
    }

}
