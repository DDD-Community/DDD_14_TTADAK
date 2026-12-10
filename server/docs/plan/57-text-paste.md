# Plan: 텍스트 붙여넣기로 원문 만들기

- 상태: 승인
- spec: `docs/spec/57-text-paste.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | 공통: `ErrorCode`에 `MATERIAL_TEXT_TOO_SHORT`, `MATERIAL_TEXT_TOO_LONG`(400, INFO)을 더한다 | 2, 4의 테스트가 이 코드로 확인한다 |
| 2 | 도메인: `Material.paste(memberId, title, FileText)`. 입력 방식 TEXT, 원본 파일 없음, 글을 뽑는 중으로 만든다. 분량 밖이면 `CustomException(MATERIAL_TEXT_TOO_SHORT/LONG)`. 글자 수 계산은 `completeExtraction`과 함께 쓴다 | AC-2, AC-3, AC-4(29자, 29자와 줄바꿈, 30자, 100,000자, 100,001자), AC-1(입력 방식 TEXT, 원본 파일 없음)의 단위 테스트 |
| 3 | 구현: `MaterialManager.paste(memberId, title, text)`. 글을 NFC로 맞춰 `FileText(null, 글)`을 만들고, `Material.paste`로 저장한 뒤 같은 트랜잭션에서 `Material.completeExtraction(원문)`으로 글 뽑기를 마치고 자료 본문을 저장한다. 파일용 `MaterialManager.completeExtraction`은 쓰지 않는다(PR #132 리뷰) | AC-1(SPLITTING, 원문은 순번 없는 파일별 글 하나, 글자 수), AC-6(NFD → NFC, NFC로 센 분량), AC-2(자료가 저장되지 않음)의 통합 테스트 |
| 4 | 응용: `NewPastedMaterial(title, text)`, `MaterialService.paste(NewPastedMaterial, memberId)` | 3과 5의 테스트로 확인한다 |
| 5 | 표현: `MaterialUploadRequest`에 `text`를 더하고 `files`의 `@NotEmpty`를 뺀다. `toNewPastedMaterial()`은 `text`가 없거나 빈 문자열이면 `validation("text")`를 던진다. 컨트롤러는 `inputType`으로 `upload`와 `paste`를 고른다. `@Schema`와 `MaterialControllerDocs`의 설명(TEXT, 오류 코드, SPLITTING) | AC-1(TEXT가 202와 SPLITTING), AC-2(400 `MATERIAL_TEXT_TOO_SHORT`), AC-7(`text` 없음, 빈 문자열), AC-8(FILE에 `files` 없음)의 컨트롤러 테스트. `toNewPastedMaterial`의 단위 테스트 |
| 6 | 계약: `docs/api/openapi.yml`의 202 설명에 TEXT면 SPLITTING을 더한다. PR 본문에서 프론트 담당자를 언급해 이 변경을 알린다(2026-12-09 사용자 결정) | 계약과 구현이 같은지 확인 |
| 7 | PR #130의 병합을 merge로 반영한다(PR을 먼저 만들어 rebase하지 않는다) | AC-5(붙여넣기로 원문을 저장하면 이벤트가 한 번 나간다)의 통합 테스트 |
| 8 | 구조 검사와 전체 검사 | `./gradlew build` 통과 |

## 구조
### 호출 순서 — 업로드 요청 (`inputType=TEXT`)
```
MaterialController.upload(request, memberId)
  switch request.inputType()
    FILE → materialService.upload(request.toNewMaterial(), memberId)        -- #53 그대로
    TEXT → materialService.paste(request.toNewPastedMaterial(), memberId)

MaterialService.paste(newPastedMaterial, memberId)         -- 트랜잭션 없음
  material = materialManager.paste(memberId, title, text)
  return material

MaterialManager.paste(memberId, title, text)              -- @Transactional
  content = FileText(null, NFC(text))
  material = materialRepository.save(Material.paste(memberId, title, content))   -- 분량 밖이면 400, 저장 없음
  materialContent = material.completeExtraction([content]) -- SPLITTING
  materialContentRepository.save(materialContent)
  publishEvent(MaterialExtractedEvent(material.getId()))   -- 리스너는 커밋 뒤에 받는다
  log "자료 붙여넣기"                                       -- 자료 본문을 저장한 뒤
  return material
```

### DTO
- 입력: `NewPastedMaterial(title, text)` (응용 계층, record, 빌더 private, `of`)
- 응답: `MaterialUploadResponse` 그대로. 같은 엔티티를 돌려줘 `status`가 SPLITTING이다

### 의존
```
MaterialController → MaterialService → MaterialManager → MaterialRepository, MaterialContentRepository
```
