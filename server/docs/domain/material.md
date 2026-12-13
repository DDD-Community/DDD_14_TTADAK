# 도메인: 자료

- 상태: 승인
- 관련: UPL 자료 넣기, LOG 글 뽑기·정리, 팀 DB 문서(2026-12-07)

## 개념
자료는 회원이 필사하려고 올린 것이다. 파일을 올리거나 글을 붙여넣으면 자료 하나가 만들어진다. 서버는 자료의 파일에서 글을 뽑아 정리한다. 정리한 파일별 글이 원문이고, 회차 나누기의 입력이다. 서버는 올린 파일을 저장하지 않고 원문만 저장한다(팀 DB 문서).

## 용어
| 한국어 | 영어 | 뜻 |
|---|---|---|
| 자료 | Material | 한 번에 올린 것. 파일 여러 개를 함께 올리면 자료 하나 |
| 입력 방식 | InputType | 자료를 만든 방법. FILE(파일을 올림), TEXT(글을 붙여넣음) |
| 원본 파일 | SourceFile | 자료를 이루는 파일 하나의 정보. 붙여넣은 글의 자료는 원본 파일이 없다 |
| 파일 형식 | FileFormat | TXT, MD, DOCX, PDF 중 하나 |
| 자료 본문 | MaterialContent | 자료의 원문과 초안. 자료 하나에 하나 |
| 원문 | content | 뽑아서 정리한 글. 파일별 글의 목록 |
| 파일별 글 | FileText | 원본 파일 하나에서 뽑은 글. 붙여넣은 글은 원본 파일 순번이 없는 파일별 글 하나다 |
| 자료 이름 | title | 자료를 가리키는 이름. 최대 30자(LOG-107 자료 이름) |
| 글자 수 | characterCount | 원문의 글자를 모두 더한 값. 공백은 세고 줄바꿈은 세지 않는다(LOG-410 글자 수) |
| 처리 상태 | processingStatus | 자료의 처리 단계. EXTRACTING → SPLITTING → DRAFT → CONFIRMED, 또는 FAILED. 나누기 방식이 NONE인 다시 나누기는 SPLITTING 대신 REFINING을 거친다 |
| 실패 이유 | failureReason | 글 뽑기나 회차 나누기가 실패한 까닭. TOO_SHORT, TOO_LONG, ENCODING_FAILED, SCANNED_PDF, ENCRYPTED_PDF, EXTRACTION_FAILED, CONTENT_TOO_LARGE, SPLIT_FAILED |
| 나누기 방식 | splitMethod | 회차를 나눌 때 고르는 방법. AUTO(AI로 나누기), NONE(나누지 않기). 자료는 저장하지 않는다 |
| 마지막 나누기 성공 여부 | isSplitSucceeded | 처리 상태와 실패 이유로 정하는 값. 자료는 저장하지 않는다. EXTRACTING, SPLITTING, REFINING이면 없다. 실패 이유가 없는 DRAFT와 CONFIRMED면 참이다. FAILED와 실패 이유가 있는 DRAFT면 거짓이다 |
| 실패한 파일 이름 | failedFileName | 원본 파일 중 글 뽑기 실패로 표시한 파일의 이름. 자료는 저장하지 않는다. 처리 상태가 FAILED가 아니거나 표시한 원본 파일이 없으면 없다 |
| 목록에 오는 처리 상태 | LISTED | 1사이클의 내 자료 목록에 오는 처리 상태. SPLITTING, REFINING, DRAFT, CONFIRMED다. EXTRACTING은 오지 않는다(HOM-12). 실패 이유가 SPLIT_FAILED인 FAILED 자료도 목록에 온다(HOM-06) |
| 최근 학습 시각 | lastStudiedAt | 마지막으로 문장을 마친 시각. 홈 정렬에 쓴다 |
| 자료 카드 | MaterialCard | 내 자료 화면의 자료 하나. 자료와 회차 수와 학습을 시작했는지를 갖고, 확정한 자료는 회차 글자 수의 합도 갖는다. 회차 수는 확정한 자료는 확정한 회차의 수이고 초안인 자료는 초안의 회차 수다(HOM-03 자료 카드). 확정한 자료의 버튼은 학습을 시작했으면 이어서 하기, 시작하지 않았으면 시작하기다(LOG-907 버튼 이름) |
| 보관 기간 | retention | 삭제 상태가 된 자료의 행을 DB에 두는 기간 |
| 정리 | purge | 삭제 상태로 보관 기간이 지난 자료와 그 자료에 딸린 행을 DB에서 지우는 일 |

## 애그리거트
### 자료 (`Material`, 루트: 자료)
#### 속성
- 회원 id (`memberId`): 올린 회원을 가리키는 식별자
- 이름 (`title`): 자료를 가리키는 이름
- 입력 방식 (`inputType`): `FILE`, `TEXT`
- 처리 상태 (`processingStatus`): `EXTRACTING` → `SPLITTING` → `DRAFT` → `CONFIRMED`, 또는 `FAILED`. 나누기 방식이 NONE인 다시 나누기는 `SPLITTING` 대신 `REFINING`(정제하는 중)을 거친다(2026-12-10 사용자 결정). 파일의 형식, 용량, 개수 문제는 요청의 응답으로 바로 알린다. 글 뽑기나 회차 나누기가 실패해 초안이 없는 자료는 `FAILED`로 남긴다
- 실패 이유 (`failureReason`): 글 뽑기나 회차 나누기가 실패한 까닭. `TOO_SHORT`, `TOO_LONG`, `ENCODING_FAILED`, `SCANNED_PDF`, `ENCRYPTED_PDF`, `EXTRACTION_FAILED`, `CONTENT_TOO_LARGE`, `SPLIT_FAILED`(R-MAT-7)
- 원본 파일 목록 (`sourceFiles`): 자료에 속한 원본 파일의 정보
- 글자 수 (`characterCount`): 원문의 글자 합(LOG-410 글자 수). 글 뽑기를 마치기 전에는 0이다(2026-12-08 사용자 결정)
- 최근 학습 시각 (`lastStudiedAt`): 마지막으로 문장을 마친 시각
- 자료 본문 (`MaterialContent`): 자료의 엔티티. 원문과 초안을 갖는다. 자료 본문이 자료를 id로 가리킨다. 글 뽑기를 마치기 전에는 없다

#### 행위
- 올리기 (`upload`): 파일로 자료를 만든다. R-MAT-1, R-MAT-2
- 붙여넣기 (`paste`): 붙여넣은 글로 자료를 만든다. 입력 방식은 `TEXT`이고 원본 파일이 없다. 만든 자료는 같은 요청에서 붙여넣은 글로 글 뽑기를 마친다(LOG-105 붙여넣기). R-MAT-1, R-MAT-2, R-MAT-3
- 이름 바꾸기 (`rename`): 처리 중이 아닌 자료의 이름을 바꾼다. R-MAT-1, R-MAT-11
- 글 뽑기 마치기 (`completeExtraction`): 원문으로 자료 본문을 만들고, 글자 수를 갖고, 처리 상태를 `SPLITTING`으로 바꾼다. R-MAT-3, R-MAT-6, R-MAT-8
- 글 뽑기 실패 (`failExtraction`): 처리 상태를 `FAILED`로 바꾸고 실패 이유를 갖는다. R-MAT-6, R-MAT-7
- 파일 탓 글 뽑기 실패 (`failExtractionOnFile`): 글 뽑기 실패와 같고, 실패한 순번의 원본 파일을 글 뽑기 실패로 표시한다. R-MAT-6, R-MAT-7, R-MAT-9
- 회차 나누기 마치기 (`completeSplitting`): 자료 본문의 초안을 받은 값으로 바꾸고 처리 상태를 `DRAFT`로 바꾼다. 처리 상태가 `SPLITTING`이나 `REFINING`이 아니면 아무것도 바꾸지 않는다. R-MAT-6
- 회차 나누기 실패 (`failSplitting`): 앞의 초안이 없는 자료는 처리 상태를 `FAILED`로 바꾼다. 앞의 초안이 있는 자료는 처리 상태를 `DRAFT`로 바꾸고 초안은 그대로 둔다. 실패 이유는 `SPLIT_FAILED`다. 처리 상태가 `SPLITTING`이나 `REFINING`이 아니면 아무것도 바꾸지 않는다. R-MAT-6, R-MAT-7
- 다시 나누기 (`resplit`): 처리 상태를 `SPLITTING`으로 바꾸고 실패 이유를 없앤다. R-MAT-6, R-MAT-7, R-MAT-10
- 정제 시작 (`refine`): 나누기 방식이 NONE인 다시 나누기다. 처리 상태를 `REFINING`으로 바꾸고 실패 이유를 없앤다. R-MAT-6, R-MAT-7, R-MAT-10
- 확정 (`confirm`): 처리 상태를 `CONFIRMED`로 바꾸고 실패 이유를 없앤다. 초안은 남는다. R-MAT-6, R-MAT-7
- 지우기 (`delete`): 자료를 삭제 상태로 바꾸고 지운 시각을 갖는다. 자료 본문도 같은 시각으로 삭제 상태가 된다. 처리 상태와 관계없이 지우고, 처리 상태와 실패 이유는 그대로다(HOM-05 삭제, 2026-12-11 사용자 결정)

#### 규칙
- R-MAT-1: 자료의 이름은 1자 이상 30자 이하다(LOG-107 자료 이름)
- R-MAT-2: 입력 방식이 `FILE`인 자료의 원본 파일은 1개 이상 10개 이하다(LOG-103 파일 개수). 입력 방식이 `TEXT`인 자료는 원본 파일이 없다(팀 DB 문서)
- R-MAT-3: 글 뽑기를 마친 자료의 글자 수는 30자 이상 100,000자 이하다(LOG-411 분량, UPL-15 분량). 붙여넣은 글이 이 범위 밖이면 자료를 만들지 않는다(2026-12-09 사용자 결정)
- R-MAT-6: 처리 상태는 `EXTRACTING`에서 `SPLITTING`이나 `FAILED`로, `SPLITTING`이나 `REFINING`에서 `DRAFT`나 `FAILED`로, `DRAFT`나 `FAILED`에서 `SPLITTING`이나 `REFINING`으로, `DRAFT`에서 `CONFIRMED`로만 바뀐다(SEC-03 확정, SEC-07 AI 제목 실패, `REFINING`은 2026-12-10 사용자 결정)
- R-MAT-7: 처리 상태가 `FAILED`인 자료와, 다시 나누기가 실패한 `DRAFT`인 자료만 실패 이유를 갖는다. 다시 나누기가 실패한 `DRAFT`의 실패 이유는 `SPLIT_FAILED`다
- R-MAT-8: 자료 하나에 자료 본문은 하나다(팀 DB 문서)
- R-MAT-9: 처리 상태가 `FAILED`이고 실패 이유가 `ENCODING_FAILED`, `SCANNED_PDF`, `ENCRYPTED_PDF`, `CONTENT_TOO_LARGE` 중 하나이거나, 파일이 열리지 않거나(손상, 암호), 열리지만 쪽의 내용이 손상돼 읽지 못하거나, 글자가 깨져(LOG-207 깨진 글자) 실패 이유가 `EXTRACTION_FAILED`인 자료만 글 뽑기 실패로 표시한 원본 파일을 갖는다. 그 원본 파일은 하나다(LOG-208 실패, 2026-12-10 사용자 결정)
- R-MAT-10: 다시 나누는 자료는 처리 상태가 `DRAFT`이거나, 처리 상태가 `FAILED`이고 실패 이유가 `SPLIT_FAILED`다. 다른 자료는 원문이 없거나, 나누거나 정제하는 중이거나, 확정한 자료다(SEC-04 회차 조정 화면, SEC-17 처음 나누기)
- R-MAT-11: 처리 상태가 `EXTRACTING`, `SPLITTING`, `REFINING`인 자료는 이름을 바꾸지 못한다. 서버가 그 자료의 글을 뽑거나 회차를 나누는 중이다(2026-12-11 사용자 결정)
- R-MAT-12: 삭제 상태이고 지운 시각이 지금 시각에서 보관 기간을 뺀 시각과 같거나 그보다 이른 자료만 정리한다. 삭제 상태가 아닌 자료는 정리하지 않는다. 처리 상태와 실패 이유는 보지 않는다(2026-12-11 사용자 결정)

### 원본 파일 (`SourceFile`, 값 객체)
#### 속성
- 순번 (`seq`): 파일의 순서. 자연 정렬(LOG-104 파일 순서)
- 파일 이름 (`name`): 올린 파일의 이름
- 파일 형식 (`type`): `TXT`, `MD`, `DOCX`, `PDF`
- 글 뽑기 실패 (`failed`): 이 파일에서 글 뽑기가 실패했는지. 파일 문제로 글 뽑기가 실패한 파일만 참이다(R-MAT-9)

### 자료 본문 (`MaterialContent`, 자료의 엔티티)
자료 본문은 자료 애그리거트의 엔티티다. 자료 본문은 자료를 id로 가리킨다. 서버는 자료 본문을 자료와 따로 읽는다. 원문과 초안이 커서, 자료 목록을 읽을 때 함께 읽지 않기 위해서다.

#### 속성
- 자료 id (`materialId`): 본문의 자료를 가리키는 식별자
- 원문 (`content`): 파일별 글의 목록
- 초안 (`draft`): 회차 나누기의 결과(`docs/domain/section.md`). 초안의 회차는 제목, 키워드 목록, 글을 갖는다. 회차 나누기에 성공하기 전에는 없다

## 불변식
| 번호 | 내용 |
|---|---|
| R-MAT-1 | 자료의 이름은 앞뒤 공백을 지운 뒤 1자 이상 30자 이하다(LOG-107 자료 이름, 앞뒤 공백은 2026-12-09 사용자 결정) |
| R-MAT-2 | 입력 방식이 FILE인 자료의 원본 파일은 1개 이상 10개 이하다(LOG-103 파일 개수). 입력 방식이 TEXT인 자료는 원본 파일이 없다(팀 DB 문서) |
| R-MAT-3 | 글 뽑기를 마친 자료의 글자 수는 30자 이상 100,000자 이하다(LOG-411 분량, UPL-15 분량). 붙여넣은 글이 이 범위 밖이면 자료를 만들지 않는다(2026-12-09 사용자 결정) |
| R-MAT-6 | 처리 상태는 EXTRACTING에서 SPLITTING이나 FAILED로, SPLITTING이나 REFINING에서 DRAFT나 FAILED로, DRAFT나 FAILED에서 SPLITTING이나 REFINING으로, DRAFT에서 CONFIRMED로만 바뀐다(SEC-03 확정, SEC-07 AI 제목 실패, REFINING은 2026-12-10 사용자 결정) |
| R-MAT-7 | 처리 상태가 FAILED인 자료와, 다시 나누기가 실패한 DRAFT인 자료만 실패 이유를 갖는다. 다시 나누기가 실패한 DRAFT의 실패 이유는 SPLIT_FAILED다 |
| R-MAT-8 | 자료 하나에 자료 본문은 하나다(팀 DB 문서) |
| R-MAT-9 | 처리 상태가 FAILED이고 실패 이유가 ENCODING_FAILED, SCANNED_PDF, ENCRYPTED_PDF, CONTENT_TOO_LARGE 중 하나이거나, 파일이 열리지 않거나(손상, 암호), 열리지만 쪽의 내용이 손상돼 읽지 못하거나, 글자가 깨져(LOG-207 깨진 글자) 실패 이유가 EXTRACTION_FAILED인 자료만 글 뽑기 실패로 표시한 원본 파일을 갖는다. 그 원본 파일은 하나다(LOG-208 실패, 2026-12-10 사용자 결정) |
| R-MAT-10 | 다시 나누는 자료는 처리 상태가 DRAFT이거나, 처리 상태가 FAILED이고 실패 이유가 SPLIT_FAILED다. 다른 자료는 원문이 없거나, 나누거나 정제하는 중이거나, 확정한 자료다(SEC-04 회차 조정 화면, SEC-17 처음 나누기) |
| R-MAT-11 | 처리 상태가 EXTRACTING, SPLITTING, REFINING인 자료는 이름을 바꾸지 못한다. 서버가 그 자료의 글을 뽑거나 회차를 나누는 중이다(2026-12-11 사용자 결정) |
| R-MAT-12 | 삭제 상태이고 지운 시각이 지금 시각에서 보관 기간을 뺀 시각과 같거나 그보다 이른 자료만 정리한다. 삭제 상태가 아닌 자료는 정리하지 않는다. 처리 상태와 실패 이유는 보지 않는다(2026-12-11 사용자 결정) |

### 파일별 글 (`FileText`, 값 객체)
#### 속성
- 원본 파일 순번 (`fileSeq`): 이 글을 뽑은 원본 파일의 순번. 붙여넣은 글이면 없다
- 텍스트 (`text`): 정리한 글

## 관계
- 자료는 회원을 id로 가리킨다. 회원 도메인은 자료를 참조하지 않는다.
- 회원이 탈퇴하면, 회원 도메인은 이벤트를 낸다. 자료 도메인은 그 이벤트를 받아 그 회원의 자료를 지운다(ADR-0008).
- 회원이 자료를 지우면, 자료 도메인은 자료와 자료 본문을 삭제 상태로 바꾸고 이벤트를 낸다. 이벤트는 자료의 식별자와 지운 시각을 담는다(ADR-0008, HOM-05 삭제).
- 자료 도메인은 자료를 지울 때 행을 지우지 않는다(ADR-0008, 2026-12-11 사용자 결정).
- 서버는 매일 자정(KST)에 정리할 자료를 찾는다(R-MAT-12). 자료 도메인은 정리할 자료의 식별자 목록으로 정리 이벤트를 내고, 같은 트랜잭션에서 그 자료와 자료 본문의 행을 지운다. 정리할 자료가 없으면 이벤트를 내지 않는다(ADR-0008, 2026-12-11 사용자 결정).
- 회차 도메인은 자료를 참조한다. 자료 도메인은 회차를 참조하지 않는다. 회차 도메인과 닿는 곳은 `docs/domain/section.md`의 "관계"에 있다.

## 정하지 않은 것
- 글 뽑기의 세부 로직(인코딩 판별, 스캔 PDF 판별, 정리, 제목 알아보기)은 도메인 행위가 아니라 구현 계층의 책임이다. 세부 규칙은 위키의 LOG-201~412에 있다.
- 보관 기간의 값은 정하지 않았다. PM이 정한다(PR #180). 정하기 전에는 임시값 30일로 구현한다(2026-12-11 사용자 결정).
