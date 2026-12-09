package com.ttadak.section.infrastructure;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.section.domain.ClozeRange;
import com.ttadak.section.fixture.SentenceFixture;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.json.JSONException;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

@RequiredArgsConstructor
@IntegrationTest
class SentenceRepositoryTest {

    private final SentenceRepository sentenceRepository;
    private final JdbcTemplate jdbcTemplate;

    @Covers({"95:AC-2", "R-SECTION-11"})
    @Test
    void 한_회차에_순번이_같은_문장은_DB가_두_번_저장하지_않는다() {
        sentenceRepository.saveAndFlush(
            SentenceFixture.sentence()
                .sectionId(1L)
                .seq(1)
                .create()
        );
        var sameSeq = SentenceFixture.sentence()
            .sectionId(1L)
            .seq(1)
            .create();

        assertThatThrownBy(() -> sentenceRepository.saveAndFlush(sameSeq))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Covers("95:AC-4")
    @Test
    void 빈칸_위치는_시작_위치와_끝_위치와_고른_까닭의_배열로_저장한다() throws JSONException {
        Long sentenceId = sentenceRepository.save(
            SentenceFixture.sentence()
                .clozeRanges(List.of(new ClozeRange(0, 3, "핵심어"), new ClozeRange(9, 16, "핵심어")))
                .create()
        )
            .getId();

        String json = jdbcTemplate.queryForObject(
            "SELECT cloze_ranges::text FROM sentence WHERE id = ?",
            String.class,
            sentenceId
        );

        JSONAssert.assertEquals(
            """
                [
                  [0, 3, "핵심어"],
                  [9, 16, "핵심어"]
                ]
                """,
            json,
            JSONCompareMode.STRICT
        );
    }

}
