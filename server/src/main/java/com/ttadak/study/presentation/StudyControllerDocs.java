package com.ttadak.study.presentation;

import com.ttadak.shared.response.ApiResponse;
import com.ttadak.study.presentation.dto.StudyCellCountsRecordRequest;
import com.ttadak.study.presentation.dto.StudyOpenRequest;
import com.ttadak.study.presentation.dto.StudyOpenResponse;
import com.ttadak.study.presentation.dto.StudyResultResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Study", description = "학습")
public abstract class StudyControllerDocs {

    @Operation(summary = "따라 쓰기 화면 열기", description = """
        로그인한 회원이 자기 회차의 단계를 열면, 진행 중인 판을 돌려주거나 새 판을 시작해 돌려준다. 회차 목록의 버튼이나 단계 칩으로 따라 쓰기 화면에 들어올 때 부른다. 응답을 받으면 브라우저는 문장마다 칠 글을 만들고 칸 수 남기기를 부른다.

        - 진행 중인 판이 있으면 그 판을 돌려준다. 문장 기록이 있는 문장은 written이 true다.
        - 진행 중인 판이 없으면 새 판을 시작한다. 완료한 단계를 열면 앞 판의 문장 기록을 지우고, 앞 판의 학습 기록은 남긴다.
        - 같은 회원, 회차, 단계의 요청 둘이 동시에 와도 진행 중인 판은 하나다.
        - activity가 없거나 상수가 아니면 DEFAULT_VALIDATION_FAILED(400)다.
        - activity가 BLANKS나 RECALL이면 STUDY_ACTIVITY_NOT_AVAILABLE(400)이고 field는 activity다. 1사이클에는 따라 쓰기만 연다.
        - 액세스 토큰이 없거나 맞지 않으면 DEFAULT_UNAUTHENTICATED(401)다.
        - 회차가 없거나, 삭제됐거나, 삭제된 자료의 회차거나, 다른 회원의 회차면 DEFAULT_NOT_FOUND(404)다.
        - 겹친 열기에서 진행 중인 판을 다시 읽지 못하면 DEFAULT_CONFLICT(409)다. 다시 열면 된다.
        """)
    public abstract ApiResponse<StudyOpenResponse> open(Long memberId, Long sectionId, StudyOpenRequest request);

    @Operation(summary = "칸 수 남기기", description = """
        브라우저가 만든 칠 글의 칸 수를 문장마다 판에 남기고, 그 칸 수로 센 진행 값을 돌려준다. 따라 쓰기 화면 열기의 응답을 받을 때마다 회차의 모든 문장의 칸 수를 한 번에 보낸다.

        - 판의 칸 수는 처음 남긴 값으로 판이 끝날 때까지 바뀌지 않는다. 이미 남긴 판이면 새 값을 검사하지 않고 버리고, 처음 남긴 값으로 센 진행 값을 준다.
        - 칸 수를 남긴 뒤 모든 문장이 씀이면 판이 끝나고 completed가 true다. 씀은 문장 기록이 있거나 칸 수가 0인 문장이다.
        - cellCounts가 없거나 문장 id나 칸 수가 비어 있으면 DEFAULT_VALIDATION_FAILED(400)다.
        - 칸 수를 남기지 않은 판에 회차의 문장과 하나씩 맞지 않는 칸 수(빠진 문장, 같은 문장 둘, 이 회차가 아닌 문장)나 0보다 작은 칸 수를 보내면 DEFAULT_VALIDATION_FAILED(400)이고 field는 cellCounts다.
        - 액세스 토큰이 없거나 맞지 않으면 DEFAULT_UNAUTHENTICATED(401)다.
        - 판이 없거나, 삭제됐거나, 다른 회원의 판이면 DEFAULT_NOT_FOUND(404)다.
        - 끝낸 판이면 STUDY_RECORD_NOT_IN_PROGRESS(409)이고 칸 수를 남기지 않는다.
        """)
    public abstract ApiResponse<StudyResultResponse> recordCellCounts(
        Long memberId,
        Long studyRecordId,
        StudyCellCountsRecordRequest request
    );

}
