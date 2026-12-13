package com.ttadak.study.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.shared.Covers;
import com.ttadak.study.fixture.SentenceRecordFixture;
import java.util.List;
import org.junit.jupiter.api.Test;

class SentenceRecordsTest {

    @Covers("163:AC-14")
    @Test
    void 정확도는_처음에_맞힌_칸_수_합을_문장_기록의_칸_수_합으로_나눠_내림한다() {
        SentenceRecords sentenceRecords = new SentenceRecords(
            List.of(
                SentenceRecordFixture.sentenceRecord()
                    .sentenceId(11L)
                    .detail(typing(32, 29))
                    .create(),
                SentenceRecordFixture.sentenceRecord()
                    .sentenceId(12L)
                    .detail(typing(20, 20))
                    .create()
            )
        );

        assertThat(sentenceRecords.accuracyPercent()).isEqualTo(94);
    }

    @Covers("163:AC-14")
    @Test
    void 문장_기록이_없으면_정확도가_없다() {
        SentenceRecords sentenceRecords = new SentenceRecords(List.of());

        assertThat(sentenceRecords.accuracyPercent()).isNull();
    }

    @Covers("163:AC-14")
    @Test
    void 문장_기록의_칸_수_합이_0이면_정확도가_없다() {
        SentenceRecords sentenceRecords = new SentenceRecords(
            List.of(
                SentenceRecordFixture.sentenceRecord()
                    .sentenceId(11L)
                    .detail(typing(0, 0))
                    .create()
            )
        );

        assertThat(sentenceRecords.accuracyPercent()).isNull();
    }

    @Covers("163:AC-2")
    @Test
    void 문장_기록이_있는_문장의_id를_답한다() {
        SentenceRecords sentenceRecords = new SentenceRecords(
            List.of(
                SentenceRecordFixture.sentenceRecord()
                    .sentenceId(11L)
                    .create(),
                SentenceRecordFixture.sentenceRecord()
                    .sentenceId(13L)
                    .create()
            )
        );

        assertThat(sentenceRecords.sentenceIds()).containsExactlyInAnyOrder(11L, 13L);
    }

    private static SentenceRecordDetail typing(int cellCount, int firstCorrectCount) {
        return SentenceRecordDetail.builder()
            .cellCount(cellCount)
            .firstCorrectCount(firstCorrectCount)
            .build();
    }

}
