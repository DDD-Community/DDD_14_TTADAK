package com.ttadak.material.infrastructure;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.material.domain.FileText;
import com.ttadak.material.fixture.MaterialContentFixture;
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
class MaterialContentRepositoryTest {

    private final MaterialContentRepository materialContentRepository;
    private final JdbcTemplate jdbcTemplate;

    @Covers({"95:AC-1", "R-MAT-8"})
    @Test
    void 같은_자료의_자료_본문은_DB가_두_번_저장하지_않는다() {
        materialContentRepository.saveAndFlush(
            MaterialContentFixture.materialContent()
                .materialId(1L)
                .create()
        );
        var sameMaterial = MaterialContentFixture.materialContent()
            .materialId(1L)
            .create();

        assertThatThrownBy(() -> materialContentRepository.saveAndFlush(sameMaterial))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Covers("95:AC-4")
    @Test
    void 붙여넣은_글의_원문은_원본_파일_순번_없이_저장한다() throws JSONException {
        Long materialContentId = materialContentRepository.save(
            MaterialContentFixture.materialContent()
                .content(List.of(new FileText(null, "구석기 시대 사람들은 뗀석기를 쓰며...")))
                .create()
        )
            .getId();

        String json = jdbcTemplate.queryForObject(
            "SELECT content::text FROM material_content WHERE id = ?",
            String.class,
            materialContentId
        );

        JSONAssert.assertEquals(
            """
                [{"text": "구석기 시대 사람들은 뗀석기를 쓰며..."}]
                """,
            json,
            JSONCompareMode.STRICT
        );
    }

}
