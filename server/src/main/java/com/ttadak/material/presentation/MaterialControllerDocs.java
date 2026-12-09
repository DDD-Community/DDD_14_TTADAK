package com.ttadak.material.presentation;

import com.ttadak.material.presentation.dto.MaterialUploadRequest;
import com.ttadak.material.presentation.dto.MaterialUploadResponse;
import com.ttadak.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Material", description = "자료")
public abstract class MaterialControllerDocs {

    @Operation(summary = "자료 업로드", description = """
        txt 파일을 올려 자료를 만든다. 자료 넣기 화면의 [회차 나누기] 버튼이 한 번 부른다. 서버는 자료를 글 뽑기 중(EXTRACTING)으로 만들어 202로 바로 응답하고, 글 뽑기는 응답 뒤에 따로 한다. 글 뽑기가 끝나면 처리 상태가 SPLITTING이나 FAILED가 된다.

        - txt가 아닌 파일이 있으면 MATERIAL_INVALID_FILE_TYPE(400)이다.
        - 파일 하나나 합계가 20MB를 넘거나, 요청이 25MB를 넘으면 MATERIAL_FILE_TOO_LARGE(400)다.
        - 파일이 10개를 넘으면 MATERIAL_TOO_MANY_FILES(400)다.
        - 자료 이름이 없거나 1~30자가 아니면, 입력 방식이 없거나 FILE이 아니면, 파일이 없으면 DEFAULT_VALIDATION_FAILED(400)다.
        - 액세스 토큰이 없거나 확인되지 않으면 DEFAULT_UNAUTHENTICATED(401)다.
        """)
    public abstract ApiResponse<MaterialUploadResponse> upload(MaterialUploadRequest request, Long memberId);

}
