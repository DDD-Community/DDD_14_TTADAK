package com.ttadak.section.implement;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.material.fixture.MaterialContentFixture;
import com.ttadak.material.infrastructure.MaterialContentRepository;
import com.ttadak.section.domain.Draft;
import com.ttadak.section.domain.DraftSection;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;

@RequiredArgsConstructor
@IntegrationTest
class DraftReaderTest {

    private final DraftReader draftReader;
    private final MaterialContentRepository materialContentRepository;

    @Covers("85:AC-1")
    @Test
    void 자료_본문의_초안을_회차의_순서대로_읽는다() {
        materialContentRepository.save(
            MaterialContentFixture.materialContent()
                .materialId(7L)
                .draft(
                    List.of(
                        new com.ttadak.material.domain.DraftSection("구석기 시대", List.of("뗀석기"), "구석기 시대에는 뗀석기를 썼다."),
                        new com.ttadak.material.domain.DraftSection("신석기 시대", List.of("간석기"), "신석기 시대에는 간석기를 썼다.")
                    )
                )
                .create()
        );

        Draft draft = draftReader.find(7L);

        assertThat(draft.sections()).containsExactly(
            new DraftSection("구석기 시대", List.of("뗀석기"), "구석기 시대에는 뗀석기를 썼다."),
            new DraftSection("신석기 시대", List.of("간석기"), "신석기 시대에는 간석기를 썼다.")
        );
    }

}
