package com.ttadak.material.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.material.fixture.MaterialContentFixture;
import com.ttadak.material.fixture.MaterialFixture;
import com.ttadak.shared.Covers;
import java.util.List;
import org.junit.jupiter.api.Test;

class MaterialTest {

    @Covers({"82:AC-11", "R-MAT-7"})
    @Test
    void 회차_나누기를_마치면_자료_본문에_초안이_저장되고_DRAFT가_되고_실패_이유가_없다() {
        Material material = MaterialFixture.material().create();
        MaterialContent materialContent = MaterialContentFixture.materialContent().create();
        List<DraftSection> draft = List.of(
            new DraftSection("선사 시대", List.of("뗀석기"), "구석기 시대 사람들은 뗀석기를 쓰며...")
        );

        material.completeSplitting(materialContent, draft);

        assertThat(materialContent.getDraft()).isEqualTo(draft);
        assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.DRAFT);
        assertThat(material.getFailureReason()).isNull();
    }

    @Covers({"82:AC-12", "R-MAT-7"})
    @Test
    void 회차_나누기가_실패하면_FAILED가_되고_실패_이유는_SPLIT_FAILED다() {
        Material material = MaterialFixture.material().create();

        material.failSplitting();

        assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(material.getFailureReason()).isEqualTo(FailureReason.SPLIT_FAILED);
    }

}
