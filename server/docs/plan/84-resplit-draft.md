# Plan: 회차 초안 다시 나누기

- 상태: 승인
- spec: `docs/spec/84-resplit-draft.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | 자료: `Material.resplit()`(R-MAT-10 검사 뒤 SPLITTING, 실패 이유 없앰), `MaterialContent.hasDraft()`, `Material.failSplitting(materialContent)`(앞의 초안이 있으면 DRAFT, 없으면 FAILED. 실패 이유는 `SPLIT_FAILED`), 오류 코드 `MATERIAL_NOT_SPLITTABLE`(409) | 도메인 단위 테스트: AC-1 (실패 이유 없는 DRAFT, `SPLIT_FAILED`인 DRAFT, `SPLIT_FAILED`인 FAILED가 SPLITTING이 되고 실패 이유가 없다). AC-2 (EXTRACTING, SPLITTING, REFINING, CONFIRMED, `TOO_SHORT`인 FAILED가 저마다 `MATERIAL_NOT_SPLITTABLE`로 거절되고 처리 상태와 실패 이유가 그대로다). AC-6 (초안이 있는 자료의 실패는 DRAFT, `SPLIT_FAILED`, 초안 그대로). AC-7 (초안이 없는 자료의 실패는 FAILED, `SPLIT_FAILED`). #82의 AC-17 테스트를 새 시그니처로 옮긴다 |
| 2 | 자료: `ProcessingStatus.REFINING`, `Material.refine()`(R-MAT-10 검사 뒤 REFINING, 실패 이유 없앰). `completeSplitting`과 `failSplitting`이 REFINING도 받는다. `isSplitSucceeded`는 REFINING이면 null | 도메인 단위 테스트: AC-1 (작업 1의 세 처리 상태가 `refine`으로 REFINING이 되고 실패 이유가 없다). AC-2 (`refine`의 거절은 `resplit`과 같은 검사라 대표로 REFINING 하나). AC-8 (REFINING인 자료의 `completeSplitting`은 DRAFT, 실패 이유 없음, 받은 초안). AC-13의 바꾸기 (REFINING인 자료의 `failSplitting`은 초안이 있으면 DRAFT, `SPLIT_FAILED`). AC-14 (`isSplitSucceeded`가 null, `failureReasonIfFailed`가 null). AC-15 (정리가 DRAFT로 바꾼 자료의 `completeSplitting`은 아무것도 바꾸지 않는다) |
| 3 | 회차: `SplitMethod`(AUTO, NONE), `Draft.unsplit(materialTitle, sourceText)`(AI가 실패할 때 대신 만드는 1회차) | 도메인 단위 테스트: AC-10 (제목은 자료의 이름, 키워드는 첫 낱말 하나, 글은 원문인 회차 하나). AC-11 (첫 낱말 12자는 그대로, 13자는 앞의 12자). AC-12 (`Draft.isSplitOf(sourceText)`를 통과한다) |
| 4 | `SectionSplitter.refine(sourceText)`: 원문 전체를 정제한 회차 하나(`SplitSection`)로 받는다. `StubSectionSplitter.refine`(글은 원문 그대로, 제목 "1회차", 키워드는 첫 낱말) | 외부 연동 테스트: 가짜 AI가 원문 그대로의 글, "1회차", 원문의 첫 낱말을 답하고 `Draft.isSplitOf`를 통과한다 |
| 5 | `DraftMaker.makeRefined(splitSource)`: `refine`을 부르고 실패하면 한 번 더 부른다. 받은 회차를 `DraftSection.fromAi`로 고쳐 결과 검사한다. 두 번 실패하거나 결과 검사에 걸리면 `Draft.unsplit` | 구현 계층 테스트 (AI는 fake): AC-8 (fake가 돌려준 글과 고친 제목, 키워드의 회차 하나. 고치기의 전수는 #82의 `DraftSection.fromAi` 테스트가 맡는다). AC-9 (첫 요청 실패, 두 번째 성공이면 부른 횟수 2와 두 번째 결과). AC-10 (두 번 실패하면 부른 횟수 2와 `unsplit`의 초안. 결과 검사에 걸리면 `unsplit`의 초안. 대표 하나씩) |
| 6 | `SourceTextReader` → `SplitSourceReader.find(materialId)`: 자료와 자료 본문을 찾아 `SplitSource(materialTitle, sourceText)`를 돌려준다 | 이름과 돌려주는 값만 바뀐다. #82의 테스트가 계속 통과한다 |
| 7 | `DraftManager.startResplit(memberId, materialId, splitMethod)`: 회원의 자료를 찾아 AUTO이면 `resplit`, NONE이면 `refine`하고 다시 나누기 이벤트 `ResplitStartedEvent(materialId, splitMethod)`를 낸다 | 구현 계층 테스트: AC-1 (돌려준 자료의 처리 상태가 AUTO이면 SPLITTING, NONE이면 REFINING이고 이벤트에 자료의 id와 나누기 방식이 담긴다. 대표로 DRAFT 하나. DB의 처리 상태와 초안은 작업 11이 맡는다. 이 테스트에서는 커밋 직후 리스너가 같은 스레드에서 초안을 만들기 때문이다). AC-3 (다른 회원의 자료는 `DEFAULT_NOT_FOUND`이고 이벤트가 없다. 없는 자료와 지워진 자료는 같은 조회 조건이라 대표 하나). AC-2의 거절은 작업 1, 2가 맡고, 여기서는 이벤트가 나가지 않는지만 대표 하나 |
| 8 | `DraftManager.fail(materialId)`가 자료 본문을 찾아 `failSplitting(materialContent)`를 부른다 | 구현 계층 테스트: AC-6 (DB의 `ai_split`이 앞의 초안 그대로이고 DRAFT, `SPLIT_FAILED`). #82의 실패 테스트(초안 없음)는 그대로 통과한다 |
| 9 | `DraftManager.failStuckSplits(now)`: SPLITTING이나 REFINING인 모든 자료를 찾고 자료마다 `failSplitting(materialContent)`를 부른다 | 구현 계층 테스트: AC-13 (초안이 있는 SPLITTING 자료가 바뀐 시각이 기준 시각의 4분 59초 전, 5분 전, 5분 1초 전. REFINING은 같은 조회라 대표로 5분과 5분 1초). #82의 AC-14 테스트에서 "초안이 있으면 그대로"인 경우를 이 티켓의 AC-13으로 바꾼다 |
| 10 | `SectionService.splitDraft(materialId, splitMethod)`: NONE이면 `makeRefined` 뒤 `complete`, AUTO이면 #82의 흐름. `MaterialExtractedListener`가 AUTO를 넘긴다. `SectionService.resplit(memberId, resplitDraft)` | 응용 계층 통합 테스트 (AI는 fake): AC-5 (초안이 있는 SPLITTING 자료를 AUTO로 나누면 새 초안, DRAFT, 실패 이유 없음). AC-6 (fake가 두 번 실패하면 앞의 초안, DRAFT, `SPLIT_FAILED`). AC-8 (REFINING 자료를 NONE으로 만들면 DB의 `ai_split`이 fake가 돌려준 회차 하나이고 DRAFT, 실패 이유 없음) |
| 11 | `ResplitStartedListener`: 다시 나누기 이벤트를 커밋 뒤에 비동기로 받아 `SectionService.splitDraft(materialId, splitMethod)`를 부른다 | 리스너 통합 테스트 (AI는 fake): AC-4 (DRAFT인 자료의 `startResplit(…, NONE)`이 커밋되면, 기다린 뒤 초안이 1회차로 바뀌고 DRAFT가 된다. fake는 나누기와 정제 요청의 응답을 따로 준비해 나누기 방식을 구별한다). AC-1 (fake가 정제 요청의 응답을 붙잡은 동안 DB의 처리 상태가 REFINING, 실패 이유 없음, 초안이 앞의 초안 그대로다) |
| 12 | `SectionController`, `SectionControllerDocs`, `SectionResplitRequest`, `SectionResplitResponse`, `ResplitDraft`. `MaterialStatusResponse`의 API 문서에 REFINING | 표현 계층 테스트: AC-1 (202와 `materialId`, `status` SPLITTING. 서비스가 받은 회원, 자료의 id, 나누기 방식이 요청의 값이다). 거절(AC-2, AC-3)은 작업 1, 2, 7이 맡는다. 처리 상태 조회의 REFINING(AC-14)은 작업 2가 맡는다. 응답 DTO는 도메인의 값을 옮기기만 한다 |
| 13 | API 계약: spec의 `API`대로 `docs/api/openapi.yml`을 고친다. 프론트는 PR에서 확인한다. 구현과 계약이 같은지 확인한다 | `/v3/api-docs`의 경로, 요청, 응답과 처리 상태의 값이 `docs/api/openapi.yml`과 같다 (사람이 확인) |
| 14 | 로컬 DB: JPA가 처리 상태 컬럼에 만든 값의 제약에 REFINING이 없으면, `ddl-auto: update`는 그 제약을 고치지 않는다. 로컬 DB에서 확인하고, 제약이 있으면 DB를 다시 만드는 방법을 PR 본문에 적는다 | 로컬 서버에서 NONE으로 다시 나누기를 요청해 REFINING이 저장된다 (사람이 확인) |

- 처리 상태가 CONFIRMED인 자료는 확정 API(#86)가 없어 만들 수 없다. 작업 1의 도메인 단위 테스트만 Fixture로 만든다.
- 400(나누기 방식이 없거나 AUTO, NONE이 아님)은 Validation과 Spring의 enum 변환이 하므로 테스트하지 않는다.
- 401은 인증 필터가 하므로 이 API의 테스트를 두지 않는다.
- AI를 기다리는 동안 트랜잭션이 없는 것(#82의 AC-13)은 NONE도 같은 `splitDraft`의 트랜잭션 없는 흐름을 지나므로 #82의 테스트가 맡는다.

## 구조
```
POST /api/materials/{materialId}/splits
SectionController.resplit(memberId, materialId, SectionResplitRequest)
  → ResplitDraft resplitDraft = request.toResplitDraft(materialId)
  → Material material = sectionService.resplit(memberId, resplitDraft)
  → 202 SectionResplitResponse.from(material)

SectionService.resplit(Long memberId, ResplitDraft resplitDraft)          트랜잭션 없음
  → draftManager.startResplit(memberId, materialId, splitMethod)            쓰기 트랜잭션
      material = findByIdAndMemberIdAndStatus (없으면 DEFAULT_NOT_FOUND)
      AUTO: material.resplit()   NONE: material.refine()
                                            (R-MAT-10, 아니면 MATERIAL_NOT_SPLITTABLE)
      publishEvent(ResplitStartedEvent(materialId, splitMethod))

ResplitStartedListener.splitDraft(event)          커밋 뒤(AFTER_COMMIT), 비동기(@Async)
  → SectionService.splitDraft(event.materialId(), event.splitMethod())

MaterialExtractedListener.splitDraft(event)
  → SectionService.splitDraft(event.materialId(), SplitMethod.AUTO)

SectionService.splitDraft(Long materialId, SplitMethod splitMethod)      트랜잭션 없음
  1. SplitSource source = splitSourceReader.find(materialId)                 읽기 트랜잭션
  NONE:
  2. Draft draft = draftMaker.makeRefined(source)                           트랜잭션 없음
  3. draftManager.complete(materialId, draft)                               쓰기 트랜잭션
  AUTO: #82와 같다. draftMaker.make(source.sourceText()) → complete / fail

SectionScheduler.failStuckSplits() → draftManager.failStuckSplits(now)   쓰기 트랜잭션
```

| 계층 | 클래스 | 맡는 일 |
|---|---|---|
| 도메인 (`material/domain`) | `ProcessingStatus.REFINING` | 나누기 방식이 NONE인 다시 나누기의 정제하는 중 |
| 도메인 (`material/domain`) | `Material.resplit()`, `Material.refine()` | R-MAT-10을 검사하고 SPLITTING이나 REFINING으로 바꾸고 실패 이유를 없앤다. 아니면 `CustomException(MATERIAL_NOT_SPLITTABLE)`. 자료 도메인은 나누기 방식을 모르므로 메서드를 둘로 둔다 |
| 도메인 (`material/domain`) | `Material.completeSplitting(…)`, `Material.failSplitting(materialContent)` | SPLITTING이나 REFINING이 아니면 아무것도 바꾸지 않는다. 실패: 자료 본문에 초안이 있으면 DRAFT, 없으면 FAILED. 실패 이유는 `SPLIT_FAILED`. 인자 없는 `failSplitting()`은 지운다 |
| 도메인 (`material/domain`) | `MaterialContent.hasDraft()` | 초안이 있는지 답한다 |
| 도메인 (`section/domain`) | `SplitMethod` enum | AUTO, NONE |
| 도메인 (`section/domain`) | `ResplitStartedEvent(materialId, splitMethod)` record | 다시 나누기 이벤트 (ADR-0012) |
| 도메인 (`section/domain`) | `Draft.unsplit(materialTitle, sourceText)` | 글이 원문인 회차 하나의 초안. 제목은 자료의 이름을 `fromAi`의 제목 규칙으로 고친 것, 키워드는 첫 낱말 하나(12자를 넘으면 앞의 12자)다 |
| 구현 (`section/implement`) | `SectionSplitter.refine(sourceText)` | 경계를 정하지 않고 원문 전체를 정제한 회차 하나로 받는다. 구현은 AI다. 실패는 예외로 알린다 |
| 구현 (`section/implement`) | `SplitSourceReader`, `SplitSource(materialTitle, sourceText)` record | `SourceTextReader`의 이름을 바꾸고 자료의 이름도 함께 읽는다. 자료나 자료 본문이 없으면 버그라서 `CustomException(DEFAULT_INTERNAL_ERROR, 상세)` |
| 구현 (`section/implement`) | `DraftMaker.makeRefined(splitSource)` | `refine` 요청은 최대 2번. 언제나 초안을 돌려준다 |
| 구현 (`section/implement`) | `DraftManager` | `startResplit`을 더한다. 나누기 방식으로 `resplit`과 `refine` 중 하나를 부른다. `fail`과 `failStuckSplits`는 자료 본문을 찾아 `failSplitting(materialContent)`를 부른다. 자료나 자료 본문이 없으면 버그라서 `CustomException(DEFAULT_INTERNAL_ERROR, 상세)`. 메서드마다 쓰기 트랜잭션 |
| 외부 연동 (`section/external`) | `StubSectionSplitter.refine` | 글은 원문 그대로, 제목 "1회차", 키워드는 원문의 첫 낱말 하나 |
| 인프라 (`material/infrastructure`) | `MaterialRepository` | `findAllWithoutDraftUpdatedBeforeAndStatus`를 `findAllByProcessingStatusInAndUpdatedAtBeforeAndStatus`로 바꾼다 |
| 응용 (`section/application`) | `SectionService` | `resplit`, `splitDraft(materialId, splitMethod)`. 트랜잭션을 두지 않는다 |
| 응용 (`section/application/dto`) | `ResplitDraft(materialId, splitMethod)` record | 다시 나누기의 입력. 경로의 자료 id와 본문의 나누기 방식을 합친다 |
| 리스너 (`section/listener`) | `ResplitStartedListener` | 다시 나누기 이벤트를 커밋 뒤에 비동기로 받는다 |
| 표현 (`section/presentation`) | `SectionController`, `SectionControllerDocs`(`@Tag` Section) | `POST /materials/{materialId}/splits`, 202 |
| 표현 (`section/presentation/dto`) | `SectionResplitRequest(splitMethod)`, `SectionResplitResponse(materialId, status)` | `@NotNull` 나누기 방식. `toResplitDraft(materialId)` |

- 로그: `[DraftManager] 다시 나누기 시작 - materialId={}, splitMethod={}`, `[DraftMaker] 정제 요청 실패 - attempt={}, error={}`, `[DraftMaker] 1회차를 대신 만듦 - reason={}`. #82의 로그는 그대로다. 원문과 글은 남기지 않는다.
- `DraftManager.failStuckSplits`는 멈춘 자료마다 자료 본문을 한 번씩 읽는다. 멈춘 자료는 서버가 꺼질 때만 생겨 드물다.
- `StubSectionSplitter`의 `firstWord`와 도메인의 첫 낱말은 같은 일이지만, 외부 연동 계층의 가짜 구현이라 도메인과 나눠 둔다. 실제 AI 연결 티켓이 가짜 구현을 지운다.
- `completeSplitting`과 `failSplitting`은 #82의 이름을 그대로 두고 REFINING도 받는다. 이름을 바꾸면 #82의 코드와 테스트가 함께 바뀌기 때문이다.
