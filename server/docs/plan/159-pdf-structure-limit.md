# Plan: PDF를 열기 전에 객체 스트림과 xref 스트림의 풀린 크기 막기

- 상태: 승인
- spec: `docs/spec/159-pdf-structure-limit.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `PdfSizeCounter`의 "한도까지만 풀어 세기"(필터 여럿의 중간 결과 포함)를 패키지 안의 클래스로 빼고, `PdfSizeCounter`가 그것을 쓰게 한다. 동작은 그대로다 | #56의 `PdfExtractorTest` 크기 한도 테스트가 그대로 통과 |
| 2 | 원본 바이트에서 객체의 머리(`N G obj`), 스트림 사전, 스트림 데이터의 범위를 찾는다. 사전은 PDFBox의 `PDFStreamParser`로 읽는다. `/Length`가 숫자이거나 간접 참조로 숫자를 찾을 수 있고 그 끝에 `endstream`이 있으면 그 길이를, 아니면 다음 `endstream`까지를 데이터로 본다 | 단위 테스트: `/Length`가 직접 값 / 간접 참조 / 틀림, 데이터 안에 `endstream` 글자가 있고 `/Length`가 맞음 |
| 3 | 구조 스트림 고르기: ① `startxref`, `/Prev`, `/XRefStm`이 가리키는 객체, ② xref 스트림의 종류 2 항목이 가리키는 번호의 객체(세대와 상관없이 그 번호의 모든 스트림), ③ `/ObjStm`·`/XRef` 글자마다 거꾸로 10바이트 구간씩 390바이트 앞까지 찾아 처음 만나는 객체 하나 | AC-6(사전에 `/Type`이 없는 객체 스트림과 xref 스트림), AC-7(10MB를 넘는 그림 스트림이 있는 PDF는 글을 뽑음), AC-11(객체 스트림 바로 앞의 작은 그림 압축 스트림은 세지 않음)의 단위 테스트. ①②③ 경로마다 하나 |
| 4 | 구조 스트림의 풀린 크기 합계 10MB. 한도를 넘는 순간 멈추고 `CONTENT_TOO_LARGE`. 그림 압축 필터가 있으면 `EXTRACTION_FAILED` | AC-4, AC-5의 단위 테스트. 임계값: 합계 10MB − 1바이트·정확히 10MB·10MB + 1바이트. 스트림 둘로 나눠 합계가 넘음. AC-8의 단위 테스트(필터 넷마다) |
| 5 | `PdfExtractor`가 시그니처 확인 뒤, 열기 전에 구조 스트림을 센다 | AC-1, AC-2, AC-3의 테스트: 1GB 폭탄 셋(객체 스트림, xref 스트림, xref 없음)이 `CONTENT_TOO_LARGE`로 실패. 테스트 JVM의 힙(Gradle 기본 512MB)에서 OOM 없이 끝남. `MaterialExtractor`를 거쳐 실패한 파일의 순번과 실패 이유가 저장됨(구현 계층 테스트 하나) |
| 6 | PDF 글 뽑기의 동시 실행 수 2개. `PdfExtractor`가 글 뽑기 전체를 허가 2개의 세마포어로 감싼다. 기다리는 동안 끼어들기(interrupt)는 받지 않는다 | AC-10의 단위 테스트: PDF 셋을 함께 시작하면 함께 도는 수가 2를 넘지 않고, 셋째는 하나가 끝난 뒤 시작. txt 글 뽑기는 PDF 둘이 도는 동안에도 끝남 |
| 7 | `openapi.yml`의 `FailureReason` 설명과 처리 상태 조회의 실패 예시, `MaterialControllerDocs`의 실패 설명에 구조 스트림의 한도를 더함 | 문서 |
| 8 | 표본 비교: 이 PC의 실제 PDF 1,938개를 #56 브랜치와 이 브랜치에서 뽑아 결과를 비교하는 일회용 프로그램(저장소에 넣지 않음) | AC-9. 결과는 승인 ②의 보고에 적는다 |
| 9 | 구조 검사와 전체 검사 | `./gradlew build` 통과 |

테스트의 폭탄 PDF는 테스트 안에서 만든다. 0으로 채운 1GB를 Flate로 압축하면 약 1MB다. 객체 스트림과 xref 스트림은 바이트를 직접 써서 만든다(PDFBox로 저장하면 사전의 키를 바꿀 수 없다). 폭탄은 테스트 클래스에서 한 번만 만든다.

## 구조
서비스와 트랜잭션은 바뀌지 않는다. #56의 흐름에서 `PdfExtractor`의 열기 앞에 세기 하나와, 흐름 전체를 감싸는 동시 실행 제한이 더해진다.

### 호출 순서 — 응답 뒤의 글 뽑기 (구현 계층 `MaterialExtractor`)
```
MaterialExtractor.extract(materialId, files)          -- @Async, 그대로
  파일마다 (순번 순서):
    text = PdfExtractor.extract(bytes)                -- PDF일 때
      허가 받기 (동시 2개, 기다림)                      -- 새로 더함
        시그니처 확인
        PdfStructureCounter.validate(bytes)           -- 새로 더함. 열기 전. 구조 스트림 10MB (넘으면 CONTENT_TOO_LARGE, 그림 압축 필터면 EXTRACTION_FAILED)
        열기 (암호, 손상) → 쪽 수 → 쪽 내용·글꼴 크기 → 쪽 읽기 → ...  -- #56 그대로
      허가 돌려주기
  UnextractableFileException(실패 이유) → failExtractionOnFile(실패 이유, 순번)   -- 그대로
```

### 클래스
- `PdfStructureCounter`(implement, 새로 만듦, 패키지 안에서만 씀): 원본 바이트에서 객체와 스트림을 찾고, 구조 스트림을 골라 풀린 크기를 센다. PDFBox의 문서 객체를 만들지 않는다. 문서 객체를 만드는 것이 막으려는 단계이기 때문이다. 객체 찾기가 커서 흐름이 묻히면 바이트를 훑는 부분을 패키지 안의 record나 클래스로 뺀다.
- `PdfDecodedSize`(implement, 새로 만듦, 패키지 안에서만 씀): 스트림 사전과 압축된 바이트를 받아, 남은 한도까지만 풀어 크기를 센다. `PdfSizeCounter`의 `SizeBudget.decodedSize`와 `LimitedOutputStream`을 옮겨 온다. `PdfSizeCounter`와 `PdfStructureCounter`가 함께 쓴다.
- `PdfSizeCounter`(implement): 풀어 세기를 `PdfDecodedSize`에 맡긴다. 동작은 그대로다.
- `PdfExtractor`(implement): `PdfStructureCounter`에 의존한다. 허가 2개의 `Semaphore`를 필드로 가지고 `extract` 전체를 감싼다. 빈이 하나라 서버 하나에서 PDF 글 뽑기가 2개로 묶인다.
- 입력·응답 DTO, 서비스, 트랜잭션은 바뀌지 않는다.

### 의존
```
MaterialExtractor
  └── PdfExtractor        (FileTextExtractor, formats: PDF)
        ├── PdfStructureCounter   -- 새로 더함
        │     └── PdfDecodedSize
        ├── PdfPageCounter
        ├── PdfSizeCounter
        │     └── PdfDecodedSize
        ├── PdfPageParser
        └── PdfPageMarginRemover
```
