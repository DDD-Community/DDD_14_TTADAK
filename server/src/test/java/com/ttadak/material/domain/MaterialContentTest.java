package com.ttadak.material.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.material.fixture.MaterialContentFixture;
import com.ttadak.shared.Covers;
import java.util.List;
import org.junit.jupiter.api.Test;

class MaterialContentTest {

    @Covers("82:AC-10")
    @Test
    void 원문은_파일별_글을_순서대로_빈_줄로_이은_글이다() {
        var materialContent = MaterialContentFixture.materialContent()
            .content(
                List.of(
                    new FileText(1, "구석기 시대에는 뗀석기를 썼다."),
                    new FileText(2, "신석기 시대에는 간석기를 썼다.")
                )
            )
            .create();

        String sourceText = materialContent.sourceText();

        assertThat(sourceText).isEqualTo("구석기 시대에는 뗀석기를 썼다.\n\n신석기 시대에는 간석기를 썼다.");
    }

    @Covers("85:AC-1")
    @Test
    void 초안을_저장한_자료_본문은_초안이_있다() {
        var materialContent = MaterialContentFixture.materialContent()
            .draft(List.of(new DraftSection("뗀석기", List.of("구석기"), "구석기 시대에는 뗀석기를 썼다.")))
            .create();

        assertThat(materialContent.hasDraft()).isTrue();
    }

    @Test
    void 초안을_저장하지_않은_자료_본문은_초안이_없다() {
        var materialContent = MaterialContentFixture.materialContent().create();

        assertThat(materialContent.hasDraft()).isFalse();
    }

}
