package com.ttadak.section.listener;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.ttadak.material.domain.DraftSection;
import com.ttadak.material.domain.FileText;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.MaterialContent;
import com.ttadak.material.domain.MaterialExtractedEvent;
import com.ttadak.material.domain.ProcessingStatus;
import com.ttadak.material.fixture.MaterialContentFixture;
import com.ttadak.material.fixture.MaterialFixture;
import com.ttadak.material.infrastructure.MaterialContentRepository;
import com.ttadak.material.infrastructure.MaterialRepository;
import com.ttadak.section.implement.SplitSection;
import com.ttadak.shared.AsyncIntegrationTest;
import com.ttadak.shared.Covers;
import com.ttadak.shared.FakeSectionSplitter;
import java.time.Duration;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

@RequiredArgsConstructor
@AsyncIntegrationTest
class MaterialExtractedListenerTest {

    private static final String SOURCE_TEXT = "구석기 시대에는 뗀석기를 썼다.";

    private final ApplicationEventPublisher eventPublisher;
    private final TransactionTemplate transactionTemplate;
    private final MaterialRepository materialRepository;
    private final MaterialContentRepository materialContentRepository;
    private final FakeSectionSplitter sectionSplitter;
    private final JdbcTemplate jdbcTemplate;

    @BeforeEach
    void clearSectionSplitter() {
        sectionSplitter.clear();
    }

    @Covers({"82:AC-13", "82:AC-15"})
    @Test
    void 원문_저장_이벤트를_낸_트랜잭션이_커밋되면_그_자료의_회차_나누기가_시작되어_DRAFT가_된다() {
        Long materialId = splittingMaterial();
        sectionSplitter.willAnswer(List.of(new SplitSection("선사 시대", List.of("뗀석기"), SOURCE_TEXT)));

        transactionTemplate.executeWithoutResult(
            status -> eventPublisher.publishEvent(new MaterialExtractedEvent(materialId))
        );

        await().atMost(Duration.ofSeconds(5))
            .untilAsserted(
                () -> assertThat(materialRepository.findById(materialId)).get()
                    .extracting(Material::getProcessingStatus)
                    .isEqualTo(ProcessingStatus.DRAFT)
            );
        assertThat(materialContentRepository.findAll()).singleElement()
            .extracting(MaterialContent::getDraft)
            .isEqualTo(List.of(new DraftSection("선사 시대", List.of("뗀석기"), SOURCE_TEXT)));
        assertThat(sectionSplitter.transactionActives()).containsExactly(false);
    }

    private Long splittingMaterial() {
        Material material = materialRepository.save(MaterialFixture.material().create());
        materialContentRepository.save(
            MaterialContentFixture.materialContent()
                .materialId(material.getId())
                .content(List.of(new FileText(1, SOURCE_TEXT)))
                .create()
        );
        jdbcTemplate.update("UPDATE material SET processing_status = 'SPLITTING' WHERE id = ?", material.getId());

        return material.getId();
    }

}
