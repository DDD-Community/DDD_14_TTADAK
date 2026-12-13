# Plan: 이어 하기 위치 저장

- 상태: 승인
- spec: `docs/spec/165-last-opened-seq.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `StudyRecord.openSentence(seq, sentenceCount)`. 끝낸 판을 거절하고, 위치의 범위를 검사한 뒤 이어 하기 위치를 바꾼다 | 도메인 단위 테스트. 진행 중인 판의 위치가 받은 값으로 바뀐다(AC-1). 0과 문장 수 + 1은 `lastOpenedSeq` 필드의 검증 오류이고, 1과 문장 수는 받는다(AC-2). 끝낸 판은 `STUDY_RECORD_NOT_IN_PROGRESS`다(AC-3). 거절된 판의 위치는 바뀌지 않는다 |
| 2 | `StudyRecord`에 `@DynamicUpdate`. `StudyRecordManager.openSentence(studyRecord, seq, sentenceCount)` | 구현 계층 테스트(실제 DB). 바꾼 위치가 DB에 남는다(AC-1). 트랜잭션 A가 진행 중인 판을 읽고 `CountDownLatch`로 기다리는 동안 다른 스레드가 마지막 문장의 기록을 남겨 판을 끝내고 커밋한다. 그 뒤 A가 위치를 바꿔 커밋해도 판의 완료 시각, 진행 중 표시, 칸 수가 그대로다(AC-6) |
| 3 | `StudyService.updateLastOpenedSeq` | 응용 계층 통합 테스트(실제 DB). 칸 수를 남기기 전의 판에 회차의 문장 수만큼의 위치를 보내면 받는다(AC-1). 다른 회원의 판은 `DEFAULT_NOT_FOUND`다(AC-4의 대표) |
| 4 | `StudyController.updateLastOpenedSeq`, `StudyControllerDocs`, `StudyLastOpenedSeqUpdateRequest`, `OpenSentence` | 표현 계층 테스트. 200과 `data` null, 받은 값을 입력 DTO로 넘김(AC-1). 끝낸 판은 409 `STUDY_RECORD_NOT_IN_PROGRESS`(AC-3). `lastOpenedSeq`가 없는 요청은 400 `DEFAULT_VALIDATION_FAILED`와 필드 `lastOpenedSeq`(API마다 하나) |
| 5 | E2E `StudyJourneyScenarioTest` | 열기, 칸 수 남기기, 위치 3 저장, 다시 열기, 칸 수 남기기, 3번 문장 쓰기, 다시 열기의 여정(AC-5) |

- AC-4의 조건(없음, 삭제됨, 다른 회원)은 `StudyRecordReader.find`가 판단하고 #163의 `StudyRecordReaderTest`가 조건마다 확인한다. 이 티켓은 응용 계층에서 대표 하나만 확인한다.
- AC-2, AC-3의 판단은 1의 도메인 단위 테스트가 확인한다. 표현 계층은 오류 응답을 대표 하나로 확인한다.
- 이어 열 문장의 계산(R-STUDY-7)은 #163의 `CellCountsTest`가 확인한다. AC-5는 저장한 위치가 그 계산에 쓰이는 것을 여정으로 확인한다.

## 구조
- 표현: `StudyController.updateLastOpenedSeq(memberId, studyRecordId, StudyLastOpenedSeqUpdateRequest)` → `request.toOpenSentence(studyRecordId)` → `StudyService.updateLastOpenedSeq(memberId, OpenSentence)` → `ApiResponse.success()`
- 응용: `StudyService.updateLastOpenedSeq(memberId, OpenSentence)`. `@Transactional`이다. 판을 읽은 트랜잭션에서 저장해야 바뀐 칼럼만 UPDATE된다.
  1. `StudyRecordReader.find(memberId, studyRecordId)`로 자기 판을 찾는다. 없으면 `DEFAULT_NOT_FOUND`다.
  2. `SentenceReader.findAll(sectionId)`로 회차의 문장을 읽어 문장 수를 얻는다.
  3. `StudyRecordManager.openSentence(studyRecord, seq, sentenceCount)`로 위치를 남긴다.
- 구현(학습): `StudyRecordManager.openSentence`. `@Transactional`이다. `StudyRecord.openSentence`를 부르고 저장한다(`recordCellCounts`와 같다).
- 도메인(학습): `StudyRecord.openSentence(int seq, int sentenceCount)`. 진행 중이 아니면 `STUDY_RECORD_NOT_IN_PROGRESS`, 위치가 1보다 작거나 문장 수보다 크면 `CustomException.validation("lastOpenedSeq", ...)`를 던진 뒤 `lastOpenedSeq`를 바꾼다. `StudyRecord`에 `@DynamicUpdate`를 달아, 판을 저장하는 모든 흐름이 바꾼 칼럼만 UPDATE한다.
- 응용 DTO: 입력 `OpenSentence(studyRecordId, seq)`.
- 요청 DTO: `StudyLastOpenedSeqUpdateRequest(lastOpenedSeq)`. 값은 필수다. 범위는 도메인이 검사한다.
