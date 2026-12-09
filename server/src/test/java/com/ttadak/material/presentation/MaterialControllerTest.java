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
import com.ttadak.material.domain.Material;
import com.ttadak.material.fixture.MaterialFixture;
import com.ttadak.shared.ControllerSliceTest;
import com.ttadak.shared.Covers;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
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

    @Covers({"53:AC-4", "R-MAT-1"})
    @ParameterizedTest(name = "\"{0}\"")
    @ValueSource(strings = {"", "   ", "　", "가나다라마바사아자차카타파하가나다라마바사아자차카타파하가나다"})
    void 자료_이름이_비었거나_공백만_있거나_30자를_넘으면_자료_이름_필드로_거절된다(String title) {
        mvcTester.post()
            .uri("/api/materials")
            .multipart()
            .file(txt("1주차.txt", "첫 문단"))
            .param("title", title)
            .param("inputType", "FILE")
            .with(jwt().jwt(token -> token.subject(String.valueOf(MEMBER_ID))))
            .assertThat()
            .hasStatus(HttpStatus.BAD_REQUEST)
            .bodyJson()
            .hasPathSatisfying("$.error.code", v -> v.assertThat().isEqualTo("DEFAULT_VALIDATION_FAILED"))
            .hasPathSatisfying(
                "$.error.data",
                v -> v.assertThat()
                    .asList()
                    .containsExactly(Map.of("field", "title", "reason", "자료 이름은 1자 이상 30자 이하여야 합니다."))
            );
        then(materialService).shouldHaveNoInteractions();
    }

    @Covers({"53:AC-4", "R-MAT-1"})
    @Test
    void 자료_이름이_30자이면_받는다() {
        given(materialService.upload(any(), eq(MEMBER_ID))).willReturn(material(12L));

        mvcTester.post()
            .uri("/api/materials")
            .multipart()
            .file(txt("1주차.txt", "첫 문단"))
            .param("title", "가".repeat(30))
            .param("inputType", "FILE")
            .with(jwt().jwt(token -> token.subject(String.valueOf(MEMBER_ID))))
            .assertThat()
            .hasStatus(HttpStatus.ACCEPTED);
    }

    @Covers({"53:AC-4", "R-MAT-1"})
    @Test
    void 자료_이름의_앞뒤_공백은_지우고_지운_뒤의_길이로_검사한다() {
        given(materialService.upload(any(), eq(MEMBER_ID))).willReturn(material(12L));

        mvcTester.post()
            .uri("/api/materials")
            .multipart()
            .file(txt("1주차.txt", "첫 문단"))
            .param("title", " 　" + "가".repeat(30) + " ")
            .param("inputType", "FILE")
            .with(jwt().jwt(token -> token.subject(String.valueOf(MEMBER_ID))))
            .assertThat()
            .hasStatus(HttpStatus.ACCEPTED);

        ArgumentCaptor<NewMaterial> captor = ArgumentCaptor.forClass(NewMaterial.class);
        then(materialService).should().upload(captor.capture(), eq(MEMBER_ID));
        assertThat(captor.getValue().title()).isEqualTo("가".repeat(30));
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

    @Covers("53:AC-5")
    @Test
    void 글_붙여넣기로_올리면_입력_방식_필드로_거절된다() {
        mvcTester.post()
            .uri("/api/materials")
            .multipart()
            .file(txt("1주차.txt", "첫 문단"))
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
                    .containsExactly(Map.of("field", "inputType", "reason", "지금은 파일만 올릴 수 있습니다."))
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

    @Covers({"53:AC-6", "R-MAT-2"})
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

    private static MockMultipartFile txt(String fileName, String content) {
        return new MockMultipartFile("files", fileName, "text/plain", content.getBytes(StandardCharsets.UTF_8));
    }

    private static Material material(Long id) {
        Material material = MaterialFixture.material().create();
        ReflectionTestUtils.setField(material, "id", id);
        return material;
    }

}
