package com.ttadak.material.implement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.material.domain.FailureReason;
import com.ttadak.material.domain.FileFormat;
import com.ttadak.material.domain.FileText;
import com.ttadak.material.domain.InputType;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.MaterialContent;
import com.ttadak.material.domain.MaterialDeletedEvent;
import com.ttadak.material.domain.MaterialExtractedEvent;
import com.ttadak.material.domain.MaterialsPurgedEvent;
import com.ttadak.material.domain.ProcessingStatus;
import com.ttadak.material.domain.SourceFile;
import com.ttadak.material.fixture.MaterialContentFixture;
import com.ttadak.material.fixture.MaterialFixture;
import com.ttadak.material.infrastructure.MaterialContentRepository;
import com.ttadak.material.infrastructure.MaterialRepository;
import com.ttadak.shared.Covers;
import com.ttadak.shared.IntegrationTest;
import com.ttadak.shared.entity.EntityStatus;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.text.Normalizer;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.dao.DataAccessException;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@RequiredArgsConstructor
@IntegrationTest
@RecordApplicationEvents
class MaterialManagerTest {

    private static final long MEMBER_ID = 1L;
    private static final LocalDateTime DELETED_AT = LocalDateTime.of(2026, 12, 11, 10, 0);
    private static final LocalDateTime PURGE_NOW = LocalDateTime.of(2027, 3, 1, 0, 0);

    private final MaterialManager materialManager;
    private final MaterialRepository materialRepository;
    private final MaterialContentRepository materialContentRepository;
    private final PlatformTransactionManager transactionManager;
    private final MaterialPurgeProperties purgeProperties;

    @Covers("53:AC-1")
    @Test
    void txt_파일_하나로_자료를_올리면_글을_뽑는_중인_자료가_저장된다() {
        Material material = materialManager.upload(MEMBER_ID, "생물", List.of(file("1주차.txt")));

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getMemberId()).isEqualTo(MEMBER_ID);
        assertThat(saved.getTitle()).isEqualTo("생물");
        assertThat(saved.getInputType()).isEqualTo(InputType.FILE);
        assertThat(saved.getSourceFiles()).containsExactly(new SourceFile(1, "1주차.txt", FileFormat.TXT));
        assertThat(saved.getCharacterCount()).isZero();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.EXTRACTING);
    }

    @Covers("53:AC-3")
    @Test
    void 파일_여러_개를_올리면_원본_파일의_순번이_파일_이름의_자연_정렬_순서다() {
        var files = List.of(file("10주차.txt"), file("2주차.txt"), file("1주차.txt"));

        Material material = materialManager.upload(MEMBER_ID, "생물", files);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getSourceFiles()).containsExactly(
            new SourceFile(1, "1주차.txt", FileFormat.TXT),
            new SourceFile(2, "2주차.txt", FileFormat.TXT),
            new SourceFile(3, "10주차.txt", FileFormat.TXT)
        );
    }

    @Covers("53:AC-2")
    @Test
    void 분량_안의_원문으로_글_뽑기를_마치면_자료_본문이_저장되고_자료는_회차를_나누는_중이_된다() {
        Material material = materialManager.upload(MEMBER_ID, "생물", List.of(file("1주차.txt")));
        List<FileText> content = List.of(new FileText(1, "가".repeat(30)));

        materialManager.completeExtraction(material.getId(), content);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.SPLITTING);
        assertThat(saved.getCharacterCount()).isEqualTo(30);
        assertThat(materialContentRepository.findAll()).singleElement().satisfies(materialContent -> {
            assertThat(materialContent.getMaterialId()).isEqualTo(material.getId());
            assertThat(materialContent.getContent()).isEqualTo(content);
        });
    }

    @Covers({"129:AC-1", "286:AC-4"})
    @Test
    void 분량_안의_원문으로_글_뽑기를_마치면_그_자료의_원문_저장_이벤트가_한_번_나간다(ApplicationEvents events) {
        Material material = materialManager.upload(MEMBER_ID, "생물", List.of(file("1주차.txt")));
        LocalDateTime before = LocalDateTime.now();

        materialManager.completeExtraction(material.getId(), List.of(new FileText(1, "가".repeat(30))));

        LocalDateTime after = LocalDateTime.now();
        assertThat(events.stream(MaterialExtractedEvent.class)).singleElement().satisfies(event -> {
            assertThat(event.materialId()).isEqualTo(material.getId());
            assertThat(event.requestedAt()).isBetween(before, after);
        });
    }

    @Covers("129:AC-2")
    @Test
    void 실패한_자료의_글_뽑기가_늦게_끝나면_원문_저장_이벤트가_나가지_않는다(ApplicationEvents events) {
        Material material = materialManager.upload(MEMBER_ID, "생물", List.of(file("1주차.txt")));
        materialManager.failExtraction(material.getId(), FailureReason.EXTRACTION_FAILED);

        materialManager.completeExtraction(material.getId(), List.of(new FileText(1, "가".repeat(30))));

        assertThat(events.stream(MaterialExtractedEvent.class)).isEmpty();
    }

    @Covers("129:AC-2")
    @Test
    void 삭제된_자료의_글_뽑기가_끝나면_원문_저장_이벤트가_나가지_않는다(ApplicationEvents events) {
        Material material = deletedMaterial();

        materialManager.completeExtraction(material.getId(), List.of(new FileText(1, "가".repeat(30))));

        assertThat(events.stream(MaterialExtractedEvent.class)).isEmpty();
    }

    @Covers("53:AC-16")
    @Test
    void 분량_밖의_원문으로_글_뽑기를_마치면_자료가_실패하고_자료_본문은_저장되지_않는다() {
        Material material = materialManager.upload(MEMBER_ID, "생물", List.of(file("1주차.txt")));

        materialManager.completeExtraction(material.getId(), List.of(new FileText(1, "가".repeat(29))));

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(saved.getFailureReason()).isEqualTo(FailureReason.TOO_SHORT);
        assertThat(materialContentRepository.findAll()).isEmpty();
    }

    @Covers("53:AC-19")
    @Test
    void 실패한_자료의_글_뽑기가_늦게_끝나면_자료_본문은_저장되지_않는다() {
        Material material = materialManager.upload(MEMBER_ID, "생물", List.of(file("1주차.txt")));
        materialManager.failExtraction(material.getId(), FailureReason.EXTRACTION_FAILED);

        materialManager.completeExtraction(material.getId(), List.of(new FileText(1, "가".repeat(30))));

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(saved.getFailureReason()).isEqualTo(FailureReason.EXTRACTION_FAILED);
        assertThat(materialContentRepository.findAll()).isEmpty();
    }

    @Covers("R-MAT-7")
    @Test
    void 글_뽑기에_실패하면_자료가_실패하고_실패_이유가_저장된다() {
        Material material = materialManager.upload(MEMBER_ID, "생물", List.of(file("1주차.txt")));

        materialManager.failExtraction(material.getId(), FailureReason.ENCODING_FAILED);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(saved.getFailureReason()).isEqualTo(FailureReason.ENCODING_FAILED);
    }

    @Covers({"125:AC-1", "125:AC-2"})
    @Test
    void 파일_하나를_가리키는_글_뽑기_실패를_저장하면_다시_읽은_자료의_실패한_파일_이름이_그_파일이다() {
        var files = List.of(file("1주차.txt"), file("2주차.txt"));
        Material material = materialManager.upload(MEMBER_ID, "생물", files);

        materialManager.failExtractionOnFile(material.getId(), FailureReason.ENCODING_FAILED, 2);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getFailureReason()).isEqualTo(FailureReason.ENCODING_FAILED);
        assertThat(saved.failedFileName()).isEqualTo("2주차.txt");
    }

    @Covers("53:AC-18")
    @ParameterizedTest(name = "만든 지 {0}초 → {1}")
    @CsvSource({
        "179, EXTRACTING",
        "180, EXTRACTING",
        "181, FAILED"
    })
    void 만든_지_3분이_지난_글을_뽑는_중인_자료만_실패로_정리된다(long seconds, ProcessingStatus expected) {
        Material material = materialManager.upload(MEMBER_ID, "생물", List.of(file("1주차.txt")));
        LocalDateTime createdAt = materialRepository.findById(material.getId()).orElseThrow().getCreatedAt();

        materialManager.failStuckExtractions(createdAt.plusSeconds(seconds));

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(expected);
    }

    @Covers({"53:AC-18", "125:AC-3"})
    @Test
    void 멈춘_글_뽑기로_정리된_자료의_실패_이유는_글_뽑기_실패이고_실패한_파일이_없다() {
        Material material = materialManager.upload(MEMBER_ID, "생물", List.of(file("1주차.txt")));
        LocalDateTime createdAt = materialRepository.findById(material.getId()).orElseThrow().getCreatedAt();

        materialManager.failStuckExtractions(createdAt.plusMinutes(10));

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getFailureReason()).isEqualTo(FailureReason.EXTRACTION_FAILED);
        assertThat(saved.failedFileName()).isNull();
    }

    @Covers("53:AC-19")
    @Test
    void 글_뽑기를_마친_자료는_멈춘_글_뽑기로_정리되지_않는다() {
        Material material = materialManager.upload(MEMBER_ID, "생물", List.of(file("1주차.txt")));
        LocalDateTime createdAt = materialRepository.findById(material.getId()).orElseThrow().getCreatedAt();
        materialManager.completeExtraction(material.getId(), List.of(new FileText(1, "가".repeat(30))));

        materialManager.failStuckExtractions(createdAt.plusMinutes(10));

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.SPLITTING);
        assertThat(saved.getFailureReason()).isNull();
    }

    @Covers("53:AC-20")
    @Test
    void 삭제된_자료의_글_뽑기가_끝나면_자료는_그대로이고_자료_본문은_저장되지_않는다() {
        Material material = deletedMaterial();

        materialManager.completeExtraction(material.getId(), List.of(new FileText(1, "가".repeat(30))));

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.EXTRACTING);
        assertThat(saved.getCharacterCount()).isZero();
        assertThat(materialContentRepository.findAll()).isEmpty();
    }

    @Covers("53:AC-20")
    @Test
    void 삭제된_자료의_글_뽑기가_실패해도_자료는_그대로다() {
        Material material = deletedMaterial();

        materialManager.failExtraction(material.getId(), FailureReason.ENCODING_FAILED);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.EXTRACTING);
        assertThat(saved.getFailureReason()).isNull();
    }

    @Covers("53:AC-20")
    @Test
    void 삭제된_자료는_멈춘_글_뽑기로_정리되지_않는다() {
        Material material = deletedMaterial();
        LocalDateTime createdAt = material.getCreatedAt();

        materialManager.failStuckExtractions(createdAt.plusMinutes(10));

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.EXTRACTING);
        assertThat(saved.getFailureReason()).isNull();
    }

    @Covers("57:AC-1")
    @Test
    void 글을_붙여넣으면_원본_파일_없는_TEXT_자료가_그_글을_원문으로_회차를_나누는_중이_된다() {
        String text = "가나다라마바사 아자차카타파하\n가나다라마바사 아자차카타파하";

        Material material = materialManager.paste(MEMBER_ID, "붙여넣은 글", text);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getInputType()).isEqualTo(InputType.TEXT);
        assertThat(saved.getSourceFiles()).isEmpty();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.SPLITTING);
        assertThat(saved.getCharacterCount()).isEqualTo(30);
        assertThat(materialContentRepository.findAll()).singleElement().satisfies(materialContent -> {
            assertThat(materialContent.getMaterialId()).isEqualTo(material.getId());
            assertThat(materialContent.getContent()).containsExactly(new FileText(null, text));
        });
    }

    @Covers({"289:AC-2", "R-MAT-14"})
    @Test
    void NUL_문자가_있는_글을_붙여넣으면_NUL_문자를_뺀_글이_원문이_된다() {
        String text = "가".repeat(20) + "\0" + "나".repeat(10);

        Material material = materialManager.paste(MEMBER_ID, "붙여넣은 글", text);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getCharacterCount()).isEqualTo(30);
        assertThat(materialContentRepository.findAll()).singleElement()
            .satisfies(
                materialContent -> assertThat(materialContent.getContent())
                    .containsExactly(new FileText(null, "가".repeat(20) + "나".repeat(10)))
            );
    }

    @Covers("289:AC-2")
    @Test
    void NUL_문자를_빼면_30자보다_짧은_글은_붙여넣지_못한다() {
        String text = "가".repeat(29) + "\0";

        assertThatThrownBy(() -> materialManager.paste(MEMBER_ID, "붙여넣은 글", text))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.MATERIAL_TEXT_TOO_SHORT);
        assertThat(materialRepository.findAll()).isEmpty();
    }

    @Covers({"57:AC-5", "286:AC-4"})
    @Test
    void 글을_붙여넣으면_그_자료의_원문_저장_이벤트가_한_번_나간다(ApplicationEvents events) {
        LocalDateTime before = LocalDateTime.now();

        Material material = materialManager.paste(MEMBER_ID, "붙여넣은 글", "가".repeat(30));

        LocalDateTime after = LocalDateTime.now();
        assertThat(events.stream(MaterialExtractedEvent.class)).singleElement().satisfies(event -> {
            assertThat(event.materialId()).isEqualTo(material.getId());
            assertThat(event.requestedAt()).isBetween(before, after);
        });
    }

    @Covers("57:AC-6")
    @Test
    void 풀어_쓴_자모로_붙여넣은_글은_NFC로_맞춰_저장하고_맞춘_글로_센다() {
        String nfc = "가".repeat(30);
        String nfd = Normalizer.normalize(nfc, Normalizer.Form.NFD);

        Material material = materialManager.paste(MEMBER_ID, "붙여넣은 글", nfd);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getCharacterCount()).isEqualTo(30);
        assertThat(materialContentRepository.findAll()).singleElement()
            .satisfies(
                materialContent -> assertThat(materialContent.getContent())
                    .containsExactly(new FileText(null, nfc))
            );
    }

    @Covers("57:AC-2")
    @Test
    void 분량_밖의_글을_붙여넣으면_자료가_저장되지_않는다() {
        assertThatThrownBy(() -> materialManager.paste(MEMBER_ID, "붙여넣은 글", "가".repeat(29)))
            .isInstanceOf(CustomException.class);

        assertThat(materialRepository.findAll()).isEmpty();
        assertThat(materialContentRepository.findAll()).isEmpty();
    }

    @Covers("174:AC-1")
    @Test
    void 자료를_지우면_자료와_자료_본문이_넘긴_시각으로_삭제_상태가_된다() {
        Material material = materialRepository.save(
            MaterialFixture.material()
                .memberId(MEMBER_ID)
                .processingStatus(ProcessingStatus.CONFIRMED)
                .create()
        );
        materialContentRepository.save(
            MaterialContentFixture.materialContent()
                .materialId(material.getId())
                .create()
        );

        materialManager.delete(MEMBER_ID, material.getId(), DELETED_AT);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.isDeleted()).isTrue();
        assertThat(saved.getDeletedAt()).isEqualTo(DELETED_AT);
        assertThat(materialContentRepository.findAll()).singleElement().satisfies(materialContent -> {
            assertThat(materialContent.isDeleted()).isTrue();
            assertThat(materialContent.getDeletedAt()).isEqualTo(DELETED_AT);
        });
    }

    @Covers("174:AC-1")
    @Test
    void 다시_나누기가_실패한_자료를_지워도_처리_상태와_실패_이유는_그대로다() {
        Material material = materialRepository.save(
            MaterialFixture.material()
                .memberId(MEMBER_ID)
                .processingStatus(ProcessingStatus.DRAFT)
                .failureReason(FailureReason.SPLIT_FAILED)
                .create()
        );

        materialManager.delete(MEMBER_ID, material.getId(), DELETED_AT);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.isDeleted()).isTrue();
        assertThat(saved.getProcessingStatus()).isEqualTo(ProcessingStatus.DRAFT);
        assertThat(saved.getFailureReason()).isEqualTo(FailureReason.SPLIT_FAILED);
    }

    @Covers("174:AC-1")
    @Test
    void 자료를_지우면_그_자료의_식별자와_지운_시각을_담은_삭제_이벤트가_한_번_나간다(ApplicationEvents events) {
        Material material = materialRepository.save(
            MaterialFixture.material()
                .memberId(MEMBER_ID)
                .create()
        );

        materialManager.delete(MEMBER_ID, material.getId(), DELETED_AT);

        assertThat(events.stream(MaterialDeletedEvent.class)).containsExactly(
            new MaterialDeletedEvent(material.getId(), DELETED_AT)
        );
    }

    @Covers("174:AC-2")
    @Test
    void 자료를_지워도_같은_회원의_다른_자료와_그_자료_본문은_삭제_상태가_아니다() {
        Material material = materialRepository.save(
            MaterialFixture.material()
                .memberId(MEMBER_ID)
                .create()
        );
        Material other = materialRepository.save(
            MaterialFixture.material()
                .memberId(MEMBER_ID)
                .create()
        );
        materialContentRepository.save(
            MaterialContentFixture.materialContent()
                .materialId(material.getId())
                .create()
        );
        MaterialContent otherContent = materialContentRepository.save(
            MaterialContentFixture.materialContent()
                .materialId(other.getId())
                .create()
        );

        materialManager.delete(MEMBER_ID, material.getId(), DELETED_AT);

        assertThat(materialRepository.findById(other.getId()).orElseThrow().isDeleted()).isFalse();
        assertThat(materialContentRepository.findById(otherContent.getId()).orElseThrow().isDeleted()).isFalse();
    }

    @Covers("174:AC-3")
    @Test
    void 자료_본문이_없는_글을_뽑는_중인_자료도_지운다() {
        Material material = materialRepository.save(
            MaterialFixture.material()
                .memberId(MEMBER_ID)
                .processingStatus(ProcessingStatus.EXTRACTING)
                .create()
        );

        materialManager.delete(MEMBER_ID, material.getId(), DELETED_AT);

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.isDeleted()).isTrue();
        assertThat(saved.getDeletedAt()).isEqualTo(DELETED_AT);
    }

    @Covers("174:AC-6")
    @Test
    void 다른_회원의_자료를_지우면_거절되고_그_자료는_삭제_상태가_아니다(ApplicationEvents events) {
        Material material = materialRepository.save(
            MaterialFixture.material()
                .memberId(MEMBER_ID)
                .create()
        );
        long otherMemberId = 2L;

        assertThatThrownBy(() -> materialManager.delete(otherMemberId, material.getId(), DELETED_AT))
            .isInstanceOf(CustomException.class)
            .extracting(ex -> ((CustomException) ex).getErrorCode())
            .isEqualTo(ErrorCode.DEFAULT_NOT_FOUND);

        assertThat(materialRepository.findById(material.getId()).orElseThrow().isDeleted()).isFalse();
        assertThat(events.stream(MaterialDeletedEvent.class)).isEmpty();
    }

    @Covers({"150:AC-3", "R-MAT-3"})
    @Test
    void 공백뿐인_글을_붙여넣으면_분량_밖으로_거절되고_자료가_저장되지_않는다() {
        // 줄바꿈을 빼고 세어도 40자라 정리하지 않으면 분량 안이다
        String blank = " \t".repeat(20) + "\n";

        assertThatThrownBy(() -> materialManager.paste(MEMBER_ID, "붙여넣은 글", blank))
            .isInstanceOfSatisfying(
                CustomException.class,
                exception -> assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.MATERIAL_TEXT_TOO_SHORT)
            );

        assertThat(materialRepository.findAll()).isEmpty();
        assertThat(materialContentRepository.findAll()).isEmpty();
    }

    @Covers("173:AC-1")
    @Test
    void 자료의_이름을_바꾸면_다시_읽은_자료의_이름이_바뀐_이름이다() {
        Material material = draftMaterial(MEMBER_ID, "한국사 핵심정리");

        materialManager.rename(MEMBER_ID, material.getId(), "한국사 총정리");

        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getTitle()).isEqualTo("한국사 총정리");
    }

    @Covers("173:AC-4")
    @Test
    void 같은_회원의_다른_자료와_같은_이름으로_바꾸면_두_자료의_이름이_같다() {
        Material other = draftMaterial(MEMBER_ID, "한국사 총정리");
        Material material = draftMaterial(MEMBER_ID, "한국사 핵심정리");

        materialManager.rename(MEMBER_ID, material.getId(), "한국사 총정리");

        assertThat(materialRepository.findAllById(List.of(other.getId(), material.getId())))
            .extracting(Material::getTitle)
            .containsExactly("한국사 총정리", "한국사 총정리");
    }

    @Covers("173:AC-6")
    @Test
    void 다른_회원의_자료는_이름을_바꾸지_못하고_저장된_이름이_그대로다() {
        Material material = draftMaterial(2L, "한국사 핵심정리");

        assertThatThrownBy(() -> materialManager.rename(MEMBER_ID, material.getId(), "한국사 총정리"))
            .isInstanceOf(CustomException.class)
            .extracting(ex -> ((CustomException) ex).getErrorCode())
            .isEqualTo(ErrorCode.DEFAULT_NOT_FOUND);
        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getTitle()).isEqualTo("한국사 핵심정리");
    }

    @Covers("173:AC-6")
    @Test
    void 삭제된_자료는_이름을_바꾸지_못하고_저장된_이름이_그대로다() {
        Material material = draftMaterial(MEMBER_ID, "한국사 핵심정리");
        material.delete(LocalDateTime.now());
        materialRepository.save(material);

        assertThatThrownBy(() -> materialManager.rename(MEMBER_ID, material.getId(), "한국사 총정리"))
            .isInstanceOf(CustomException.class)
            .extracting(ex -> ((CustomException) ex).getErrorCode())
            .isEqualTo(ErrorCode.DEFAULT_NOT_FOUND);
        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        assertThat(saved.getTitle()).isEqualTo("한국사 핵심정리");
    }

    @Covers("164:AC-16")
    @Test
    void 다른_요청이_자료를_1초_넘게_잡고_있으면_최근_학습_시각을_바꾸지_않고_DB_오류가_난다() throws Exception {
        LocalDateTime studiedAt = LocalDateTime.of(2026, 12, 12, 10, 0);
        Material material = materialRepository.save(
            MaterialFixture.material()
                .memberId(MEMBER_ID)
                .create()
        );
        CountDownLatch locked = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        ExecutorService executor = Executors.newSingleThreadExecutor();
        CompletableFuture<Void> holder = CompletableFuture.runAsync(
            () -> new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
                materialRepository
                    .findWithLockByIdAndMemberIdAndStatus(material.getId(), MEMBER_ID, EntityStatus.ACTIVE);
                locked.countDown();
                awaitQuietly(release);
            }),
            executor
        );
        locked.await(5, TimeUnit.SECONDS);
        long startedNanos = System.nanoTime();

        try {
            assertThatThrownBy(() -> materialManager.recordStudied(material.getId(), studiedAt))
                .isInstanceOf(DataAccessException.class);
            assertThat(Duration.ofNanos(System.nanoTime() - startedNanos))
                .isGreaterThanOrEqualTo(Duration.ofSeconds(1))
                .isLessThan(Duration.ofSeconds(3));
        } finally {
            release.countDown();
            holder.get(5, TimeUnit.SECONDS);
            executor.shutdown();
        }
        assertThat(materialRepository.findById(material.getId()).orElseThrow().getLastStudiedAt()).isNull();
    }

    @Covers("184:AC-1")
    @Test
    void 삭제_상태로_보관_기간이_지난_자료를_정리하면_자료와_자료_본문의_행이_없다() {
        Material material = deletedMaterial(ProcessingStatus.CONFIRMED, purgeBefore().minusDays(1));
        materialContentRepository.save(
            MaterialContentFixture.materialContent()
                .materialId(material.getId())
                .create()
        );

        materialManager.purgeDeleted(PURGE_NOW);

        assertThat(materialRepository.findAll()).isEmpty();
        assertThat(materialContentRepository.findAll()).isEmpty();
    }

    @Covers("184:AC-1")
    @Test
    void 삭제_상태로_보관_기간이_지난_자료를_정리하면_그_자료의_식별자_전부를_담은_자료_정리_이벤트가_한_번_나간다(ApplicationEvents events) {
        Material first = deletedMaterial(ProcessingStatus.CONFIRMED, purgeBefore().minusDays(1));
        Material second = deletedMaterial(ProcessingStatus.DRAFT, purgeBefore().minusDays(2));

        materialManager.purgeDeleted(PURGE_NOW);

        assertThat(events.stream(MaterialsPurgedEvent.class)).singleElement()
            .satisfies(
                event -> assertThat(event.materialIds()).containsExactlyInAnyOrder(first.getId(), second.getId())
            );
    }

    @Covers({"184:AC-2", "R-MAT-12"})
    @ParameterizedTest(name = "지운 시각이 정리 기준 시각보다 {0}초 늦다 → 남는다: {1}")
    @CsvSource({
        "1, true",
        "0, false",
        "-1, false"
    })
    void 지운_시각이_정리_기준_시각과_같거나_이른_자료만_정리된다(long secondsAfterPurgeBefore, boolean remains) {
        Material material = deletedMaterial(
            ProcessingStatus.CONFIRMED,
            purgeBefore().plusSeconds(secondsAfterPurgeBefore)
        );

        materialManager.purgeDeleted(PURGE_NOW);

        assertThat(materialRepository.existsById(material.getId())).isEqualTo(remains);
    }

    @Covers("184:AC-3")
    @Test
    void 삭제_상태가_아닌_자료는_오래되어도_정리되지_않고_자료_정리_이벤트도_나가지_않는다(ApplicationEvents events) {
        Material material = materialRepository.save(
            MaterialFixture.material()
                .memberId(MEMBER_ID)
                .processingStatus(ProcessingStatus.CONFIRMED)
                .create()
        );
        LocalDateTime oneYearLater = material.getCreatedAt().plusYears(1);

        materialManager.purgeDeleted(oneYearLater);

        assertThat(materialRepository.existsById(material.getId())).isTrue();
        assertThat(events.stream(MaterialsPurgedEvent.class)).isEmpty();
    }

    @Covers("184:AC-4")
    @Test
    void 자료를_정리해도_정리하지_않을_같은_회원의_자료와_그_자료_본문의_행은_그대로다() {
        Material purged = deletedMaterial(ProcessingStatus.CONFIRMED, purgeBefore().minusDays(1));
        Material kept = deletedMaterial(ProcessingStatus.CONFIRMED, purgeBefore().plusDays(1));
        materialContentRepository.save(
            MaterialContentFixture.materialContent()
                .materialId(purged.getId())
                .create()
        );
        MaterialContent keptContent = materialContentRepository.save(
            MaterialContentFixture.materialContent()
                .materialId(kept.getId())
                .create()
        );

        materialManager.purgeDeleted(PURGE_NOW);

        assertThat(materialRepository.findAll()).extracting(Material::getId).containsExactly(kept.getId());
        assertThat(materialContentRepository.findAll()).extracting(MaterialContent::getId)
            .containsExactly(keptContent.getId());
    }

    @Covers({"184:AC-5", "R-MAT-12"})
    @Test
    void 자료_본문이_없는_글을_뽑는_중인_자료도_삭제_상태로_보관_기간이_지났으면_정리된다() {
        Material material = deletedMaterial(ProcessingStatus.EXTRACTING, purgeBefore().minusDays(1));

        materialManager.purgeDeleted(PURGE_NOW);

        assertThat(materialRepository.existsById(material.getId())).isFalse();
    }

    private LocalDateTime purgeBefore() {
        return PURGE_NOW.minus(purgeProperties.retention());
    }

    private Material deletedMaterial(ProcessingStatus processingStatus, LocalDateTime deletedAt) {
        Material material = MaterialFixture.material()
            .memberId(MEMBER_ID)
            .processingStatus(processingStatus)
            .create();
        material.delete(deletedAt);

        return materialRepository.save(material);
    }

    private static void awaitQuietly(CountDownLatch latch) {
        try {
            latch.await(10, TimeUnit.SECONDS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    private Material draftMaterial(Long memberId, String title) {
        return materialRepository.save(
            MaterialFixture.material()
                .memberId(memberId)
                .title(title)
                .processingStatus(ProcessingStatus.DRAFT)
                .create()
        );
    }

    private Material deletedMaterial() {
        Material material = materialManager.upload(MEMBER_ID, "생물", List.of(file("1주차.txt")));
        Material saved = materialRepository.findById(material.getId()).orElseThrow();
        saved.delete(LocalDateTime.now());
        return materialRepository.save(saved);
    }

    private MaterialFile file(String fileName) {
        byte[] content = "가".repeat(30).getBytes();
        return new MaterialFile(fileName, content, content.length);
    }

}
