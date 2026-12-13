# Plan: PDF에서 원문 뽑기

- 상태: 승인
- spec: `docs/spec/56-upload-pdf.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `pdfbox`(3.0.8) 의존성 추가 | 빌드 |
| 2 | 원본 파일에서 쪽수를 지운다. `SourceFile.withoutPageCount`를 쪽수 없는 생성자로 바꾸고, 쓰는 곳과 테스트를 고친다 | AC-15의 저장소 테스트(원본 파일의 JSON에 `pageCount` 키가 없음) |
| 3 | 업로드가 받는 형식에 PDF를 더한다 | AC-1(`노트.pdf`, `노트.PDF`), AC-16(`.hwp`, `.pptx`의 거절)의 단위 테스트 |
| 4 | PDF를 열기: 시그니처, 암호, 손상. 열린 뒤 쪽을 읽다 난 손상도 파일의 문제로 본다 | AC-9(여는 데 암호가 필요함 / 권한만 제한함), AC-12(`%PDF-`가 아님 / 손상 / 열리지만 쪽이 손상)의 단위 테스트 |
| 5 | 쪽 순서대로 기본 순서로 읽기, 글자가 없는 쪽 건너뛰기, NFC | AC-2, AC-8, AC-13의 단위 테스트 |
| 6 | 단 판정과 단 나눠 읽기 | AC-3(두 단, 가로지르는 줄이 있는 두 단, 단 안의 상자), AC-4의 단위 테스트. 임계값: 단마다 24·25·26줄, 틈의 폭이 글자 높이의 중앙값 직전·정확히·직후, 틈을 지나는 조각이 15% 직전·정확히·직후 |
| 7 | 깨진 글자의 판별과 지우기 | AC-10, AC-11의 단위 테스트. 임계값: 4.9%·5%·5.1%에 가까운 세 점. `(cid:숫자)`를 한 글자로 셈 |
| 8 | 스캔 PDF의 판별 | AC-7의 단위 테스트. 임계값: 쪽당 평균 49·50·51자, 쪽이 없는 PDF |
| 9 | 머리말·꼬리말과 쪽 번호 지우기 | AC-5(쪽 번호 꼴, 숫자를 `#`으로 바꿔 같은 줄, 3쪽 직전·정확히, 50% 직전·정확히, 위치로 맨 위·아래 2줄만 후보, 쪽 번호 꼴은 반복 줄로 견주지 않음(2026-12-10 사용자 결정)), AC-6(2쪽 PDF는 쪽 번호만, 3쪽 PDF는 반복 줄도)의 단위 테스트 |
| 10 | 쪽 판정의 로그 | AC-17의 단위 테스트(로그 한 줄에 쪽 판정과 그림 비율이 있고 파일 이름과 글이 없음. 크기 초과나 쪽 손상으로 실패해도 읽은 쪽까지 남김). 임계값: 그림 넓이 29%·30%·31% |
| 11 | `MaterialExtractor`가 PDF의 실패를 실패 이유와 실패한 파일로 바꾼다 | AC-7, AC-9, AC-10, AC-12의 구현 계층 테스트(재시도 없음, 실패 이유, 실패한 원본 파일의 표시). 실패 이유마다 하나 |
| 12 | txt, md, PDF를 함께 올린 글 뽑기 | AC-14의 통합 테스트 |
| 13 | API 문서(`MaterialControllerDocs`, `MaterialUploadRequest`)와 `FileValidator`의 받는 형식 설명 | AC-1의 컨트롤러 테스트(`.pdf` 업로드가 202) |
| 14 | 풀어 읽는 양의 한도 | AC-18, AC-19의 단위 테스트. 임계값: ① 쪽 내용의 합계가 100MB − 1바이트·정확히 100MB·100MB + 1바이트, ② 글꼴의 합계가 30MB − 1바이트·정확히 30MB·30MB + 1바이트. ①에 폼 XObject와 Type3 글꼴의 글자 그리기가, ②에 ToUnicode·Encoding CMap·CIDToGIDMap이 들어감. 같은 스트림을 여러 쪽이 써도 한 번만 셈. `MaterialExtractor`의 `CONTENT_TOO_LARGE` 처리는 #55의 테스트가 확인한다 |
| 15 | `FailureReason`의 `CONTENT_TOO_LARGE` 설명과 처리 상태 조회의 실패 예시(`openapi.yml`), 업로드의 실패 설명(`MaterialControllerDocs`)에 PDF의 한도를 더함 | 문서 |
| 16 | 쪽 수의 한도. 쪽을 읽기 전에 쪽 트리를 돌며 실제로 달린 쪽을 세고, 2,001쪽째에서 멈춘다 | AC-20, AC-21의 단위 테스트. 임계값: 1,999쪽·2,000쪽·2,001쪽. 쪽 트리에 적힌 쪽 수(`/Count`)가 작아도 실제 쪽으로 센다 |
| 17 | 쪽 트리에 적힌 쪽 수가 틀린 PDF | AC-22의 단위 테스트(적힌 수가 실제보다 커도 글을 뽑음, 쪽당 평균을 실제 쪽으로 셈, 로그의 읽은 쪽수) |
| 18 | `FailureReason`의 `CONTENT_TOO_LARGE` 설명, 처리 상태 조회의 실패 예시(`openapi.yml`), 업로드의 실패 설명(`MaterialControllerDocs`)에 쪽 수의 한도를 더함 | 문서 |
| 19 | 구조 검사와 전체 검사 | `./gradlew build` 통과 |

테스트의 PDF는 테스트 안에서 PDFBox의 기본 글꼴(Helvetica)로 만든다. 줄은 위치를 정해 그린다. NFD 한글이 필요한 AC-13은 한글 몇 글자만 든 작은 PDF(약 4KB)를 테스트 자원에 둔다. 한글 규칙(쪽 번호 꼴 `3쪽` 등)은 PDF 없이 줄 값으로 확인한다. 암호 PDF는 PDFBox의 보호 정책으로 만든다.

## 구조
서비스와 트랜잭션은 바뀌지 않는다. 글 뽑기는 #53의 흐름 그대로 `MaterialExtractor`가 형식마다 `FileTextExtractor`를 고른다.

### 호출 순서 — 응답 뒤의 글 뽑기 (구현 계층 `MaterialExtractor`)
```
MaterialExtractor.extract(materialId, files)          -- @Async
  파일마다 (순번 순서):
    text = PdfExtractor.extract(bytes)                -- PDF일 때
      시그니처 확인 → 열기 (암호, 손상)
      PdfPageCounter.validate: 실제로 달린 쪽 2,000쪽 (넘으면 CONTENT_TOO_LARGE)  -- 쪽 트리의 /Kids를 직접 따라가 2,001쪽째에서 멈춘다
      풀어 읽는 양 세기: 쪽 내용·폼·Type3 글자 100MB, 글꼴 30MB (넘으면 CONTENT_TOO_LARGE)
      PdfPageParser.parse(document, 쪽마다 받기)        -- 문서를 한 번 훑는다. 쪽마다 단 판정, 줄과 위치, 그림 넓이
      깨진 글자 판별과 지우기 → 스캔 PDF 판별
      글자가 없는 쪽 빼기 → PdfPageMarginRemover.remove(쪽들)
      줄을 \n으로 잇기 → NFC → 쪽 판정 로그
  UnextractableFileException(실패 이유) → failExtractionOnFile(실패 이유, 순번)
  (이후는 #53과 같다)
```

### 클래스
- `PdfExtractor`(implement, 새로 만듦): `FileTextExtractor`를 구현하고 `PDF`를 맡는다. 위 흐름을 가지고, 판정의 결과로 예외를 던지고, 쪽 판정을 로그 한 줄로 남긴다. 쪽을 읽기 전에 쪽마다 쪽 내용과, 자원(폼 XObject, 글꼴)을 따라가며 풀어 크기를 더하고 한도를 넘는 순간 멈춘다. 같은 스트림은 한 번만 센다. `DocxExtractor.validateUnpackedSize`와 같은 모양이다. 세는 일이 커서 `PdfExtractor`의 흐름이 묻히면 패키지 안의 클래스(`PdfSizeCounter`)로 뺀다.
- `PdfPageParser`(implement, 새로 만듦, 패키지 안에서만 씀): 쪽들을 차례로 읽어, 쪽마다 글자의 위치를 모아 줄 조각을 만들고, 단을 판정하고(AC-3, AC-4), 읽는 순서대로 줄과 그 줄의 위치를 넘긴다. 그림을 그리는 위치로 그림 넓이의 비율도 센다. 문서는 한 번만 훑는다. 쪽마다 문서를 다시 훑으면 걸리는 시간이 쪽 수의 제곱으로 늘어서다(PR #160 리뷰). 내용이 없는 쪽은 줄이 없는 쪽으로 넘긴다. 단 판정이 커서 `PdfExtractor`의 흐름이 묻히지 않게 뺀다.
- `PdfPageMarginRemover`(implement, 새로 만듦, 패키지 안에서만 씀): 쪽들의 줄에서 LOG-302의 조건을 채우는 줄을 지운다. 후보는 쪽마다 위치로 맨 위 2줄과 맨 아래 2줄이다.
- `PdfPage`, `PdfLine`(implement, 새로 만듦, record, 패키지 안에서만 씀): 쪽의 줄 목록, 단 판정, 그림 넓이의 비율과, 줄의 글과 위치. 공백을 뺀 글자 수와 깨진 글자 수를 스스로 세고, 깨진 글자를 지우고, NFC로 맞춘다.
- `UnextractableFileException`(implement, 리뷰 뒤 바꿈 2026-12-10 사용자 결정): 파일의 문제로 글을 뽑지 못했다. 실패 이유(`FailureReason`)를 담는다. #55가 만든 `EncodingNotDetectedException`, `FileNotReadableException`, `ContentTooLargeException`과 이 티켓의 스캔·암호 PDF 예외를 하나로 합쳤다. 실패 이유만 다르고 `MaterialExtractor`의 처리는 같아서다
- `MaterialExtractor`(implement): 예외를 잡는 줄을 `UnextractableFileException`을 잡는 줄 하나로 바꾸고, 실패 이유를 예외에서 꺼내 넘긴다. `MaterialManager.failExtractionOnFile`에 실패한 파일의 순번을 넘긴다. 트랜잭션은 그대로 `MaterialManager`의 메서드가 연다.
- `FileValidator`(implement): 받는 형식에 `PDF`를 더한다.
- `MaterialExtractionScheduler`: `material/application`에서 `material/scheduler`로 옮긴다. 동작은 그대로다. #129의 spec이 스케줄러를 고치는 다음 티켓에 넘긴 일이다(2026-12-11 사용자 결정).
- `SourceFile`(domain): 쪽수를 지운다.
- 입력·응답 DTO는 바뀌지 않는다.

### 의존
```
MaterialExtractor
  ├── PlainTextExtractor  (FileTextExtractor, formats: TXT, MD)
  ├── PdfExtractor        (FileTextExtractor, formats: PDF)
  │     ├── PdfPageCounter
  │     ├── PdfSizeCounter
  │     ├── PdfPageParser
  │     └── PdfPageMarginRemover
  └── MaterialManager
```
