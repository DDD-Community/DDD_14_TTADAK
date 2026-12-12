# Spec: 조정한 초안을 확정해 회차 만들기

- 상태: 승인
- 관련: `docs/domain/section.md`, `docs/domain/material.md`, ADR-0008, `docs/api/openapi.yml`의 `confirmMaterial`, SEC-03 확정, SEC-14 조정할 수 있는 것, SEC-18 글자 고치기, SEC-20 조정한 회차의 분량, SEC-22 키워드, LOG-509 회차 조정, LOG-510 확정

## 목표
회원이 회차 확인 화면의 [이대로 시작하기]로 조정한 회차 목록을 확정한다. 서버는 받은 목록을 검사하고, 보낸 순서대로 회차를 저장하고, 자료를 CONFIRMED로 바꾸고, 확정 이벤트를 낸다.

## 범위
- 할 것:
  - 확정 API(`POST /api/materials/{materialId}/confirmation`)
  - 받은 목록의 검사(R-SECTION-3, R-SECTION-4, R-SECTION-5, R-SECTION-6, R-SECTION-8, R-SECTION-12)
  - 회원이 넣은 키워드가 그 회차의 글에 그대로 있는지의 검사(2026-12-10 사용자 결정)
  - 회차 글자 수의 합이 100,000자 이하인지의 검사(2026-12-10 사용자 결정)
  - 회차 저장과 자료의 처리 상태 CONFIRMED
  - 확정 이벤트(자료의 식별자)를 확정과 같은 트랜잭션에서 내기
  - 같은 자료의 확정과 다시 나누기를 한 번에 하나씩 처리하기(2026-12-10 사용자 결정). 다시 나누기(#84)가 자료를 읽는 곳도 함께 바꾼다
  - API 계약의 설명을 이 spec에 맞추기
- 안 할 것:
  - 확정한 회차의 문장 만들기(LOG-601 회차를 확정할 때). 확정 이벤트를 받는 후속 티켓이 한다. 이 티켓만 병합된 동안에는 확정해도 문장이 없다
  - 빈칸 위치. 2사이클에 들어간다(2026-12-10 사용자 결정)
  - 확정한 글로 키워드를 다시 뽑는 일. 서버는 받은 키워드를 검사만 한다(2026-12-10 사용자 결정)
  - 받은 글을 원문과 견주는 일. 회원이 글을 고치고 회차를 빼므로 받은 글은 원문과 다르다(SEC-14, SEC-18)
  - 확정한 회차 목록의 조회. #93이 한다
  - 규칙을 어긴 곳이 여럿인 목록. 서버는 목록의 앞에서부터 처음 찾은 하나만 알린다
  - DRAFT가 아닌 자료에 규칙을 어긴 목록을 보내는 경우. 서버는 처리 상태를 먼저 보므로 409로 거절한다
  - 자료를 올려 확정까지 가는 여정의 E2E 테스트. 자료를 올리는 여정의 E2E 테스트가 아직 없다
  - 회차의 글을 문단으로 나눠 저장하는 일. 서버는 받은 글 전체를 한 덩어리로 저장한다
- 먼저 필요: #85(병합됨), #84(병합됨)

## 수용 기준
| 번호 | 상황 | 결과 |
|---|---|---|
| AC-1 | 회원이 DRAFT인 자기 자료(실패 이유가 있거나 없음)에 규칙을 지킨 목록을 확정한다 | 200과 자료의 id, 처리 상태 CONFIRMED, 저장한 회차 수로 응답한다. 회차가 보낸 순서대로 순서 1부터 저장되고, 회차마다 제목, 키워드, 글, 글자 수를 갖는다. 자료는 CONFIRMED이고 실패 이유가 없다. 자료의 초안은 그대로다 |
| AC-2 | 제목과 키워드의 앞뒤에 공백이 있다 | 앞뒤 공백을 지운 값으로 검사하고 저장한다. 글은 받은 그대로 저장한다 |
| AC-3 | 목록에 회차가 없다 | 400 `DEFAULT_VALIDATION_FAILED`, field는 `sections`다 (R-SECTION-3) |
| AC-4 | 회차의 제목이 공백뿐이거나, 31자이거나, 줄바꿈이 있다 | 400 `DEFAULT_VALIDATION_FAILED`, field는 `sections[i].title`이다. i는 0부터 센 회차의 자리다. 1자와 30자의 제목은 통과한다 (R-SECTION-4, R-SECTION-5) |
| AC-5 | 회차의 키워드가 0개이거나 4개다. 키워드 하나가 공백뿐이거나 13자다. 한 회차에 같은 키워드가 둘이다. 키워드가 그 회차의 글에 없다 | 400 `DEFAULT_VALIDATION_FAILED`, field는 `sections[i].keywords`다. 1개와 3개, 1자와 12자의 키워드는 통과한다 (R-SECTION-6) |
| AC-6 | 회차의 글이 공백뿐이다 | 400 `DEFAULT_VALIDATION_FAILED`, field는 `sections[i].content`다 (R-SECTION-4) |
| AC-7 | 회차가 2개 이상인 목록에서 한 회차의 글자 수가 599자이거나 1,801자다 | 400 `DEFAULT_VALIDATION_FAILED`, field는 `sections[i].content`다. 600자와 1,800자의 회차는 통과한다. 글자 수는 공백을 세고 줄바꿈을 세지 않는다 (R-SECTION-8, LOG-410 글자 수) |
| AC-8 | 회차가 1개인 목록에서 그 회차의 글자 수가 599자이거나 1,801자다 | 통과한다 (R-SECTION-8) |
| AC-9 | 회차 글자 수의 합이 100,001자다 | 400 `DEFAULT_VALIDATION_FAILED`, field는 `sections`다. 합이 100,000자인 목록은 통과한다 (R-SECTION-12) |
| AC-10 | 규칙을 어긴 목록을 확정한다 (AC-3 ~ AC-7, AC-9) | 회차가 저장되지 않고, 자료의 처리 상태와 실패 이유가 그대로다 |
| AC-11 | 처리 상태가 EXTRACTING, SPLITTING, REFINING, FAILED, CONFIRMED인 자료를 확정한다 | 409 `MATERIAL_NOT_DRAFT`와 메시지 "확정할 수 없는 자료입니다."로 거절한다. 회차가 저장되지 않고, 처리 상태와 실패 이유가 그대로다 (R-MAT-6) |
| AC-12 | 없거나, 지워졌거나, 다른 회원의 자료를 확정한다 | 404 `DEFAULT_NOT_FOUND`로 거절한다 |
| AC-13 | 확정이 회차를 저장한다 | 서버는 자료의 식별자를 담은 확정 이벤트를 확정과 같은 트랜잭션에서 낸다. 이벤트를 받은 쪽이 실패하면 회차가 저장되지 않고 자료는 DRAFT 그대로다 (ADR-0008) |
| AC-14 | 같은 자료의 확정 요청 여럿이 동시에 온다 | 하나만 성공하고 나머지는 409 `MATERIAL_NOT_DRAFT`다. 저장된 회차는 한 벌이다 (R-SECTION-1) |
| AC-15 | 같은 자료의 확정과 다시 나누기가 동시에 온다 | 먼저 처리된 요청만 성공한다. 확정이 먼저이면 다시 나누기는 409 `MATERIAL_NOT_SPLITTABLE`이고 자료는 CONFIRMED다. 다시 나누기가 먼저이면, 자료가 SPLITTING이나 REFINING인 동안 확정은 409 `MATERIAL_NOT_DRAFT`이고 회차가 저장되지 않는다 (R-MAT-6) |

## API
`docs/api/openapi.yml`의 `POST /materials/{materialId}/confirmation`(`confirmMaterial`)을 따른다. 요청과 응답의 필드는 바뀌지 않는다.

이 티켓이 계약의 설명을 아래처럼 고친다. 프론트는 이 PR에서 확인한다.
- "확정 시 회차별 문장 나누기(sentence)와 빈칸 선별(cloze_ranges)이 실행된다"를 "확정하면 서버가 회차마다 문장을 만든다. 빈칸은 1사이클에 만들지 않는다"로 고친다.
- 키워드(`ConfirmSection.keywords`): 키워드는 그 회차의 글(`content`)에 그대로 있어야 한다.
- 제목과 키워드: 서버가 앞뒤 공백을 지운 뒤에 검사하고 저장한다.
- 회차 글자 수의 합은 100,000자 이하다.
- 400: field가 `sections`인 경우(회차가 없음, 글자 수의 합이 100,000자를 넘음)를 더한다.

## 데이터 변경
테이블은 바꾸지 않는다. #95가 만든 `section`에 회차를 저장하고, `material.processing_status`를 CONFIRMED로 바꾼다.

- `section.content`: 받은 글 전체를 항목 하나(`[{"text": "…"}]`)로 저장한다.
- `material_content.ai_split`: 확정한 뒤에도 그대로 둔다.
- 같은 자료의 확정과 다시 나누기는 `material`의 그 행을 잠가(`SELECT … FOR UPDATE`) 차례로 처리한다.
