package com.ttadak.e2e;

import static org.assertj.core.api.Assertions.assertThat;

import com.ttadak.section.implement.SplitSection;
import com.ttadak.shared.Covers;
import com.ttadak.shared.E2ETest;
import com.ttadak.shared.FakeSectionSplitter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.boot.test.web.server.LocalServerPort;
import tools.jackson.databind.JsonNode;

@E2ETest
class MaterialExtractionFailureScenarioTest {

    private static final String VALID_TEXT = "고구려는 광개토대왕 때 영토를 크게 넓혔습니다. 통일신라는 불교 문화를 꽃피웠습니다.";

    private final ApiClient api;
    private final FakeSectionSplitter fakeSectionSplitter;

    MaterialExtractionFailureScenarioTest(@LocalServerPort int port, FakeSectionSplitter fakeSectionSplitter) {
        this.api = new ApiClient(port);
        this.fakeSectionSplitter = fakeSectionSplitter;
    }

    static Stream<Arguments> unextractableFiles() {
        return Stream.of(
            Arguments.of(
                "공백뿐인 파일",
                "blank.txt",
                " \n\t \n  ".getBytes(StandardCharsets.UTF_8),
                "TOO_SHORT",
                null
            ),
            Arguments.of("글자를 읽지 못하는 파일", "broken.txt", new byte[]{'a', 0x00, 'b'}, "ENCODING_FAILED", "broken.txt")
        );
    }

    @BeforeEach
    void setUp() {
        fakeSectionSplitter.clear();
    }

    @Covers({"R-MAT-6", "R-MAT-7", "R-MAT-9"})
    @ParameterizedTest(name = "{0}의 글 뽑기가 실패하면 실패한 상태로 남고 다시 올리면 회차 나누기까지 간다")
    @MethodSource("unextractableFiles")
    void 글_뽑기에_실패한_자료는_실패한_상태로_남고_다시_올리면_초안이_만들어진다(
        String label,
        String fileName,
        byte[] content,
        String failureReason,
        String failedFileName
    ) {
        fakeSectionSplitter.willAnswer(List.of(new SplitSection("삼국과 남북국", List.of("광개토대왕"), VALID_TEXT)));
        String accessToken = api.loginAndGetAccessToken("google-subject-1");

        JsonNode failedUpload = api.uploadFile(accessToken, "읽지 못하는 자료", fileName, content);
        long failedMaterialId = failedUpload.path("data").path("materialId").asLong();
        JsonNode failedStatus = api.awaitStatus(accessToken, failedMaterialId, "FAILED");
        JsonNode retriedUpload = api.uploadFile(
            accessToken,
            "읽지 못하는 자료",
            "retry.txt",
            VALID_TEXT.getBytes(StandardCharsets.UTF_8)
        );
        long retriedMaterialId = retriedUpload.path("data").path("materialId").asLong();
        JsonNode retriedStatus = api.awaitStatus(accessToken, retriedMaterialId, "DRAFT");

        assertThat(failedStatus.path("data").path("isSplitSucceeded").asBoolean()).isFalse();
        assertThat(failedStatus.path("data").path("failureReason").asString()).isEqualTo(failureReason);
        assertThat(failedStatus.path("data").path("failedFileName").asString(null)).isEqualTo(failedFileName);
        assertThat(retriedMaterialId).isNotEqualTo(failedMaterialId);
        assertThat(retriedStatus.path("data").path("isSplitSucceeded").asBoolean()).isTrue();
        assertThat(retriedStatus.path("data").path("failureReason").isNull()).isTrue();
    }

}
