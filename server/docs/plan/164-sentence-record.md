# Plan: 문장을 마친 결과 저장

- 상태: 승인
- spec: `docs/spec/164-sentence-record.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | 오류 코드 `STUDY_CELL_COUNTS_NOT_RECORDED`(409), `STUDY_RECORD_BUSY`(409). `CellCounts.cellCountOf(sentenceId)`, `SentenceRecords.contains(sentenceId)`·`with(sentenceRecord)` | (2의 테스트가 쓴다) |
| 2 | `StudyRecord.writeSentence`. 거절의 순서대로 검사하고 문장 기록을 만들며, 그 기록까지 모든 문장이 씀이면 판을 끝낸다 | 도메인 단위 테스트. 기록의 칸 수는 판의 그 문장의 칸 수이고 나머지는 받은 값이다(AC-1). 마지막 안 씀 문장이면 판이 끝나 완료 시각이 남고 진행 중 표시가 지워진다(AC-2). 이미 기록이 있는 문장은 진행 중인 판과 끝낸 판 모두 기록을 만들지 않는다(AC-3, AC-4). 끝낸 판의 새 문장은 `STUDY_RECORD_NOT_IN_PROGRESS`(AC-5), 칸 수가 없는 판은 `STUDY_CELL_COUNTS_NOT_RECORDED`(AC-6), 판의 칸 수에 없는 문장은 `DEFAULT_NOT_FOUND`(AC-7)다. 처음에 맞은 칸 수는 칸 수−1과 칸 수에서 받고 칸 수+1에서 `firstCorrectCount` 필드의 검증 오류다(AC-8). 거절된 판은 상태가 바뀌지 않는다 |
| 3 | `StudyRecordReader.findForWrite(memberId, studyRecordId)`. 그 트랜잭션의 잠금 대기 상한을 3초로 걸고 판 행을 잠가 읽는다 | 구현 계층 테스트(실제 DB). 없는 판, 삭제된 판, 다른 회원의 판은 `DEFAULT_NOT_FOUND`(AC-9) |
| 4 | `SentenceRecordWriter.write`, `StudyRecordManager.writeSentence` | 구현 계층 테스트(실제 DB). 새 기록이 저장되고 판의 완료가 DB에 남는다(AC-1, AC-2). 이미 기록이 있는 문장은 기록이 늘지 않고 처음 값이 남는다(AC-3). 다른 트랜잭션이 판 행을 잠근 채 기다리면 `STUDY_RECORD_BUSY`이고 기록이 남지 않는다(AC-14) |
| 5 | `MaterialManager.recordStudied(materialId, now)`와 자료 저장소의 조건부 갱신(R-MAT-13을 집행한다). 그 트랜잭션의 잠금 대기 상한을 1초로 건다 | 저장소 통합 테스트(실제 DB). 조건부 갱신이 곧 규칙이라 저장소에서 확인한다. 최근 학습 시각이 없거나 받은 시각보다 1초 이르면 받은 시각으로 바뀌고, 같거나 1초 늦으면 그대로다. 삭제된 자료는 바뀌지 않는다(AC-10, R-MAT-13). 구현 계층 테스트(실제 DB). 다른 트랜잭션이 자료 행을 잠근 채 기다리면 1초 이상 지나 DB 오류(`DataAccessException`)가 나고 시각은 그대로다(AC-16. 오류를 경고로 바꾸는 것은 6) |
| 6 | `LastStudiedAtRecorder.record(materialId, now)`. `MaterialManager.recordStudied`를 부르고 DB 오류를 잡아 경고 로그를 남긴다 | 단위 테스트. `MaterialManager`의 목이 DB 오류나 트랜잭션을 열지 못하는 오류를 던져도 예외가 나가지 않고 경고 로그가 남는다(AC-11) |
| 7 | `StudyService.writeSentenceRecord` | 응용 계층 통합 테스트(실제 DB). 새 기록을 남기면 자료의 최근 학습 시각이 요청을 처리한 시각으로 바뀌고, 이미 있는 기록을 다시 보내면 바뀌지 않는다(AC-10). 남은 두 문장의 기록을 동시에 보내면 둘 다 성공하고 판이 끝난다(AC-12). 같은 문장의 기록을 동시에 보내면 둘 다 성공하고 문장 기록은 하나다(AC-13) |
| 8 | `StudyController.writeSentenceRecord`, `StudyControllerDocs`, `StudySentenceRecordWriteRequest`, `NewSentenceRecord` | 표현 계층 테스트. 200과 `completed`, `writtenCharCount`, `progress`의 네 값, 받은 값을 입력 DTO로 넘김(AC-1). 칸 수가 없는 판은 409 `STUDY_CELL_COUNTS_NOT_RECORDED`(AC-6). `firstCorrectCount`가 없는 요청은 400 `DEFAULT_VALIDATION_FAILED`와 필드 `firstCorrectCount`(API마다 하나) |
| 9 | E2E `StudyJourneyScenarioTest` | 붙여넣기, 확정, 열기, 칸 수 남기기, 문장마다 기록, 다시 열기의 여정(AC-15) |
| 10 | #163과 PR #167이 병합된 뒤 rebase하고, 프론트와 합의한 뒤 `docs/api/openapi.yml`의 `writeSentenceRecord` 409에 `STUDY_RECORD_BUSY`를 더한다 | (문서라 테스트를 두지 않는다) |
| 11 | `SentenceRecordWriteLimiter`. 동시에 처리하는 문장 기록 요청을 회원마다 3개, 서버 한 대에서 5개까지 센다. `StudyRecordManager.writeSentence`가 저장 전에 자리를 얻고, 끝나면(성공, 거절, 오류 모두) 돌려준다 | 단위 테스트. 한 회원의 4번째, 전체의 6번째 자리는 얻지 못하고, 다른 회원은 얻는다. 돌려준 자리는 다시 얻는다. 구현 계층 테스트(실제 DB). 그 회원의 자리 3개가 차 있으면 기다리지 않고 `STUDY_RECORD_BUSY`이고 기록이 남지 않는다(AC-17). 전체 자리 5개가 차 있으면 같다(AC-18). 거절된 요청과 마친 요청이 자리를 돌려줘, 그 뒤의 기록은 남는다 |

- AC-9의 조건(없음, 삭제됨, 다른 회원)은 `findForWrite`의 조회 한 줄이 판단하므로 3에서 조건마다 확인하고, 위 계층에서 다시 확인하지 않는다.
- AC-3~AC-8의 판단은 2의 도메인 단위 테스트가 확인한다. 표현 계층은 상태 코드와 오류 코드의 응답을 대표 하나로 확인한다.
- 잠금 대기를 확인하는 AC-14는 `sleep`이 아니라 잠근 트랜잭션을 `CountDownLatch`로 붙잡아 둔다. 기다리는 쪽은 상한 3초가 지나 거절된다.
- 기록 저장과 판의 완료가 함께 커밋되는 것은 `@Transactional`이 보장하므로 테스트하지 않는다.
- 회차를 바꾸지 않는 것(LOG-905)은 이 API가 회차의 상태를 바꾸는 코드를 부르지 않아 테스트를 두지 않는다.

## 구조
- 표현: `StudyController.writeSentenceRecord(memberId, studyRecordId, StudySentenceRecordWriteRequest)` → `request.toNewSentenceRecord(studyRecordId)` → `StudyService.writeSentenceRecord(memberId, NewSentenceRecord)` → `StudyResultResponse.from(studyResult)`
- 응용: `StudyService.writeSentenceRecord(memberId, NewSentenceRecord)`. 트랜잭션을 열지 않는다. 기록 저장과 최근 학습 시각의 갱신이 다른 트랜잭션이어야 해서다(ADR-0015). 현재 시각 하나를 읽어 두 곳에 넘긴다.
  1. `StudyRecordReader.find(memberId, studyRecordId)`로 자기 판을 찾는다. 없으면 `DEFAULT_NOT_FOUND`다.
  2. `SectionReader.find(memberId, sectionId)`로 판의 회차를 읽어 자료 id를 얻는다.
  3. `StudyRecordManager.writeSentence(memberId, NewSentence, now)`로 기록을 남긴다. 결과는 `WrittenSentenceRecord(studyRecord, sentenceRecords, written)`다.
  4. 새 기록이면 `LastStudiedAtRecorder.record(materialId, now)`로 자료의 최근 학습 시각을 바꾼다.
  5. `StudyResult.of(studyRecord, sentenceRecords)`를 돌려준다.
- 구현(학습): `study/implement`
  - `StudyRecordManager.writeSentence`: 트랜잭션을 열지 않는다. `SentenceRecordWriteLimiter`에서 자리를 얻지 못하면 `STUDY_RECORD_BUSY`로 거절하고, 얻으면 `SentenceRecordWriter.write`를 부른 뒤 `finally`에서 자리를 돌려준다. `SentenceRecordWriter.write`를 부르고, 잠금 대기 상한을 넘긴 예외(`PessimisticLockingFailureException`)를 `STUDY_RECORD_BUSY`로 바꾼다. 예외는 트랜잭션 밖에서 잡는다.
  - `SentenceRecordWriter.write`: `@Transactional`이다. `StudyRecordReader.findForWrite`로 판 행을 잠가 읽고, `SentenceRecordReader.findAll`로 판의 문장 기록을 읽고, `StudyRecord.writeSentence`가 만든 기록이 있으면 저장한다. 같은 클래스 안의 호출에는 트랜잭션이 걸리지 않아 `StudyRecordManager`와 나눈다(`StudyRecordStarter`와 같다).
  - `StudyRecordReader.findForWrite`: 저장소의 `SET LOCAL lock_timeout = '3s'`(네이티브 쿼리)를 부른 뒤 비관적 잠금(`PESSIMISTIC_WRITE`)으로 자기 판을 읽는다.
  - `LastStudiedAtRecorder.record`: 트랜잭션을 열지 않는다. `MaterialManager.recordStudied`를 부르고 `DataAccessException`과 `TransactionException`(트랜잭션을 열거나 커밋하지 못함)을 잡아 `[LastStudiedAtRecorder] 최근 학습 시각 갱신 실패 - materialId=, now=`를 경고로 남긴다. 목으로 DB 오류를 대신하는 테스트가 필요해, 저장소를 쓰는 `StudyRecordManager`와 나눈다.
  - `SentenceRecordWriteLimiter`: 회원별 수(`ConcurrentHashMap`)와 서버 전체 수(`Semaphore`)를 기다리지 않고 얻는다(`tryAcquire`). 회원의 수가 0이 되면 그 회원의 칸을 지운다. 상한(3개, 5개)은 상수다. 수를 세는 상태가 있어 `StudyRecordManager`와 나누고, 단위 테스트로 셈을 확인한다.
  - `NewSentence`(문장 id, 처음에 맞은 칸 수, 쓴 시간, 쓴 시각)와 `WrittenSentenceRecord`는 구현 계층의 record다.
- 구현(자료): `MaterialManager.recordStudied(materialId, now)`. `@Transactional`이다. 저장소의 `SET LOCAL lock_timeout = '1s'`(네이티브 쿼리)를 부른 뒤, `MaterialRepository`의 `@Modifying` JPQL 한 줄로, 삭제되지 않은 자료의 최근 학습 시각이 없거나 `now`보다 이르면 `now`로 바꾼다. 바꿀 행이 없으면 조용히 끝난다.
- 도메인(학습): `study/domain`
  - `StudyRecord.writeSentence(sentenceId, firstCorrectCount, durationSec, completedAt, SentenceRecords, now)` → `Optional<SentenceRecord>`. 거절의 순서(spec)대로 검사한 뒤 `SentenceRecord.write`로 기록을 만들고, 그 기록을 더한 문장 기록으로 모든 문장이 씀이면 `complete(now)`한다. 이미 기록이 있으면 빈 값이다.
  - `SentenceRecord.write`의 마지막 인자는 쓴 시각(`completedAt`)이다. 세부 기록은 칸 수와 처음에 맞은 칸 수만 채운다.
- 응용 DTO: 입력 `NewSentenceRecord(studyRecordId, sentenceId, firstCorrectCount, durationSec, completedAt)`. 결과는 있는 `StudyResult`를 쓴다.
- 요청 DTO: `StudySentenceRecordWriteRequest(sentenceId, firstCorrectCount, durationSec, completedAt)`. 네 값 모두 필수이고, 두 수는 0 이상이다. 응답은 있는 `StudyResultResponse`를 쓴다.
- 저장소: `StudyRecordRepository`에 잠금 대기 상한 걸기와 잠가 읽기, `MaterialRepository`에 잠금 대기 상한 걸기와 최근 학습 시각의 조건부 갱신을 더한다.
