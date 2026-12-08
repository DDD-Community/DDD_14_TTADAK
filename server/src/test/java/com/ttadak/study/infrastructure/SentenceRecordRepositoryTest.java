package com.ttadak.study.infrastructure;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import com.ttadak.study.domain.SentenceRecordDetail;
import com.ttadak.study.fixture.SentenceRecordFixture;
import java.util.List;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.json.JSONException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

@RequiredArgsConstructor
@IntegrationTest
class SentenceRecordRepositoryTest {

    private final SentenceRecordRepository sentenceRecordRepository;
    private final JdbcTemplate jdbcTemplate;

    @Covers({"95:AC-3", "R-STUDY-2"})
    @Test
    void 한_판에서_같은_문장의_문장_기록은_DB가_두_번_저장하지_않는다() {
        sentenceRecordRepository.saveAndFlush(
            SentenceRecordFixture.sentenceRecord()
                .studyRecordId(1L)
                .sentenceId(1L)
                .create()
        );
        var sameSentence = SentenceRecordFixture.sentenceRecord()
            .studyRecordId(1L)
            .sentenceId(1L)
            .create();

        assertThatThrownBy(() -> sentenceRecordRepository.saveAndFlush(sameSentence))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Covers("95:AC-4")
    @ParameterizedTest(name = "{0}")
    @MethodSource("detailsByActivity")
    void 세부_기록은_단계마다_있는_키만_담아_저장한다(String activity, SentenceRecordDetail detail, String expectedJson)
        throws JSONException {
        Long sentenceRecordId = sentenceRecordRepository.save(
            SentenceRecordFixture.sentenceRecord()
                .detail(detail)
                .create()
        )
            .getId();

        String json = jdbcTemplate.queryForObject(
            "SELECT detail::text FROM sentence_record WHERE id = ?",
            String.class,
            sentenceRecordId
        );

        JSONAssert.assertEquals(expectedJson, json, JSONCompareMode.STRICT);
    }

    static Stream<Arguments> detailsByActivity() {
        return Stream.of(
            Arguments.of(
                "따라쓰기",
                SentenceRecordDetail.builder()
                    .cellCount(31)
                    .firstCorrectCount(29)
                    .build(),
                """
                    {"cellCount": 31, "firstCorrectCount": 29}
                    """
            ),
            Arguments.of(
                "빈칸",
                SentenceRecordDetail.builder()
                    .cellCount(12)
                    .firstCorrectCount(9)
                    .hintLevel(2)
                    .build(),
                """
                    {"cellCount": 12, "firstCorrectCount": 9, "hintLevel": 2}
                    """
            ),
            Arguments.of(
                "백지",
                SentenceRecordDetail.builder()
                    .answerText("신석기 시대에는 빗살무니 토기를 만들고 농경을 시작하였다.")
                    .peeked(true)
                    .acceptedWords(List.of(2))
                    .build(),
                """
                    {
                      "answerText": "신석기 시대에는 빗살무니 토기를 만들고 농경을 시작하였다.",
                      "peeked": true,
                      "acceptedWords": [2]
                    }
                    """
            )
        );
    }

}
