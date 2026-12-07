# Spec: 회차 도메인 설계와 API 계약 초안

- 상태: 승인
- 관련: `docs/domain/section.md`, `docs/domain/material.md`, `docs/architecture.md`, `docs/api/openapi.yml`, ADR-0008, ADR-0011, SEC 회차 구분, LOG 회차 나누기

## 목표
회차의 도메인 문서를 쓰고 아키텍처에 회차 도메인을 더한다. 자료 도메인과 닿는 곳을 정한다. 프론트와 병렬로 개발하도록 에픽 #79 범위의 API 계약 초안을 고친다.

## 범위
- 할 것:
  - `docs/domain/section.md`: 개념, 용어, 애그리거트, 불변식, 관계
  - `docs/architecture.md`: 회차 도메인 추가, `section` → `material` 참조 방향, AI 연동
  - `docs/adr/0011-회차-경계를-ai로-나누기.md`: 회차 경계를 AI로 나누는 결정과 이유
  - `docs/domain/material.md`: 회차 도메인이 부르는 처리 상태의 행위, 마지막 나누기 성공 여부, 실패 이유, 불변식 R-MAT-6과 R-MAT-7
  - `docs/api/openapi.yml`: 회차 나누기, 회차 목록과 나누는 상태 조회, 다시 나누기, 확정. 자료 업로드(`POST /materials`)는 회차 나누기(`POST /sections/splits`)로 바꾼다
  - 회차의 영어 이름을 `session`에서 `section`으로 바꾸기: 계약 전체, `.claude/rules/api-design.md`와 `.claude/rules/conventions.md`의 예시
- 안 할 것:
  - 코드 구현. 구현은 에픽 #79의 구현 티켓이 한다
  - 테이블 설계. 처음 필요한 구현 티켓의 spec이 정한다
  - AI에 보내는 지시, AI의 응답 형식, 알맞은 범위를 벗어난 회차의 처리, AI의 요청이 실패했을 때 다시 요청하는 방법. 회차 나누기를 구현하는 티켓의 spec이 정한다
  - 회차 조정의 도메인과 계약. 에픽 #80이 정한다. 계약에는 조정 API를 두지 않는다
  - 글 뽑기의 세부 로직과 파일 일부만 실패했을 때의 처리. 구현 티켓이 정한다
  - PDF 자료의 쪽 범위와 글 뽑기의 진행(읽은 쪽 수). PDF 글 뽑기(#56)가 문단의 쪽을 정한 뒤에 정한다. 계약에는 쪽 범위를 두지 않는다
  - 나누는 중에 읽은 쪽 수와 찾은 회차 수를 보여 주는 일. 화면은 처리 상태로 단계만 보여 준다
  - 글 뽑기와 회차 나누기를 요청과 따로 처리하는 방법. #82의 spec이 정한다
  - 확정 이벤트를 받아 문장과 빈칸을 만드는 일. 필사 도메인을 정할 때 정한다
  - 위키의 정책(SEC 회차 구분, LOG 회차 나누기)을 고치는 일
  - 다시 나누기와 확정의 요청이 동시에 오는 경우(#86)와 처리가 멈춰 EXTRACTING이나 SPLITTING에 남는 경우(#82)
  - 다시 나누기가 실패한 자료의 나누기 방식을 앞의 값으로 되돌리는 일. 나누기 방식은 마지막으로 고른 값이다
  - 다시 나누기의 실패를 알리는 화면의 문구. 디자인 확인이 필요하다
- 먼저 필요: 없음

## 수용 기준
| 번호 | 상황 | 결과 |
|---|---|---|
| AC-1 | [문서] `docs/domain/section.md`를 읽는다 | 회차, 글, 키워드, 목표 분량, 회차 나누기, 결과 검사, 초안, 확정의 개념과 용어가 정의되어 있다. AUTO이면 AI가 원문을 회차로 나누고, NONE은 AI를 부르지 않고, 회차가 글을 복사해 갖는다고 적혀 있다 |
| AC-2 | [문서] `docs/domain/section.md`를 읽는다 | 회차 애그리거트의 속성과 행위, 불변식 R-SECTION-1~7이 정의되어 있다 |
| AC-3 | [문서] `docs/architecture.md`를 읽는다 | 회차 도메인이 도메인 목록에 있고, `section` → `material` 참조 방향이 정의되어 있다 |
| AC-4 | [문서] `docs/domain/section.md`의 "관계"를 읽는다 | 원문을 읽는 방법, 처리 상태를 바꾸는 주체, 자료를 지울 때 회차를 지우는 방법, 회차 나누기를 시작하는 방법, 확정을 알리는 방법이 정의되어 있다 |
| AC-5 | [문서] `docs/domain/material.md`를 읽는다 | 처리 상태를 바꾸는 행위 7개, 마지막 나누기 성공 여부, 실패 이유, 처리 상태가 바뀌는 순서(R-MAT-6)가 정의되어 있다 |
| AC-6 | [문서] `docs/api/openapi.yml`의 `GET /materials/{materialId}/sections`를 읽는다 | 처리 상태마다 돌려주는 회차, 자료 요약(전체 회차 수, 총 분량, 예상 학습 시간), 회차 카드의 항목(순서, 제목, 키워드, 글자 수, 예상 시간), `isSplitSucceeded`(EXTRACTING과 SPLITTING이면 `null`), `failureReason`, `failedFileName`가 정의되어 있다. 돌려주는 회차가 없으면 자료 요약의 세 값은 0이다 |
| AC-7 | [문서] `docs/api/openapi.yml`의 `POST /materials/{materialId}/splits`를 읽는다 | 나누기 방식을 받아 202로 응답하고, 처리 상태가 DRAFT나 FAILED가 아니거나 원문이 없는 자료이면 409 `MATERIAL_NOT_SPLITTABLE`로 거절한다 |
| AC-8 | [문서] `docs/api/openapi.yml`의 `POST /materials/{materialId}/confirmation`을 읽는다 | 처리 상태가 DRAFT인 자료를 확정하고, DRAFT가 아니면 409 `MATERIAL_NOT_DRAFT`로 거절한다 |
| AC-9 | [문서] `docs/api/openapi.yml`의 위 세 경로를 읽는다 | 자료가 없거나 다른 회원의 자료이면 404 `DEFAULT_NOT_FOUND`로 응답한다 |
| AC-10 | [문서] `docs/api/openapi.yml`, `docs/architecture.md`, `docs/domain/`, `.claude/rules/`에서 `session`을 대소문자 구분 없이 찾는다 | 찾은 것이 없다 |
| AC-11 | [문서] `docs/api/openapi.yml`의 `POST /materials/{materialId}/splits`와 `docs/domain/section.md`를 읽는다 | 새 회차 목록은 결과 검사를 통과한 때에만 앞의 목록을 바꾼다. 실패하고 앞의 목록이 있으면 DRAFT와 `isSplitSucceeded` false, 없으면 FAILED다 |
| AC-12 | [문서] `docs/adr/0011-회차-경계를-ai로-나누기.md`를 읽는다 | AUTO의 회차 경계를 AI API로 정하는 결정, 빨리 구현한다는 이유, 비용이 부담이 되면 규칙 나누기로 전환한다는 것이 적혀 있다 |
| AC-13 | [문서] `docs/api/openapi.yml`을 읽는다 | 나누기 방식은 AUTO와 NONE이고, 회차 나누기 요청에 `splitMethod`가 없다. 나누는 중 화면의 단계는 처리 상태 EXTRACTING과 SPLITTING으로 보여 준다 |
| AC-14 | [문서] `docs/api/openapi.yml`의 `POST /sections/splits`를 읽는다 | 파일이나 글을 받아 202로 `materialId`와 처리 상태를 응답한다. 자료 업로드 경로(`POST /materials`)는 없다 |

## API
계약은 `docs/api/openapi.yml`의 아래 네 경로다.
- `POST /sections/splits`: 회차 나누기. 파일이나 글을 받는다.
- `GET /materials/{materialId}/sections`: 회차 목록과 회차 나누는 상태 조회. 상태 조회와 목록 조회는 한 경로다.
- `POST /materials/{materialId}/splits`: 다시 나누기
- `POST /materials/{materialId}/confirmation`: 확정

## 데이터 변경
없음.

## 검토 중 정책
AI가 원문을 회차로 나눈다(ADR-0011). 이 결정과 어긋나는 정책은 "따르지 않는다"로 적었다.

| 번호와 이름 | 이 spec이 따르는 내용 |
|---|---|
| SEC-01 | 따르지 않는다. 확정 목록의 정책이고 문구 수정이 검토 요청 중이다. AI가 경계를 정한다 |
| SEC-03 확정 | 회원이 확정해야 필사를 시작한다. 처리 상태 DRAFT → CONFIRMED |
| SEC-07 AI 제목 실패 | 결과 검사에 걸린 자료는 다시 나누거나 나누지 않고 시작한다. AI가 실패한 자료를 번호 제목으로 보여 주는 내용은 따르지 않는다. AI의 회차 나누기가 실패하고 앞의 회차 목록이 없으면 처리 상태는 FAILED다 |
| SEC-09 AI의 범위 | 따르지 않는다. AI가 경계를 정하고 제목과 키워드를 붙인다 |
| SEC-11 문단 단위 | 따르지 않는다. AI가 정하는 경계가 문단의 사이여야 하는지는 정하지 않았다 |
| SEC-12 | 따르지 않는다. AI가 모든 회차의 제목을 붙인다 |
| SEC-13 예상 시간 | 회차 카드와 자료 요약의 `estimatedMinutes` |
| SEC-16 회차 분량 | AI가 나누는 회차의 목표 분량 1,200자와 알맞은 범위 600자 이상 1,800자 이하만 따른다. 제목과 분량의 규칙으로 나누는 내용은 따르지 않는다 |
| SEC-17 나누는 방법 | 다시 나누기 요청의 `splitMethod`(AUTO, NONE). 처음 나눌 때 나누는 방법을 고르는 것과 파일마다 1회차는 따르지 않는다 |
| SEC-19 회차 확인 화면 | 회차 카드의 항목(순서, 제목, 키워드, 예상 시간) |
| SEC-21 | 따르지 않는다. 서버는 규칙으로 경계를 정하지 않는다 |
| SEC-22 키워드 | 불변식 R-SECTION-6의 키워드 3개 제한 |
| LOG-202 | 실패 이유 `ENCODING_FAILED` |
| LOG-206 스캔 PDF | 실패 이유 `SCANNED_PDF`, `ENCRYPTED_PDF` |
| LOG-208 실패 | 실패 이유 `EXTRACTION_FAILED`. 다시 시도와 시간 제한은 구현 티켓이 정한다 |
| LOG-411 분량 | 실패 이유 `TOO_SHORT`, `TOO_LONG` |
| LOG-410 글자 수 | 회차의 글자 수를 세는 법 |
| LOG-501 목표 분량 | AI가 나누는 회차의 목표 분량 1,200자와 알맞은 범위 600자 이상 1,800자 이하 |
| LOG-503~505 나누는 순서와 분량으로 나누기 | 따르지 않는다. 서버는 규칙으로 경계를 정하지 않는다 |
| LOG-502 나누는 방법 | 다시 나누기 요청의 `splitMethod`. AUTO는 AI가 나눈다. NONE은 AI를 부르지 않는다. 파일마다 1회차는 따르지 않는다. 1,800자 이하의 AUTO를 1회차로 만드는지는 정하지 않았다 |
| LOG-506 제목 순서 | 따르지 않는다. AI가 모든 회차의 제목을 붙인다. 회차는 제목 출처를 갖지 않는다 |
| LOG-507 AI 제목·키워드 요청 | 불변식 R-SECTION-5(AI 제목 1~30자), R-SECTION-6(키워드 1~12자, 회차의 글에 있는 낱말)의 숫자만 따른다. 나누는 중에 회차를 먼저 돌려주는 내용은 따르지 않는다 |
| LOG-508 결과 검사 | 불변식 R-SECTION-2, R-SECTION-3, R-SECTION-4. 문단 대신 회차의 글과 원문을 견준다. 앞의 회차 목록이 없으면 처리 상태 FAILED |
| LOG-510 확정 | 확정을 이벤트로 알린다 |
| LOG-1102 회차 예상 시간 | `estimatedMinutes`의 계산식 |
| LOG-1104 보여 주는 꼴 | `estimatedMinutes`의 반올림 |
| HOM-05 삭제 | 자료를 지우면 그 자료의 회차를 지운다 |

## 정해야 할 것
없음.
