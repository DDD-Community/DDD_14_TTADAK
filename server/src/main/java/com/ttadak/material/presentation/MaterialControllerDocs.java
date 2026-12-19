package com.ttadak.material.presentation;

import com.ttadak.material.implement.MaterialSort;
import com.ttadak.material.presentation.dto.MaterialRenameRequest;
import com.ttadak.material.presentation.dto.MaterialRenameResponse;
import com.ttadak.material.presentation.dto.MaterialStatusResponse;
import com.ttadak.material.presentation.dto.MaterialSummaryResponse;
import com.ttadak.material.presentation.dto.MaterialUploadRequest;
import com.ttadak.material.presentation.dto.MaterialUploadResponse;
import com.ttadak.shared.response.ApiResponse;
import com.ttadak.shared.response.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@Tag(name = "Material", description = "자료")
public abstract class MaterialControllerDocs {

    @Operation(summary = "자료 업로드", description = """
        txt, md, docx, pdf 파일을 올리거나(FILE) 글을 붙여넣어(TEXT) 자료를 만든다. 자료 넣기 화면의 [회차 나누기] 버튼이 한 번 부른다.

        FILE: 확장자는 .txt, .md, .markdown, .docx, .pdf를 받고 대소문자를 가리지 않는다. md는 마크다운 기호를 지우지 않고 파일의 글 그대로 원문이 된다. docx는 본문의 문단과 표를 순서대로 읽고, 자동 번호를 문단 앞에 붙인다. 머리글, 바닥글, 각주, 미주, 메모, 텍스트 상자, 도형, 그림, 변경 추적에서 지운 글은 읽지 않는다. pdf는 쪽 순서대로 줄을 읽고, 두 단으로 된 쪽은 왼쪽 단을 다 읽은 뒤 오른쪽 단을 읽는다. pdf의 줄바꿈은 그대로 남고, 쪽마다 반복되는 머리말·꼬리말과 쪽 번호는 지운다. 그림 속 글자는 읽지 않는다. 서버는 자료를 글 뽑기 중(EXTRACTING)으로 만들어 202로 바로 응답하고, 글 뽑기는 응답 뒤에 따로 한다. 글 뽑기가 끝나면 처리 상태가 SPLITTING이나 FAILED가 된다. 파일의 내용을 읽어야 아는 실패(글자 인코딩 판별 실패, 손상되거나 암호가 걸린 docx, 풀면 30MB를 넘는 docx, 자동 번호 하나의 글자가 100자를 넘는 docx(CONTENT_TOO_LARGE), 스캔 pdf(SCANNED_PDF), 여는 데 암호가 필요한 pdf(ENCRYPTED_PDF), 쪽 내용을 풀면 100MB를 넘거나 넣은 글꼴을 풀면 30MB를 넘거나 객체 스트림과 xref 스트림을 풀면 합계가 10MB를 넘거나 쪽이 2,000쪽을 넘거나 글자가 2,000,000개를 넘거나 한 쪽의 글자가 100,000개를 넘는 pdf(CONTENT_TOO_LARGE), 손상되거나 글자가 깨진 pdf)는 202 뒤에 FAILED와 실패 이유로만 알 수 있다. 그림이 많은 docx는 20MB보다 작아도 풀면 30MB를 넘는 경우가 있다. 파일 하나라도 실패하면 자료 전체가 FAILED다.

        TEXT: 붙여넣은 글은 글 뽑기를 건너뛴다. 서버는 글을 NFC로 맞춰 원문으로 저장하고 202로 응답한다. 응답의 status는 SPLITTING이다. 분량은 줄바꿈을 빼고 30자 이상 100,000자 이하이고, 범위 밖이면 자료를 만들지 않는다.

        - 확장자가 .txt, .md, .markdown, .docx, .pdf가 아닌 파일이 있으면 MATERIAL_INVALID_FILE_TYPE(400)이다.
        - 파일 하나나 합계가 20MB를 넘거나, 요청이 25MB를 넘으면 MATERIAL_FILE_TOO_LARGE(400)다.
        - 파일이 10개를 넘으면 MATERIAL_TOO_MANY_FILES(400)다.
        - 붙여넣은 글이 30자보다 짧거나 공백, 탭, 줄바꿈뿐이면 MATERIAL_TEXT_TOO_SHORT(400), 100,000자보다 길면 MATERIAL_TEXT_TOO_LONG(400)이다.
        - 자료 이름이 없거나 1~30자가 아니면, 입력 방식이 없으면, FILE인데 파일이 없으면, TEXT인데 글이 없거나 빈 문자열이면 DEFAULT_VALIDATION_FAILED(400)다.
        - 액세스 토큰이 없거나 확인되지 않으면 DEFAULT_UNAUTHENTICATED(401)다.
        """)
    public abstract ApiResponse<MaterialUploadResponse> upload(@Valid MaterialUploadRequest request, Long memberId);

    @Operation(summary = "자료 이름 바꾸기", description = """
        로그인한 회원이 자기 자료의 이름을 바꾼다. 내 자료 카드의 더보기 메뉴가 부른다.

        - title은 앞뒤 공백을 지운 뒤 1~30자여야 한다. 응답의 title은 공백을 지운 값이다. 다른 자료와 이름이 같아도 된다.
        - title을 보내지 않았거나 null이거나 규칙을 어기면 DEFAULT_VALIDATION_FAILED(400)다.
        - 처리 상태가 EXTRACTING, SPLITTING, REFINING인 자료는 이름을 바꾸지 않고 MATERIAL_PROCESSING(409)이다.
        - 액세스 토큰이 없거나 맞지 않으면 DEFAULT_UNAUTHENTICATED(401)다.
        - 자료가 없거나, 삭제됐거나, 다른 회원의 자료면 DEFAULT_NOT_FOUND(404)다.
        """)
    public abstract ApiResponse<MaterialRenameResponse> rename(
        Long memberId,
        Long materialId,
        @Valid MaterialRenameRequest request
    );

    @Operation(summary = "자료 처리 상태 조회", description = """
        로그인한 회원이 자기 자료의 처리 상태(status), 마지막 회차 나누기의 성공 여부, 실패 이유, 글 뽑기에 실패한 파일의 이름을 본다. 회차 나누는 중 화면이 되풀이해 부른다.

        - failedFileName은 글 뽑기에 실패한 파일의 이름이다. 파일 하나를 가리킬 수 없으면 null이다.
        - 액세스 토큰이 없거나 맞지 않으면 DEFAULT_UNAUTHENTICATED(401)다.
        - 자료가 없거나, 삭제됐거나, 다른 회원의 자료면 DEFAULT_NOT_FOUND(404)다.
        """)
    public abstract ApiResponse<MaterialStatusResponse> findStatus(Long memberId, Long materialId);

    @Operation(summary = "내 자료 목록 조회", description = """
        로그인한 회원이 내 자료 화면의 자료 카드를 한 페이지씩 본다. hasNext가 true이면 page를 1 올려 다음 페이지를 부른다.

        - RECENTLY_STUDIED는 최근 학습 시각이 늦은 자료가 먼저이고, 학습한 적이 없는 자료는 넣은 시각으로 견준다. RECENTLY_ADDED는 넣은 시각이 늦은 자료가 먼저다. TITLE은 자료 이름의 오름차순이다. 숫자, 한글, 영문의 차례이고 이름 속 숫자는 크기순이다.
        - 정렬의 값이 같은 자료는 나중에 넣은 자료가 먼저 온다.
        - 글 뽑는 중(EXTRACTING)인 자료와 글 뽑기에 실패한 자료는 오지 않는다. 그래서 status가 FAILED인 자료는 모두 회차 나누기에 실패한 자료다.
        - buttonState는 CONFIRMED이면 최근 학습 시각이 있을 때 CONTINUE, 없을 때 START다. DRAFT이면 CONFIRM이다. SPLITTING, REFINING이면 PROCESSING(누를 수 없음), FAILED이면 VIEW_DETAIL이다. buttonState는 null이 아니다. RESTART는 1사이클에 오지 않는다.
        - 목록에 올 자료가 없으면 빈 content와 false인 hasNext로 응답한다.
        - page가 1보다 작거나, size가 10 미만이거나 30 초과이거나, sort가 RECENTLY_STUDIED, RECENTLY_ADDED, TITLE이 아니면 DEFAULT_VALIDATION_FAILED(400)이고 error.data에 그 필드가 있다.
        - 액세스 토큰이 없거나 맞지 않으면 DEFAULT_UNAUTHENTICATED(401)다.
        """)
    public abstract ApiResponse<PageResponse<MaterialSummaryResponse>> findMaterials(
        Long memberId,
        @Parameter(description = "정렬. 보내지 않으면 RECENTLY_STUDIED다", example = "RECENTLY_STUDIED") MaterialSort sort,
        @Parameter(description = "페이지 번호. 1부터 센다. 보내지 않으면 1이다", example = "1") @Min(value = 1, message = "페이지 번호는 1 이상이어야 합니다.") int page,
        @Parameter(description = "페이지 크기. 10 이상 30 이하다. 보내지 않으면 20이다", example = "20") @Min(value = 10, message = "페이지 크기는 10 이상이어야 합니다.") @Max(value = 30, message = "페이지 크기는 30 이하여야 합니다.") int size
    );

    @Operation(summary = "자료 삭제", description = """
        로그인한 회원이 자기 자료와 그 자료의 회차, 필사 기록을 모두 지운다. 되돌릴 수 없다. 자료 카드의 더보기 메뉴와 회차 나누는 중 화면의 [취소]가 부른다.

        - 자료의 처리 상태와 관계없이 지울 수 있다. 회차를 나누는 중인 자료도 지운다.
        - 액세스 토큰이 없거나 맞지 않으면 DEFAULT_UNAUTHENTICATED(401)다.
        - 자료가 없거나, 삭제됐거나, 다른 회원의 자료면 DEFAULT_NOT_FOUND(404)다.
        """)
    public abstract ApiResponse<Void> delete(Long memberId, Long materialId);

}
