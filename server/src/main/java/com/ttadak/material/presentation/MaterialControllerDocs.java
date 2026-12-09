package com.ttadak.material.presentation;

import com.ttadak.material.presentation.dto.MaterialStatusResponse;
import com.ttadak.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Material", description = "자료")
public abstract class MaterialControllerDocs {

    @Operation(summary = "자료 처리 상태 조회", description = """
        로그인한 회원이 자기 자료의 처리 상태(status), 마지막 회차 나누기의 성공 여부, 실패 이유를 본다. 회차 나누는 중 화면이 되풀이해 부른다.

        - failedFileName은 지금 늘 null이다.
        - 액세스 토큰이 없거나 맞지 않으면 DEFAULT_UNAUTHENTICATED(401)다.
        - 자료가 없거나, 삭제됐거나, 다른 회원의 자료면 DEFAULT_NOT_FOUND(404)다.
        """)
    public abstract ApiResponse<MaterialStatusResponse> findStatus(Long memberId, Long materialId);

}
