package com.ttadak.material.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import com.ttadak.material.application.MaterialService;
import com.ttadak.material.application.dto.NewMaterial;
import com.ttadak.material.application.dto.NewPastedMaterial;
import com.ttadak.material.application.dto.RenameMaterial;
import com.ttadak.material.domain.FailureReason;
import com.ttadak.material.domain.FileFormat;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.ProcessingStatus;
import com.ttadak.material.domain.SourceFile;
import com.ttadak.material.fixture.MaterialFixture;
import com.ttadak.shared.ControllerSliceTest;
import com.ttadak.shared.Covers;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

@RequiredArgsConstructor
@ControllerSliceTest(MaterialController.class)
class MaterialControllerTest {

    private static final long MEMBER_ID = 7L;

    private final MockMvcTester mvcTester;

    @MockitoBean
    private MaterialService materialService;

    @Covers("53:AC-1")
    @Test
    void 파일을_올리면_글을_뽑는_중인_자료를_받았다는_응답을_받는다() {
        given(materialService.upload(any(), eq(MEMBER_ID))).willReturn(material(12L));

        mvcTester.post()
            .uri("/api/materials")
            .multipart()
            .file(txt("1주차.txt", "첫 문단"))
            .param("title", "생물")
            .param("inputType", "FILE")
            .with(jwt().jwt(token -> token.subject(String.valueOf(MEMBER_ID))))
            .assertThat()
            .hasStatus(HttpStatus.ACCEPTED)
            .bodyJson()
            .hasPathSatisfying("$.result", v -> v.assertThat().isEqualTo("SUCCESS"))
            .hasPathSatisfying("$.data.materialId", v -> v.assertThat().isEqualTo(12))
            .hasPathSatisfying("$.data.status", v -> v.assertThat().isEqualTo("EXTRACTING"));
    }

    @Test
    void 올린_파일의_이름과_내용을_자료_이름과_인증한_회원의_id와_함께_넘긴다() {
        given(materialService.upload(any(), eq(MEMBER_ID))).willReturn(material(12L));

        mvcTester.post()
            .uri("/api/materials")
            .multipart()
            .file(txt("2주차.txt", "둘째"))
            .file(txt("1주차.txt", "첫째"))
            .param("title", "생물")
            .param("inputType", "FILE")
            .with(jwt().jwt(token -> token.subject(String.valueOf(MEMBER_ID))))
            .exchange();

        ArgumentCaptor<NewMaterial> captor = ArgumentCaptor.forClass(NewMaterial.class);
        then(materialService).should().upload(captor.capture(), eq(MEMBER_ID));
        NewMaterial newMaterial = captor.getValue();
        assertThat(newMaterial.title()).isEqualTo("생물");
        assertThat(newMaterial.files())
            .extracting(file -> file.fileName(), file -> new String(file.content(), StandardCharsets.UTF_8))
            .containsExactly(tuple("2주차.txt", "둘째"), tuple("1주차.txt", "첫째"));
    }

    @Covers("53:AC-4")
    @Test
    void 자료_이름이_없으면_자료_이름_필드로_거절된다() {
        mvcTester.post()
            .uri("/api/materials")
            .multipart()
            .file(txt("1주차.txt", "첫 문단"))
            .param("inputType", "FILE")
            .with(jwt().jwt(token -> token.subject(String.valueOf(MEMBER_ID))))
            .assertThat()
            .hasStatus(HttpStatus.BAD_REQUEST)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_VALIDATION_FAILED"))
            .hasPathSatisfying("$.error.data[0].field", v -> v.assertThat().isEqualTo("title"));
    }

    @Covers("57:AC-1")
    @Test
    void 글을_붙여넣으면_회차를_나누는_중인_자료를_받았다는_응답을_받는다() {
        Material material = MaterialFixture.material()
            .processingStatus(ProcessingStatus.SPLITTING)
            .create();
        ReflectionTestUtils.setField(material, "id", 12L);
        given(materialService.paste(any(), eq(MEMBER_ID))).willReturn(material);

        mvcTester.post()
            .uri("/api/materials")
            .multipart()
            .param("title", "생물")
            .param("inputType", "TEXT")
            .param("text", "세포는 생물의 기본 단위다.")
            .with(jwt().jwt(token -> token.subject(String.valueOf(MEMBER_ID))))
            .assertThat()
            .hasStatus(HttpStatus.ACCEPTED)
            .bodyJson()
            .hasPathSatisfying("$.result", v -> v.assertThat().isEqualTo("SUCCESS"))
            .hasPathSatisfying("$.data.materialId", v -> v.assertThat().isEqualTo(12))
            .hasPathSatisfying("$.data.status", v -> v.assertThat().isEqualTo("SPLITTING"));
    }

    @Test
    void 붙여넣은_글을_자료_이름과_인증한_회원의_id와_함께_넘긴다() {
        given(materialService.paste(any(), eq(MEMBER_ID))).willReturn(material(12L));

        mvcTester.post()
            .uri("/api/materials")
            .multipart()
            .param("title", "생물")
            .param("inputType", "TEXT")
            .param("text", "세포는 생물의 기본 단위다.")
            .with(jwt().jwt(token -> token.subject(String.valueOf(MEMBER_ID))))
            .exchange();

        ArgumentCaptor<NewPastedMaterial> captor = ArgumentCaptor.forClass(NewPastedMaterial.class);
        then(materialService).should().paste(captor.capture(), eq(MEMBER_ID));
        assertThat(captor.getValue()).isEqualTo(NewPastedMaterial.of("생물", "세포는 생물의 기본 단위다."));
        then(materialService).should(never()).upload(any(), any());
    }

    @Covers("57:AC-2")
    @Test
    void 너무_짧은_글을_붙여넣으면_글이_짧다는_오류로_거절된다() {
        given(materialService.paste(any(), eq(MEMBER_ID)))
            .willThrow(new CustomException(ErrorCode.MATERIAL_TEXT_TOO_SHORT));

        mvcTester.post()
            .uri("/api/materials")
            .multipart()
            .param("title", "생물")
            .param("inputType", "TEXT")
            .param("text", "짧은 글")
            .with(jwt().jwt(token -> token.subject(String.valueOf(MEMBER_ID))))
            .assertThat()
            .hasStatus(HttpStatus.BAD_REQUEST)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("MATERIAL_TEXT_TOO_SHORT"));
    }

    @Covers("57:AC-7")
    @Test
    void 글_없이_붙여넣으면_글_필드로_거절된다() {
        mvcTester.post()
            .uri("/api/materials")
            .multipart()
            .param("title", "생물")
            .param("inputType", "TEXT")
            .with(jwt().jwt(token -> token.subject(String.valueOf(MEMBER_ID))))
            .assertThat()
            .hasStatus(HttpStatus.BAD_REQUEST)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_VALIDATION_FAILED"))
            .hasPathSatisfying(
                "$.error.data",
                v -> v.assertThat()
                    .asList()
                    .containsExactly(Map.of("field", "text", "reason", "붙여넣을 글은 필수입니다."))
            );
        then(materialService).shouldHaveNoInteractions();
    }

    @Covers("53:AC-5")
    @Test
    void 입력_방식이_없으면_입력_방식_필드로_거절된다() {
        mvcTester.post()
            .uri("/api/materials")
            .multipart()
            .file(txt("1주차.txt", "첫 문단"))
            .param("title", "생물")
            .with(jwt().jwt(token -> token.subject(String.valueOf(MEMBER_ID))))
            .assertThat()
            .hasStatus(HttpStatus.BAD_REQUEST)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_VALIDATION_FAILED"))
            .hasPathSatisfying("$.error.data[0].field", v -> v.assertThat().isEqualTo("inputType"));
    }

    @Covers({"53:AC-6", "57:AC-8", "R-MAT-2"})
    @Test
    void 파일_없이_파일로_올리면_파일_필드로_거절된다() {
        mvcTester.post()
            .uri("/api/materials")
            .multipart()
            .param("title", "생물")
            .param("inputType", "FILE")
            .with(jwt().jwt(token -> token.subject(String.valueOf(MEMBER_ID))))
            .assertThat()
            .hasStatus(HttpStatus.BAD_REQUEST)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_VALIDATION_FAILED"))
            .hasPathSatisfying("$.error.data[0].field", v -> v.assertThat().isEqualTo("files"));
        then(materialService).shouldHaveNoInteractions();
    }

    @Covers({"92:AC-1", "92:AC-5"})
    @Test
    void 회차를_나누는_중인_자료의_처리_상태를_조회하면_값이_없는_필드도_null로_받는다() {
        Material material = MaterialFixture.material()
            .processingStatus(ProcessingStatus.SPLITTING)
            .create();
        given(materialService.findStatus(7L, 3L)).willReturn(material);

        findStatus(7L, 3L)
            .assertThat()
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .hasPathSatisfying("$.result", v -> v.assertThat().isEqualTo("SUCCESS"))
            .hasPathSatisfying("$.data.status", v -> v.assertThat().isEqualTo("SPLITTING"))
            .hasPathSatisfying("$.data.isSplitSucceeded", v -> v.assertThat().isNull())
            .hasPathSatisfying("$.data.failureReason", v -> v.assertThat().isNull())
            .hasPathSatisfying("$.data.failedFileName", v -> v.assertThat().isNull());
    }

    @Covers({"92:AC-4", "92:AC-5"})
    @Test
    void 실패한_자료의_처리_상태를_조회하면_나누기_실패와_실패_이유를_받는다() {
        Material material = MaterialFixture.material()
            .processingStatus(ProcessingStatus.FAILED)
            .failureReason(FailureReason.SCANNED_PDF)
            .create();
        given(materialService.findStatus(7L, 3L)).willReturn(material);

        findStatus(7L, 3L)
            .assertThat()
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .hasPathSatisfying("$.data.status", v -> v.assertThat().isEqualTo("FAILED"))
            .hasPathSatisfying("$.data.isSplitSucceeded", v -> v.assertThat().isEqualTo(false))
            .hasPathSatisfying("$.data.failureReason", v -> v.assertThat().isEqualTo("SCANNED_PDF"))
            .hasPathSatisfying("$.data.failedFileName", v -> v.assertThat().isNull());
    }

    @Covers("125:AC-1")
    @Test
    void 파일_하나를_읽지_못해_실패한_자료의_처리_상태를_조회하면_실패한_파일_이름을_받는다() {
        Material material = MaterialFixture.material()
            .sourceFiles(
                List.of(
                    SourceFile.withoutPageCount(1, "1주차.txt", FileFormat.TXT),
                    new SourceFile(2, "2주차.txt", FileFormat.TXT, null, true)
                )
            )
            .processingStatus(ProcessingStatus.FAILED)
            .failureReason(FailureReason.ENCODING_FAILED)
            .create();
        given(materialService.findStatus(7L, 3L)).willReturn(material);

        findStatus(7L, 3L)
            .assertThat()
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .hasPathSatisfying("$.data.failureReason", v -> v.assertThat().isEqualTo("ENCODING_FAILED"))
            .hasPathSatisfying("$.data.failedFileName", v -> v.assertThat().isEqualTo("2주차.txt"));
    }

    @Covers("174:AC-1")
    @Test
    void 자료를_지우면_data가_없는_성공_응답을_받고_인증한_회원의_id와_자료의_id를_넘긴다() {
        assertThat(
            mvcTester.delete()
                .uri("/api/materials/{materialId}", 3L)
                .with(jwt().jwt(token -> token.subject(String.valueOf(MEMBER_ID))))
        )
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .hasPathSatisfying("$.result", v -> v.assertThat().isEqualTo("SUCCESS"))
            .hasPathSatisfying("$.data", v -> v.assertThat().isNull());

        then(materialService).should().delete(MEMBER_ID, 3L);
    }

    @Covers({"173:AC-1", "173:AC-2"})
    @Test
    void 자료의_이름을_바꾸면_자료의_id와_바뀐_이름을_받는다() {
        Material material = MaterialFixture.material()
            .title("한국사 총정리")
            .processingStatus(ProcessingStatus.DRAFT)
            .create();
        ReflectionTestUtils.setField(material, "id", 12L);
        given(materialService.rename(eq(MEMBER_ID), any())).willReturn(material);

        rename(12L, """
            {"title": " 한국사 총정리 "}
            """)
            .assertThat()
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .hasPathSatisfying("$.result", v -> v.assertThat().isEqualTo("SUCCESS"))
            .hasPathSatisfying("$.data.materialId", v -> v.assertThat().isEqualTo(12))
            .hasPathSatisfying("$.data.title", v -> v.assertThat().isEqualTo("한국사 총정리"));
    }

    @Covers("173:AC-1")
    @Test
    void 이름_바꾸기에_인증한_회원의_id와_경로의_자료_id와_요청의_이름을_넘긴다() {
        given(materialService.rename(eq(MEMBER_ID), any())).willReturn(material(12L));

        rename(12L, """
            {"title": "한국사 총정리"}
            """).exchange();

        ArgumentCaptor<RenameMaterial> captor = ArgumentCaptor.forClass(RenameMaterial.class);
        then(materialService).should().rename(eq(MEMBER_ID), captor.capture());
        assertThat(captor.getValue()).isEqualTo(RenameMaterial.of(12L, "한국사 총정리"));
    }

    @Covers("173:AC-3")
    @Test
    void 이름_없이_이름을_바꾸면_자료_이름_필드로_거절된다() {
        rename(12L, "{}")
            .assertThat()
            .hasStatus(HttpStatus.BAD_REQUEST)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_VALIDATION_FAILED"))
            .hasPathSatisfying("$.error.data[0].field", v -> v.assertThat().isEqualTo("title"));
        then(materialService).shouldHaveNoInteractions();
    }

    @Covers("173:AC-5")
    @Test
    void 처리_중인_자료의_이름을_바꾸면_처리_중이라는_오류로_거절된다() {
        given(materialService.rename(eq(MEMBER_ID), any()))
            .willThrow(new CustomException(ErrorCode.MATERIAL_PROCESSING));

        rename(12L, """
            {"title": "한국사 총정리"}
            """)
            .assertThat()
            .hasStatus(HttpStatus.CONFLICT)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("MATERIAL_PROCESSING"))
            .hasPathSatisfying("$.error.message", v -> v.assertThat().isEqualTo("처리 중인 자료입니다."));
    }

    private MockMvcTester.MockMvcRequestBuilder rename(Long materialId, String body) {
        return mvcTester.patch()
            .uri("/api/materials/{materialId}", materialId)
            .contentType(MediaType.APPLICATION_JSON)
            .content(body)
            .with(jwt().jwt(token -> token.subject(String.valueOf(MEMBER_ID))));
    }

    private MvcTestResult findStatus(Long memberId, Long materialId) {
        return mvcTester.get()
            .uri("/api/materials/{materialId}/status", materialId)
            .with(jwt().jwt(token -> token.subject(String.valueOf(memberId))))
            .exchange();
    }

    private static MockMultipartFile txt(String fileName, String content) {
        return new MockMultipartFile("files", fileName, "text/plain", content.getBytes(StandardCharsets.UTF_8));
    }

    private static Material material(Long id) {
        Material material = MaterialFixture.material().create();
        ReflectionTestUtils.setField(material, "id", id);
        return material;
    }

}
