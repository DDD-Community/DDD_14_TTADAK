# Spec: 회차 도메인 설계와 API 계약 초안

- 상태: 승인
- 관련: `docs/domain/section.md`, `docs/domain/material.md`, `docs/architecture.md`, `docs/api/openapi.yml`, ADR-0008, ADR-0011, SEC 회차 구분, LOG 회차 나누기

## 목표
회차의 도메인 문서를 쓰고 아키텍처에 회차 도메인을 더한다. 자료 도메인과 닿는 곳을 정한다. 프론트와 병렬로 개발하도록 에픽 #79 범위의 API 계약 초안을 고친다.

## 범위
- 할 것:
  - `docs/domain/section.md`: 개념, 용어, 애그리거트(회차), 불변식, 관계
  - `docs/architecture.md`: 회차 도메인 추가, `section` → `material` 참조 방향, AI 연동
  - `docs/adr/0011-회차-경계를-ai로-나누기.md`: 회차 경계를 AI로 나누는 결정과 이유
  - `docs/domain/material.md`: 초안, 처리 상태를 바꾸는 행위, 마지막 나누기 성공 여부, 실패 이유, 불변식 R-MAT-6과 R-MAT-7
  - `docs/api/openapi.yml`: 자료 업로드, 처리 상태 조회, 초안 조회, 다시 나누기, 확정, 회차 목록 조회. 경로마다 화면이 부르는 때를 적는다. 자료 상세 조회(`GET /materials/{materialId}`)는 지운다
  - `docs/api/openapi.yml`의 내 자료 목록 조회(`GET /materials`): 응답과 정렬을 내 자료 화면에 맞춘다
  - `docs/api/openapi.yml`의 필사 API 초안(`/attempts`)을 지운다. 필사 도메인을 정할 때 다시 쓴다
  - 회차의 영어 이름을 `session`에서 `section`으로 바꾸기: 계약 전체, `.claude/rules/api-design.md`와 `.claude/rules/conventions.md`의 예시
- 안 할 것:
  - 코드 구현. 구현은 에픽 #79의 구현 티켓이 한다
  - 테이블 설계. 초안을 보관하는 테이블도 여기에 든다. 처음 필요한 구현 티켓의 spec이 정한다
  - AI에 보내는 지시, AI의 응답 형식, 알맞은 범위를 벗어난 초안의 회차의 처리, AI의 요청이 실패했을 때 다시 요청하는 방법. 회차 나누기를 구현하는 티켓의 spec이 정한다
  - 조정하는 중의 값을 서버에 저장하는 일. 회원은 화면에서 조정하고 서버는 확정 요청으로 조정한 목록만 받는다. 계약에는 조정 API를 두지 않는다
  - 회차 하나만 다시 나누는 조정과 필사 포함 여부(SEC-14 조정할 수 있는 것)
  - 확정한 뒤에 회차를 고치는 일(SEC-15). 회차는 만든 뒤에 바뀌지 않는다(R-SECTION-9)
  - 회차 카드의 단계(따라쓰기, 빈칸, 백지)의 상태, 자료 카드의 완료한 회차 수와 버튼 상태를 필사 기록에서 구하는 방법. 필사 도메인을 정할 때 정한다. 계약에는 응답의 모양만 둔다
  - 내 자료 화면에서 처리 상태가 DRAFT인 자료의 카드에 보여 줄 것. 화면 확인이 필요하다
  - 글 뽑기의 세부 로직과 파일 일부만 실패했을 때의 처리. 구현 티켓이 정한다
  - PDF 자료의 쪽 범위와 글 뽑기의 진행(읽은 쪽 수). PDF 글 뽑기(#56)가 문단의 쪽을 정한 뒤에 정한다. 계약에는 쪽 범위를 두지 않는다
  - 나누는 중에 읽은 쪽 수와 찾은 회차 수를 보여 주는 일. 화면은 처리 상태로 단계만 보여 준다
  - 글 뽑기와 회차 나누기를 요청과 따로 처리하는 방법. #82의 spec이 정한다
  - 확정 이벤트를 받아 문장과 빈칸을 만드는 일. 필사 도메인을 정할 때 정한다
  - 위키의 정책(SEC 회차 구분, LOG 회차 나누기)을 고치는 일
  - 다시 나누기와 확정의 요청이 동시에 오는 경우(#86)와 처리가 멈춰 EXTRACTING이나 SPLITTING에 남는 경우(#82)
  - 원문을 문단 목록으로 둘지 파일마다의 글로 둘지 정하는 일. 자료 도메인을 맡은 사람과 정한다
  - 다시 나누기의 실패를 알리는 화면의 문구. 디자인 확인이 필요하다
- 먼저 필요: 없음

## 수용 기준
| 번호 | 상황 | 결과 |
|---|---|---|
| AC-1 | [문서] `docs/domain/section.md`를 읽는다 | 회차, 초안, 글, 키워드, 목표 분량, 회차 나누기, 결과 검사, 조정, 확정의 개념과 용어가 정의되어 있다. AUTO이면 AI가 원문을 나눠 초안을 만들고, NONE은 AI를 부르지 않고, 초안이 글을 복사해 갖고, 초안은 자료가 갖고, 서버가 회원이 확정한 목록으로 회차를 만든다고 적혀 있다 |
| AC-2 | [문서] `docs/domain/section.md`를 읽는다 | 회차 애그리거트의 속성과 행위, 불변식 R-SECTION-1~9가 정의되어 있다. 초안은 회차 도메인의 애그리거트가 아니라고 적혀 있다 |
| AC-3 | [문서] `docs/architecture.md`를 읽는다 | 회차 도메인이 도메인 목록에 있고, `section` → `material` 참조 방향이 정의되어 있다 |
| AC-4 | [문서] `docs/domain/section.md`의 "관계"를 읽는다 | 원문을 읽는 방법, 초안을 저장하는 곳, 처리 상태를 바꾸는 주체, 자료를 지울 때 초안과 회차를 지우는 방법, 회차 나누기를 시작하는 방법, 조정한 목록을 받는 방법, 확정한 뒤에 초안이 남는 것, 확정을 알리는 방법, 확정과 같은 트랜잭션에서 문장을 만드는 것이 정의되어 있다 |
| AC-5 | [문서] `docs/domain/material.md`를 읽는다 | 자료의 속성에 초안이 있고, 처리 상태를 바꾸는 행위 7개, 실패 이유, 마지막 나누기 성공 여부를 처리 상태와 실패 이유로 정하는 방법, 처리 상태가 바뀌는 순서(R-MAT-6), 실패 이유를 갖는 자료(R-MAT-7)가 정의되어 있다 |
| AC-6 | [문서] `docs/api/openapi.yml`의 `GET /materials/{materialId}/sections`를 읽는다 | CONFIRMED인 자료의 회차, 자료 요약(전체 회차 수, 총 분량, 예상 학습 시간), 자료 이름, 회차 카드의 항목(`sectionId`, 순서, 제목, 키워드, 글자 수, 예상 시간, 단계마다의 상태)이 정의되어 있다. 단계의 상태는 따라쓰기, 빈칸, 백지마다 시작 전, 진행 중, 마침 중 하나다. CONFIRMED가 아니면 회차는 빈 배열이고 자료 요약의 세 값은 0이다. 응답에 글과 `status`, `isSplitSucceeded`, `failureReason`, `failedFileName`은 없다 |
| AC-7 | [문서] `docs/api/openapi.yml`의 `POST /materials/{materialId}/splits`를 읽는다 | 나누기 방식을 받아 202로 응답하고, 처리 상태가 DRAFT나 FAILED가 아니거나 원문이 없는 자료이면 409 `MATERIAL_NOT_SPLITTABLE`로 거절한다 |
| AC-8 | [문서] `docs/api/openapi.yml`의 `POST /materials/{materialId}/confirmation`을 읽는다 | 최종 회차 목록(회차마다 제목, 키워드, 글)을 받아 처리 상태가 DRAFT인 자료를 확정하고, DRAFT가 아니면 409 `MATERIAL_NOT_DRAFT`로 거절한다. 요청에 `sectionId`와 순서는 없고 배열의 순서가 회차의 순서다. 제목, 키워드, 글의 규칙(R-SECTION-3, R-SECTION-4, R-SECTION-5, R-SECTION-6, R-SECTION-8)을 어기면 400 `DEFAULT_VALIDATION_FAILED`로 거절한다 |
| AC-9 | [문서] `docs/api/openapi.yml`의 `/materials/{materialId}` 아래 다섯 경로(`status`, `draft`, `splits`, `confirmation`, `sections`)를 읽는다 | 자료가 없거나 다른 회원의 자료이면 404 `DEFAULT_NOT_FOUND`로 응답한다 |
| AC-10 | [문서] `docs/api/openapi.yml`, `docs/architecture.md`, `docs/domain/`, `.claude/rules/`에서 `session`을 대소문자 구분 없이 찾는다 | 찾은 것이 없다 |
| AC-11 | [문서] `docs/api/openapi.yml`의 `POST /materials/{materialId}/splits`와 `docs/domain/section.md`를 읽는다 | 새 초안은 결과 검사를 통과한 때에만 앞의 초안을 바꾼다. 실패하고 앞의 초안이 있으면 DRAFT와 `isSplitSucceeded` false, 없으면 FAILED다 |
| AC-12 | [문서] `docs/adr/0011-회차-경계를-ai로-나누기.md`를 읽는다 | AUTO의 회차 경계를 AI API로 정하는 결정, 빨리 구현한다는 이유, 비용이 부담이 되면 규칙 나누기로 전환한다는 것이 적혀 있다 |
| AC-13 | [문서] `docs/api/openapi.yml`을 읽는다 | 나누기 방식은 AUTO와 NONE이고, 자료 업로드 요청에 `splitMethod`가 없다. 나누는 중 화면의 단계는 처리 상태 EXTRACTING과 SPLITTING으로 보여 준다 |
| AC-14 | [문서] `docs/api/openapi.yml`의 `POST /materials`를 읽는다 | 파일이나 글을 받아 202로 `materialId`와 처리 상태를 응답한다. `POST /sections/splits` 경로는 없다 |
| AC-15 | [문서] `docs/api/openapi.yml`의 `GET /materials/{materialId}/status`를 읽는다 | `status`, `isSplitSucceeded`(EXTRACTING과 SPLITTING이면 `null`), `failureReason`, `failedFileName`만 돌려준다. 회차 확인 화면의 [전체 다시 나누기]가 실패해 앞의 초안이 남은 DRAFT를 가르려고 `isSplitSucceeded`를 둔다고 적혀 있다. 자료 상세 조회(`GET /materials/{materialId}`)는 없다 |
| AC-16 | [문서] `docs/api/openapi.yml`의 `GET /materials/{materialId}/draft`를 읽는다 | 처리 상태가 DRAFT인 자료의 초안을 돌려준다. 자료 이름, 자료 요약(전체 회차 수, 총 분량, 예상 학습 시간)과 회차마다 순서, 제목, 키워드, 글자 수, 예상 시간, 글이 있고 `sectionId`와 단계의 상태는 없다. DRAFT가 아니면 `data`는 `null`이다 |
| AC-17 | [문서] `docs/api/openapi.yml`의 아래 `API`의 여섯 경로의 설명을 읽는다 | 경로마다 화면이 부르는 때가 적혀 있다. 처리 상태 조회에는 되풀이해 부르는 주기와 멈추는 조건, 처리 상태마다 화면이 다음에 부를 경로가 적혀 있다 |
| AC-18 | [문서] `docs/api/openapi.yml`의 `GET /materials`를 읽는다 | 정렬(최근 학습 순, 최근 추가 순, 이름 순)을 받고 보내지 않으면 최근 학습 순이다. 자료마다 이름, 처리 상태, 회차 수, 총 분량, 완료한 회차 수, 버튼 상태(시작하기, 이어서 하기, 다시 하기), 최근 학습 시각, 넣은 시각을 돌려준다. 처리 상태가 CONFIRMED가 아닌 자료의 버튼 상태는 `null`이다 |
| AC-19 | [문서] `docs/api/openapi.yml`에서 `attempt`를 대소문자 구분 없이 찾는다 | 찾은 것이 없다 |

## API
계약은 `docs/api/openapi.yml`의 아래 여섯 경로다.
- `POST /materials`: 자료 업로드. 파일이나 글을 받는다. 서버가 이어서 회차를 나눈다.
- `GET /materials/{materialId}/status`: 처리 상태 조회. 처리 상태와 실패 항목만 돌려준다. 나누는 중 화면이 이 경로를 되풀이해 부른다.
- `GET /materials/{materialId}/draft`: 초안 조회. 회차 확인 화면이 조정할 초안을 글과 함께 받는다.
- `POST /materials/{materialId}/splits`: 다시 나누기
- `POST /materials/{materialId}/confirmation`: 확정. 회원이 조정한 최종 회차 목록을 받는다.
- `GET /materials/{materialId}/sections`: 회차 목록 조회. 확정한 회차와 합계를 돌려준다.

내 자료 목록 조회(`GET /materials`)는 응답과 정렬만 고친다.

자료 하나에 처리 상태와 초안은 하나씩이라서 `status`와 `draft`는 단수로 쓴다.

## 데이터 변경
없음.

## 검토 중 정책
AI가 원문을 회차로 나눈다(ADR-0011). 이 결정과 어긋나는 정책은 "따르지 않는다"로 적었다.

| 번호와 이름 | 이 spec이 따르는 내용 |
|---|---|
| SEC-01 | 따르지 않는다. 확정 목록의 정책이고 문구 수정이 검토 요청 중이다. AI가 경계를 정한다 |
| SEC-03 확정 | 회원이 확정해야 필사를 시작한다. 처리 상태 DRAFT → CONFIRMED |
| SEC-07 AI 제목 실패 | 결과 검사에 걸린 자료는 다시 나누거나 나누지 않고 시작한다. AI가 실패한 자료를 번호 제목으로 보여 주는 내용은 따르지 않는다. AI의 회차 나누기가 실패하고 앞의 초안이 없으면 처리 상태는 FAILED다 |
| SEC-09 AI의 범위 | 따르지 않는다. AI가 경계를 정하고 제목과 키워드를 붙인다 |
| SEC-11 문단 단위 | 따르지 않는다. AI가 정하는 경계가 문단의 사이여야 하는지는 정하지 않았다 |
| SEC-12 | 따르지 않는다. AI가 모든 회차의 제목을 붙인다 |
| SEC-13 예상 시간 | 회차 카드와 자료 요약의 `estimatedMinutes` |
| SEC-14 조정할 수 있는 것 | 순서 바꾸기, 제목 바꾸기, 합치기, 나누기, 빼기의 결과를 확정 요청의 최종 회차 목록으로 받는다. 전체 다시 나누기는 다시 나누기 요청이다. 회차 하나만 다시 나누기는 정하지 않았다 |
| SEC-15 확정 뒤 조정 | 따르지 않는다. 회차는 만든 뒤에 바뀌지 않는다 |
| SEC-16 회차 분량 | AI가 나누는 회차의 목표 분량 1,200자와 알맞은 범위 600자 이상 1,800자 이하만 따른다. 제목과 분량의 규칙으로 나누는 내용은 따르지 않는다 |
| SEC-17 나누는 방법 | 다시 나누기 요청의 `splitMethod`(AUTO, NONE). 처음 나눌 때 나누는 방법을 고르는 것과 파일마다 1회차는 따르지 않는다 |
| SEC-18 글 고치기 | 회원이 확정하기 전에 고친 글을 확정 요청으로 받는다. 고친 글이 회차의 글이 된다 |
| SEC-19 회차 확인 화면 | 회차 카드의 항목(순서, 제목, 키워드, 예상 시간) |
| SEC-04 조정 화면 | 회차 확인 화면의 [전체 다시 나누기]는 다시 나누기 요청(AUTO)이다. 카드마다의 [다시 나누기]는 정하지 않았다 |
| SEC-20 조정한 회차의 분량 | 회차가 2개 이상인 목록의 회차는 1,800자 이하다(R-SECTION-8). 600자 이상이어야 하는 것과, 정책이 정하지 않은 나누지 않은 자료를 회차가 1개이면 제한하지 않는 것으로 다루는 것은 2026-12-08 사용자 결정이다 |
| SEC-21 | 따르지 않는다. 서버는 규칙으로 경계를 정하지 않는다 |
| SEC-22 키워드 | 불변식 R-SECTION-6의 키워드 3개 제한만 따른다. 키워드 없이 보여 주는 내용은 따르지 않는다. 회차의 키워드는 1개 이상이다(2026-12-08 사용자 결정) |
| LOG-202 | 실패 이유 `ENCODING_FAILED` |
| LOG-206 스캔 PDF | 실패 이유 `SCANNED_PDF`, `ENCRYPTED_PDF` |
| LOG-208 실패 | 실패 이유 `EXTRACTION_FAILED`. 다시 시도와 시간 제한은 구현 티켓이 정한다 |
| LOG-411 분량 | 실패 이유 `TOO_SHORT`, `TOO_LONG` |
| LOG-410 글자 수 | 회차의 글자 수를 세는 법 |
| LOG-501 목표 분량 | AI가 나누는 회차의 목표 분량 1,200자와 알맞은 범위 600자 이상 1,800자 이하. 확정하는 회차의 글자 수 제한(R-SECTION-8) |
| LOG-503~505 나누는 순서와 분량으로 나누기 | 따르지 않는다. 서버는 규칙으로 경계를 정하지 않는다 |
| LOG-502 나누는 방법 | 다시 나누기 요청의 `splitMethod`. AUTO는 AI가 나눈다. NONE은 AI를 부르지 않는다. 파일마다 1회차는 따르지 않는다. 1,800자 이하의 AUTO를 1회차로 만드는지는 정하지 않았다 |
| LOG-506 제목 순서 | 따르지 않는다. AI가 모든 회차의 제목을 붙인다. 회차는 제목 출처를 갖지 않는다 |
| LOG-507 AI 제목·키워드 요청 | 불변식 R-SECTION-5(제목 1~30자), R-SECTION-6(키워드 1~12자, AI가 붙인 키워드는 회차의 글에 있는 낱말)의 숫자만 따른다. 나누는 중에 회차를 먼저 돌려주는 내용은 따르지 않는다 |
| LOG-508 결과 검사 | 불변식 R-SECTION-2, R-SECTION-3, R-SECTION-4. 문단 대신 초안의 회차의 글과 원문을 견준다. 앞의 초안이 없으면 처리 상태 FAILED |
| LOG-509 회차 조정 | 따르지 않는다. 서버는 조정마다 요청을 받지 않는다. 조정으로 새로 생긴 회차의 제목과 키워드는 AI가 아니라 회원이 넣는다(2026-12-08 사용자 결정) |
| LOG-510 확정 | 확정을 이벤트로 알린다 |
| LOG-1102 회차 예상 시간 | `estimatedMinutes`의 계산식 |
| LOG-1104 보여 주는 꼴 | `estimatedMinutes`의 반올림 |
| HOM-02 순서 | 최근 학습 순이 기본값이다. 정렬을 바꾸지 않는다는 내용은 따르지 않는다. 화면에 정렬 선택(최근 학습 순, 최근 추가 순, 이름 순)이 있다(2026-12-08 사용자 결정) |
| HOM-03 자료 카드 | 자료 카드의 항목(이름, 회차 수, 글자 수, 완료한 회차 수, 최근 학습 시각) |
| HOM-06 처리 중인 자료 | 나누는 중이거나 실패한 자료도 목록에 처리 상태와 함께 돌려준다 |
| LOG-905 | 완료한 회차는 백지 단계를 마친 회차다 |
| LOG-907 버튼 이름 | 버튼 상태 START, CONTINUE, RESTART |
| HOM-05 삭제 | 자료를 지우면 그 자료의 초안과 회차를 지운다 |

## 정해야 할 것
- 회원이 넣은 키워드가 그 회차의 글에 있는 낱말이어야 하는지. 팀에서 이야기한 뒤 정한다.
- [나누지 않고 시작] 뒤에 회차 확인 화면을 거치는지와, NONE으로 나눈 초안의 제목과 키워드. 팀에서 이야기한 뒤 정한다.
