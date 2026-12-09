# Plan: 원문을 AI로 나눠 회차 초안 만들기

- 상태: 승인
- spec: `docs/spec/82-ai-split-draft.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `DraftSection.fromAi(title, keywords, content)`: AI가 붙인 제목과 키워드를 고친 초안의 회차 | 도메인 단위 테스트: AC-1 (줄바꿈과 앞뒤 공백). AC-2 (29자와 30자는 그대로, 31자는 앞 30자. NFC로 합친 한글 한 글자를 한 글자로 센다). AC-3 (빈 키워드, 13자 키워드, 글에 없는 키워드는 빠지고 11자와 12자 키워드는 남는다). AC-4 (같은 키워드 둘은 하나, 남은 키워드 2개와 3개는 그대로, 4개는 앞 3개) |
| 2 | `Draft.of(sections)`, `Draft.isSplitOf(sourceText)`: 결과 검사 | 도메인 단위 테스트: AC-5 (회차 사이의 줄바꿈이 원문과 달라도 통과). AC-6 (빠진 글, 겹친 글, 순서가 바뀐 글, 회차 0개, 빈 제목, 빈 글, 키워드 0개의 회차가 저마다 걸린다) |
| 3 | `SectionSplitter`, `SplitSection`: 원문을 회차로 나누는 인터페이스와 나눈 회차 | 인터페이스라 테스트가 없다 |
| 4 | `DraftMaker.make(sourceText)`: 나누기를 부르고, 실패하면 한 번 더 부르고, 결과를 초안으로 바꿔 검사한다 | 구현 계층 테스트 (나누기는 fake): AC-7 (첫 요청 실패, 두 번째 성공이면 부른 횟수 2와 두 번째 결과의 초안). AC-8 (두 번 실패하면 부른 횟수 2와 실패). 결과 검사에 걸린 결과는 실패 (대표 하나) |
| 5 | `StubSectionSplitter`: 실제 AI 모델 대신 쓰는 가짜 구현 | 외부 연동 테스트: AC-9. 500자 문단 셋은 1,000자(문단 둘)와 500자의 2회차. 700자 문단 둘은 1,400자의 1회차. 2,000자 문단 하나는 자르지 않은 1회차. 900자 뒤의 599·600자 문단은 담고 601자는 자른다. 제목 "1회차"부터 차례로, 키워드가 회차의 글에 있고 `Draft.isSplitOf`를 통과한다 |
| 6 | 자료: `MaterialContent.sourceText()`, `Material.completeSplitting(materialContent, draft)`, `Material.failSplitting()` | 도메인 단위 테스트: AC-10 (파일별 글 둘을 원문의 순서대로 빈 줄로 이은 글). AC-11 (자료 본문의 초안이 받은 값이 되고 DRAFT, 실패 이유 없음). AC-12 (FAILED와 `SPLIT_FAILED`, 초안 없음) |
| 7 | `SourceTextReader`, `DraftManager.complete`, `DraftManager.fail`, `SectionService.splitDraft(materialId)` | 응용 계층 통합 테스트 (나누기는 fake): AC-11 (DB의 `ai_split`에 나눈 순서대로 제목, 키워드, 글이 있고 DRAFT, 실패 이유 없음). AC-12 (요청 두 번 실패의 대표 하나: FAILED, `SPLIT_FAILED`, `ai_split`이 없음). AC-13 (fake가 불릴 때 트랜잭션이 열려 있지 않다) |
| 8 | `DraftManager.failStuckSplits(now)`, 스케줄링 설정 (테스트 프로필은 끈다) | 구현 계층 테스트: AC-14 (자료가 바뀐 시각이 기준 시각의 4분 59초 전, 5분 전, 5분 1초 전. 초안이 있거나, SPLITTING이 아니거나, 지워진 자료는 5분이 넘어도 그대로) |
| 9 | 이름 바꾸기: `SplitAiClient` → `SectionSplitter`, `AiSplitSection` → `SplitSection`, `StubSplitAiClient` → `StubSectionSplitter`, 지금의 `SectionSplitter` → `DraftMaker`(`split` → `make`), 테스트의 `FakeSplitAiClient` → `FakeSectionSplitter` | 동작이 그대로라 작업 1~8의 테스트가 계속 통과한다 |
| 10 | 스케줄러 분리: `section/scheduler/SectionScheduler`가 1분마다 `DraftManager.failStuckSplits(now)`를 부른다. `SectionService`에서 `failStuckSplits`를 뺀다 | Spring의 스케줄링 기능과 위임뿐이라 테스트가 없다. 구조 검사에 `scheduler` 계층을 더한다 |
| 11 | 원문 저장 이벤트와 리스너: `material/domain/MaterialExtractedEvent(materialId)`, `section/listener/MaterialExtractedListener`(커밋 뒤, 비동기), 비동기 설정 | 리스너 통합 테스트 (나누기는 fake): AC-15 (SPLITTING인 자료의 이벤트를 트랜잭션 안에서 내고 커밋하면, 기다린 뒤 그 자료의 초안이 저장되고 DRAFT가 된다). AC-13 (리스너를 거쳐 fake가 불릴 때 트랜잭션이 열려 있지 않다. 받는 방식이 커밋 뒤, 비동기가 아니면 실패한다). 구조 검사에 `listener` 계층을 더한다 |
| 12 | 버그의 예외: `CustomException(errorCode, detail)` 생성자(메시지는 상세 메시지). 버그의 표준 예외 세 곳(`SourceTextReader`, `DraftManager`, `SocialIdentityReader`)을 `CustomException(DEFAULT_INTERNAL_ERROR, 상세)`로 바꾼다 | 오류 응답 테스트: AC-16 (상세 메시지를 담은 버그의 예외를 던지는 시험용 컨트롤러의 응답이 500, `DEFAULT_INTERNAL_ERROR`, 오류 코드의 메시지이고 상세 메시지가 없다). 세 곳의 예외는 지금의 코드로 만들 수 없는 상황이라 테스트하지 않는다 |
| 13 | `Material.completeSplitting`, `Material.failSplitting`: 처리 상태가 SPLITTING이 아니면 아무것도 바꾸지 않는다(`completeExtraction`과 같은 모양) | 도메인 단위 테스트: AC-11, AC-12의 자료를 SPLITTING으로 준비한다. AC-17 (FAILED인 자료에 마치기와 실패를 부르면 처리 상태, 실패 이유, 초안이 그대로) |

- 가짜 AI(`StubSectionSplitter`)는 운영 코드의 빈이다. 실제 AI 모델을 잇는 티켓이 `AiSectionSplitter`로 바꾼다. 통합 테스트는 테스트의 fake로 바꾼다.
- 결과 검사와 고치기의 경우는 작업 1, 2의 도메인 단위 테스트에서만 전수 확인한다. 작업 4 이후는 대표 하나만 본다.
- 처리 상태가 SPLITTING인 자료는 테스트에서 자료를 저장한 뒤 처리 상태를 SQL로 바꿔 만든다. 글 뽑기 마치기(`completeExtraction`)가 아직 없다.
- 작업 11의 테스트는 비동기로 끝나는 일을 Awaitility로 기다린다(`sleep`을 쓰지 않는다). 테스트 의존성에 Awaitility를 더한다. 버전은 Spring Boot가 관리한다.
- 롤백된 이벤트를 거르는 것과 비동기로 받는 것은 Spring의 기능이라 테스트하지 않는다(spec `안 할 것`).
- `SocialIdentityReader`의 응답은 바뀌지 않는다. 표준 예외도 `CustomException(DEFAULT_INTERNAL_ERROR)`도 전역 예외 처리기가 500과 `DEFAULT_INTERNAL_ERROR`로 응답한다. 상세 메시지는 로그에만 남는다.

## 구조
```
[자료 쪽: 글 뽑기 티켓]  completeExtraction 뒤에 MaterialExtractedEvent(materialId) 발행

MaterialExtractedListener.splitDraft(event)  커밋 뒤(AFTER_COMMIT), 비동기(@Async)
  → SectionService.splitDraft(event.materialId())

SectionService.splitDraft(Long materialId)                       트랜잭션 없음
  1. String sourceText = sourceTextReader.find(materialId)          읽기 트랜잭션
  2. Optional<Draft> draft = draftMaker.make(sourceText)            트랜잭션 없음 (AC-13)
  3. 없으면 draftManager.fail(materialId)                            쓰기 트랜잭션
     있으면 draftManager.complete(materialId, draft)                 쓰기 트랜잭션

SectionScheduler.failStuckSplits()           1분마다 (@Scheduled)
  → draftManager.failStuckSplits(LocalDateTime.now())               쓰기 트랜잭션
```

| 계층 | 클래스 | 맡는 일 |
|---|---|---|
| 도메인 (`section/domain`) | `DraftSection(title, keywords, content)` record | 초안의 회차. `fromAi`가 제목과 키워드를 고친다(spec AC-1~4). `isComplete`가 제목, 글, 키워드가 있는지 답한다 |
| 도메인 (`section/domain`) | `Draft(sections)` record | 초안. `isSplitOf(sourceText)`가 결과 검사를 한다. 공백과 줄바꿈(`Character.isWhitespace`)을 뺀 글을 견준다 |
| 도메인 (`section/domain`) | `CharacterCount` | 글자 수 세기와 앞에서 자르기 |
| 도메인 (`material/domain`) | `MaterialContent.sourceText()` | 파일별 글을 순서대로 빈 줄로 이은 원문 |
| 도메인 (`material/domain`) | `Material.completeSplitting(materialContent, draft)`, `Material.failSplitting()` | 자료 본문의 초안을 바꾸고 DRAFT로, 또는 FAILED와 `SPLIT_FAILED`로 바꾼다 |
| 도메인 (`material/domain`) | `MaterialExtractedEvent(materialId)` record | 원문 저장 이벤트. 자료의 식별자만 담는다(ADR-0012). 글 뽑기 티켓이 낸다 |
| 구현 (`section/implement`) | `SectionSplitter` interface, `SplitSection` record | 원문을 회차로 나눈다. 구현은 AI다. 실패는 예외로 알린다 |
| 구현 (`section/implement`) | `DraftMaker` | 나누기를 부르고 다시 요청은 최대 1번(요청은 최대 2번). 결과를 고치고 검사해 `Optional<Draft>`를 돌려준다 |
| 구현 (`section/implement`) | `SourceTextReader` | 자료 본문을 찾아 원문을 돌려준다 |
| 구현 (`section/implement`) | `DraftManager` | `complete`: 자료와 자료 본문을 찾아 회차의 초안을 자료 쪽 `DraftSection`으로 바꿔 넘긴다. `fail`: 회차 나누기 실패. 자료나 자료 본문이 없으면 버그라서 `CustomException(DEFAULT_INTERNAL_ERROR, 상세)`를 던진다. 상세에 자료의 식별자를 담는다. `failStuckSplits(now)`: 초안이 없고 `updatedAt`이 `now`의 5분 전보다 이른 SPLITTING인 자료를 실패시킨다. 메서드마다 쓰기 트랜잭션 |
| 응용 (`section/application`) | `SectionService` | 위 흐름. `splitDraft`에 트랜잭션을 두지 않는다 |
| 외부 연동 (`section/external`) | `StubSectionSplitter` | 원문을 빈 줄로 문단으로 나누고, 문단을 차례로 담다가 다음 문단을 담으면 1,200자에서 더 멀어지면 자른다(같은 거리면 담는다). 제목은 "N회차", 키워드는 회차의 글의 첫 낱말(12자를 넘으면 앞의 12자) 하나 |
| 리스너 (`section/listener`) | `MaterialExtractedListener` | 원문 저장 이벤트를 커밋 뒤에 비동기로 받아 `SectionService.splitDraft`를 부른다 |
| 스케줄러 (`section/scheduler`) | `SectionScheduler` | 1분마다 현재 시각으로 `DraftManager.failStuckSplits`를 부른다. 서버를 여러 대로 늘리면 ShedLock으로 한 서버에서만 돌게 바꾼다 |
| 설정 (`shared/config`) | 스케줄링 설정, 비동기 설정 | `@EnableScheduling`(테스트 프로필은 속성으로 끈다), `@EnableAsync`(Spring Boot의 기본 작업 실행기를 쓴다) |

- 로그: `[DraftMaker] 나누기 요청 실패 - attempt={}, error={}`, `[DraftMaker] 결과 검사 실패 - sectionCount={}`, `[DraftManager] 회차 나누기 실패 - materialId={}`, `[DraftManager] 멈춘 회차 나누기 실패 처리 - materialId={}`. 원문과 글은 남기지 않는다.
- 회차 애그리거트(`Section`)와 값 객체 `Keyword`는 쓰지 않는다. 확정(#86)이 쓴다. 초안의 키워드는 문자열이다.
- 회차 쪽 `DraftSection`과 자료 쪽 `DraftSection`은 따로 둔다. 도메인 사이에 값 객체를 공유하지 않는다(`docs/architecture.md`).
