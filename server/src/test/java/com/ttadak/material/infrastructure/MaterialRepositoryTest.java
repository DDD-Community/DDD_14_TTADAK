package com.ttadak.material.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.material.domain.FileFormat;
import com.ttadak.material.domain.SourceFile;
import com.ttadak.material.fixture.MaterialFixture;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.json.JSONException;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.springframework.jdbc.core.JdbcTemplate;

@RequiredArgsConstructor
@IntegrationTest
class MaterialRepositoryTest {

    private final MaterialRepository materialRepository;
    private final JdbcTemplate jdbcTemplate;

    @Covers("95:AC-4")
    @Test
    void 원본_파일_목록은_PDF에만_쪽수를_담아_저장한다() throws JSONException {
        Long materialId = materialRepository.save(
            MaterialFixture.material()
                .sourceFiles(
                    List.of(
                        new SourceFile(1, "한국사_핵심정리.pdf", FileFormat.PDF, 68, false),
                        SourceFile.withoutPageCount(2, "메모.txt", FileFormat.TXT)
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
                  {"seq": 1, "name": "한국사_핵심정리.pdf", "type": "PDF", "pageCount": 68},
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
                        SourceFile.withoutPageCount(1, "1주차.txt", FileFormat.TXT),
                        new SourceFile(2, "2주차.txt", FileFormat.TXT, null, true)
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
                        SourceFile.withoutPageCount(1, "1주차.txt", FileFormat.TXT),
                        new SourceFile(2, "2주차.txt", FileFormat.TXT, null, true)
                    )
                )
                .create()
        )
            .getId();

        var saved = materialRepository.findById(materialId).orElseThrow();

        assertThat(saved.getSourceFiles()).containsExactly(
            SourceFile.withoutPageCount(1, "1주차.txt", FileFormat.TXT),
            new SourceFile(2, "2주차.txt", FileFormat.TXT, null, true)
        );
    }

}
