package com.ttadak.study.implement;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import com.ttadak.study.domain.SentenceRecord;
import com.ttadak.study.domain.SentenceRecords;
import com.ttadak.study.fixture.SentenceRecordFixture;
import com.ttadak.study.infrastructure.SentenceRecordRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;

@RequiredArgsConstructor
@IntegrationTest
class SentenceRecordReaderTest {

    private static final Long STUDY_RECORD_ID = 1L;
    private static final Long OTHER_STUDY_RECORD_ID = 2L;

    private final SentenceRecordReader sentenceRecordReader;
    private final SentenceRecordRepository sentenceRecordRepository;

    @Covers("163:AC-2")
    @Test
    void 판의_삭제되지_않은_문장_기록만_읽는다() {
        SentenceRecord deleted = SentenceRecordFixture.sentenceRecord()
            .studyRecordId(STUDY_RECORD_ID)
            .sentenceId(12L)
            .create();
        deleted.delete(LocalDateTime.of(2026, 12, 12, 10, 0));
        sentenceRecordRepository.saveAll(
            List.of(
                SentenceRecordFixture.sentenceRecord()
                    .studyRecordId(STUDY_RECORD_ID)
                    .sentenceId(11L)
                    .create(),
                deleted,
                SentenceRecordFixture.sentenceRecord()
                    .studyRecordId(OTHER_STUDY_RECORD_ID)
                    .sentenceId(13L)
                    .create()
            )
        );

        SentenceRecords sentenceRecords = sentenceRecordReader.findAll(STUDY_RECORD_ID);

        assertThat(sentenceRecords.sentenceIds()).containsExactly(11L);
    }

}
