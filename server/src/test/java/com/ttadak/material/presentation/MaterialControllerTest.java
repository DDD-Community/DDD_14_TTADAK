package com.ttadak.material.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import com.ttadak.material.application.MaterialService;
import com.ttadak.material.application.dto.NewMaterial;
import com.ttadak.material.domain.FailureReason;
import com.ttadak.material.domain.FileFormat;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.MaterialName;
import com.ttadak.material.domain.SourceFile;
import com.ttadak.shared.ControllerSliceTest;
import com.ttadak.shared.Covers;
import com.ttadak.shared.error.CustomException;
import com.ttadak.shared.error.ErrorCode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@RequiredArgsConstructor
@ControllerSliceTest(MaterialController.class)
class MaterialControllerTest {

    private static final long MEMBER_ID = 7L;
    private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 12, 7, 10, 30, 0);

    private final MockMvcTester mvcTester;

    @MockitoBean
    private MaterialService materialService;

    @Covers("53:AC-1")
    @Test
    void 파일을_올리면_뽑는_중인_자료가_만들어졌다는_응답을_받는다() {
        given(materialService.upload(any(), eq(MEMBER_ID))).willReturn(material(1L, "1장"));

        mvcTester.post()
            .uri("/api/materials")
            .multipart()
            .file(txt("1장.txt", "첫 문단"))
            .param("inputType", "FILE")
            .with(jwt().jwt(token -> token.subject(String.valueOf(MEMBER_ID))))
            .assertThat()
            .hasStatus(HttpStatus.CREATED)
            .bodyJson()
            .hasPathSatisfying("$.result", v -> v.assertThat().isEqualTo("SUCCESS"))
            .hasPathSatisfying("$.data.materialId", v -> v.assertThat().isEqualTo(1))
            .hasPathSatisfying("$.data.title", v -> v.assertThat().isEqualTo("1장"))
            .hasPathSatisfying("$.data.inputType", v -> v.assertThat().isEqualTo("FILE"))
            .hasPathSatisfying("$.data.status", v -> v.assertThat().isEqualTo("EXTRACTING"))
            .hasPathSatisfying("$.data.createdAt", v -> v.assertThat().isEqualTo("2026-12-07T10:30:00"));
    }

    @Test
    void 올린_파일들의_이름과_내용과_크기를_자료_이름과_인증한_회원의_id와_함께_넘긴다() {
        given(materialService.upload(any(), eq(MEMBER_ID))).willReturn(material(1L, "모음"));

        mvcTester.post()
            .uri("/api/materials")
            .multipart()
            .file(txt("2장.txt", "둘째"))
            .file(txt("1장.txt", "첫째"))
            .param("title", "모음")
            .param("inputType", "FILE")
            .with(jwt().jwt(token -> token.subject(String.valueOf(MEMBER_ID))))
            .exchange();

        ArgumentCaptor<NewMaterial> captor = ArgumentCaptor.forClass(NewMaterial.class);
        then(materialService).should().upload(captor.capture(), eq(MEMBER_ID));
        NewMaterial newMaterial = captor.getValue();
        assertThat(newMaterial.title()).isEqualTo("모음");
        assertThat(newMaterial.files())
            .extracting(
                file -> file.fileName(),
                file -> new String(file.content(), StandardCharsets.UTF_8),
                file -> file.size()
            )
            .containsExactly(
                tuple("2장.txt", "둘째", 6L),
                tuple("1장.txt", "첫째", 6L)
            );
    }

    @Covers("R-MAT-1")
    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
        '   '                           | 자료 이름은 비어 있을 수 없습니다.
        가나다라마바사아자차카타파하가나다라마바사아자차카타파하가나다 | 자료 이름은 30자 이하여야 합니다.
        """)
    void 자료_이름이_규칙에_맞지_않으면_자료_이름_필드와_사유로_거절된다(String title, String reason) {
        mvcTester.post()
            .uri("/api/materials")
            .multipart()
            .file(txt("1장.txt", "첫 문단"))
            .param("title", title)
            .param("inputType", "FILE")
            .with(jwt().jwt(token -> token.subject(String.valueOf(MEMBER_ID))))
            .assertThat()
            .hasStatus(HttpStatus.BAD_REQUEST)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_VALIDATION_FAILED"))
            .hasPathSatisfying(
                "$.error.data",
                v -> v.assertThat().asList().containsExactly(Map.of("field", "title", "reason", reason))
            );
        then(materialService).shouldHaveNoInteractions();
    }

    @Test
    void 자료_이름이_30자면_받는다() {
        given(materialService.upload(any(), eq(MEMBER_ID))).willReturn(material(1L, "가".repeat(30)));

        mvcTester.post()
            .uri("/api/materials")
            .multipart()
            .file(txt("1장.txt", "첫 문단"))
            .param("title", "가".repeat(30))
            .param("inputType", "FILE")
            .with(jwt().jwt(token -> token.subject(String.valueOf(MEMBER_ID))))
            .assertThat()
            .hasStatus(HttpStatus.CREATED);
    }

    @Test
    void 글_붙여넣기로_올리면_입력_방식_필드와_사유로_거절된다() {
        mvcTester.post()
            .uri("/api/materials")
            .multipart()
            .file(txt("1장.txt", "첫 문단"))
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
                    .containsExactly(Map.of("field", "inputType", "reason", "지금은 파일만 올릴 수 있습니다."))
            );
        then(materialService).shouldHaveNoInteractions();
    }

    @Covers("53:AC-19")
    @Test
    void 뽑는_중인_자료를_조회하면_처리_상태가_뽑는_중이다() {
        given(materialService.findMaterial(1L, MEMBER_ID)).willReturn(material(1L, "1장"));

        mvcTester.get()
            .uri("/api/materials/1")
            .with(jwt().jwt(token -> token.subject(String.valueOf(MEMBER_ID))))
            .assertThat()
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .hasPathSatisfying("$.data.materialId", v -> v.assertThat().isEqualTo(1))
            .hasPathSatisfying("$.data.title", v -> v.assertThat().isEqualTo("1장"))
            .hasPathSatisfying("$.data.inputType", v -> v.assertThat().isEqualTo("FILE"))
            .hasPathSatisfying("$.data.status", v -> v.assertThat().isEqualTo("EXTRACTING"))
            .hasPathSatisfying("$.data.splitMethod", v -> v.assertThat().isNull())
            .hasPathSatisfying("$.data.failureReason", v -> v.assertThat().isNull())
            .hasPathSatisfying("$.data.totalPages", v -> v.assertThat().isNull())
            .hasPathSatisfying("$.data.sessions", v -> v.assertThat().asList().isEmpty())
            .hasPathSatisfying("$.data.progress", v -> v.assertThat().isNull())
            .hasPathSatisfying("$.data.lastStudiedAt", v -> v.assertThat().isNull())
            .hasPathSatisfying("$.data.createdAt", v -> v.assertThat().isEqualTo("2026-12-07T10:30:00"))
            .hasPathSatisfying(
                "$.data.sourceFiles",
                v -> v.assertThat()
                    .asList()
                    .containsExactly(Map.of("seq", 1, "name", "1장.txt", "type", "TXT", "bytes", 120))
            );
    }

    @Covers("53:AC-20")
    @Test
    void 뽑기를_마친_자료를_조회하면_처리_상태가_나누는_중이고_글자_수가_있다() {
        Material material = material(1L, "1장");
        material.completeExtraction(1_234);
        given(materialService.findMaterial(1L, MEMBER_ID)).willReturn(material);

        mvcTester.get()
            .uri("/api/materials/1")
            .with(jwt().jwt(token -> token.subject(String.valueOf(MEMBER_ID))))
            .assertThat()
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .hasPathSatisfying("$.data.status", v -> v.assertThat().isEqualTo("SPLITTING"))
            .hasPathSatisfying("$.data.charCount", v -> v.assertThat().isEqualTo(1_234));
    }

    @Covers("53:AC-21")
    @Test
    void 실패한_자료를_조회하면_처리_상태가_실패이고_실패_사유가_있다() {
        Material material = material(1L, "1장");
        material.fail(FailureReason.ENCODING_FAILED);
        given(materialService.findMaterial(1L, MEMBER_ID)).willReturn(material);

        mvcTester.get()
            .uri("/api/materials/1")
            .with(jwt().jwt(token -> token.subject(String.valueOf(MEMBER_ID))))
            .assertThat()
            .hasStatus(HttpStatus.OK)
            .bodyJson()
            .hasPathSatisfying("$.data.status", v -> v.assertThat().isEqualTo("FAILED"))
            .hasPathSatisfying("$.data.failureReason", v -> v.assertThat().isEqualTo("ENCODING_FAILED"));
    }

    @Test
    void 조회할_자료가_없으면_자료를_찾을_수_없다는_응답을_받는다() {
        given(materialService.findMaterial(1L, MEMBER_ID)).willThrow(new CustomException(ErrorCode.DEFAULT_NOT_FOUND));

        mvcTester.get()
            .uri("/api/materials/1")
            .with(jwt().jwt(token -> token.subject(String.valueOf(MEMBER_ID))))
            .assertThat()
            .hasStatus(HttpStatus.NOT_FOUND)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_NOT_FOUND"));
    }

    private static MockMultipartFile txt(String fileName, String content) {
        return new MockMultipartFile("files", fileName, "text/plain", content.getBytes(StandardCharsets.UTF_8));
    }

    private static Material material(Long id, String title) {
        Material material = Material.upload(
            MEMBER_ID,
            new MaterialName(title),
            List.of(SourceFile.of(1, "1장.txt", FileFormat.TXT, 120))
        );
        ReflectionTestUtils.setField(material, "id", id);
        ReflectionTestUtils.setField(material, "createdAt", CREATED_AT);
        return material;
    }

}
