package com.ttadak.section.listener;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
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
import com.ttadak.section.application.SectionService;
import com.ttadak.section.domain.SplitMethod;
import com.ttadak.section.implement.SplitSection;
import com.ttadak.shared.AsyncIntegrationTest;
import com.ttadak.shared.Covers;
import com.ttadak.shared.FakeSectionSplitter;
import com.ttadak.shared.error.AsyncExceptionHandler;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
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
    private final Logger handlerLogger = (Logger) LoggerFactory.getLogger(AsyncExceptionHandler.class);
    private final ListAppender<ILoggingEvent> handlerLogs = new ListAppender<>();

    @BeforeEach
    void clearSectionSplitter() {
        sectionSplitter.clear();
    }

    @BeforeEach
    void captureHandlerLogs() {
        handlerLogs.start();
        handlerLogger.addAppender(handlerLogs);
    }

    @AfterEach
    void releaseHandlerLogs() {
        handlerLogger.detachAppender(handlerLogs);
    }

    @Covers({"82:AC-13", "82:AC-15"})
    @Test
    void 원문_저장_이벤트를_낸_트랜잭션이_커밋되면_그_자료의_회차_나누기가_시작되어_DRAFT가_된다() {
        Long materialId = splittingMaterial();
        sectionSplitter.willAnswer(List.of(new SplitSection("선사 시대", List.of("뗀석기"), SOURCE_TEXT)));

        transactionTemplate.executeWithoutResult(
            status -> eventPublisher.publishEvent(new MaterialExtractedEvent(materialId, LocalDateTime.now()))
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

    @Covers("123:AC-4")
    @Test
    void 원문_저장_이벤트로_시작한_회차_나누기는_비동기_Executor의_스레드에서_실행된다() {
        Long materialId = splittingMaterial();
        sectionSplitter.willAnswer(List.of(new SplitSection("선사 시대", List.of("뗀석기"), SOURCE_TEXT)));

        transactionTemplate.executeWithoutResult(
            status -> eventPublisher.publishEvent(new MaterialExtractedEvent(materialId, LocalDateTime.now()))
        );

        await().atMost(Duration.ofSeconds(5))
            .untilAsserted(
                () -> assertThat(materialRepository.findById(materialId)).get()
                    .extracting(Material::getProcessingStatus)
                    .isEqualTo(ProcessingStatus.DRAFT)
            );
        assertThat(sectionSplitter.threadNames()).singleElement().asString().startsWith("ttadak-async-");
    }

    @Covers("123:AC-3")
    @Test
    void 원문_저장_이벤트로_시작한_회차_나누기에서_자료_본문이_없으면_오류_코드와_자료의_식별자와_실패한_메서드가_오류_수준으로_한_번_남는다() {
        Material material = materialRepository.save(MaterialFixture.material().create());
        Long materialId = material.getId();
        jdbcTemplate.update("UPDATE material SET processing_status = 'SPLITTING' WHERE id = ?", materialId);

        var extractedEvent = new MaterialExtractedEvent(materialId, LocalDateTime.now());

        transactionTemplate.executeWithoutResult(status -> eventPublisher.publishEvent(extractedEvent));

        await().atMost(Duration.ofSeconds(5))
            .untilAsserted(
                () -> assertThat(handlerLogs.list).singleElement().satisfies(event -> {
                    assertThat(event.getLevel()).isEqualTo(Level.ERROR);
                    assertThat(event.getFormattedMessage()).contains(
                        "code=DEFAULT_INTERNAL_ERROR",
                        "message=자료 본문 없음 - materialId=" + materialId + ",",
                        "method=MaterialExtractedListener.splitDraft",
                        "params=[" + extractedEvent + "]"
                    );
                })
            );
    }

    @Covers("286:AC-5")
    @Test
    void 이벤트가_담은_요청한_시각으로_회차_나누기를_시작한다() {
        SectionService sectionService = mock(SectionService.class);
        LocalDateTime requestedAt = LocalDateTime.of(2026, 12, 18, 12, 0, 0);

        new MaterialExtractedListener(sectionService).splitDraft(new MaterialExtractedEvent(1L, requestedAt));

        verify(sectionService).splitDraft(1L, SplitMethod.AUTO, requestedAt);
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
