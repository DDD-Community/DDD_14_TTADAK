# Plan: 글 뽑기를 마치면 원문 저장 이벤트 발행

- 상태: 승인
- spec: `docs/spec/129-material-extracted-event.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | 구현: `MaterialManager.completeExtraction`이 원문을 저장하면 `ApplicationEventPublisher`로 `MaterialExtractedEvent(materialId)`를 낸다. 원문을 저장하지 않으면(`Material.completeExtraction`이 빈 값을 돌려줌, 삭제된 자료) 내지 않는다 | AC-1(이벤트 한 번, 자료의 식별자), AC-2(a 늦게 도착한 결과, b 삭제된 자료)의 통합 테스트. `MaterialManagerTest`에 `@RecordApplicationEvents`로 이벤트를 센다 |
| 2 | 흐름 확인: 올린 파일의 글 뽑기부터 회차 나누기까지 | AC-1의 비동기 통합 테스트(`@AsyncIntegrationTest`, Awaitility). `MaterialExtractor.extract`를 부르면 자료가 DRAFT가 되고, `FakeSectionSplitter`가 한 번 불린다. 새 테스트 클래스 `MaterialExtractionFlowTest`(material/implement) |
| 3 | 구현: `MaterialFile.format()`의 `IllegalStateException`을 `CustomException(DEFAULT_INTERNAL_ERROR, "형식을 검사하지 않은 파일 - fileName=...")`로 바꾼다 | AC-3의 단위 테스트(`MaterialFileTest`) |
| 4 | 구현: `MaterialExtractor.extractText()`의 `IllegalStateException`을 `CustomException(DEFAULT_INTERNAL_ERROR, "글을 뽑을 곳이 없는 형식 - fileName=..., format=...")`로 바꾼다 | AC-4의 통합 테스트(`MaterialExtractorTest`). docx 파일로 `extract`를 부르고, 글 뽑기 오류 로그에 남은 예외의 오류 코드와 상세 메시지를 확인한다 |
| 5 | 구조 검사와 전체 검사 | `./gradlew build` 통과 |

## 구조
클래스를 새로 만들지 않는다. 서비스와 DTO는 바뀌지 않는다.

### 호출 순서 — 글 뽑기를 마칠 때 (구현 계층 `MaterialManager`, `@Transactional`)
```
MaterialManager.completeExtraction(materialId, content)
  material = 삭제되지 않은 자료 조회        -- 없으면 무시하고 끝 (이벤트 없음)
  material.completeExtraction(content)     -- 원문을 저장할 때만 자료 본문을 돌려줌
    있으면: 자료 본문 저장
            eventPublisher.publishEvent(MaterialExtractedEvent(materialId))
  -- 커밋 뒤: section의 MaterialExtractedListener가 비동기로 회차 나누기 시작 (#124)
```

### 의존
```
MaterialManager
  ├── MaterialRepository
  ├── MaterialContentRepository
  └── ApplicationEventPublisher   (새로 더함)
```
