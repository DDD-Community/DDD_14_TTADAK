# Plan: 따라 쓰기 화면 열기와 칸 수 남기기

- 상태: 승인
- spec: `docs/spec/163-study-open.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `Activity`의 상수를 `TYPING`, `BLANKS`, `RECALL`로 바꾼다 | (이름만 바뀐다. 2 이후의 테스트가 `TYPING`을 쓴다) |
| 2 | 값 객체 `CellCount`(문장 id, 순번, 칸 수)와 일급 컬렉션 `CellCounts`. 회차의 문장과 하나씩 맞는지 검사하고, 씀 여부에 따른 진행률, 남은 문장 수, 이어 열 문장, 칸 수 합을 답한다 | 도메인 단위 테스트. 문장이 빠짐, 같은 문장 둘, 이 회차가 아닌 문장은 `cellCounts` 필드의 검증 오류다(AC-9). 진행률은 내림한다(0·25·17 중 0·25가 씀이면 59), 모두 씀일 때만 100, 칸 수 합 0이면 100(AC-13). 이어 열 문장은 위치의 문장이 안 씀, 씀이고 뒤에 안 씀이 있음, 씀이고 뒤에 없어 앞에서 찾음, 위치 0, 모두 씀(null)의 다섯 경우(AC-15) |
| 3 | 일급 컬렉션 `SentenceRecords`. 문장 기록이 있는 문장 id와 정확도를 답한다 | 도메인 단위 테스트. 32칸에 29칸, 20칸에 20칸이면 94, 문장 기록이 없으면 null, 칸 수 합이 0이면 null(AC-14) |
| 4 | `StudyRecord`: 진행 중 표시와 칸 수를 더하고, `start`가 `TYPING`이 아니면 거절한다. `recordCellCounts`, `complete`, `progress`, `writtenCharCount`, `isInProgress` | 도메인 단위 테스트. `BLANKS`·`RECALL`로 시작하면 `STUDY_ACTIVITY_NOT_AVAILABLE`(AC-4). 칸 수를 처음 남긴다(AC-7). 이미 남긴 판은 새 값을 버린다(AC-8). 칸 수를 남긴 순간 모두 씀이면 판이 끝나고 완료 시각이 남고 진행 중 표시가 지워진다(AC-10). 끝낸 판에 칸 수를 남기면 `STUDY_RECORD_NOT_IN_PROGRESS`이고 칸 수가 남지 않는다(AC-11). 끝나지 않은 판의 `writtenCharCount`는 null이다 |
| 5 | `StudyRecord`의 유니크 제약(회원 id, 회차 id, 단계, 진행 중 표시) | 저장소 테스트(실제 DB). 같은 회원, 회차, 단계에 진행 중인 판 둘은 저장되지 않는다. 끝낸 판은 여럿 저장된다(R-STUDY-1, ADR-0014) |
| 6 | 회차 도메인: `SectionReader.find(memberId, sectionId)`와 `SentenceReader.findAll(sectionId)` | 구현 계층 테스트(실제 DB). 없는 회차, 삭제된 회차, 삭제된 자료의 회차, 다른 회원의 회차는 `DEFAULT_NOT_FOUND`(AC-5). 문장은 순번의 순서로 읽고 삭제된 문장은 읽지 않는다(AC-1) |
| 7 | `StudyRecordReader.find(memberId, studyRecordId)`, `SentenceRecordReader.findAll(studyRecordId)` | 구현 계층 테스트(실제 DB). 없는 판, 삭제된 판, 다른 회원의 판은 `DEFAULT_NOT_FOUND`(AC-12). 삭제된 문장 기록은 읽지 않는다 |
| 8 | `StudyRecordManager.open`, `StudyRecordStarter.start` | 구현 계층 테스트(실제 DB). 진행 중인 판이 없으면 판을 만든다(AC-1). 있으면 그 판을 돌려주고 판이 늘지 않는다(AC-2). 끝낸 판만 있으면 새 판을 만들고, 앞 판의 문장 기록은 삭제 상태가 되고 앞 판의 학습 기록은 남는다(AC-3) |
| 9 | `StudyRecordManager.recordCellCounts` | 구현 계층 테스트(실제 DB). 남긴 칸 수와 완료가 DB에 남는다(AC-7, AC-10) |
| 10 | `StudyService.open`, `StudyService.recordCellCounts` | 응용 계층 통합 테스트(실제 DB). 동시에 온 열기 둘이 같은 판 id를 받고 진행 중인 판은 하나다(AC-6). 다른 회원의 회차는 판을 만들지 않고 거절한다(AC-5, 확인 단계). 칸 수를 남기면 판의 문장 기록으로 센 진행 값을 돌려준다(AC-7) |
| 11 | `StudyController`, `StudyControllerDocs`, 요청·응답 DTO, 오류 코드 `STUDY_ACTIVITY_NOT_AVAILABLE`·`STUDY_RECORD_NOT_IN_PROGRESS` | 표현 계층 테스트. 열기는 200과 계약의 필드(`studyRecordId`, `activity`, `sectionOrder`, `sectionTitle`, `lastOpenedSeq`, `sentences[].sentenceId·seq·paragraphSeq·text·written`)(AC-1). `BLANKS`는 400 `STUDY_ACTIVITY_NOT_AVAILABLE`, 필드 `activity`(AC-4). 칸 수는 200과 `completed`, `writtenCharCount`, `progress`의 네 값(AC-7). 끝낸 판은 409 `STUDY_RECORD_NOT_IN_PROGRESS`(AC-11) |
| 12 | PR #167이 병합된 뒤 rebase하고, `docs/domain/study.md`의 R-STUDY-1에 ADR-0014를 적는다 | (문서라 테스트를 두지 않는다) |

- AC-5의 조건(없음, 삭제된 회차, 삭제된 자료, 다른 회원)은 `SectionReader.find`가 판단하므로 6의 테스트에서 조건마다 확인한다. 서비스의 확인 단계는 다른 회원의 회차 하나만 확인한다.
- 새 판의 저장과 앞 판의 문장 기록 삭제가 함께 성공하거나 함께 실패하는 것은 `@Transactional`이 보장하므로 테스트하지 않는다. 다시 읽어도 진행 중인 판이 없어 시작을 한 번 더 하는 경로는 겹친 요청의 순서를 테스트에서 정할 수 없어 테스트하지 않는다.
- AC-4, AC-9, AC-11의 거절은 도메인 단위 테스트가 확인한다. 표현 계층은 상태 코드와 오류 코드의 응답만 대표 하나로 확인한다.

## 구조
- 표현: `StudyController`(`study/presentation`)가 `StudyControllerDocs`를 상속한다.
  - `open(memberId, sectionId, StudyOpenRequest)` → `StudyService.open(memberId, OpenStudy)` → `StudyOpenResponse.from(openedStudy)`
  - `recordCellCounts(memberId, studyRecordId, StudyCellCountsRecordRequest)` → `StudyService.recordCellCounts(memberId, RecordCellCounts)` → `StudyResultResponse.from(studyResult)`
- 응용: `StudyService`(`study/application`)
  - `open(memberId, OpenStudy)`: 트랜잭션을 열지 않는다. 판을 만드는 저장과 제약 위반 뒤의 다시 읽기가 다른 트랜잭션이어야 해서다(`MemberManager.findOrSignUp`과 같다).
    1. `SectionReader.find(memberId, sectionId)`로 자기 회차를 찾는다. 없으면 `DEFAULT_NOT_FOUND`다.
    2. `StudyRecordManager.open(memberId, sectionId, activity, now)`로 판을 연다.
    3. `SentenceReader.findAll(sectionId)`로 회차의 문장을 읽는다.
    4. `SentenceRecordReader.findAll(studyRecordId)`로 판의 문장 기록을 읽는다.
    5. `OpenedStudy.of(studyRecord, section, sentences, sentenceRecords)`를 돌려준다.
  - `recordCellCounts(memberId, RecordCellCounts)`: `@Transactional`이다. 칸 수를 검사할 문장과 진행 값을 셀 문장 기록을 같은 트랜잭션에서 읽는다.
    1. `StudyRecordReader.find(memberId, studyRecordId)`로 자기 판을 찾는다. 없으면 `DEFAULT_NOT_FOUND`다.
    2. `SentenceReader.findAll(sectionId)`로 회차의 문장을 읽는다.
    3. `SentenceRecordReader.findAll(studyRecordId)`로 판의 문장 기록을 읽는다.
    4. `StudyRecordManager.recordCellCounts(studyRecord, cellCounts, sentences, sentenceRecords, now)`로 칸 수를 남긴다.
    5. `StudyResult.of(studyRecord, sentenceRecords)`를 돌려준다.
- 구현(학습): `study/implement`
  - `StudyRecordManager.open`: 트랜잭션을 열지 않는다. 진행 중인 판을 찾아 있으면 돌려준다. 없으면 `StudyRecordStarter.start`로 새 판을 시작한다. 시작이 진행 중인 판의 유니크 제약에 걸리면 진행 중인 판을 다시 읽어 돌려준다. 다시 읽어도 없으면 시작을 한 번 더 하고, 그때도 제약에 걸려 다시 읽은 판이 없으면 `DEFAULT_CONFLICT`다. 다른 제약의 위반은 잡지 않는다(ADR-0014).
  - `StudyRecordStarter.start`: `@Transactional`이다. `StudyRecord.start`로 만든 판을 `saveAndFlush`하고, 같은 회원, 회차, 단계의 다른 판의 문장 기록을 삭제 상태로 바꾼다. 같은 클래스 안의 호출에는 트랜잭션이 걸리지 않아 `StudyRecordManager`와 나눈다.
  - `StudyRecordManager.recordCellCounts`: 회차의 문장을 값(문장 id, 순번)으로 바꿔 `StudyRecord.recordCellCounts`에 넘긴다.
  - `StudyRecordReader.find(memberId, studyRecordId)`, `SentenceRecordReader.findAll(studyRecordId)`
- 구현(회차): `section/implement`
  - `SectionReader.find(memberId, sectionId)`: 삭제되지 않은 회차를 읽고, `MaterialReader.find(memberId, materialId)`로 자료가 그 회원의 삭제되지 않은 자료인지 확인한다.
  - `SentenceReader.findAll(sectionId)`: 새 클래스. 삭제되지 않은 문장을 순번의 순서로 읽는다.
- 도메인(학습): `study/domain`
  - `StudyRecord`: `inProgress`(진행 중이면 TRUE, 끝내면 NULL), `cellCounts`(jsonb, `List<CellCount>`). 행위는 `start`, `recordCellCounts(List<SentenceCellCount>, 문장 id마다의 순번, SentenceRecords, now)`이고, 판을 끝내는 일은 `recordCellCounts` 안에서 한다. 질의는 `isInProgress`, `progress(SentenceRecords)`(→ `StudyProgress`), `writtenCharCount`다. 이미 칸 수를 남긴 판이면 보낸 칸 수를 검사하지 않고 버리므로, 회차의 문장과 맞는지의 검사는 `recordCellCounts` 안에서 한다.
  - `SentenceCellCount`(브라우저가 보낸 문장 id와 칸 수), `CellCount`(문장 id, 순번, 칸 수. jsonb에 저장, `@Embeddable` 없음, Jackson 어노테이션으로 모양을 정함. 칸 수가 0보다 작으면 `cellCounts` 필드의 검증 오류), `CellCounts`(`CellCount`의 일급 컬렉션. 계산할 때 만든다), `SentenceRecords`, `StudyProgress`(진행률, 남은 문장 수, 정확도, 이어 열 문장) record
- 응용 DTO(`study/application/dto`): 입력 `OpenStudy(sectionId, activity)`, `RecordCellCounts(studyRecordId, cellCounts)`. 결과 `OpenedStudy(studyRecord, section, sentences, writtenSentenceIds)`, `StudyResult(completed, writtenCharCount, progress)`
- 응답 DTO(`study/presentation/dto`): `StudyOpenResponse`와 중첩 `StudySentenceResponse`, `StudyResultResponse`와 중첩 `StudyProgressResponse`
- 오류 코드: `STUDY_ACTIVITY_NOT_AVAILABLE`(400), `STUDY_RECORD_NOT_IN_PROGRESS`(409). 전용 오류 코드에 필드를 붙이는 `CustomException.validation(ErrorCode, field)`를 더한다
- 저장소: `StudyRecordRepository`에 진행 중인 판 찾기와 자기 판 찾기를 더한다. `SentenceRecordRepository`에 판의 문장 기록 찾기와 같은 회원, 회차, 단계의 다른 판의 문장 기록을 삭제 상태로 바꾸기를, `SentenceRepository`에 회차의 문장 찾기를, `SectionRepository`에 회차 찾기를 더한다.
