package com.ttadak.section.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ttadak.shared.Covers;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import com.ttadak.shared.error.FieldViolation;
import java.text.Normalizer;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SectionTest {

    private static final Long MATERIAL_ID = 1L;
    private static final String CONTENT = "구석기 시대 사람들은 뗀석기를 쓰며 고인돌을 남겼다.";

    @Covers({"86:AC-4", "R-SECTION-5"})
    @ParameterizedTest(name = "{0}자")
    @ValueSource(ints = {1, 30})
    void 제목이_1자_이상_30자_이하이면_회차가_확정된다(int length) {
        String title = "가".repeat(length);
        DraftSection draftSection = DraftSection.adjusted(title, List.of("구석기"), CONTENT);

        Section section = Section.confirm(MATERIAL_ID, 1, draftSection);

        assertThat(section.getTitle()).isEqualTo(title);
    }

    @Covers({"86:AC-4", "R-SECTION-4", "R-SECTION-5"})
    @ParameterizedTest(name = "\"{0}\"")
    @ValueSource(strings = {"", "   ", "가나다라마바사아자차카타파하가나다라마바사아자차카타파하가나다", "선사\n시대", "선사\r\n시대"})
    void 제목이_공백뿐이거나_31자이거나_줄바꿈이_있으면_회차를_확정하지_못한다(String title) {
        DraftSection draftSection = DraftSection.adjusted(title, List.of("구석기"), CONTENT);

        assertThatThrownBy(() -> Section.confirm(MATERIAL_ID, 1, draftSection))
            .isInstanceOf(CustomException.class)
            .satisfies(ex -> {
                CustomException exception = (CustomException) ex;
                assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_VALIDATION_FAILED);
                assertThat(exception.getErrors())
                    .extracting(FieldViolation::field)
                    .containsExactly("sections[0].title");
            });
    }

    @Covers({"86:AC-5", "R-SECTION-6"})
    @ParameterizedTest(name = "키워드 {0}개")
    @ValueSource(ints = {1, 3})
    void 키워드가_1개_이상_3개_이하이면_회차가_확정된다(int count) {
        List<String> keywords = List.of("구석기", "뗀석기", "고인돌").subList(0, count);
        DraftSection draftSection = DraftSection.adjusted("선사 시대", keywords, CONTENT);

        Section section = Section.confirm(MATERIAL_ID, 1, draftSection);

        assertThat(section.getKeywords()).containsExactlyElementsOf(keywords);
    }

    @Covers({"86:AC-5", "R-SECTION-6"})
    @ParameterizedTest(name = "키워드 {0}개")
    @ValueSource(ints = {0, 4})
    void 키워드가_없거나_4개이면_회차를_확정하지_못한다(int count) {
        List<String> keywords = List.of("구석기", "뗀석기", "고인돌", "시대").subList(0, count);
        DraftSection draftSection = DraftSection.adjusted("선사 시대", keywords, CONTENT);

        assertThatThrownBy(() -> Section.confirm(MATERIAL_ID, 1, draftSection))
            .isInstanceOf(CustomException.class)
            .satisfies(ex -> {
                CustomException exception = (CustomException) ex;
                assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_VALIDATION_FAILED);
                assertThat(exception.getErrors())
                    .extracting(FieldViolation::field)
                    .containsExactly("sections[0].keywords");
            });
    }

    @Covers({"86:AC-5", "R-SECTION-6"})
    @ParameterizedTest(name = "\"{0}\"")
    @ValueSource(strings = {"뗀", "뗀석기를쓰며고인돌을남겼"})
    void 키워드가_1자_이상_12자_이하이면_회차가_확정된다(String keyword) {
        String content = "구석기 시대 사람들은 뗀석기를쓰며고인돌을남겼다.";
        DraftSection draftSection = DraftSection.adjusted("선사 시대", List.of(keyword), content);

        Section section = Section.confirm(MATERIAL_ID, 1, draftSection);

        assertThat(section.getKeywords()).containsExactly(keyword);
    }

    @Covers({"86:AC-5", "R-SECTION-6"})
    @ParameterizedTest(name = "\"{0}\"")
    @ValueSource(strings = {"", "   ", "뗀석기를쓰며고인돌을남겼다"})
    void 키워드가_공백뿐이거나_13자이면_회차를_확정하지_못한다(String keyword) {
        String content = "구석기 시대 사람들은 뗀석기를쓰며고인돌을남겼다.";
        DraftSection draftSection = DraftSection.adjusted("선사 시대", List.of("구석기", keyword), content);

        assertThatThrownBy(() -> Section.confirm(MATERIAL_ID, 1, draftSection))
            .isInstanceOf(CustomException.class)
            .satisfies(ex -> {
                CustomException exception = (CustomException) ex;
                assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_VALIDATION_FAILED);
                assertThat(exception.getErrors())
                    .extracting(FieldViolation::field)
                    .containsExactly("sections[0].keywords");
            });
    }

    @Covers({"86:AC-5", "R-SECTION-6"})
    @Test
    void 한_회차에_같은_키워드가_둘이면_회차를_확정하지_못한다() {
        DraftSection draftSection = DraftSection.adjusted("선사 시대", List.of("고인돌", " 고인돌"), CONTENT);

        assertThatThrownBy(() -> Section.confirm(MATERIAL_ID, 1, draftSection))
            .isInstanceOf(CustomException.class)
            .satisfies(ex -> {
                CustomException exception = (CustomException) ex;
                assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_VALIDATION_FAILED);
                assertThat(exception.getErrors())
                    .extracting(FieldViolation::field)
                    .containsExactly("sections[0].keywords");
            });
    }

    @Covers({"86:AC-5", "R-SECTION-6"})
    @Test
    void 키워드가_그_회차의_글에_없으면_회차를_확정하지_못한다() {
        DraftSection draftSection = DraftSection.adjusted("선사 시대", List.of("구석기", "빗살무늬토기"), CONTENT);

        assertThatThrownBy(() -> Section.confirm(MATERIAL_ID, 1, draftSection))
            .isInstanceOf(CustomException.class)
            .satisfies(ex -> {
                CustomException exception = (CustomException) ex;
                assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_VALIDATION_FAILED);
                assertThat(exception.getErrors())
                    .extracting(FieldViolation::field)
                    .containsExactly("sections[0].keywords");
            });
    }

    @Covers({"86:AC-5", "R-SECTION-6"})
    @Test
    void 자모로_나뉜_키워드는_합친_글자로_세고_글과_견준다() {
        String keyword = Normalizer.normalize("뗀석기를쓰며고인돌을남겼", Normalizer.Form.NFD);
        String content = "구석기 시대 사람들은 뗀석기를쓰며고인돌을남겼다.";
        DraftSection draftSection = DraftSection.adjusted("선사 시대", List.of(keyword), content);

        Section section = Section.confirm(MATERIAL_ID, 1, draftSection);

        assertThat(section.getKeywords()).containsExactly(keyword);
    }

    @Covers({"86:AC-6", "R-SECTION-4"})
    @ParameterizedTest(name = "\"{0}\"")
    @ValueSource(strings = {"", "  \n "})
    void 글이_공백뿐이면_회차를_확정하지_못한다(String content) {
        DraftSection draftSection = DraftSection.adjusted("선사 시대", List.of("구석기"), content);

        assertThatThrownBy(() -> Section.confirm(MATERIAL_ID, 1, draftSection))
            .isInstanceOf(CustomException.class)
            .satisfies(ex -> {
                CustomException exception = (CustomException) ex;
                assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.DEFAULT_VALIDATION_FAILED);
                assertThat(exception.getErrors())
                    .extracting(FieldViolation::field)
                    .containsExactly("sections[0].content");
            });
    }

    @Covers("93:AC-5")
    @Test
    void 회차의_예상_시간은_회차_글자_수로_계산한다() {
        DraftSection draftSection = DraftSection.adjusted("선사 시대", List.of("가"), "가".repeat(1_243));
        Section section = Section.confirm(MATERIAL_ID, 1, draftSection);

        int estimatedMinutes = section.estimatedMinutes();

        assertThat(estimatedMinutes).isEqualTo(12);
    }

    @Covers("86:AC-4")
    @Test
    void 오류가_가리키는_회차의_자리는_순서에서_1을_뺀_값이다() {
        DraftSection draftSection = DraftSection.adjusted(" ", List.of("구석기"), CONTENT);

        assertThatThrownBy(() -> Section.confirm(MATERIAL_ID, 2, draftSection))
            .isInstanceOf(CustomException.class)
            .satisfies(ex -> {
                CustomException exception = (CustomException) ex;
                assertThat(exception.getErrors())
                    .extracting(FieldViolation::field)
                    .containsExactly("sections[1].title");
            });
    }

}
