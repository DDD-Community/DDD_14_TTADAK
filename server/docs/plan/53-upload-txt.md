# Plan: 텍스트 파일을 올려 원문 뽑기

- 상태: 승인
- spec: `docs/spec/53-upload-txt.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | 예전 설계의 코드와 테스트를 지운다: `MaterialName`, `Paragraph`, `ParagraphKind`, `TextCleaner`, `ParagraphProcessor`, `HeadingDetector`, `MaterialDetailResponse`, `SourceFileResponse`, 실행기 한도 설정, `MATERIAL_EMPTY_FILE`·`MATERIAL_INVALID_SIGNATURE`·`MATERIAL_UPLOAD_BUSY`, `HoldableTaskExecutor` | 컴파일 |
| 2 | 도메인: `Material.upload`가 이름(R-MAT-1)과 원본 파일 수(R-MAT-2)를 검사한다 | AC-4, AC-6의 단위 테스트(0자, 1자, 30자, 31자, 파일 0개, 1개, 10개, 11개) |
| 3 | 도메인: `FileText`의 글자 수, `Material.completeExtraction`(EXTRACTING만, 분량 검사, 자료 본문 생성, SPLITTING), `Material.failExtraction`(EXTRACTING만, FAILED와 실패 이유) | AC-2, AC-15, AC-16(29·30·100,000·100,001자), AC-19의 단위 테스트 |
| 4 | 구현: `FileValidator`(형식, 용량, 개수) | AC-7, AC-8, AC-9의 단위 테스트 |
| 5 | 구현: `FileNameOrder`(자연 정렬) | AC-3의 단위 테스트 |
| 6 | 구현: `TxtExtractor`(앞 8KB의 0x00 검사, UTF-8 BOM → UTF-8 → CP949, NFC) | AC-11, AC-12, AC-13, AC-14의 단위 테스트 |
| 7 | 구현: `MaterialManager`(올리기, 글 뽑기 마치기, 글 뽑기 실패, 멈춘 글 뽑기 정리) | AC-1, AC-2, AC-16, AC-18(2분 59초, 3분, 3분 1초), AC-19의 통합 테스트 |
| 8 | 구현: `MaterialExtractor`(응답 뒤의 글 뽑기, 재시도). 비동기 실행 설정 | AC-2, AC-3, AC-12, AC-13, AC-17의 통합 테스트 |
| 9 | 응용: `MaterialService.upload`, `MaterialExtractionScheduler` | AC-1, AC-10의 통합 테스트 |
| 10 | 표현: `MaterialController`, `MaterialUploadRequest`, `MaterialUploadResponse`, `MaterialControllerDocs`, multipart 폼 값과 요청 한도의 오류 처리 | AC-1, AC-4~AC-9의 컨트롤러 테스트 |
| 11 | 구조 검사와 전체 검사 | `./gradlew build` 통과 |

## 구조

### 호출 순서 — 업로드
```
MaterialService.upload(NewMaterial, memberId)
  1. fileValidator.validate(files)                 -- 형식, 용량, 개수. 실패하면 CustomException
  2. material = materialManager.upload(memberId, newMaterial)
                                                  -- 자연 정렬로 순번을 매긴 원본 파일로 Material.upload, EXTRACTING으로 저장
  3. materialExtractor.extract(material.id, 정렬한 파일)   -- @Async. 바로 돌아온다
  return material
```

### 호출 순서 — 응답 뒤의 글 뽑기 (구현 계층 `MaterialExtractor`)
```
MaterialExtractor.extract(materialId, files)      -- @Async
  파일마다 (순번 순서):
    text = txtExtractor.extract(bytes)            -- 0x00 검사, 인코딩 판별, NFC
    content += FileText(순번, text)
  materialManager.completeExtraction(materialId, content)
  실패할 때:
    0x00이나 인코딩 판별 실패 → materialManager.failExtraction(materialId, ENCODING_FAILED). 재시도 없음
    그 밖의 예외 → 처음부터 한 번 더. 또 실패하면 materialManager.failExtraction(materialId, EXTRACTION_FAILED)
```

### 호출 순서 — 멈춘 글 뽑기 정리
```
MaterialExtractionScheduler.failStuckExtractions()  -- 1분마다 (fixedDelay)
  materialManager.failStuckExtractions(LocalDateTime.now())
    만든 시각이 now - 3분보다 이른 EXTRACTING 자료마다 material.failExtraction(EXTRACTION_FAILED)
```

### 도메인의 행위
- `Material.completeExtraction(List<FileText> content)` — EXTRACTING이 아니면 아무것도 바꾸지 않는다. 글자 수가 분량 밖이면 FAILED(`TOO_SHORT`, `TOO_LONG`)가 된다. 분량 안이면 글자 수를 갖고 SPLITTING이 되며 자료 본문(`MaterialContent.extract`)을 돌려준다. `MaterialManager`가 돌려받은 자료 본문을 저장한다
- `Material.failExtraction(FailureReason)` — EXTRACTING이 아니면 아무것도 바꾸지 않는다

### 의존
```
MaterialService
  ├── FileValidator
  ├── MaterialManager (← MaterialRepository, MaterialContentRepository, FileNameOrder)
  └── MaterialExtractor
        ├── TxtExtractor
        └── MaterialManager
MaterialExtractionScheduler
  └── MaterialManager
```

### DTO
입력:
- `NewMaterial(String title, List<NewMaterialFile> files)` — 표현 → 응용. `NewMaterialFile`은 파일 이름과 바이트 배열을 가진다. 컨트롤러가 `MultipartFile`에서 바이트를 읽어 만든다. 응답 뒤의 글 뽑기에서는 `MultipartFile`을 읽을 수 없다

응답:
- `MaterialUploadResponse` — `materialId`, `status` (계약 기준)

### 트랜잭션
- `MaterialManager.upload()` — `@Transactional`. 자료를 EXTRACTING으로 저장
- `MaterialManager.completeExtraction()` — `@Transactional`. 자료를 읽어 행위를 부르고, 돌려받은 자료 본문을 저장
- `MaterialManager.failExtraction()` — `@Transactional`
- `MaterialManager.failStuckExtractions()` — `@Transactional`. 멈춘 자료를 한 번에 FAILED로
- 서비스와 `MaterialExtractor`에는 `@Transactional`을 두지 않는다. 글 뽑기 중에 DB 트랜잭션을 열어 두지 않는다
