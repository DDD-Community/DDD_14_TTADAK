package com.ttadak.section.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import com.ttadak.shared.Covers;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import com.ttadak.shared.error.FieldViolation;
import java.text.Normalizer;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.util.ReflectionTestUtils;

class SectionTest {

    private static final Long MATERIAL_ID = 1L;
    private static final String CONTENT = "구석기 시대 사람들은 뗀석기를 쓰며 고인돌을 남겼다.";
    private static final Long SECTION_ID = 7L;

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

    @Covers({"256:AC-4", "R-SECTION-6"})
    @Test
    void 글에_있는_키워드가_4개이면_회차를_확정하지_못한다() {
        List<String> keywords = List.of("구석기", "뗀석기", "고인돌", "시대");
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
    void 자모로_나뉜_키워드는_합친_글자로_세고_글과_견준다() {
        String keyword = Normalizer.normalize("뗀석기를쓰며고인돌을남겼", Normalizer.Form.NFD);
        String content = "구석기 시대 사람들은 뗀석기를쓰며고인돌을남겼다.";
        DraftSection draftSection = DraftSection.adjusted("선사 시대", List.of(keyword), content);

        Section section = Section.confirm(MATERIAL_ID, 1, draftSection);

        assertThat(section.getKeywords()).containsExactly(keyword);
    }

    @Covers({"256:AC-1", "R-SECTION-6"})
    @Test
    void 키워드_가운데_글에_없는_것은_빠지고_글에_있는_것은_받은_차례대로_저장된다() {
        DraftSection draftSection = DraftSection.adjusted("선사 시대", List.of("고인돌", "빗살무늬토기", "구석기"), CONTENT);

        Section section = Section.confirm(MATERIAL_ID, 1, draftSection);

        assertThat(section.getKeywords()).containsExactly("고인돌", "구석기");
    }

    @Covers("256:AC-1")
    @Test
    void 글이_자모로_나뉘어_있어도_합친_글자의_키워드를_글에서_찾는다() {
        String content = Normalizer.normalize(CONTENT, Normalizer.Form.NFD);
        DraftSection draftSection = DraftSection.adjusted("선사 시대", List.of("고인돌"), content);

        Section section = Section.confirm(MATERIAL_ID, 1, draftSection);

        assertThat(section.getKeywords()).containsExactly("고인돌");
    }

    @Covers("256:AC-2")
    @ParameterizedTest(name = "{3}")
    @CsvSource({
        "빗살무늬토기, '  구석기 시대에는 뗀석기를 썼다.', 구석기, 글에 없는 키워드뿐",
        ", '구석기 시대에는 뗀석기를 썼다.', 구석기, 빈 키워드 목록",
        ", '가나다라마바사아자차카 시대', 가나다라마바사아자차카, 첫 낱말 11자",
        ", '가나다라마바사아자차카타 시대', 가나다라마바사아자차카타, 첫 낱말 12자",
        ", '가나다라마바사아자차카타파 시대', 가나다라마바사아자차카타, 첫 낱말 13자는 앞의 12자"
    })
    void 남는_키워드가_없으면_글의_첫_낱말의_앞_12자까지가_키워드로_저장된다(
        String keyword,
        String content,
        String expectedKeyword,
        String description
    ) {
        List<String> keywords = keyword == null ? List.of() : List.of(keyword);
        DraftSection draftSection = DraftSection.adjusted("선사 시대", keywords, content);

        Section section = Section.confirm(MATERIAL_ID, 1, draftSection);

        assertThat(section.getKeywords()).containsExactly(expectedKeyword);
    }

    @Covers({"256:AC-4", "R-SECTION-6"})
    @ParameterizedTest(name = "{1}")
    @CsvSource({
        "'구석기,뗀석기,고인돌,빗살무늬토기', 4번째가 글에 없음",
        "'빗살무늬토기와간석기유물들', 글에 없는 13자"
    })
    void 받은_키워드가_4개이거나_13자이면_글에_없는_키워드여도_회차를_확정하지_못한다(String keywords, String description) {
        DraftSection draftSection = DraftSection.adjusted("선사 시대", List.of(keywords.split(",")), CONTENT);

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

    @Covers({"149:AC-2", "R-SECTION-13"})
    @Test
    void 문장을_나누면_공백뿐인_줄을_건너뛰고_순번과_문단_순번을_매긴다() {
        Section section = savedSection("첫 문단이다.\n\n   \n둘째 문단이다. 다음 문장이다.");

        List<Sentence> sentences = section.splitSentences();

        assertThat(sentences)
            .extracting(Sentence::getSeq, Sentence::getParagraphSeq, Sentence::getText)
            .containsExactly(
                tuple(1, 1, "첫 문단이다."),
                tuple(2, 2, "둘째 문단이다."),
                tuple(3, 2, "다음 문장이다.")
            );
    }

    @Covers("149:AC-2")
    @Test
    void 문장은_두_문단에_걸치지_않는다() {
        Section section = savedSection("첫 문단의 끝 부호 없는 줄\n둘째 문단이다.");

        List<Sentence> sentences = section.splitSentences();

        assertThat(sentences)
            .extracting(Sentence::getParagraphSeq, Sentence::getText)
            .containsExactly(tuple(1, "첫 문단의 끝 부호 없는 줄"), tuple(2, "둘째 문단이다."));
    }

    @Covers({"149:AC-3", "R-SECTION-14"})
    @Test
    void 문장의_글은_문단의_글을_그대로_자르고_앞뒤_공백만_지운_글이고_회차를_가리킨다() {
        Section section = savedSection("  광합성은 빛을 쓴다. 1771년 J. Priestley가 처음 관찰했다.  ");

        List<Sentence> sentences = section.splitSentences();

        assertThat(sentences)
            .extracting(Sentence::getSectionId, Sentence::getText, Sentence::getCharacterCount)
            .containsExactly(
                tuple(SECTION_ID, "광합성은 빛을 쓴다.", 11),
                tuple(SECTION_ID, "1771년 J. Priestley가 처음 관찰했다.", 28)
            );
    }

    @Covers({"149:AC-15", "R-SECTION-13", "R-SECTION-14"})
    @ParameterizedTest(name = "{0}")
    @MethodSource("brokenSentences")
    void 나눈_문장이_결과_검사를_어기면_문장_만들기가_실패한다(String reason, List<String> texts) {
        Section section = savedSection("가나다 라마바.\n사아자.");
        List<Sentence> sentences = sentencesOf(texts);

        assertThatThrownBy(() -> section.verifySentences(sentences))
            .isInstanceOf(CustomException.class)
            .extracting("errorCode")
            .isEqualTo(ErrorCode.DEFAULT_INTERNAL_ERROR);
    }

    static Stream<Arguments> brokenSentences() {
        return Stream.of(
            Arguments.of("문장이 없음", List.of()),
            Arguments.of("회차의 글에 없는 글", List.of("가나다 라마바.", "사아자.", "차카타.")),
            Arguments.of("빠진 글", List.of("가나다 라마바.")),
            Arguments.of("순서가 바뀐 글", List.of("사아자.", "가나다 라마바."))
        );
    }

    @Covers({"149:AC-15", "R-SECTION-14"})
    @Test
    void 문장_사이와_문단_사이에_공백과_줄바꿈만_남은_문장은_결과_검사를_통과한다() {
        Section section = savedSection("가나다 라마바.\n사아자.");
        List<Sentence> sentences = sentencesOf(List.of("가나다", "라마바.", "사아자."));

        section.verifySentences(sentences);
    }

    private static Section savedSection(String content) {
        String keyword = content.strip().substring(0, 1);
        Section section = Section.confirm(MATERIAL_ID, 1, DraftSection.adjusted("광합성", List.of(keyword), content));
        ReflectionTestUtils.setField(section, "id", SECTION_ID);

        return section;
    }

    private static List<Sentence> sentencesOf(List<String> texts) {
        return IntStream.range(0, texts.size())
            .mapToObj(i -> Sentence.confirm(SECTION_ID, i + 1, 1, texts.get(i), List.of()))
            .toList();
    }

}
