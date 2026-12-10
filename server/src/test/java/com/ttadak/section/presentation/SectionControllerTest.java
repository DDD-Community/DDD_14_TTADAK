package com.ttadak.section.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.ProcessingStatus;
import com.ttadak.material.fixture.MaterialFixture;
import com.ttadak.section.application.SectionService;
import com.ttadak.section.application.dto.MaterialDraft;
import com.ttadak.section.application.dto.ResplitDraft;
import com.ttadak.section.domain.Draft;
import com.ttadak.section.domain.DraftSection;
import com.ttadak.section.domain.SplitMethod;
import com.ttadak.shared.ControllerSliceTest;
import com.ttadak.shared.Covers;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

@RequiredArgsConstructor
@ControllerSliceTest(SectionController.class)
class SectionControllerTest {

    private static final long MEMBER_ID = 7L;
    private static final long MATERIAL_ID = 3L;

    private final MockMvcTester mvcTester;

    @MockitoBean
    private SectionService sectionService;

    @Covers("84:AC-1")
    @Test
    void 자료를_다시_나누면_자료의_id와_회차를_나누는_중이라는_응답을_받는다() {
        given(sectionService.resplit(eq(MEMBER_ID), any())).willReturn(splittingMaterial(12L));

        resplit(12L, "NONE")
            .assertThat()
            .hasStatus(HttpStatus.ACCEPTED)
            .bodyJson()
            .hasPathSatisfying("$.result", v -> v.assertThat().isEqualTo("SUCCESS"))
            .hasPathSatisfying("$.data.materialId", v -> v.assertThat().isEqualTo(12))
            .hasPathSatisfying("$.data.status", v -> v.assertThat().isEqualTo("SPLITTING"));
    }

    @Covers("84:AC-1")
    @Test
    void 다시_나누기에_경로의_자료_id와_요청의_나누기_방식과_인증한_회원의_id를_넘긴다() {
        given(sectionService.resplit(eq(MEMBER_ID), any())).willReturn(splittingMaterial(12L));

        resplit(12L, "NONE").exchange();

        ArgumentCaptor<ResplitDraft> captor = ArgumentCaptor.forClass(ResplitDraft.class);
        then(sectionService).should().resplit(eq(MEMBER_ID), captor.capture());
        assertThat(captor.getValue()).isEqualTo(ResplitDraft.of(12L, SplitMethod.NONE));
    }

    private MockMvcTester.MockMvcRequestBuilder resplit(Long materialId, String splitMethod) {
        return mvcTester.post()
            .uri("/api/materials/{materialId}/splits", materialId)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"splitMethod": "%s"}
                """.formatted(splitMethod))
            .with(jwt().jwt(token -> token.subject(String.valueOf(MEMBER_ID))));
    }

    private static Material splittingMaterial(Long id) {
        Material material = MaterialFixture.material()
            .processingStatus(ProcessingStatus.SPLITTING)
            .create();
        ReflectionTestUtils.setField(material, "id", id);
        return material;
    }

    @Covers("85:AC-1")
    @Test
    void DRAFT인_자료의_초안을_조회하면_자료와_회차마다의_글자_수와_예상_시간과_글을_받는다() {
        Material material = MaterialFixture.material()
            .title("한국사 요약")
            .create();
        Draft draft = Draft.of(
            List.of(
                new DraftSection("선사 시대", List.of("뗀석기", "고인돌"), "가".repeat(1_243)),
                new DraftSection("고조선", List.of("8조법"), "나".repeat(356))
            )
        );
        given(sectionService.findDraft(MEMBER_ID, MATERIAL_ID))
            .willReturn(MaterialDraft.of(material, draft));

        findDraft()
            .assertThat()
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .hasPathSatisfying("$.result", v -> v.assertThat().isEqualTo("SUCCESS"))
            .hasPathSatisfying("$.data.materialTitle", v -> v.assertThat().isEqualTo("한국사 요약"))
            .hasPathSatisfying("$.data.sectionCount", v -> v.assertThat().isEqualTo(2))
            .hasPathSatisfying("$.data.charCount", v -> v.assertThat().isEqualTo(1_599))
            .hasPathSatisfying("$.data.estimatedMinutes", v -> v.assertThat().isEqualTo(16))
            .hasPathSatisfying("$.data.sections[0].sectionOrder", v -> v.assertThat().isEqualTo(1))
            .hasPathSatisfying("$.data.sections[0].title", v -> v.assertThat().isEqualTo("선사 시대"))
            .hasPathSatisfying("$.data.sections[0].keywords", v -> v.assertThat().isEqualTo(List.of("뗀석기", "고인돌")))
            .hasPathSatisfying("$.data.sections[0].charCount", v -> v.assertThat().isEqualTo(1_243))
            .hasPathSatisfying("$.data.sections[0].estimatedMinutes", v -> v.assertThat().isEqualTo(12))
            .hasPathSatisfying("$.data.sections[0].content", v -> v.assertThat().isEqualTo("가".repeat(1_243)))
            .hasPathSatisfying("$.data.sections[1].sectionOrder", v -> v.assertThat().isEqualTo(2))
            .hasPathSatisfying("$.data.sections[1].title", v -> v.assertThat().isEqualTo("고조선"))
            .hasPathSatisfying("$.data.sections[1].keywords", v -> v.assertThat().isEqualTo(List.of("8조법")))
            .hasPathSatisfying("$.data.sections[1].charCount", v -> v.assertThat().isEqualTo(356))
            .hasPathSatisfying("$.data.sections[1].estimatedMinutes", v -> v.assertThat().isEqualTo(4))
            .hasPathSatisfying("$.data.sections[1].content", v -> v.assertThat().isEqualTo("나".repeat(356)));
    }

    @Covers("85:AC-2")
    @Test
    void 초안을_조회할_수_없는_자료면_오류_코드의_상태와_메시지로_응답한다() {
        given(sectionService.findDraft(MEMBER_ID, MATERIAL_ID))
            .willThrow(new CustomException(ErrorCode.MATERIAL_DRAFT_NOT_READY));

        findDraft()
            .assertThat()
            .hasStatus(HttpStatus.CONFLICT)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("MATERIAL_DRAFT_NOT_READY"))
            .hasPathSatisfying("$.error.message", v -> v.assertThat().isEqualTo("아직 회차 초안이 만들어지지 않았습니다."));
    }

    private MvcTestResult findDraft() {
        return mvcTester.get()
            .uri("/api/materials/{materialId}/draft", MATERIAL_ID)
            .with(jwt().jwt(token -> token.subject(String.valueOf(MEMBER_ID))))
            .exchange();
    }

}
