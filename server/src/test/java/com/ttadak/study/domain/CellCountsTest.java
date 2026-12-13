package com.ttadak.study.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.shared.Covers;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class CellCountsTest {

    /** 회차의 문장 id와 순번. 문장 11, 12, 13이 순번 1, 2, 3이다. */
    private static final Map<Long, Integer> SECTION_SENTENCES = Map.of(11L, 1, 12L, 2, 13L, 3);

    @Covers("163:AC-9")
    @ParameterizedTest(name = "{0}")
    @MethodSource("unmatchedCellCounts")
    void 회차의_문장과_하나씩_맞지_않는_칸_수는_거절된다(String situation, List<SentenceCellCount> submitted) {
        assertThatThrownBy(() -> CellCounts.of(submitted, SECTION_SENTENCES))
            .isInstanceOfSatisfying(CustomException.class, ex -> {
                assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_VALIDATION_FAILED);
                assertThat(ex.getErrors().getFirst().field()).isEqualTo("cellCounts");
            });
    }

    static Stream<Arguments> unmatchedCellCounts() {
        return Stream.of(
            Arguments.of(
                "문장이 빠짐",
                List.of(new SentenceCellCount(11L, 0), new SentenceCellCount(12L, 25))
            ),
            Arguments.of(
                "같은 문장이 둘",
                List.of(
                    new SentenceCellCount(11L, 0),
                    new SentenceCellCount(12L, 25),
                    new SentenceCellCount(12L, 25),
                    new SentenceCellCount(13L, 17)
                )
            ),
            Arguments.of(
                "이 회차가 아닌 문장",
                List.of(new SentenceCellCount(11L, 0), new SentenceCellCount(12L, 25), new SentenceCellCount(99L, 17))
            )
        );
    }

    @Covers("163:AC-9")
    @Test
    void 칸_수가_0보다_작으면_거절된다() {
        List<SentenceCellCount> submitted = List.of(
            new SentenceCellCount(11L, 0),
            new SentenceCellCount(12L, -1),
            new SentenceCellCount(13L, 17)
        );

        assertThatThrownBy(() -> CellCounts.of(submitted, SECTION_SENTENCES))
            .isInstanceOfSatisfying(CustomException.class, ex -> {
                assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_VALIDATION_FAILED);
                assertThat(ex.getErrors().getFirst().field()).isEqualTo("cellCounts");
            });
    }

    @Covers("163:AC-7")
    @Test
    void 회차의_문장과_하나씩_맞는_칸_수는_순번의_순서로_문장마다_남는다() {
        List<SentenceCellCount> submitted = List.of(
            new SentenceCellCount(13L, 17),
            new SentenceCellCount(11L, 0),
            new SentenceCellCount(12L, 25)
        );

        CellCounts cellCounts = CellCounts.of(submitted, SECTION_SENTENCES);

        assertThat(cellCounts.values()).containsExactly(
            new CellCount(11L, 1, 0),
            new CellCount(12L, 2, 25),
            new CellCount(13L, 3, 17)
        );
    }

    @Covers("163:AC-13")
    @ParameterizedTest(name = "{0}")
    @MethodSource("progressCases")
    void 진행률은_씀인_문장의_칸_수_합을_모든_문장의_칸_수_합으로_나눠_내림한다(
        String situation,
        List<CellCount> values,
        Set<Long> recordedSentenceIds,
        int expectedPercent
    ) {
        CellCounts cellCounts = new CellCounts(values);

        assertThat(cellCounts.progressPercent(recordedSentenceIds)).isEqualTo(expectedPercent);
    }

    static Stream<Arguments> progressCases() {
        return Stream.of(
            Arguments.of(
                "칸 수 0인 문장과 문장 기록이 있는 문장이 씀",
                List.of(new CellCount(11L, 1, 0), new CellCount(12L, 2, 25), new CellCount(13L, 3, 17)),
                Set.of(12L),
                59
            ),
            Arguments.of(
                "하나 빼고 모두 씀이면 100에 가까워도 내림한다",
                List.of(new CellCount(11L, 1, 1), new CellCount(12L, 2, 199)),
                Set.of(12L),
                99
            ),
            Arguments.of(
                "모두 씀",
                List.of(new CellCount(11L, 1, 1), new CellCount(12L, 2, 199)),
                Set.of(11L, 12L),
                100
            ),
            Arguments.of(
                "모든 문장의 칸 수 합이 0",
                List.of(new CellCount(11L, 1, 0), new CellCount(12L, 2, 0)),
                Set.of(),
                100
            )
        );
    }

    @Covers("163:AC-7")
    @Test
    void 남은_문장_수는_문장_기록이_없고_칸_수가_0이_아닌_문장의_수다() {
        CellCounts cellCounts = new CellCounts(
            List.of(new CellCount(11L, 1, 0), new CellCount(12L, 2, 25), new CellCount(13L, 3, 17))
        );

        assertThat(cellCounts.remainingSentenceCount(Set.of(12L))).isEqualTo(1);
    }

    @Covers("163:AC-10")
    @Test
    void 모든_문장의_칸_수_합을_답한다() {
        CellCounts cellCounts = new CellCounts(
            List.of(new CellCount(11L, 1, 0), new CellCount(12L, 2, 25), new CellCount(13L, 3, 17))
        );

        assertThat(cellCounts.totalCellCount()).isEqualTo(42);
    }

    @Covers({"163:AC-15", "R-STUDY-7"})
    @ParameterizedTest(name = "{0}")
    @MethodSource("resumeCases")
    void 이어_열_문장은_이어_하기_위치에서_첫_안_씀_문장이다(
        String situation,
        Set<Long> recordedSentenceIds,
        int lastOpenedSeq,
        Integer expectedSeq
    ) {
        CellCounts cellCounts = new CellCounts(
            List.of(
                new CellCount(11L, 1, 10),
                new CellCount(12L, 2, 10),
                new CellCount(13L, 3, 10),
                new CellCount(14L, 4, 10)
            )
        );

        assertThat(cellCounts.resumeSeq(recordedSentenceIds, lastOpenedSeq)).isEqualTo(expectedSeq);
    }

    static Stream<Arguments> resumeCases() {
        return Stream.of(
            Arguments.of("위치의 문장이 안 씀이면 그 문장", Set.of(11L), 3, 3),
            Arguments.of("위치의 문장이 씀이면 그 뒤의 첫 안 씀 문장", Set.of(11L, 12L), 2, 3),
            Arguments.of("위치의 문장이 씀이고 뒤에 안 씀이 없으면 앞에서부터 첫 안 씀 문장", Set.of(12L, 14L), 4, 1),
            Arguments.of("위치가 0이면 앞에서부터 첫 안 씀 문장", Set.of(11L), 0, 2),
            Arguments.of("모두 씀이면 없음", Set.of(11L, 12L, 13L, 14L), 2, null)
        );
    }

}
