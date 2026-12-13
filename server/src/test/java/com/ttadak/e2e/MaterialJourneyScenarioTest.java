package com.ttadak.e2e;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.material.domain.InputType;
import com.ttadak.material.domain.Material;
import com.ttadak.material.fixture.PdfFixture;
import com.ttadak.material.infrastructure.MaterialRepository;
import com.ttadak.section.domain.Section;
import com.ttadak.section.domain.Sentence;
import com.ttadak.section.domain.SplitMethod;
import com.ttadak.section.implement.SplitSection;
import com.ttadak.section.infrastructure.SectionRepository;
import com.ttadak.section.infrastructure.SentenceRepository;
import com.ttadak.section.presentation.dto.SectionConfirmRequest;
import com.ttadak.section.presentation.dto.SectionConfirmRequest.SectionRequest;
import com.ttadak.shared.Covers;
import com.ttadak.shared.E2ETest;
import com.ttadak.shared.FakeSectionSplitter;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;
import tools.jackson.databind.JsonNode;

@E2ETest
@ExtendWith(OutputCaptureExtension.class)
class MaterialJourneyScenarioTest {

    private static final String FIRST_TEXT = "고구려는 광개토대왕 때 영토를 크게 넓혔습니다. ".repeat(30).trim();
    private static final String SECOND_TEXT = "통일신라는 불교 문화를 꽃피웠습니다. ".repeat(40).trim();

    private static final String SHORT_TEXT = "고구려는 광개토대왕 때 영토를 크게 넓혔습니다. 통일신라는 불교 문화를 꽃피웠습니다.";

    private final ApiClient api;
    private final FakeSectionSplitter fakeSectionSplitter;
    private final MaterialRepository materialRepository;
    private final SectionRepository sectionRepository;
    private final SentenceRepository sentenceRepository;

    MaterialJourneyScenarioTest(
        @LocalServerPort int port,
        FakeSectionSplitter fakeSectionSplitter,
        MaterialRepository materialRepository,
        SectionRepository sectionRepository,
        SentenceRepository sentenceRepository
    ) {
        this.api = new ApiClient(port);
        this.fakeSectionSplitter = fakeSectionSplitter;
        this.materialRepository = materialRepository;
        this.sectionRepository = sectionRepository;
        this.sentenceRepository = sentenceRepository;
    }

    @BeforeEach
    void setUp() {
        fakeSectionSplitter.clear();
    }

    @Covers({"R-MAT-6", "R-SECTION-1", "R-SECTION-14", "208:AC-8"})
    @Test
    void 파일을_올려_나눈_초안을_다시_나누고_조정해_확정하면_회차와_문장이_저장되고_자료_이름을_바꿀_수_있다(CapturedOutput output) {
        fakeSectionSplitter.willAnswer(
            List.of(
                new SplitSection("삼국 시대", List.of("광개토대왕"), FIRST_TEXT),
                new SplitSection("남북국 시대", List.of("불교"), SECOND_TEXT)
            )
        );
        fakeSectionSplitter.willAnswer(
            List.of(
                new SplitSection("다시 나눈 첫째 회차", List.of("영토"), FIRST_TEXT),
                new SplitSection("다시 나눈 둘째 회차", List.of("문화를"), SECOND_TEXT)
            )
        );
        String accessToken = api.loginAndGetAccessToken("google-subject-1");
        byte[] file = (FIRST_TEXT + "\n" + SECOND_TEXT).getBytes(StandardCharsets.UTF_8);

        JsonNode uploaded = api.uploadFile(accessToken, "한국사 요약", "history.txt", file);
        long materialId = uploaded.path("data").path("materialId").asLong();
        JsonNode firstDraftStatus = api.awaitStatus(accessToken, materialId, "DRAFT");
        JsonNode firstDraft = api.draft(accessToken, materialId);
        JsonNode resplit = api.resplit(accessToken, materialId, SplitMethod.AUTO);
        JsonNode secondDraftStatus = api.awaitStatus(accessToken, materialId, "DRAFT");
        JsonNode secondDraft = api.draft(accessToken, materialId);
        JsonNode draftList = api.materials(accessToken);
        JsonNode confirmed = api.confirm(
            accessToken,
            materialId,
            new SectionConfirmRequest(
                List.of(
                    new SectionRequest("조정한 첫째 회차", List.of("영토"), FIRST_TEXT),
                    new SectionRequest("조정한 둘째 회차", List.of("문화를"), SECOND_TEXT)
                )
            )
        );
        JsonNode sections = api.sections(accessToken, materialId);
        JsonNode renamed = api.rename(accessToken, materialId, "한국사 핵심 정리");
        JsonNode confirmedList = api.materials(accessToken);

        assertThat(uploaded.path("data").path("status").asString()).isEqualTo("EXTRACTING");
        assertThat(firstDraftStatus.path("data").path("isSplitSucceeded").asBoolean()).isTrue();
        assertThat(titlesOf(firstDraft.path("data").path("sections"))).containsExactly("삼국 시대", "남북국 시대");
        assertThat(resplit.path("data").path("status").asString()).isEqualTo("SPLITTING");
        assertThat(secondDraftStatus.path("data").path("isSplitSucceeded").asBoolean()).isTrue();
        assertThat(titlesOf(secondDraft.path("data").path("sections"))).containsExactly(
            "다시 나눈 첫째 회차",
            "다시 나눈 둘째 회차"
        );
        assertThat(confirmed.path("data").path("status").asString()).isEqualTo("CONFIRMED");
        assertThat(confirmed.path("data").path("sectionCount").asInt()).isEqualTo(2);
        assertThat(titlesOf(sections.path("data").path("sections"))).containsExactly("조정한 첫째 회차", "조정한 둘째 회차");
        assertThat(renamed.path("data").path("title").asString()).isEqualTo("한국사 핵심 정리");
        assertThat(draftList.path("data").path("content").get(0).path("buttonState").asString()).isEqualTo("CONFIRM");
        JsonNode confirmedCard = confirmedList.path("data").path("content").get(0);
        assertThat(confirmedCard.path("title").asString()).isEqualTo("한국사 핵심 정리");
        assertThat(confirmedCard.path("sectionCount").asInt()).isEqualTo(2);
        assertThat(confirmedCard.path("buttonState").asString()).isEqualTo("START");
        assertSavedSentences(materialId, List.of(FIRST_TEXT, SECOND_TEXT));
        assertThat(output.getAll()).doesNotContain("고구려는 광개토대왕", "통일신라는 불교");
    }

    @Covers({"R-MAT-2", "R-MAT-6", "R-SECTION-14"})
    @Test
    void 글을_붙여넣어_시작해도_같은_여정을_지나_확정하면_원본_파일이_없는_자료의_회차와_문장이_저장된다() {
        fakeSectionSplitter.willAnswer(List.of(new SplitSection("삼국과 남북국", List.of("광개토대왕"), SHORT_TEXT)));
        fakeSectionSplitter.willAnswer(List.of(new SplitSection("다시 나눈 회차", List.of("영토"), SHORT_TEXT)));
        String accessToken = api.loginAndGetAccessToken("google-subject-1");

        JsonNode pasted = api.uploadText(accessToken, "붙여넣은 글", SHORT_TEXT);
        long materialId = pasted.path("data").path("materialId").asLong();
        JsonNode firstDraftStatus = api.awaitStatus(accessToken, materialId, "DRAFT");
        JsonNode firstDraft = api.draft(accessToken, materialId);
        JsonNode resplit = api.resplit(accessToken, materialId, SplitMethod.AUTO);
        JsonNode secondDraftStatus = api.awaitStatus(accessToken, materialId, "DRAFT");
        JsonNode secondDraft = api.draft(accessToken, materialId);
        JsonNode confirmed = api.confirm(
            accessToken,
            materialId,
            new SectionConfirmRequest(List.of(new SectionRequest("조정한 회차", List.of("영토"), SHORT_TEXT)))
        );
        JsonNode sections = api.sections(accessToken, materialId);
        JsonNode renamed = api.rename(accessToken, materialId, "붙여넣은 글 정리");

        assertThat(pasted.path("data").path("status").asString()).isEqualTo("SPLITTING");
        assertThat(firstDraftStatus.path("data").path("isSplitSucceeded").asBoolean()).isTrue();
        assertThat(titlesOf(firstDraft.path("data").path("sections"))).containsExactly("삼국과 남북국");
        assertThat(resplit.path("data").path("status").asString()).isEqualTo("SPLITTING");
        assertThat(secondDraftStatus.path("data").path("isSplitSucceeded").asBoolean()).isTrue();
        assertThat(titlesOf(secondDraft.path("data").path("sections"))).containsExactly("다시 나눈 회차");
        assertThat(confirmed.path("data").path("status").asString()).isEqualTo("CONFIRMED");
        assertThat(titlesOf(sections.path("data").path("sections"))).containsExactly("조정한 회차");
        assertThat(renamed.path("data").path("title").asString()).isEqualTo("붙여넣은 글 정리");
        Material material = materialRepository.findById(materialId).orElseThrow();
        assertThat(material.getInputType()).isEqualTo(InputType.TEXT);
        assertThat(material.getSourceFiles()).isEmpty();
        assertSavedSentences(materialId, List.of(SHORT_TEXT));
    }

    @Covers("R-MAT-10")
    @Test
    void 초안을_나누지_않음으로_다시_나누면_회차_하나인_초안이_되고_확정된다() {
        fakeSectionSplitter.willAnswer(
            List.of(
                new SplitSection("삼국 시대", List.of("광개토대왕"), FIRST_TEXT),
                new SplitSection("남북국 시대", List.of("불교"), SECOND_TEXT)
            )
        );
        String source = FIRST_TEXT + " " + SECOND_TEXT;
        fakeSectionSplitter.willAnswerRefine(new SplitSection("한 번에 보기", List.of("영토"), source));
        String accessToken = api.loginAndGetAccessToken("google-subject-1");
        JsonNode pasted = api.uploadText(accessToken, "한국사", source);
        long materialId = pasted.path("data").path("materialId").asLong();
        api.awaitStatus(accessToken, materialId, "DRAFT");

        api.resplit(accessToken, materialId, SplitMethod.NONE);
        api.awaitStatus(accessToken, materialId, "DRAFT");
        JsonNode draft = api.draft(accessToken, materialId);
        JsonNode confirmed = api.confirm(
            accessToken,
            materialId,
            new SectionConfirmRequest(List.of(new SectionRequest("한 번에 보기", List.of("영토"), source)))
        );

        assertThat(titlesOf(draft.path("data").path("sections"))).containsExactly("한 번에 보기");
        assertThat(confirmed.path("data").path("sectionCount").asInt()).isEqualTo(1);
        assertSavedSentences(materialId, List.of(source));
    }

    @Covers("R-MAT-6")
    @Test
    void 여러_파일을_올리면_파일_이름_순서로_이은_원문을_나눠_확정된다() {
        // PDF는 쪽의 글자가 50자보다 적으면 스캔본으로 본다.
        String first = "Goguryeo greatly expanded its territory in the reign of King Gwanggaeto the Great.";
        String second = "백제는 근초고왕 때 전성기를 맞았습니다.";
        String third = "통일신라는 불교 문화를 꽃피웠습니다.";
        String joined = String.join("\n", first, second, third);
        fakeSectionSplitter.willAnswer(List.of(new SplitSection("삼국과 남북국", List.of("전성기"), joined)));
        String accessToken = api.loginAndGetAccessToken("google-subject-1");
        Map<String, byte[]> files = new LinkedHashMap<>();
        files.put("3-silla.md", third.getBytes(StandardCharsets.UTF_8));
        byte[] pdf = PdfFixture.pdf()
            .page(page -> page.text(50, 100, first))
            .create();
        files.put("1-goguryeo.pdf", pdf);
        files.put("2-baekje.txt", second.getBytes(StandardCharsets.UTF_8));

        JsonNode uploaded = api.uploadFiles(accessToken, "삼국 정리", files);
        long materialId = uploaded.path("data").path("materialId").asLong();
        api.awaitStatus(accessToken, materialId, "DRAFT");
        JsonNode confirmed = api.confirm(
            accessToken,
            materialId,
            new SectionConfirmRequest(List.of(new SectionRequest("삼국과 남북국", List.of("전성기"), joined)))
        );

        assertThat(fakeSectionSplitter.requests()).singleElement()
            .asString()
            .containsSubsequence(first, second, third);
        assertThat(confirmed.path("data").path("status").asString()).isEqualTo("CONFIRMED");
        assertSavedSentences(materialId, List.of(joined));
    }

    @Covers({"R-MAT-6", "R-MAT-10", "R-SECTION-9"})
    @Test
    void 확정한_자료에_다시_나누기나_다시_확정을_보내면_거절되고_회차_목록은_그대로다() {
        String accessToken = api.loginAndGetAccessToken("google-subject-1");
        long materialId = confirmedMaterial(accessToken);
        JsonNode before = api.sections(accessToken, materialId);

        JsonNode resplit = api.resplit(accessToken, materialId, SplitMethod.AUTO);
        JsonNode reconfirmed = api.confirm(
            accessToken,
            materialId,
            new SectionConfirmRequest(List.of(new SectionRequest("바꾼 회차", List.of("영토"), SHORT_TEXT)))
        );
        JsonNode after = api.sections(accessToken, materialId);

        assertThat(resplit.path("error").path("code").asString()).isEqualTo("MATERIAL_NOT_SPLITTABLE");
        assertThat(reconfirmed.path("error").path("code").asString()).isEqualTo("MATERIAL_NOT_DRAFT");
        assertThat(after).isEqualTo(before);
    }

    @Covers("R-SECTION-9")
    @Test
    void 로그아웃하고_다시_로그인해도_내_자료와_회차가_그대로다() {
        String firstAccessToken = api.loginAndGetAccessToken("google-subject-1");
        long materialId = confirmedMaterial(firstAccessToken);
        JsonNode before = api.sections(firstAccessToken, materialId);

        JsonNode logout = api.logout(firstAccessToken);
        String secondAccessToken = api.loginAndGetAccessToken("google-subject-1");
        JsonNode status = api.status(secondAccessToken, materialId);
        JsonNode after = api.sections(secondAccessToken, materialId);

        assertThat(logout.path("result").asString()).isEqualTo("SUCCESS");
        assertThat(status.path("data").path("status").asString()).isEqualTo("CONFIRMED");
        assertThat(after).isEqualTo(before);
    }

    private long confirmedMaterial(String accessToken) {
        fakeSectionSplitter.willAnswer(List.of(new SplitSection("삼국과 남북국", List.of("광개토대왕"), SHORT_TEXT)));
        JsonNode uploaded = api.uploadText(accessToken, "확정한 자료", SHORT_TEXT);
        long materialId = uploaded.path("data").path("materialId").asLong();
        api.awaitStatus(accessToken, materialId, "DRAFT");
        api.confirm(
            accessToken,
            materialId,
            new SectionConfirmRequest(List.of(new SectionRequest("삼국과 남북국", List.of("광개토대왕"), SHORT_TEXT)))
        );

        return materialId;
    }

    private void assertSavedSentences(long materialId, List<String> sectionTexts) {
        List<Section> savedSections = sectionRepository.findAll()
            .stream()
            .filter(section -> section.getMaterialId().equals(materialId))
            .sorted(Comparator.comparingInt(Section::getSectionOrder))
            .toList();
        assertThat(savedSections).hasSize(sectionTexts.size());
        for (int i = 0; i < savedSections.size(); i++) {
            assertThat(savedSections.get(i).getSectionOrder()).isEqualTo(i + 1);
            Long sectionId = savedSections.get(i).getId();
            String joinedSentences = sentenceRepository.findAll()
                .stream()
                .filter(sentence -> sentence.getSectionId().equals(sectionId))
                .sorted(Comparator.comparingInt(Sentence::getSeq))
                .map(Sentence::getText)
                .reduce("", String::concat);

            assertThat(withoutWhitespace(joinedSentences)).isEqualTo(withoutWhitespace(sectionTexts.get(i)));
        }
    }

    private List<String> titlesOf(JsonNode sections) {
        return sections.valueStream().map(section -> section.path("title").asString()).toList();
    }

    private String withoutWhitespace(String text) {
        return text.replaceAll("\\s", "");
    }

}
