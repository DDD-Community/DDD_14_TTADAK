# Plan: docx 파일을 올려 원문 뽑기

- 상태: 승인
- spec: `docs/spec/55-upload-docx.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `poi-ooxml`(5.4.1) 의존성 추가. 풀린 크기를 세는 데 쓰는 `commons-compress`는 테스트와 운영이 같은 버전을 쓰게 1.28.0으로 명시(2026-12-09 사용자 결정) | 빌드 |
| 2 | 업로드가 받는 형식에 DOCX 추가 | AC-1, AC-15 |
| 3 | docx의 본문 문단과 표를 순서대로 뽑기, 감싼 문단·행·칸, NFC | AC-2, AC-3, AC-4, AC-10 |
| 4 | 자동 번호: 목록·단계마다 세기, 시작 번호, 여러 단계의 수, 형식 12가지와 숫자 대신, 글머리 기호 | AC-5, AC-6, AC-8, AC-9 |
| 5 | 스타일과 물려받은 스타일에 걸린 번호 | AC-7 |
| 6 | 열리지 않는 docx의 실패: 재시도 없이 `EXTRACTION_FAILED` | AC-12 |
| 7 | txt, md, docx를 함께 올린 글 뽑기 | AC-11 |
| 8 | API 문서와 `FileValidator`의 받는 형식 설명 | 없음 (설명 문구) |
| 9 | 깨진 번호 정의의 값은 번호 없이 넘기기 | AC-18 |
| 10 | 압축 한도(항목의 압축률, docx 하나의 풀린 크기 합계)의 실패: 재시도 없이 `CONTENT_TOO_LARGE` | AC-13, AC-14, AC-16, AC-17 |

테스트의 docx는 테스트 안에서 POI로 만든다. 번호 정의와 스타일은 XML 조각으로 넣는다.

## 구조
서비스와 트랜잭션은 바뀌지 않는다. 글 뽑기는 #53의 흐름 그대로 `MaterialExtractor`가 형식마다 `FileTextExtractor`를 고른다.

- `FileValidator`(implement): 받는 형식에 `DOCX`를 더한다.
- `DocxExtractor`(implement, 새로 만듦): `FileTextExtractor`를 구현하고 `DOCX`를 맡는다. 바이트로 문서를 열어 본문의 요소(문단, 표)를 순서대로 읽고, 줄을 `\n`으로 이어 NFC로 맞춘다. 열기 전에 zip의 항목을 풀어 보며 항목마다 압축률을, 모든 항목의 풀린 크기 합계를 센다. 압축률이 0.1% 미만이거나 합계가 30MB를 넘으면 열지 않고 `ContentTooLargeException`을 던진다. 열지 못하면 `FileNotReadableException`을 던진다. 항목은 POI와 같은 zip 읽기(commons-compress의 `ZipArchiveInputStream`)로 풀어, POI가 여는 항목을 빠짐없이 센다. POI의 전역 설정(`ZipSecureFile`)의 압축률 검사는 끈다. POI는 읽는 도중의 압축률을 봐서, 항목 전체의 압축률이 0.1% 이상인 파일도 막기 때문이다(AC-13, 2026-12-09 사용자 결정). POI의 항목 하나의 한도는 합계의 상한과 같게 둔다.
- `DocxNumbering`(implement, 새로 만듦, 패키지 안에서만 씀): 문서 하나의 번호 정의와 스타일을 읽고, 문단을 차례로 받아 번호 글자를 돌려준다. 목록·단계의 수를 가진다. `DocxExtractor`가 문서마다 하나 만든다. 번호 계산이 커서 `DocxExtractor`의 흐름이 묻히지 않게 뺀다.
- `WordXml`(implement, 새로 만듦, 패키지 안에서만 씀): WordprocessingML 요소를 DOM으로 찾고 값을 읽는다. 콘텐츠 컨트롤과 사용자 XML로 감싼 요소는 열고 들어가 찾는다. `DocxExtractor`와 `DocxNumbering`이 함께 쓴다.
- `FileNotReadableException`(implement, 새로 만듦): 파일의 문제로 글을 뽑지 못했다. `MaterialExtractor`가 받아 재시도 없이 `EXTRACTION_FAILED`로 실패시킨다. `EncodingNotDetectedException`(`ENCODING_FAILED`)과 실패 이유가 달라 따로 둔다.
- `ContentTooLargeException`(implement, 새로 만듦): 압축을 풀면 너무 커지는 파일이다. `MaterialExtractor`가 받아 재시도 없이 `CONTENT_TOO_LARGE`로 실패시킨다.
- `FailureReason`(domain): `CONTENT_TOO_LARGE`를 더한다.
- `MaterialExtractor`(implement): `FileNotReadableException`과 `ContentTooLargeException`을 잡는 줄을 더한다. 인코딩 실패처럼 `MaterialManager.failExtractionOnFile`에 실패한 파일의 순번을 넘긴다. 트랜잭션은 그대로 `MaterialManager`의 메서드가 연다.
- `FileTextExtractor`의 설명에 `FileNotReadableException`과 `ContentTooLargeException`을 더한다.
- 입력·응답 DTO는 바뀌지 않는다.
