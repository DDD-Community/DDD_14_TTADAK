package com.ttadak.material.presentation;

import com.ttadak.material.presentation.dto.MaterialStatusResponse;
import com.ttadak.material.presentation.dto.MaterialUploadRequest;
import com.ttadak.material.presentation.dto.MaterialUploadResponse;
import com.ttadak.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Material", description = "자료")
public abstract class MaterialControllerDocs {

    @Operation(summary = "자료 업로드", description = """
        txt나 md 파일을 올리거나(FILE) 글을 붙여넣어(TEXT) 자료를 만든다. 자료 넣기 화면의 [회차 나누기] 버튼이 한 번 부른다.

        FILE: 확장자는 .txt, .md, .markdown을 받고 대소문자를 가리지 않는다. md는 마크다운 기호를 지우지 않고 파일의 글 그대로 원문이 된다. 서버는 자료를 글 뽑기 중(EXTRACTING)으로 만들어 202로 바로 응답하고, 글 뽑기는 응답 뒤에 따로 한다. 글 뽑기가 끝나면 처리 상태가 SPLITTING이나 FAILED가 된다.

        TEXT: 붙여넣은 글은 글 뽑기를 건너뛴다. 서버는 글을 NFC로 맞춰 원문으로 저장하고 202로 응답한다. 응답의 status는 SPLITTING이다. 분량은 줄바꿈을 빼고 30자 이상 100,000자 이하이고, 범위 밖이면 자료를 만들지 않는다.

        - 확장자가 .txt, .md, .markdown이 아닌 파일이 있으면 MATERIAL_INVALID_FILE_TYPE(400)이다.
        - 파일 하나나 합계가 20MB를 넘거나, 요청이 25MB를 넘으면 MATERIAL_FILE_TOO_LARGE(400)다.
        - 파일이 10개를 넘으면 MATERIAL_TOO_MANY_FILES(400)다.
        - 붙여넣은 글이 30자보다 짧으면 MATERIAL_TEXT_TOO_SHORT(400), 100,000자보다 길면 MATERIAL_TEXT_TOO_LONG(400)이다.
        - 자료 이름이 없거나 1~30자가 아니면, 입력 방식이 없으면, FILE인데 파일이 없으면, TEXT인데 글이 없거나 빈 문자열이면 DEFAULT_VALIDATION_FAILED(400)다.
        - 액세스 토큰이 없거나 확인되지 않으면 DEFAULT_UNAUTHENTICATED(401)다.
        """)
    public abstract ApiResponse<MaterialUploadResponse> upload(MaterialUploadRequest request, Long memberId);

    @Operation(summary = "자료 처리 상태 조회", description = """
        로그인한 회원이 자기 자료의 처리 상태(status), 마지막 회차 나누기의 성공 여부, 실패 이유, 글 뽑기에 실패한 파일의 이름을 본다. 회차 나누는 중 화면이 되풀이해 부른다.

        - failedFileName은 글 뽑기에 실패한 파일의 이름이다. 파일 하나를 가리킬 수 없으면 null이다.
        - 액세스 토큰이 없거나 맞지 않으면 DEFAULT_UNAUTHENTICATED(401)다.
        - 자료가 없거나, 삭제됐거나, 다른 회원의 자료면 DEFAULT_NOT_FOUND(404)다.
        """)
    public abstract ApiResponse<MaterialStatusResponse> findStatus(Long memberId, Long materialId);

}
