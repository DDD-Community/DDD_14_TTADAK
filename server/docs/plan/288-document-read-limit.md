# Plan: docx와 PDF를 읽는 작업의 상한

- 상태: 승인
- spec: `docs/spec/288-document-read-limit.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | docx 번호 글자의 길이 상한 | AC-1, AC-2: `DocxExtractorTest`. 99자, 100자, 101자. 영문자 번호의 큰 시작 번호 |
| 2 | docx 번호 정의와 스타일을 한 번씩만 읽기 | AC-3, AC-4: `DocxExtractorTest`. 10초의 시간 제한을 걸고 원문까지 확인 |
| 3 | PDF 글자 수 상한 | AC-5: 한도의 직전, 정확히(`PdfReadBudgetTest`). AC-6: 직후(`PdfReadBudgetTest`)와 2,000,000개를 넘는 PDF(`PdfExtractorTest`) |
| 4 | PDF 시간 상한 | AC-7: 59.999초, 60초(`PdfReadBudgetTest`). AC-8: 60초 직후(`PdfReadBudgetTest`)와, 시간을 재는 함수를 바꾼 `PdfExtractorTest`에서 파일 탓이 아닌 예외. 다시 뽑기는 기존 `MaterialExtractorTest`가 확인한다. AC-9: `PdfExtractorConcurrencyTest` |
| 5 | API 문서의 `CONTENT_TOO_LARGE` 설명 | 문구 확인 |
| 6 | 이 PC의 실제 PDF와 docx를 고치기 전과 뒤에 뽑아 비교 | 원문이나 실패 이유가 모두 같다. 파일 이름과 글은 남기지 않는다 |
| 7 | PDF 한 쪽의 글자 수 상한 | AC-10, AC-11: 한도의 직전, 정확히, 직후와 쪽이 바뀌면 다시 세기(`PdfReadBudgetTest`), 쪽마다 따로 세기와 100,000개를 넘는 쪽(`PdfExtractorTest`). 6번의 비교를 다시 한다 |

## 구조
서비스는 바뀌지 않는다. 구현 계층(`material/implement`)만 바뀌고, 트랜잭션은 없다.

- `PdfReadBudget` (새 클래스): PDF 파일 하나의 남은 글자 수와 시간. `countLetter()`는 파일에서 2,000,000개나 한 쪽에서 100,000개(`startPage()`부터 센다)를 넘으면 `CONTENT_TOO_LARGE`의 `UnextractableFileException`을, `checkTime()`은 60초를 넘으면 `PdfReadTimeoutException`을 던진다. 시간을 재는 함수(`LongSupplier`, 나노초)를 생성자로 받는다
- `PdfReadTimeoutException` (새 클래스): `UnextractableFileException`이 아닌 `RuntimeException`. `MaterialExtractor`의 지금 재시도 경로를 탄다
- `PdfExtractor`: 동시 실행 순서를 받은 뒤 `PdfReadBudget`을 만들어 `PdfPageParser.parse`에 넘긴다. 시간을 재는 함수는 `System::nanoTime`이고, 테스트는 패키지 생성자로 바꿔 넣는다
- `PdfPageParser`: 글자마다 `countLetter()`, 연산·글자·쪽마다 `checkTime()`. 쪽의 그림 넓이를 세는 처리의 연산도 `checkTime()`을 부른다. 위 두 예외는 "쪽이 깨짐"으로 바꾸지 않고 그대로 내보낸다
- `DocxNumbering`: 목록의 단계 정의는 `numId`마다, 스타일이 정하는 번호 속성은 스타일마다 한 번만 만들어 기억한다. 번호 글자를 만드는 중에 100자를 넘으면 `CONTENT_TOO_LARGE`를 던진다
