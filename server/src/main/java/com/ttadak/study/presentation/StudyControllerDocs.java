package com.ttadak.study.presentation;

import com.ttadak.shared.response.ApiResponse;
import com.ttadak.study.presentation.dto.StudyCellCountsRecordRequest;
import com.ttadak.study.presentation.dto.StudyLastOpenedSeqUpdateRequest;
import com.ttadak.study.presentation.dto.StudyOpenRequest;
import com.ttadak.study.presentation.dto.StudyOpenResponse;
import com.ttadak.study.presentation.dto.StudyResultResponse;
import com.ttadak.study.presentation.dto.StudySentenceRecordWriteRequest;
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

    @Operation(summary = "이어 하기 위치 저장", description = """
        회원이 연 문장의 순번을 판의 이어 하기 위치로 남긴다. 문장을 열 때(다음 문장으로 넘어갈 때, 진행 막대나 앞·뒤 문장으로 옮길 때)와 나가기(✕)를 누를 때 부른다. 다시 열면 이 위치부터 이어서 쓴다.

        - 이어 하기 위치를 바꿔도 문장의 씀 여부는 바뀌지 않는다.
        - 두 탭에서 같은 판을 쓰면 나중에 온 위치가 남는다.
        - lastOpenedSeq가 없거나, 1보다 작거나, 회차의 문장 수보다 크면 DEFAULT_VALIDATION_FAILED(400)이고 field는 lastOpenedSeq다.
        - 액세스 토큰이 없거나 맞지 않으면 DEFAULT_UNAUTHENTICATED(401)다.
        - 판이 없거나, 삭제됐거나, 다른 회원의 판이면 DEFAULT_NOT_FOUND(404)다.
        - 끝낸 판이면 STUDY_RECORD_NOT_IN_PROGRESS(409)이고 위치를 남기지 않는다. 브라우저는 다시 보내지 않는다.
        """)
    public abstract ApiResponse<Void> updateLastOpenedSeq(
        Long memberId,
        Long studyRecordId,
        StudyLastOpenedSeqUpdateRequest request
    );

    @Operation(summary = "문장 기록 남기기", description = """
        회원이 문장을 마칠 때마다 그 판에 문장 기록을 남기고, 진행 값을 돌려준다. 칸 수가 0인 문장은 보내지 않는다. 보내지 못하면 브라우저가 쌓아 두었다가 다시 보낸다.

        - 문장 기록의 칸 수는 판에 남긴 그 문장의 칸 수다. 요청에 칸 수가 없다.
        - 마지막 안 씀 문장의 기록이면 판이 끝나고 completed가 true, writtenCharCount는 모든 문장의 칸 수 합이다.
        - 같은 판, 같은 문장의 기록이 이미 있으면 새 기록을 버리고 200으로 지금의 값을 준다. 판이 끝났어도 같다.
        - 새 기록을 남기면 자료의 최근 학습 시각이 바뀐다.
        - 값이 없거나 0보다 작으면 DEFAULT_VALIDATION_FAILED(400)다.
        - firstCorrectCount가 이 문장의 칸 수보다 크면 DEFAULT_VALIDATION_FAILED(400)이고 field는 firstCorrectCount다.
        - 액세스 토큰이 없거나 맞지 않으면 DEFAULT_UNAUTHENTICATED(401)다.
        - 판이 없거나, 삭제됐거나, 다른 회원의 판이거나, 판의 칸 수에 없는 문장이면 DEFAULT_NOT_FOUND(404)다.
        - 끝낸 판에 온 새 문장의 기록이면 STUDY_RECORD_NOT_IN_PROGRESS(409)이고 기록을 남기지 않는다. 브라우저는 다시 보내지 않는다.
        - 칸 수를 남기지 않은 판이면 STUDY_CELL_COUNTS_NOT_RECORDED(409)다. 칸 수를 남긴 뒤 다시 보낸다.
        - 같은 판의 다른 요청을 3초 넘게 기다리거나, 동시에 처리하는 기록이 회원마다 3개, 서버마다 5개를 넘으면 STUDY_RECORD_BUSY(409)이고 기록을 남기지 않는다. 브라우저는 다시 보낸다.
        """)
    public abstract ApiResponse<StudyResultResponse> writeSentenceRecord(
        Long memberId,
        Long studyRecordId,
        StudySentenceRecordWriteRequest request
    );

}
