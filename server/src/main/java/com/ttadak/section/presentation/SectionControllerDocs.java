package com.ttadak.section.presentation;

import com.ttadak.section.presentation.dto.DraftResponse;
import com.ttadak.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Section", description = "회차")
public abstract class SectionControllerDocs {

    @Operation(summary = "초안 조회", description = """
        로그인한 회원이 자기 자료의 초안을 회차마다의 글과 함께 본다. 처리 상태 조회의 status가 DRAFT가 되면 회차 확인 화면이 한 번 부른다. DRAFT인 자료의 회차 확인 화면에 다시 들어올 때도 한 번 부른다.

        - 다시 나누기가 실패해 앞의 초안이 남은 DRAFT 자료는 앞의 초안을 준다.
        - 액세스 토큰이 없거나 맞지 않으면 DEFAULT_UNAUTHENTICATED(401)다.
        - 자료가 없거나, 삭제됐거나, 다른 회원의 자료면 DEFAULT_NOT_FOUND(404)다.
        - 자료가 DRAFT가 아니면(EXTRACTING, SPLITTING, FAILED, CONFIRMED) MATERIAL_DRAFT_NOT_READY(409)다. 화면은 처리 상태 조회로 status를 다시 확인한다.
        """)
    public abstract ApiResponse<DraftResponse> findDraft(Long memberId, Long materialId);

}
