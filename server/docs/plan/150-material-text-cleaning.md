# Plan: 공백뿐인 원문 거르기

- 상태: 승인
- spec: `docs/spec/150-material-text-cleaning.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `TextCleaner`가 공백뿐인 글을 빈 글로, 그 밖의 글은 그대로 돌려준다 | 공백·탭·줄바꿈·전각 공백만 있는 글은 빈 글. 공백뿐이 아닌 글과 U+00A0만 있는 글은 그대로 (`TextCleanerTest`의 단위 테스트) |
| 2 | `MaterialExtractor`가 파일마다 뽑은 글을 `TextCleaner`로 정리한 뒤 파일별 글로 만든다 | AC-1: 공백뿐인 txt는 `FAILED`, `TOO_SHORT`이고 자료 본문이 없다. AC-2: 공백뿐이 아닌 txt의 원문은 뽑은 글 그대로다 (`MaterialExtractorTest`) |
| 3 | `MaterialManager.paste`가 NFC로 맞춘 글을 `TextCleaner`로 정리한다 | AC-3: 공백 40자는 `MATERIAL_TEXT_TOO_SHORT`이고 자료가 없다. AC-4: 기존 붙여넣기 테스트가 그대로 통과한다 (`MaterialManagerTest`) |
| 4 | `MaterialControllerDocs`의 붙여넣기 설명을 고친다 | 문서 변경. 테스트 없음 |

## 구조
- 새 클래스: 구현 계층의 `TextCleaner`(`material/implement`). `FileNameSorter`처럼 상태 없는 `final` 클래스이고, 정적 메서드 `clean(String)`이 정리한 글을 돌려준다. 인터페이스를 만들지 않는다. 구현이 하나다.
- 파일: `MaterialExtractor.extractText`가 형식의 `FileTextExtractor`로 뽑은 글을 `TextCleaner.clean`에 넘기고, 그 결과로 `FileText`를 만든다. 정리는 DB 트랜잭션 밖(비동기 글 뽑기)에서 한다. `MaterialManager.completeExtraction`의 트랜잭션은 바뀌지 않는다.
- 붙여넣기: `MaterialManager.paste`가 NFC로 맞춘 글을 `TextCleaner.clean`에 넘겨 `FileText`를 만든다. 트랜잭션은 지금처럼 `paste` 하나다.
- 분량 검사와 글자 수는 지금처럼 `Material`이 받은 파일별 글로 센다. 도메인은 바뀌지 않는다.
