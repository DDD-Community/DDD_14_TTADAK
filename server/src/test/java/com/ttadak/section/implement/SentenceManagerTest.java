package com.ttadak.section.implement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import com.ttadak.section.domain.DraftSection;
import com.ttadak.section.domain.Section;
import com.ttadak.section.domain.Sentence;
import com.ttadak.section.infrastructure.SectionRepository;
import com.ttadak.section.infrastructure.SentenceRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

@RequiredArgsConstructor
@IntegrationTest
class SentenceManagerTest {

    private static final Long MATERIAL_ID = 1L;
    private static final Long OTHER_MATERIAL_ID = 2L;

    private final SentenceManager sentenceManager;
    private final SectionRepository sectionRepository;
    private final SentenceRepository sentenceRepository;

    @Covers({"149:AC-1", "R-SECTION-13"})
    @Test
    void 자료의_문장을_만들면_그_자료의_회차마다_순번이_1부터_이어진_문장이_저장된다() {
        Section first = saveSection(MATERIAL_ID, 1, "구석기 시대에는 뗀석기를 썼다. 동굴에서 살았다.");
        Section second = saveSection(MATERIAL_ID, 2, "신석기 시대에는 간석기를 썼다.");

        sentenceManager.confirm(MATERIAL_ID);

        assertThat(sentenceRepository.findAll(Sort.by("sectionId", "seq")))
            .extracting(Sentence::getSectionId, Sentence::getSeq, Sentence::getText)
            .containsExactly(
                tuple(first.getId(), 1, "구석기 시대에는 뗀석기를 썼다."),
                tuple(first.getId(), 2, "동굴에서 살았다."),
                tuple(second.getId(), 1, "신석기 시대에는 간석기를 썼다.")
            );
    }

    @Covers("149:AC-1")
    @Test
    void 자료의_문장을_만들면_다른_자료의_회차에는_문장을_만들지_않는다() {
        saveSection(MATERIAL_ID, 1, "구석기 시대에는 뗀석기를 썼다.");
        Section other = saveSection(OTHER_MATERIAL_ID, 1, "신석기 시대에는 간석기를 썼다.");

        sentenceManager.confirm(MATERIAL_ID);

        assertThat(sentenceRepository.findAll())
            .extracting(Sentence::getSectionId)
            .doesNotContain(other.getId())
            .hasSize(1);
    }

    private Section saveSection(Long materialId, int sectionOrder, String content) {
        DraftSection draftSection = DraftSection.adjusted("선사 시대", List.of("시대"), content);

        return sectionRepository.save(Section.confirm(materialId, sectionOrder, draftSection));
    }

}
