package com.ttadak.material.infrastructure;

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
                        new SourceFile(1, "한국사_핵심정리.pdf", FileFormat.PDF, 68),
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

}
