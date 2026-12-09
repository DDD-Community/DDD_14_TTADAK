package com.ttadak.material.presentation;

import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import com.ttadak.material.application.MaterialService;
import com.ttadak.material.domain.FailureReason;
import com.ttadak.material.domain.Material;
import com.ttadak.material.domain.ProcessingStatus;
import com.ttadak.material.fixture.MaterialFixture;
import com.ttadak.shared.ControllerSliceTest;
import com.ttadak.shared.Covers;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

@RequiredArgsConstructor
@ControllerSliceTest(MaterialController.class)
class MaterialControllerTest {

    private final MockMvcTester mvcTester;

    @MockitoBean
    private MaterialService materialService;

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

    private MvcTestResult findStatus(Long memberId, Long materialId) {
        return mvcTester.get()
            .uri("/api/materials/{materialId}/status", materialId)
            .with(jwt().jwt(token -> token.subject(String.valueOf(memberId))))
            .exchange();
    }

}
