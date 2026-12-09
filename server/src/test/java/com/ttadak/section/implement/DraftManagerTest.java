package com.ttadak.section.implement;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.material.domain.FailureReason;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.ProcessingStatus;
import com.ttadak.material.fixture.MaterialContentFixture;
import com.ttadak.material.fixture.MaterialFixture;
import com.ttadak.material.infrastructure.MaterialContentRepository;
import com.ttadak.material.infrastructure.MaterialRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.jdbc.core.JdbcTemplate;

@RequiredArgsConstructor
@IntegrationTest
class DraftManagerTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 8, 12, 0, 0);

    private final DraftManager draftManager;
    private final MaterialRepository materialRepository;
    private final MaterialContentRepository materialContentRepository;
    private final JdbcTemplate jdbcTemplate;

    @Covers({"82:AC-14", "R-MAT-6"})
    @ParameterizedTest(name = "SPLITTING이 된 지 {0}초")
    @ValueSource(ints = {299, 300})
    void SPLITTING이_된_지_5분이_지나지_않았으면_그대로_SPLITTING이다(int elapsedSeconds) {
        Long materialId = splittingMaterialUpdatedAt(NOW.minusSeconds(elapsedSeconds));

        draftManager.failStuckSplits(NOW);

        assertThat(materialRepository.findById(materialId)).get()
            .extracting(Material::getProcessingStatus)
            .isEqualTo(ProcessingStatus.SPLITTING);
    }

    @Covers({"82:AC-14", "R-MAT-6", "R-MAT-7"})
    @Test
    void SPLITTING이_된_지_5분_1초가_지나면_FAILED와_SPLIT_FAILED가_된다() {
        Long materialId = splittingMaterialUpdatedAt(NOW.minusSeconds(301));

        draftManager.failStuckSplits(NOW);

        assertThat(materialRepository.findById(materialId)).get().satisfies(material -> {
            assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
            assertThat(material.getFailureReason()).isEqualTo(FailureReason.SPLIT_FAILED);
        });
    }

    @Covers("82:AC-14")
    @Test
    void 초안이_있는_자료는_SPLITTING이_된_지_5분이_넘어도_그대로다() {
        Long materialId = splittingMaterialUpdatedAt(NOW.minusMinutes(10));
        jdbcTemplate.update(
            "UPDATE material_content SET ai_split = '[{\"title\": \"1회차\", \"keywords\": [\"뗀석기\"], \"text\": \"뗀석기\"}]'::jsonb"
        );

        draftManager.failStuckSplits(NOW);

        assertThat(materialRepository.findById(materialId)).get()
            .extracting(Material::getProcessingStatus)
            .isEqualTo(ProcessingStatus.SPLITTING);
    }

    @Covers("82:AC-14")
    @Test
    void SPLITTING이_아닌_자료는_바뀐_지_5분이_넘어도_그대로다() {
        Long materialId = splittingMaterialUpdatedAt(NOW.minusMinutes(10));
        jdbcTemplate.update("UPDATE material SET processing_status = 'EXTRACTING' WHERE id = ?", materialId);

        draftManager.failStuckSplits(NOW);

        assertThat(materialRepository.findById(materialId)).get()
            .extracting(Material::getProcessingStatus)
            .isEqualTo(ProcessingStatus.EXTRACTING);
    }

    @Covers("82:AC-14")
    @Test
    void 지워진_자료는_SPLITTING이_된_지_5분이_넘어도_그대로다() {
        Long materialId = splittingMaterialUpdatedAt(NOW.minusMinutes(10));
        jdbcTemplate.update("UPDATE material SET status = 'DELETED' WHERE id = ?", materialId);

        draftManager.failStuckSplits(NOW);

        assertThat(materialRepository.findById(materialId)).get()
            .extracting(Material::getProcessingStatus)
            .isEqualTo(ProcessingStatus.SPLITTING);
    }

    private Long splittingMaterialUpdatedAt(LocalDateTime updatedAt) {
        Material material = materialRepository.save(MaterialFixture.material().create());
        materialContentRepository.save(
            MaterialContentFixture.materialContent()
                .materialId(material.getId())
                .create()
        );
        jdbcTemplate.update(
            "UPDATE material SET processing_status = 'SPLITTING', updated_at = ? WHERE id = ?",
            updatedAt,
            material.getId()
        );

        return material.getId();
    }

}
