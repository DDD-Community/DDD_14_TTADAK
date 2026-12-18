package com.ttadak.section.presentation;

import com.ttadak.section.presentation.dto.DraftResponse;
import com.ttadak.section.presentation.dto.SectionConfirmRequest;
import com.ttadak.section.presentation.dto.SectionConfirmResponse;
import com.ttadak.section.presentation.dto.SectionListResponse;
import com.ttadak.section.presentation.dto.SectionResplitRequest;
import com.ttadak.section.presentation.dto.SectionResplitResponse;
import com.ttadak.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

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
        @Valid SectionResplitRequest request
    );

    @Operation(summary = "회차 확정", description = """
        로그인한 회원이 회차 확인 화면의 [이대로 시작하기]로 조정한 최종 회차 목록을 확정한다. 서버는 받은 목록을 검사하고, 보낸 순서대로 회차를 저장하고, 자료를 CONFIRMED로 바꾼다. 확정하면 서버가 회차마다 문장을 만든다. 빈칸은 1사이클에 만들지 않는다.

        - sections는 최종 목록 전체다. 배열의 순서가 회차의 순서다. 서버는 받은 글을 원문이나 초안과 견주지 않는다.
        - 서버는 제목과 키워드의 앞뒤 공백을 지운 뒤에 검사하고 저장한다. 글은 NUL 문자(U+0000)만 빼고 받은 그대로 저장한다.
        - 규칙을 어긴 곳이 여럿이어도 처음 찾은 하나만 알린다.
        - 회차가 없거나 회차 글자 수의 합이 100,000자를 넘으면 DEFAULT_VALIDATION_FAILED(400)이고 field는 sections다.
        - 제목이 공백뿐이거나 30자를 넘거나 줄바꿈이 있으면 DEFAULT_VALIDATION_FAILED(400)이고 field는 sections[i].title이다. i는 0부터 센 회차의 자리다.
        - 그 회차의 글에 없는 키워드는 저장하지 않는다. 남는 키워드가 없으면 글의 첫 낱말(앞의 12자까지)을 키워드로 저장한다.
        - 받은 키워드가 3개를 넘거나, 키워드 하나가 공백뿐이거나 12자를 넘거나, 글에 있는 같은 키워드가 둘이면 DEFAULT_VALIDATION_FAILED(400)이고 field는 sections[i].keywords다. 3개와 12자는 글에 없는 키워드도 지켜야 한다.
        - 글이 공백뿐이면 DEFAULT_VALIDATION_FAILED(400)이고 field는 sections[i].content다.
        - 액세스 토큰이 없거나 맞지 않으면 DEFAULT_UNAUTHENTICATED(401)다.
        - 자료가 없거나, 삭제됐거나, 다른 회원의 자료면 DEFAULT_NOT_FOUND(404)다.
        - 자료가 DRAFT가 아니면(EXTRACTING, SPLITTING, REFINING, FAILED, CONFIRMED) MATERIAL_NOT_DRAFT(409)다. 서버는 처리 상태를 목록의 규칙보다 먼저 본다.
        - 문장을 만들지 못하면 DEFAULT_INTERNAL_ERROR(500)다. 회차와 문장은 저장되지 않고 자료는 DRAFT 그대로라 다시 확정할 수 있다.
        """)
    public abstract ApiResponse<SectionConfirmResponse> confirm(
        Long memberId,
        Long materialId,
        @Valid SectionConfirmRequest request
    );

    @Operation(summary = "초안 조회", description = """
        로그인한 회원이 자기 자료의 초안을 회차마다의 글과 함께 본다. 처리 상태 조회의 status가 DRAFT가 되면 회차 확인 화면이 한 번 부른다. DRAFT인 자료의 회차 확인 화면에 다시 들어올 때도 한 번 부른다.

        - 다시 나누기가 실패해 앞의 초안이 남은 DRAFT 자료는 앞의 초안을 준다.
        - 액세스 토큰이 없거나 맞지 않으면 DEFAULT_UNAUTHENTICATED(401)다.
        - 자료가 없거나, 삭제됐거나, 다른 회원의 자료면 DEFAULT_NOT_FOUND(404)다.
        - 자료가 DRAFT가 아니면(EXTRACTING, SPLITTING, REFINING, FAILED, CONFIRMED) MATERIAL_DRAFT_NOT_READY(409)다. 화면은 처리 상태 조회로 status를 다시 확인한다.
        """)
    public abstract ApiResponse<DraftResponse> findDraft(Long memberId, Long materialId);

    @Operation(summary = "회차 목록 조회", description = """
        로그인한 회원이 회차를 확정한 자기 자료의 회차 목록을 본다. 회차 확정에 성공한 뒤 회차 목록 화면이 부른다. 확정하기 전의 회차 확인 화면은 초안 조회를 부른다.

        - 회차는 순서대로다. 회차의 글(content)은 주지 않는다.
        - 회차마다 steps는 TYPING, BLANKS, RECALL의 순서로 셋이다.
        - TYPING은 진행 중인 따라 쓰기 판이 있으면 IN_PROGRESS, 진행 중인 판이 없고 완료한 판이 있으면 COMPLETED, 판이 없으면 NOT_STARTED다. 완료한 따라 쓰기를 다시 열면 IN_PROGRESS다.
        - BLANKS와 RECALL은 1사이클에 늘 NOT_STARTED다.
        - 액세스 토큰이 없거나 맞지 않으면 DEFAULT_UNAUTHENTICATED(401)다.
        - 자료가 없거나, 삭제됐거나, 다른 회원의 자료면 DEFAULT_NOT_FOUND(404)다.
        - 자료가 CONFIRMED가 아니면(EXTRACTING, SPLITTING, REFINING, DRAFT, FAILED) MATERIAL_NOT_CONFIRMED(409)다.
        """)
    public abstract ApiResponse<SectionListResponse> findSections(Long memberId, Long materialId);

}
