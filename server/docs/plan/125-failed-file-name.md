# Plan: 글 뽑기에 실패한 파일 이름 저장

- 상태: 승인
- spec: `docs/spec/125-failed-file-name.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | 구현: 원본 파일(`SourceFile`)에 글 뽑기 실패(`failed`)를 더한다. 표시가 없으면 JSON에 키를 내지 않는다 | AC-2의 저장소 테스트(`MaterialRepositoryTest`). 표시한 원본 파일에만 `"failed": true`가 있는 jsonb를 저장하고 다시 읽는다 |
| 2 | 구현: 자료(`Material`)의 글 뽑기 실패가 실패한 원본 파일의 순번을 받는 경우, 그 원본 파일만 표시한 원본 파일 목록으로 바꾼다. 실패한 파일 이름(`failedFileName`)의 질의를 더한다 | AC-1, AC-3(c, d), AC-4, R-MAT-9의 도메인 단위 테스트(`MaterialTest`). 순번을 받은 실패는 그 파일만 표시하고 이름을 준다. 순번 없는 실패와 분량 밖 실패는 `null`. FAILED가 아닌 자료는 `null`. 글을 뽑는 중이 아닌 자료의 실패는 표시하지 않는다 |
| 3 | 구현: `MaterialManager.failExtraction`이 실패한 원본 파일의 순번을 받아 자료에 넘긴다 | AC-1, AC-2의 구현 계층 테스트(`MaterialManagerTest`). 저장 뒤 다시 읽은 자료의 실패한 파일 이름 |
| 4 | 구현: `MaterialExtractor`가 파일마다 글을 뽑다가 인코딩을 판별하지 못하면 그 파일의 순번으로 글 뽑기 실패를 저장한다 | AC-1의 통합 테스트(`MaterialExtractorTest`). `1주차.txt`(UTF-8), `2주차.txt`(판별 못 함)를 올리면 실패한 파일 이름이 `2주차.txt`. AC-3(a)는 기존의 "다시 뽑아도 예외가 나면 실패" 테스트에 실패한 파일 이름이 `null`인 확인을 더한다. AC-3(b)는 `failStuckExtractions` 테스트에 같은 확인을 더한다 |
| 5 | 구현: `MaterialStatusResponse.from`이 자료의 실패한 파일 이름을 준다. `MaterialControllerDocs`와 `@Schema`의 "늘 null" 설명을 계약의 문장으로 바꾼다 | AC-1의 표현 계층 테스트(`MaterialControllerTest`)에서 `failedFileName`이 응답에 실린다. `null`인 경우는 2의 단위 테스트가 확인한다 |
| 6 | 구조 검사와 전체 검사 | `./gradlew build` 통과 |

## 구조
클래스를 새로 만들지 않는다. 서비스와 DTO의 묶음은 바뀌지 않는다.

### 호출 순서 — 인코딩을 판별하지 못할 때 (`MaterialExtractor.extract`, `@Async`, 트랜잭션 없음)
```
MaterialExtractor.extract(materialId, files)
  파일 이름의 자연 정렬 순서로 파일마다 글을 뽑는다
    순번 n의 파일에서 EncodingNotDetectedException
      materialManager.failExtraction(materialId, ENCODING_FAILED, n)   -- 다시 뽑지 않음
  그 밖의 예외를 두 번 겪으면
      materialManager.failExtraction(materialId, EXTRACTION_FAILED)    -- 지금 그대로, 순번 없음
```

### 호출 순서 — 실패 저장 (구현 계층 `MaterialManager`, `@Transactional`)
```
MaterialManager.failExtraction(materialId, failureReason, failedFileSeq)
  material = 삭제되지 않은 자료 조회        -- 없으면 무시하고 끝
  material.failExtraction(failureReason, failedFileSeq)
    -- 글을 뽑는 중이 아니면 아무것도 바꾸지 않음 (R-MAT-6)
    -- 실패 이유, FAILED, 순번이 같은 원본 파일만 표시한 원본 파일 목록
```

### 조회
```
MaterialStatusResponse.from(material)
  failedFileName = material.failedFileName()   -- FAILED가 아니거나 표시한 원본 파일이 없으면 null
```
