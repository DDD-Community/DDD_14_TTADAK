package com.ttadak.section.presentation;

import com.ttadak.section.presentation.dto.DraftResponse;
import com.ttadak.section.presentation.dto.SectionResplitRequest;
import com.ttadak.section.presentation.dto.SectionResplitResponse;
import com.ttadak.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Section", description = "회차")
public abstract class SectionControllerDocs {

    @Operation(summary = "회차 다시 나누기", description = """
        로그인한 회원이 초안이 있거나 회차 나누기가 실패한 자기 자료를 다시 나눈다. 회차 확인 화면의 [전체 다시 나누기]와 나누기 실패 화면의 [다시 나누기]는 AUTO를, 나누기 실패 화면의 [나누지 않고 시작]은 NONE을 보낸다. 서버는 자료를 AUTO이면 회차 나누는 중(SPLITTING), NONE이면 원문 정리하는 중(REFINING)으로 바꿔 202로 바로 응답하고, 초안은 응답 뒤에 따로 만든다. 결과는 자료 처리 상태 조회로 본다.

        - AUTO는 AI가 회차를 나눈다. 다시 나누기가 실패하면 앞의 초안이 있는 자료는 앞의 초안을 남기고 DRAFT가 되고, 없는 자료는 FAILED가 된다.
        - NONE은 AI가 경계를 정하지 않고 원문 전체를 정제해 1회차로 만든다. AI가 실패해도 정제하지 않은 원문, 자료 이름, 첫 낱말로 1회차를 만들어 DRAFT가 된다.
        - 나누기 방식이 없거나 AUTO, NONE이 아니면 DEFAULT_VALIDATION_FAILED(400)다.
        - 액세스 토큰이 없거나 맞지 않으면 DEFAULT_UNAUTHENTICATED(401)다.
        - 자료가 없거나, 삭제됐거나, 다른 회원의 자료면 DEFAULT_NOT_FOUND(404)다.
        - 처리 상태가 DRAFT가 아니고, FAILED이면서 실패 이유가 SPLIT_FAILED인 것도 아니면 MATERIAL_NOT_SPLITTABLE(409)다.
        """)
    public abstract ApiResponse<SectionResplitResponse> resplit(
        Long memberId,
        Long materialId,
        SectionResplitRequest request
    );

    @Operation(summary = "초안 조회", description = """
        로그인한 회원이 자기 자료의 초안을 회차마다의 글과 함께 본다. 처리 상태 조회의 status가 DRAFT가 되면 회차 확인 화면이 한 번 부른다. DRAFT인 자료의 회차 확인 화면에 다시 들어올 때도 한 번 부른다.

        - 다시 나누기가 실패해 앞의 초안이 남은 DRAFT 자료는 앞의 초안을 준다.
        - 액세스 토큰이 없거나 맞지 않으면 DEFAULT_UNAUTHENTICATED(401)다.
        - 자료가 없거나, 삭제됐거나, 다른 회원의 자료면 DEFAULT_NOT_FOUND(404)다.
        - 자료가 DRAFT가 아니면(EXTRACTING, SPLITTING, REFINING, FAILED, CONFIRMED) MATERIAL_DRAFT_NOT_READY(409)다. 화면은 처리 상태 조회로 status를 다시 확인한다.
        """)
    public abstract ApiResponse<DraftResponse> findDraft(Long memberId, Long materialId);

}
