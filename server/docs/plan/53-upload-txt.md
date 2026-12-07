# Plan: 텍스트 파일을 올려 원문 뽑기

- 상태: 승인
- spec: `docs/spec/53-upload-txt.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | MaterialStatus enum, ErrorCode 추가 | - |
| 2 | 도메인: Material 엔티티(DB v6 기준, source_files jsonb), FileFormat enum, 실패 사유 enum, 파일 이름으로 자료 이름 만들기, 문단 record | R-MAT-1~3, AC-16, AC-17 단위 테스트 |
| 3 | 인프라: MaterialRepository | - |
| 4 | 구현: FileValidator(형식·용량·개수·시그니처) | AC-3, AC-4, AC-5, AC-6 단위 테스트 |
| 5 | 구현: TxtExtractor(인코딩 판별·텍스트 추출) | AC-7 단위 테스트 |
| 6 | 구현: TextCleaner(NFC, 공백 정리) | AC-8 단위 테스트 |
| 7 | 구현: ParagraphProcessor(줄 하나를 문단 하나로, 목록, 나누기, 제거). 줄 잇기 코드와 Komoran 의존성을 지운다 | AC-9, AC-10, AC-11, AC-12, AC-13 단위 테스트 |
| 8 | 구현: HeadingDetector(번호 꼴, 약한 제목) | AC-14, AC-15 단위 테스트 |
| 9 | 구현: MaterialManager(초기 저장, 상태 변경, 조회) | AC-2(파일 순서), AC-16(제목이 없을 때 자동 이름), AC-17, AC-18(사유 저장) 통합 테스트 |
| 10 | 응용: MaterialService(업로드, 조회). 구현: MaterialExtractor(비동기 추출, 재시도). 비동기 실행 설정 | AC-1, AC-2, AC-18(재시도) 통합 테스트 |
| 11 | 표현: MaterialController, DTO, MaterialControllerDocs | AC-19, AC-20, AC-21 컨트롤러 테스트 |
| 12 | 구조 검사: material 패키지 추가 | ArchitectureTest |
| 13 | 전체 검사 | `./gradlew build` 통과 |
| 14 | 도메인: 자료는 EXTRACTING일 때만 뽑기를 마치거나 실패한다 | AC-24 단위 테스트 |
| 15 | 설정: 실행기 한도(`spring.task.execution.pool`). 응용: 실행기가 거절하면 자료를 실패로 남기고 `MATERIAL_UPLOAD_BUSY`. 계약에 503 추가 | AC-22 통합 테스트 |
| 16 | 구현: `MaterialManager.failStuckExtractions(now)`. 응용: 1분마다 부르는 `MaterialExtractionScheduler`, 스케줄 설정 | AC-23 통합 테스트(직전, 정확히, 직후) |
| 17 | 도메인: `Material`에 `@Version`. 늦게 커밋하는 트랜잭션은 거절된다. 뽑기 쪽은 `MaterialExtractor`의 재시도가 다시 읽어 R-MAT-6에 걸리고, 정리 쪽은 다음 분에 다시 돈다 | AC-25 통합 테스트(정리가 먼저, 뽑기 마침이 먼저) |
| 18 | 전체 검사 | `./gradlew build` 통과 |

## 구조

### 호출 순서 — 업로드
```
MaterialService.upload(NewMaterial, memberId)
  1. files = newMaterial의 파일을 구현 계층의 MaterialFile로 바꾼다
  2. fileValidator.validateFiles(files)         -- 형식, 용량, 개수
  3. fileValidator.validateSignatures(files)     -- txt: 앞 8KB에 0x00
  4. material = materialManager.saveInitial(memberId, title, files)
                                                -- 파일 이름의 자연 정렬, 이름(없으면 자동 생성), EXTRACTING으로 저장
  5. materialExtractor.extract(material.id, files)   -- @Async. 바로 돌아온다
  return material
```

### 호출 순서 — 비동기 추출 (구현 계층 MaterialExtractor)
```
MaterialExtractor.extract(materialId, files)    -- @Async
  파일 이름의 자연 정렬 순서로, 파일마다:
    text = txtExtractor.extract(content)        -- BOM → UTF-8 → CP949
    text = textCleaner.clean(text)              -- NFC, 공백
    paragraphs = paragraphProcessor.process(text)        -- 줄 하나가 문단 하나, 목록, 나누기, 제거
    paragraphs = headingDetector.detect(paragraphs)      -- 번호 꼴, 약한 제목 (파일마다)
  charCount = 모든 문단 글자 수의 합 (LOG-410 글자 수)
  materialManager.completeExtraction(materialId, charCount)  -- 분량 밖이면 FAILED, 아니면 SPLITTING
  실패 시:
    인코딩 판별 실패 → materialManager.fail(materialId, ENCODING_FAILED). 재시도 없음
    그 밖의 예외 → 한 번 더 처음부터 뽑는다. 또 실패하면 materialManager.fail(materialId, EXTRACTION_FAILED)
```

### 호출 순서 — 조회
```
MaterialService.findMaterial(materialId, memberId)
  return materialManager.find(materialId, memberId)   -- 없거나 삭제됐거나 남의 자료면 DEFAULT_NOT_FOUND
```

### 의존
```
MaterialService
  ├── FileValidator
  ├── MaterialManager (← MaterialRepository)
  └── MaterialExtractor
        ├── TxtExtractor
        ├── TextCleaner
        ├── ParagraphProcessor
        ├── HeadingDetector
        └── MaterialManager
```

### DTO
입력:
- `NewMaterial(String title, List<NewMaterialFile> files)` — 표현 → 응용. `title`은 null일 수 있다. `NewMaterialFile`은 파일 이름, 바이트 배열, 크기를 가진다. 컨트롤러가 MultipartFile에서 바이트를 읽어 만든다(비동기 처리에서 MultipartFile이 유효하지 않으므로)
- `MaterialFile` — 응용 → 구현. 구현 계층의 record. `NewMaterialFile`이 바꿔 만든다

응답:
- `MaterialUploadResponse` — materialId, title, inputType, status, createdAt (계약 기준)
- `MaterialDetailResponse` — materialId, title, inputType, status, splitMethod, charCount, failureReason, totalPages(null), sourceFiles, sessions(빈 배열), progress(null), lastStudiedAt, createdAt (계약 기준)
  - `SourceFileResponse` — seq, name, type, bytes

### 호출 순서 — 실행기가 거절할 때
```
MaterialService.upload
  4. material = materialManager.upload(...)
  5. materialExtractor.extract(...)  -- 실행기가 가득 차 TaskRejectedException
       → materialManager.fail(material.id, EXTRACTION_FAILED)
       → throw CustomException(MATERIAL_UPLOAD_BUSY)
```

### 호출 순서 — 멈춘 뽑기 정리
```
MaterialExtractionScheduler.failStuckExtractions()   -- 1분마다 (fixedDelay)
  materialManager.failStuckExtractions(LocalDateTime.now())
    올린 시각이 now - 3분보다 이른 EXTRACTING 자료마다 material.fail(EXTRACTION_FAILED)
```

### 트랜잭션
- `MaterialManager.saveInitial()` — `@Transactional`. Material을 EXTRACTING 상태로 저장
- `MaterialManager.completeExtraction()` — `@Transactional`. 글자 수 갱신과 SPLITTING, 또는 분량 밖이면 FAILED
- `MaterialManager.fail()` — `@Transactional`. FAILED와 사유 저장
- `MaterialManager.failStuckExtractions()` — `@Transactional`. 멈춘 자료를 한 번에 FAILED로
- `Material`의 `@Version`으로, 같은 자료를 함께 고친 트랜잭션 중 나중에 커밋하는 쪽이 `ObjectOptimisticLockingFailureException`으로 롤백된다. 정리가 롤백되면 그 회차에 고른 다른 자료도 다음 분에 다시 정리된다
- 서비스와 `MaterialExtractor`에는 `@Transactional`을 두지 않는다. 비동기 추출 중 DB 트랜잭션을 열어 두지 않는다
