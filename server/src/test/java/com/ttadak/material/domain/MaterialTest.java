package com.ttadak.material.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.material.fixture.MaterialContentFixture;
import com.ttadak.material.fixture.MaterialFixture;
import com.ttadak.shared.Covers;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import com.ttadak.shared.error.FieldViolation;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.util.ReflectionTestUtils;

class MaterialTest {

    @Covers({"R-MAT-1", "53:AC-4", "173:AC-3"})
    @ParameterizedTest(name = "{0}자")
    @ValueSource(ints = {1, 30})
    void 이름이_1자_이상_30자_이하이면_자료가_올라간다(int length) {
        String title = "가".repeat(length);

        Material material = MaterialFixture.material()
            .title(title)
            .create();

        assertThat(material.getTitle()).isEqualTo(title);
    }

    @Covers({"R-MAT-1", "53:AC-4"})
    @Test
    void 이름의_앞뒤_공백은_지우고_지운_뒤의_길이로_검사한다() {
        String title = "가".repeat(30);

        Material material = MaterialFixture.material()
            .title(" 　" + title + " ")
            .create();

        assertThat(material.getTitle()).isEqualTo(title);
    }

    @Covers({"R-MAT-1", "53:AC-4", "173:AC-3"})
    @ParameterizedTest(name = "\"{0}\"")
    @ValueSource(strings = {"", "   ", "　", "가나다라마바사아자차카타파하가나다라마바사아자차카타파하가나다"})
    void 이름이_비었거나_공백만_있거나_30자를_넘으면_자료를_올리지_못한다(String title) {
        MaterialFixture fixture = MaterialFixture.material()
            .title(title);

        assertThatThrownBy(fixture::create)
            .isInstanceOf(CustomException.class)
            .satisfies(ex -> {
                CustomException exception = (CustomException) ex;
                assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_VALIDATION_FAILED);
                assertThat(exception.getErrors()).containsExactly(
                    new FieldViolation("title", "자료 이름은 1자 이상 30자 이하여야 합니다.")
                );
            });
    }

    @Covers({"289:AC-3", "R-MAT-14"})
    @Test
    void 올리는_자료의_이름은_NUL_문자를_지운_뒤의_길이로_검사하고_저장한다() {
        String title = "가".repeat(30);

        Material material = MaterialFixture.material()
            .title("\0 " + title + "\0")
            .create();

        assertThat(material.getTitle()).isEqualTo(title);
    }

    @Covers({"289:AC-3", "R-MAT-14"})
    @Test
    void 붙여넣는_자료의_이름에서_NUL_문자를_지운다() {
        Material material = Material.paste(1L, "붙여넣은\0 글", new FileText(null, "가".repeat(30)));

        assertThat(material.getTitle()).isEqualTo("붙여넣은 글");
    }

    @Covers({"289:AC-3", "R-MAT-14"})
    @Test
    void 바꾸는_자료의_이름에서_NUL_문자를_지운다() {
        Material material = MaterialFixture.material()
            .processingStatus(ProcessingStatus.DRAFT)
            .create();

        material.rename("한국사\0 총정리");

        assertThat(material.getTitle()).isEqualTo("한국사 총정리");
    }

    @Covers({"289:AC-4", "R-MAT-14"})
    @Test
    void NUL_문자를_빼면_빈_이름으로는_바꾸지_못하고_이름이_그대로다() {
        Material material = MaterialFixture.material()
            .title("한국사 핵심정리")
            .processingStatus(ProcessingStatus.DRAFT)
            .create();

        assertThatThrownBy(() -> material.rename("\0 \0"))
            .isInstanceOf(CustomException.class)
            .satisfies(ex -> {
                CustomException exception = (CustomException) ex;
                assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_VALIDATION_FAILED);
                assertThat(exception.getErrors()).containsExactly(
                    new FieldViolation("title", "자료 이름은 1자 이상 30자 이하여야 합니다.")
                );
            });
        assertThat(material.getTitle()).isEqualTo("한국사 핵심정리");
    }

    @Covers({"R-MAT-2", "53:AC-6"})
    @ParameterizedTest(name = "파일 {0}개")
    @ValueSource(ints = {1, 10})
    void 파일로_올린_자료의_원본_파일이_1개_이상_10개_이하이면_자료가_올라간다(int count) {
        Material material = MaterialFixture.material()
            .sourceFiles(sourceFiles(count))
            .create();

        assertThat(material.getSourceFiles()).hasSize(count);
    }

    @Covers({"R-MAT-2", "53:AC-6"})
    @ParameterizedTest(name = "파일 {0}개")
    @ValueSource(ints = {0, 11})
    void 파일로_올린_자료의_원본_파일이_없거나_10개를_넘으면_자료를_올리지_못한다(int count) {
        MaterialFixture fixture = MaterialFixture.material()
            .sourceFiles(sourceFiles(count));

        assertThatThrownBy(fixture::create)
            .isInstanceOf(CustomException.class)
            .satisfies(ex -> {
                CustomException exception = (CustomException) ex;
                assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_VALIDATION_FAILED);
                assertThat(exception.getErrors()).containsExactly(
                    new FieldViolation("files", "파일은 1개 이상 10개 이하여야 합니다.")
                );
            });
    }

    @Covers({"R-MAT-3", "53:AC-2", "53:AC-16"})
    @ParameterizedTest(name = "{0}자")
    @ValueSource(ints = {30, 100_000})
    void 분량_안의_원문으로_글_뽑기를_마치면_글자_수를_갖고_회차를_나누는_중이_된다(int length) {
        Material material = extractingMaterial();

        material.completeExtraction(List.of(new FileText(1, "가".repeat(length))));

        assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.SPLITTING);
        assertThat(material.getCharacterCount()).isEqualTo(length);
        assertThat(material.getFailureReason()).isNull();
    }

    @Covers({"53:AC-2", "R-MAT-8"})
    @Test
    void 글_뽑기를_마치면_원문을_가진_자료_본문을_돌려준다() {
        Material material = extractingMaterial();
        List<FileText> content = List.of(new FileText(1, "가".repeat(30)));

        Optional<MaterialContent> materialContent = material.completeExtraction(content);

        assertThat(materialContent).hasValueSatisfying(value -> {
            assertThat(value.getMaterialId()).isEqualTo(material.getId());
            assertThat(value.getContent()).isEqualTo(content);
        });
    }

    @Covers("53:AC-15")
    @Test
    void 글자_수는_모든_파일별_글의_글자_수를_더한_값이다() {
        Material material = extractingMaterial();

        material.completeExtraction(List.of(new FileText(1, "가".repeat(20)), new FileText(2, "나".repeat(15))));

        assertThat(material.getCharacterCount()).isEqualTo(35);
    }

    @Covers({"R-MAT-3", "53:AC-16"})
    @ParameterizedTest(name = "{0}자 → {1}")
    @CsvSource({
        "29, TOO_SHORT",
        "100001, TOO_LONG"
    })
    void 분량_밖의_원문으로_글_뽑기를_마치면_실패하고_자료_본문이_없다(int length, FailureReason expected) {
        Material material = extractingMaterial();

        Optional<MaterialContent> materialContent = material
            .completeExtraction(List.of(new FileText(1, "가".repeat(length))));

        assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(material.getFailureReason()).isEqualTo(expected);
        assertThat(material.getCharacterCount()).isZero();
        assertThat(materialContent).isEmpty();
    }

    @Covers({"R-MAT-6", "53:AC-19"})
    @Test
    void 글_뽑기에_실패한_자료의_글_뽑기가_늦게_끝나도_바뀌지_않는다() {
        Material material = extractingMaterial();
        material.failExtraction(FailureReason.EXTRACTION_FAILED);

        Optional<MaterialContent> materialContent = material
            .completeExtraction(List.of(new FileText(1, "가".repeat(30))));

        assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(material.getFailureReason()).isEqualTo(FailureReason.EXTRACTION_FAILED);
        assertThat(material.getCharacterCount()).isZero();
        assertThat(materialContent).isEmpty();
    }

    @Covers({"R-MAT-6", "R-MAT-7"})
    @Test
    void 글_뽑기에_실패하면_실패하고_실패_이유를_갖는다() {
        Material material = extractingMaterial();

        material.failExtraction(FailureReason.ENCODING_FAILED);

        assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(material.getFailureReason()).isEqualTo(FailureReason.ENCODING_FAILED);
    }

    @Covers({"125:AC-1", "R-MAT-9"})
    @Test
    void 파일_하나를_가리키는_글_뽑기_실패면_그_원본_파일만_표시하고_그_이름이_실패한_파일_이름이다() {
        Material material = MaterialFixture.material()
            .sourceFiles(sourceFiles(2))
            .create();

        material.failExtractionOnFile(FailureReason.ENCODING_FAILED, 2);

        assertThat(material.getSourceFiles()).containsExactly(
            new SourceFile(1, "1주차.txt", FileFormat.TXT),
            new SourceFile(2, "2주차.txt", FileFormat.TXT, true)
        );
        assertThat(material.failedFileName()).isEqualTo("2주차.txt");
    }

    @Covers({"125:AC-3", "R-MAT-9"})
    @Test
    void 파일_하나를_가리키지_않는_글_뽑기_실패면_원본_파일을_표시하지_않고_실패한_파일_이름이_없다() {
        Material material = MaterialFixture.material()
            .sourceFiles(sourceFiles(2))
            .create();

        material.failExtraction(FailureReason.EXTRACTION_FAILED);

        assertThat(material.getSourceFiles()).noneMatch(SourceFile::failed);
        assertThat(material.failedFileName()).isNull();
    }

    @Covers({"125:AC-3", "R-MAT-9"})
    @ParameterizedTest(name = "{0}자")
    @ValueSource(ints = {29, 100_001})
    void 분량_밖이라_실패한_자료는_실패한_파일_이름이_없다(int length) {
        Material material = extractingMaterial();

        material.completeExtraction(List.of(new FileText(1, "가".repeat(length))));

        assertThat(material.getSourceFiles()).noneMatch(SourceFile::failed);
        assertThat(material.failedFileName()).isNull();
    }

    @Covers("125:AC-4")
    @ParameterizedTest
    @EnumSource(value = ProcessingStatus.class, names = {"EXTRACTING", "SPLITTING", "DRAFT", "CONFIRMED"})
    void 실패하지_않은_자료는_실패한_파일_이름이_없다(ProcessingStatus processingStatus) {
        Material material = MaterialFixture.material()
            .sourceFiles(List.of(new SourceFile(1, "1주차.txt", FileFormat.TXT, true)))
            .processingStatus(processingStatus)
            .create();

        assertThat(material.failedFileName()).isNull();
    }

    @Covers({"R-MAT-6", "R-MAT-9"})
    @Test
    void 글_뽑기를_마친_자료의_글_뽑기가_늦게_파일_하나를_가리켜_실패해도_원본_파일을_표시하지_않는다() {
        Material material = extractingMaterial();
        material.completeExtraction(List.of(new FileText(1, "가".repeat(30))));

        material.failExtractionOnFile(FailureReason.ENCODING_FAILED, 1);

        assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.SPLITTING);
        assertThat(material.getSourceFiles()).noneMatch(SourceFile::failed);
    }

    @Covers({"R-MAT-6", "53:AC-19"})
    @Test
    void 글_뽑기를_마친_자료의_글_뽑기가_늦게_실패해도_바뀌지_않는다() {
        Material material = extractingMaterial();
        material.completeExtraction(List.of(new FileText(1, "가".repeat(30))));

        material.failExtraction(FailureReason.EXTRACTION_FAILED);

        assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.SPLITTING);
        assertThat(material.getFailureReason()).isNull();
        assertThat(material.getCharacterCount()).isEqualTo(30);
    }

    @Covers({"82:AC-11", "R-MAT-6", "R-MAT-7"})
    @Test
    void 회차_나누기를_마치면_자료_본문에_초안이_저장되고_DRAFT가_되고_실패_이유가_없다() {
        Material material = MaterialFixture.material()
            .processingStatus(ProcessingStatus.SPLITTING)
            .create();
        MaterialContent materialContent = MaterialContentFixture.materialContent().create();
        List<DraftSection> draft = List.of(
            new DraftSection("선사 시대", List.of("뗀석기"), "구석기 시대 사람들은 뗀석기를 쓰며...")
        );

        material.completeSplitting(materialContent, draft);

        assertThat(materialContent.getDraft()).isEqualTo(draft);
        assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.DRAFT);
        assertThat(material.getFailureReason()).isNull();
    }

    @Covers({"82:AC-12", "84:AC-7", "R-MAT-6", "R-MAT-7"})
    @Test
    void 앞의_초안이_없는_자료의_회차_나누기가_실패하면_FAILED가_되고_실패_이유는_SPLIT_FAILED다() {
        Material material = MaterialFixture.material()
            .processingStatus(ProcessingStatus.SPLITTING)
            .create();
        MaterialContent materialContent = MaterialContentFixture.materialContent().create();

        material.failSplitting(materialContent);

        assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(material.getFailureReason()).isEqualTo(FailureReason.SPLIT_FAILED);
    }

    @Covers({"84:AC-6", "R-SECTION-7", "R-MAT-6", "R-MAT-7"})
    @Test
    void 앞의_초안이_있는_자료의_회차_나누기가_실패하면_초안이_그대로이고_DRAFT가_되고_실패_이유는_SPLIT_FAILED다() {
        Material material = MaterialFixture.material()
            .processingStatus(ProcessingStatus.SPLITTING)
            .create();
        List<DraftSection> draft = List.of(
            new DraftSection("선사 시대", List.of("뗀석기"), "구석기 시대 사람들은 뗀석기를 쓰며...")
        );
        MaterialContent materialContent = MaterialContentFixture.materialContent()
            .draft(draft)
            .create();

        material.failSplitting(materialContent);

        assertThat(materialContent.getDraft()).isEqualTo(draft);
        assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.DRAFT);
        assertThat(material.getFailureReason()).isEqualTo(FailureReason.SPLIT_FAILED);
    }

    @Covers({"82:AC-17", "84:AC-15", "R-MAT-6"})
    @Test
    void 회차를_나누는_중이_아닌_자료는_회차_나누기를_마쳐도_처리_상태와_초안이_그대로다() {
        Material material = MaterialFixture.material()
            .processingStatus(ProcessingStatus.FAILED)
            .failureReason(FailureReason.SPLIT_FAILED)
            .create();
        MaterialContent materialContent = MaterialContentFixture.materialContent().create();
        List<DraftSection> draft = List.of(
            new DraftSection("선사 시대", List.of("뗀석기"), "구석기 시대 사람들은 뗀석기를 쓰며...")
        );

        material.completeSplitting(materialContent, draft);

        assertThat(materialContent.getDraft()).isNull();
        assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(material.getFailureReason()).isEqualTo(FailureReason.SPLIT_FAILED);
    }

    @Covers({"84:AC-15", "R-MAT-6"})
    @Test
    void 정리가_앞의_초안으로_되돌린_자료는_초안_만들기를_늦게_마쳐도_초안과_처리_상태와_실패_이유가_그대로다() {
        Material material = MaterialFixture.material()
            .processingStatus(ProcessingStatus.DRAFT)
            .failureReason(FailureReason.SPLIT_FAILED)
            .create();
        List<DraftSection> previousDraft = List.of(
            new DraftSection("선사 시대", List.of("뗀석기"), "구석기 시대 사람들은 뗀석기를 쓰며...")
        );
        MaterialContent materialContent = MaterialContentFixture.materialContent()
            .draft(previousDraft)
            .create();
        List<DraftSection> lateDraft = List.of(
            new DraftSection("한국사", List.of("구석기"), "구석기 시대 사람들은 뗀석기를 쓰며...")
        );

        material.completeSplitting(materialContent, lateDraft);

        assertThat(materialContent.getDraft()).isEqualTo(previousDraft);
        assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.DRAFT);
        assertThat(material.getFailureReason()).isEqualTo(FailureReason.SPLIT_FAILED);
    }

    @Covers({"82:AC-17", "R-MAT-6"})
    @Test
    void 회차를_나누는_중이_아닌_자료는_회차_나누기가_실패해도_처리_상태와_실패_이유가_그대로다() {
        Material material = MaterialFixture.material()
            .processingStatus(ProcessingStatus.FAILED)
            .failureReason(FailureReason.TOO_SHORT)
            .create();
        MaterialContent materialContent = MaterialContentFixture.materialContent().create();

        material.failSplitting(materialContent);

        assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
        assertThat(material.getFailureReason()).isEqualTo(FailureReason.TOO_SHORT);
    }

    @Covers({"84:AC-1", "R-MAT-10", "R-MAT-6", "R-MAT-7"})
    @ParameterizedTest(name = "{0}, {1}")
    @CsvSource(value = {
        "DRAFT, null",
        "DRAFT, SPLIT_FAILED",
        "FAILED, SPLIT_FAILED"
    }, nullValues = "null")
    void 초안이거나_회차_나누기가_실패한_자료를_다시_나누면_회차를_나누는_중이_되고_실패_이유가_없다(
        ProcessingStatus processingStatus,
        FailureReason failureReason
    ) {
        Material material = MaterialFixture.material()
            .processingStatus(processingStatus)
            .failureReason(failureReason)
            .create();

        material.resplit();

        assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.SPLITTING);
        assertThat(material.getFailureReason()).isNull();
    }

    @Covers({"84:AC-2", "R-MAT-10"})
    @ParameterizedTest(name = "{0}, {1}")
    @CsvSource(value = {
        "EXTRACTING, null",
        "SPLITTING, null",
        "REFINING, null",
        "CONFIRMED, null",
        "FAILED, TOO_SHORT"
    }, nullValues = "null")
    void 원문이_없거나_나누는_중이거나_확정한_자료는_다시_나누지_못하고_처리_상태와_실패_이유가_그대로다(
        ProcessingStatus processingStatus,
        FailureReason failureReason
    ) {
        Material material = MaterialFixture.material()
            .processingStatus(processingStatus)
            .failureReason(failureReason)
            .create();

        assertThatThrownBy(material::resplit)
            .isInstanceOf(CustomException.class)
            .extracting(ex -> ((CustomException) ex).getErrorCode())
            .isEqualTo(ErrorCode.MATERIAL_NOT_SPLITTABLE);
        assertThat(material.getProcessingStatus()).isEqualTo(processingStatus);
        assertThat(material.getFailureReason()).isEqualTo(failureReason);
    }

    @Covers({"84:AC-1", "R-MAT-10", "R-MAT-6", "R-MAT-7"})
    @ParameterizedTest(name = "{0}, {1}")
    @CsvSource(value = {
        "DRAFT, null",
        "DRAFT, SPLIT_FAILED",
        "FAILED, SPLIT_FAILED"
    }, nullValues = "null")
    void 초안이거나_회차_나누기가_실패한_자료의_정제를_시작하면_정제하는_중이_되고_실패_이유가_없다(
        ProcessingStatus processingStatus,
        FailureReason failureReason
    ) {
        Material material = MaterialFixture.material()
            .processingStatus(processingStatus)
            .failureReason(failureReason)
            .create();

        material.refine();

        assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.REFINING);
        assertThat(material.getFailureReason()).isNull();
    }

    @Covers({"84:AC-2", "R-MAT-10"})
    @Test
    void 정제하는_중인_자료는_정제를_다시_시작하지_못하고_처리_상태가_그대로다() {
        Material material = MaterialFixture.material()
            .processingStatus(ProcessingStatus.REFINING)
            .create();

        assertThatThrownBy(material::refine)
            .isInstanceOf(CustomException.class)
            .extracting(ex -> ((CustomException) ex).getErrorCode())
            .isEqualTo(ErrorCode.MATERIAL_NOT_SPLITTABLE);
        assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.REFINING);
    }

    @Covers({"84:AC-8", "R-MAT-6", "R-MAT-7"})
    @Test
    void 정제하는_중인_자료의_초안_만들기를_마치면_자료_본문에_초안이_저장되고_DRAFT가_된다() {
        Material material = MaterialFixture.material()
            .processingStatus(ProcessingStatus.REFINING)
            .create();
        MaterialContent materialContent = MaterialContentFixture.materialContent().create();
        List<DraftSection> draft = List.of(
            new DraftSection("한국사", List.of("구석기"), "구석기 시대 사람들은 뗀석기를 쓰며...")
        );

        material.completeSplitting(materialContent, draft);

        assertThat(materialContent.getDraft()).isEqualTo(draft);
        assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.DRAFT);
        assertThat(material.getFailureReason()).isNull();
    }

    @Covers({"84:AC-13", "R-SECTION-7", "R-MAT-6", "R-MAT-7"})
    @Test
    void 앞의_초안이_있고_정제하는_중인_자료가_실패하면_초안이_그대로이고_DRAFT가_되고_실패_이유는_SPLIT_FAILED다() {
        Material material = MaterialFixture.material()
            .processingStatus(ProcessingStatus.REFINING)
            .create();
        List<DraftSection> draft = List.of(
            new DraftSection("선사 시대", List.of("뗀석기"), "구석기 시대 사람들은 뗀석기를 쓰며...")
        );
        MaterialContent materialContent = MaterialContentFixture.materialContent()
            .draft(draft)
            .create();

        material.failSplitting(materialContent);

        assertThat(materialContent.getDraft()).isEqualTo(draft);
        assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.DRAFT);
        assertThat(material.getFailureReason()).isEqualTo(FailureReason.SPLIT_FAILED);
    }

    @Covers({"86:AC-1", "R-MAT-6", "R-MAT-7"})
    @ParameterizedTest(name = "실패 이유 {0}")
    @CsvSource(value = {"null", "SPLIT_FAILED"}, nullValues = "null")
    void 초안인_자료를_확정하면_CONFIRMED가_되고_실패_이유가_없다(FailureReason failureReason) {
        Material material = MaterialFixture.material()
            .processingStatus(ProcessingStatus.DRAFT)
            .failureReason(failureReason)
            .create();

        material.confirm();

        assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.CONFIRMED);
        assertThat(material.getFailureReason()).isNull();
    }

    @Covers({"86:AC-11", "R-MAT-6"})
    @ParameterizedTest(name = "{0}, {1}")
    @CsvSource(value = {
        "EXTRACTING, null",
        "SPLITTING, null",
        "REFINING, null",
        "FAILED, SPLIT_FAILED",
        "CONFIRMED, null"
    }, nullValues = "null")
    void 초안이_아닌_자료는_확정하지_못하고_처리_상태와_실패_이유가_그대로다(
        ProcessingStatus processingStatus,
        FailureReason failureReason
    ) {
        Material material = MaterialFixture.material()
            .processingStatus(processingStatus)
            .failureReason(failureReason)
            .create();

        assertThatThrownBy(material::confirm)
            .isInstanceOf(CustomException.class)
            .extracting(ex -> ((CustomException) ex).getErrorCode())
            .isEqualTo(ErrorCode.MATERIAL_NOT_DRAFT);
        assertThat(material.getProcessingStatus()).isEqualTo(processingStatus);
        assertThat(material.getFailureReason()).isEqualTo(failureReason);
    }

    @Covers({"92:AC-1", "84:AC-14"})
    @ParameterizedTest
    @EnumSource(value = ProcessingStatus.class, names = {"EXTRACTING", "SPLITTING", "REFINING"})
    void 글을_뽑거나_회차를_나누는_중인_자료는_마지막_나누기_성공_여부가_없다(ProcessingStatus processingStatus) {
        Material material = MaterialFixture.material()
            .processingStatus(processingStatus)
            .create();

        assertThat(material.isSplitSucceeded()).isNull();
    }

    @Covers("92:AC-2")
    @ParameterizedTest
    @EnumSource(value = ProcessingStatus.class, names = {"DRAFT", "CONFIRMED"})
    void 실패_이유가_없는_초안이나_확정한_자료는_마지막_나누기에_성공했다(ProcessingStatus processingStatus) {
        Material material = MaterialFixture.material()
            .processingStatus(processingStatus)
            .create();

        assertThat(material.isSplitSucceeded()).isTrue();
    }

    @Covers({"92:AC-3", "92:AC-4"})
    @ParameterizedTest
    @CsvSource({
        "DRAFT, SPLIT_FAILED",
        "FAILED, SPLIT_FAILED",
        "FAILED, SCANNED_PDF"
    })
    void 다시_나누기가_실패한_초안이나_실패한_자료는_마지막_나누기에_실패했다(
        ProcessingStatus processingStatus,
        FailureReason failureReason
    ) {
        Material material = MaterialFixture.material()
            .processingStatus(processingStatus)
            .failureReason(failureReason)
            .create();

        assertThat(material.isSplitSucceeded()).isFalse();
    }

    @Covers("92:AC-4")
    @Test
    void 실패한_자료는_그_실패_이유를_알린다() {
        Material material = MaterialFixture.material()
            .processingStatus(ProcessingStatus.FAILED)
            .failureReason(FailureReason.SCANNED_PDF)
            .create();

        assertThat(material.failureReasonIfFailed()).isEqualTo(FailureReason.SCANNED_PDF);
    }

    @Covers("92:AC-3")
    @Test
    void 다시_나누기가_실패한_초안은_실패_이유를_알리지_않는다() {
        Material material = MaterialFixture.material()
            .processingStatus(ProcessingStatus.DRAFT)
            .failureReason(FailureReason.SPLIT_FAILED)
            .create();

        assertThat(material.failureReasonIfFailed()).isNull();
    }

    @Covers({"R-MAT-2", "R-MAT-3", "57:AC-1", "57:AC-4"})
    @ParameterizedTest(name = "{0}자")
    @ValueSource(ints = {30, 100_000})
    void 분량_안의_글을_붙여넣으면_원본_파일_없이_글을_뽑는_중인_TEXT_자료가_만들어진다(int length) {
        Material material = Material.paste(1L, "붙여넣은 글", new FileText(null, "가".repeat(length)));

        assertThat(material.getInputType()).isEqualTo(InputType.TEXT);
        assertThat(material.getSourceFiles()).isEmpty();
        assertThat(material.getProcessingStatus()).isEqualTo(ProcessingStatus.EXTRACTING);
        assertThat(material.getTitle()).isEqualTo("붙여넣은 글");
    }

    @Covers({"R-MAT-3", "57:AC-2", "57:AC-3"})
    @ParameterizedTest(name = "{0}")
    @MethodSource("outOfRangePastedTexts")
    void 분량_밖의_글을_붙여넣으면_자료를_만들지_못한다(String description, String text, ErrorCode expected) {
        FileText content = new FileText(null, text);

        assertThatThrownBy(() -> Material.paste(1L, "붙여넣은 글", content))
            .isInstanceOf(CustomException.class)
            .extracting(ex -> ((CustomException) ex).getErrorCode())
            .isEqualTo(expected);
    }

    static Stream<Arguments> outOfRangePastedTexts() {
        return Stream.of(
            Arguments.of("29자", "가".repeat(29), ErrorCode.MATERIAL_TEXT_TOO_SHORT),
            Arguments.of("29자와 줄바꿈", "가".repeat(29) + "\n", ErrorCode.MATERIAL_TEXT_TOO_SHORT),
            Arguments.of("100,001자", "가".repeat(100_001), ErrorCode.MATERIAL_TEXT_TOO_LONG)
        );
    }

    @Covers("85:AC-1")
    @Test
    void DRAFT인_자료는_초안_상태다() {
        Material material = MaterialFixture.material()
            .processingStatus(ProcessingStatus.DRAFT)
            .create();

        assertThat(material.isDraft()).isTrue();
    }

    @Covers("85:AC-2")
    @ParameterizedTest(name = "{0}")
    @EnumSource(value = ProcessingStatus.class, names = {"EXTRACTING", "SPLITTING", "FAILED", "CONFIRMED"})
    void DRAFT가_아닌_자료는_초안_상태가_아니다(ProcessingStatus processingStatus) {
        Material material = MaterialFixture.material()
            .processingStatus(processingStatus)
            .create();

        assertThat(material.isDraft()).isFalse();
    }

    @Covers("93:AC-1")
    @Test
    void CONFIRMED인_자료는_확정_상태다() {
        Material material = MaterialFixture.material()
            .processingStatus(ProcessingStatus.CONFIRMED)
            .create();

        assertThat(material.isConfirmed()).isTrue();
    }

    @Covers("93:AC-2")
    @ParameterizedTest(name = "{0}")
    @EnumSource(value = ProcessingStatus.class, names = {"EXTRACTING", "SPLITTING", "REFINING", "DRAFT", "FAILED"})
    void CONFIRMED가_아닌_자료는_확정_상태가_아니다(ProcessingStatus processingStatus) {
        Material material = MaterialFixture.material()
            .processingStatus(processingStatus)
            .create();

        assertThat(material.isConfirmed()).isFalse();
    }

    @Covers({"173:AC-1", "R-MAT-11"})
    @ParameterizedTest(name = "{0}")
    @EnumSource(value = ProcessingStatus.class, names = {"DRAFT", "CONFIRMED", "FAILED"})
    void 처리_중이_아닌_자료의_이름을_바꾸면_이름이_바뀐다(ProcessingStatus processingStatus) {
        Material material = MaterialFixture.material()
            .title("한국사 핵심정리")
            .processingStatus(processingStatus)
            .create();

        material.rename("한국사 총정리");

        assertThat(material.getTitle()).isEqualTo("한국사 총정리");
    }

    @Covers({"173:AC-2", "R-MAT-1"})
    @Test
    void 앞뒤에_공백이_있는_이름으로_바꾸면_공백을_지운_이름으로_바뀐다() {
        Material material = MaterialFixture.material()
            .processingStatus(ProcessingStatus.DRAFT)
            .create();

        material.rename(" 　한국사 총정리 ");

        assertThat(material.getTitle()).isEqualTo("한국사 총정리");
    }

    @Covers({"173:AC-5", "R-MAT-11"})
    @ParameterizedTest(name = "{0}")
    @EnumSource(value = ProcessingStatus.class, names = {"EXTRACTING", "SPLITTING", "REFINING"})
    void 처리_중인_자료는_이름을_바꾸지_못하고_이름이_그대로다(ProcessingStatus processingStatus) {
        Material material = MaterialFixture.material()
            .title("한국사 핵심정리")
            .processingStatus(processingStatus)
            .create();

        assertThatThrownBy(() -> material.rename("한국사 총정리"))
            .isInstanceOf(CustomException.class)
            .extracting(ex -> ((CustomException) ex).getErrorCode())
            .isEqualTo(ErrorCode.MATERIAL_PROCESSING);
        assertThat(material.getTitle()).isEqualTo("한국사 핵심정리");
    }

    @Covers({"173:AC-3", "R-MAT-1"})
    @Test
    void 규칙을_어긴_이름으로는_바꾸지_못하고_이름이_그대로다() {
        Material material = MaterialFixture.material()
            .title("한국사 핵심정리")
            .processingStatus(ProcessingStatus.DRAFT)
            .create();

        assertThatThrownBy(() -> material.rename("가".repeat(31)))
            .isInstanceOf(CustomException.class)
            .satisfies(ex -> {
                CustomException exception = (CustomException) ex;
                assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_VALIDATION_FAILED);
                assertThat(exception.getErrors()).containsExactly(
                    new FieldViolation("title", "자료 이름은 1자 이상 30자 이하여야 합니다.")
                );
            });
        assertThat(material.getTitle()).isEqualTo("한국사 핵심정리");
    }

    @Covers({"286:AC-3", "286:AC-4"})
    @ParameterizedTest(name = "요청한 지 {0}초")
    @CsvSource({
        "299, false",
        "300, false",
        "301, true"
    })
    void 회차_나누기는_요청한_지_5분을_넘긴_때에만_시간을_넘긴_것이다(long elapsedSeconds, boolean expected) {
        LocalDateTime requestedAt = LocalDateTime.of(2026, 12, 18, 12, 0, 0);

        boolean splitExpired = Material.isSplitExpired(requestedAt, requestedAt.plusSeconds(elapsedSeconds));

        assertThat(splitExpired).isEqualTo(expected);
    }

    private Material extractingMaterial() {
        Material material = MaterialFixture.material().create();
        ReflectionTestUtils.setField(material, "id", 1L);
        return material;
    }

    private List<SourceFile> sourceFiles(int count) {
        return IntStream.rangeClosed(1, count)
            .mapToObj(seq -> new SourceFile(seq, seq + "주차.txt", FileFormat.TXT))
            .toList();
    }

}
