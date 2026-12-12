package com.ttadak.material.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.material.domain.FileFormat;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.SourceFile;
import com.ttadak.material.fixture.MaterialFixture;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.json.JSONException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.springframework.jdbc.core.JdbcTemplate;

@RequiredArgsConstructor
@IntegrationTest
class MaterialRepositoryTest {

    private static final LocalDateTime STUDIED_AT = LocalDateTime.of(2026, 12, 12, 10, 0, 2);

    private final MaterialRepository materialRepository;
    private final JdbcTemplate jdbcTemplate;

    @Covers("56:AC-15")
    @Test
    void 원본_파일_목록은_PDF도_쪽수_없이_저장한다() throws JSONException {
        Long materialId = materialRepository.save(
            MaterialFixture.material()
                .sourceFiles(
                    List.of(
                        new SourceFile(1, "한국사_핵심정리.pdf", FileFormat.PDF),
                        new SourceFile(2, "메모.txt", FileFormat.TXT)
                    )
                )
                .create()
        )
            .getId();

        String json = jdbcTemplate.queryForObject(
            "SELECT file_infos::text FROM material WHERE id = ?",
            String.class,
            materialId
        );

        JSONAssert.assertEquals(
            """
                [
                  {"seq": 1, "name": "한국사_핵심정리.pdf", "type": "PDF"},
                  {"seq": 2, "name": "메모.txt", "type": "TXT"}
                ]
                """,
            json,
            JSONCompareMode.STRICT
        );
    }

    @Covers({"125:AC-2", "R-MAT-9"})
    @Test
    void 원본_파일_목록은_글_뽑기_실패로_표시한_원본_파일에만_표시를_담아_저장한다() throws JSONException {
        Long materialId = materialRepository.save(
            MaterialFixture.material()
                .sourceFiles(
                    List.of(
                        new SourceFile(1, "1주차.txt", FileFormat.TXT),
                        new SourceFile(2, "2주차.txt", FileFormat.TXT, true)
                    )
                )
                .create()
        )
            .getId();

        String json = jdbcTemplate.queryForObject(
            "SELECT file_infos::text FROM material WHERE id = ?",
            String.class,
            materialId
        );

        JSONAssert.assertEquals(
            """
                [
                  {"seq": 1, "name": "1주차.txt", "type": "TXT"},
                  {"seq": 2, "name": "2주차.txt", "type": "TXT", "failed": true}
                ]
                """,
            json,
            JSONCompareMode.STRICT
        );
    }

    @Covers({"125:AC-2", "R-MAT-9"})
    @Test
    void 저장한_원본_파일_목록을_다시_읽으면_글_뽑기_실패로_표시한_원본_파일만_표시가_있다() {
        Long materialId = materialRepository.save(
            MaterialFixture.material()
                .sourceFiles(
                    List.of(
                        new SourceFile(1, "1주차.txt", FileFormat.TXT),
                        new SourceFile(2, "2주차.txt", FileFormat.TXT, true)
                    )
                )
                .create()
        )
            .getId();

        var saved = materialRepository.findById(materialId).orElseThrow();

        assertThat(saved.getSourceFiles()).containsExactly(
            new SourceFile(1, "1주차.txt", FileFormat.TXT),
            new SourceFile(2, "2주차.txt", FileFormat.TXT, true)
        );
    }

    @Covers({"164:AC-10", "R-MAT-13"})
    @Test
    void 학습한_적_없는_자료는_최근_학습_시각이_받은_시각이_된다() {
        Material material = materialRepository.save(MaterialFixture.material().create());

        materialRepository.updateLastStudiedAtIfEarlierAndActive(material.getId(), STUDIED_AT);

        assertThat(materialRepository.findById(material.getId()).orElseThrow().getLastStudiedAt())
            .isEqualTo(STUDIED_AT);
    }

    @Covers({"164:AC-10", "R-MAT-13"})
    @Test
    void 최근_학습_시각이_받은_시각보다_1초_이르면_받은_시각으로_바뀐다() {
        Material material = materialRepository.save(
            MaterialFixture.material()
                .lastStudiedAt(STUDIED_AT.minusSeconds(1))
                .create()
        );

        materialRepository.updateLastStudiedAtIfEarlierAndActive(material.getId(), STUDIED_AT);

        assertThat(materialRepository.findById(material.getId()).orElseThrow().getLastStudiedAt())
            .isEqualTo(STUDIED_AT);
    }

    @Covers({"164:AC-10", "R-MAT-13"})
    @ParameterizedTest
    @ValueSource(longs = {0, 1})
    void 최근_학습_시각이_받은_시각과_같거나_늦으면_그대로다(long laterSeconds) {
        LocalDateTime saved = STUDIED_AT.plusSeconds(laterSeconds);
        Material material = materialRepository.save(
            MaterialFixture.material()
                .lastStudiedAt(saved)
                .create()
        );

        materialRepository.updateLastStudiedAtIfEarlierAndActive(material.getId(), STUDIED_AT);

        assertThat(materialRepository.findById(material.getId()).orElseThrow().getLastStudiedAt()).isEqualTo(saved);
    }

    @Covers("164:AC-10")
    @Test
    void 삭제된_자료의_최근_학습_시각은_바뀌지_않는다() {
        Material deleted = MaterialFixture.material().create();
        deleted.delete(STUDIED_AT.minusDays(1));
        materialRepository.save(deleted);

        materialRepository.updateLastStudiedAtIfEarlierAndActive(deleted.getId(), STUDIED_AT);

        assertThat(materialRepository.findById(deleted.getId()).orElseThrow().getLastStudiedAt()).isNull();
    }

}
