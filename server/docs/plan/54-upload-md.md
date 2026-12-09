# Plan: 마크다운 파일을 올려 원문 뽑기

- 상태: 승인
- spec: `docs/spec/54-upload-md.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | 도메인: `FileFormat`이 형식마다 확장자 목록을 갖는다. MD는 `md`, `markdown`이다 | AC-1(`노트.md`, `노트.MD`, `노트.markdown`, `노트.Markdown`이 MD), AC-7(`노트.mdx`는 형식이 없음)의 단위 테스트 |
| 2 | 구현: `FileValidator`가 받는 형식에 MD를 더한다 | AC-1, AC-3(txt와 md를 함께), AC-7(`.docx`, `.pdf`, `.mdx`의 거절)의 단위 테스트 |
| 3 | 구현: `TxtExtractor`를 `PlainTextExtractor`로 바꾸고 TXT와 MD를 맡긴다. `FileTextExtractor.format()`을 `formats()`(맡는 형식의 Set)로 바꾼다. `TxtExtractorTest`도 `PlainTextExtractorTest`로 바꾼다 | AC-2(마크다운 기호가 남음), AC-4(UTF-8 BOM, UTF-8, CP949), AC-5(인코딩 판별 실패, 앞 8KB의 0x00), AC-6의 단위 테스트. txt의 기존 테스트는 그대로 통과 |
| 4 | 구현: `MaterialExtractor`가 extractor마다 `formats()`를 펼쳐 형식별로 찾는다 | AC-2, AC-3의 통합 테스트(md 하나, txt와 md를 함께) |
| 5 | 표현: `MaterialControllerDocs`와 `MaterialUploadRequest`의 받는 형식 설명 | AC-1의 컨트롤러 테스트(`.md` 업로드가 202) |
| 6 | 구조 검사와 전체 검사 | `./gradlew build` 통과 |

## 구조
#53의 구조(`docs/plan/53-upload-txt.md`)를 그대로 쓴다. 서비스의 호출 순서, DTO, 트랜잭션은 바뀌지 않는다.

### 호출 순서 — 응답 뒤의 글 뽑기 (구현 계층 `MaterialExtractor`)
```
MaterialExtractor.extract(materialId, files)      -- @Async
  파일마다 (순번 순서):
    extractor = 파일 형식의 FileTextExtractor       -- TXT, MD → PlainTextExtractor
    text = extractor.extract(bytes)               -- 0x00 검사, 인코딩 판별, NFC. 마크다운 기호는 그대로
  (이후는 #53과 같다)
```

### 의존
```
MaterialExtractor
  ├── PlainTextExtractor  (FileTextExtractor, formats: TXT, MD)
  └── MaterialManager
```
