# Spec: 텍스트 붙여넣기로 원문 만들기

- 상태: 승인
- 관련: `docs/domain/material.md`, `docs/api/openapi.yml`, `docs/spec/53-upload-txt.md`, UPL-01 받는 것, UPL-09 올리는 방법, UPL-15 분량, LOG-105 붙여넣기, LOG-411 분량

## 목표
회원이 자료 넣기의 텍스트 붙여넣기 탭에서 글을 보내면, 서버는 그 글로 자료를 만들고 같은 요청에서 원문으로 저장해 자료를 SPLITTING으로 회차 나누기에 넘긴다. 붙여넣은 글은 글 뽑기를 건너뛴다(LOG-105 붙여넣기).

## 범위
- 할 것:
  - 업로드 요청의 `inputType=TEXT`와 `text`를 받는다. #53이 만든 TEXT의 거절을 푼다
  - 붙여넣은 글을 NFC로 맞춰(LOG-301 문자 정리) 원본 파일 순번이 없는 파일별 글 하나로 저장한다
  - 붙여넣은 글의 분량이 30자 이상 100,000자 이하가 아니면 자료를 만들지 않고 400으로 거절한다(LOG-411 분량, 2026-12-09 사용자 결정). 오류 코드 `MATERIAL_TEXT_TOO_SHORT`, `MATERIAL_TEXT_TOO_LONG`을 더한다
  - 업로드의 202 응답의 `status`는 TEXT면 `SPLITTING`이다(2026-12-09 사용자 결정). 계약(`docs/api/openapi.yml`)과 API 문서(`MaterialControllerDocs`, `MaterialUploadRequest`의 `@Schema`)에 적는다
- 안 할 것:
  - 서식 지우기. 서버는 `text`를 글자로만 받아 서식이 들어올 곳이 없다. 서식 없는 글로 붙여넣는 것은 화면의 일이다(LOG-105 붙여넣기)
  - 자료 이름 만들기(LOG-107 자료 이름의 첫 줄 앞 30자). 화면이 만들어 `title`로 보낸다
  - NFC 말고 글의 정리. 공백만 30자 이상인 글도 받는다. `docs/spec/53-upload-txt.md`의 결정과 같다
  - 제어 문자(예: 0x00)의 검사. 붙여넣은 글은 받은 그대로 NFC만 맞춘다
  - TEXT 요청에 함께 온 `files`, FILE 요청에 함께 온 `text`. 서버는 입력 방식에 맞지 않는 필드를 쓰지 않고 거절하지도 않는다
- 먼저 필요: #53(PR #87, 병합됨). AC-5는 #129(PR #130)가 원문 저장 이벤트를 내야 확인할 수 있어, PR #130의 병합 뒤 merge로 반영하고 AC-5를 확인한다

## 수용 기준
| 번호 | 상황 | 결과 |
|---|---|---|
| AC-1 | `inputType=TEXT`로 30자 이상 100,000자 이하의 글을 보낸다 | 202와 `status: SPLITTING`이 돌아온다. 자료의 입력 방식은 TEXT이고 원본 파일이 없다. 원문은 원본 파일 순번이 없는 파일별 글 하나이고, 글은 보낸 글과 같다. 글자 수는 그 글의 글자 수다 |
| AC-2 | 붙여넣은 글의 글자 수가 29자다. 줄바꿈은 세지 않는다(예: 29자와 줄바꿈 하나) | 400 `MATERIAL_TEXT_TOO_SHORT`로 거절된다. 자료가 만들어지지 않는다 |
| AC-3 | 붙여넣은 글의 글자 수가 100,001자다 | 400 `MATERIAL_TEXT_TOO_LONG`으로 거절된다. 자료가 만들어지지 않는다 |
| AC-4 | 붙여넣은 글의 글자 수가 경계값(30자, 100,000자)이다 | AC-1과 같이 받는다 |
| AC-5 | AC-1의 원문이 저장된다 | 원문 저장 이벤트가 한 번 나가 회차 나누기가 시작된다 |
| AC-6 | 붙여넣은 글의 한글이 풀어 쓴 자모(NFD)다 | 원문은 NFC다. 분량은 NFC로 맞춘 글로 센다(LOG-411 분량의 정리한 원문 기준) |
| AC-7 | `inputType=TEXT`인데 `text`가 없거나 빈 문자열이다 | 400 `DEFAULT_VALIDATION_FAILED`로 거절된다. 필드는 `text`다 |
| AC-8 | `inputType=FILE`인데 `files`가 없다 | 400 `DEFAULT_VALIDATION_FAILED`로 거절된다. 필드는 `files`다. FILE의 다른 동작은 #53, #54와 같다 |

## API
API 계약은 `docs/api/openapi.yml`의 `POST /materials`를 따른다. 이 티켓은 계약의 202 응답 설명에 "TEXT면 `status`는 SPLITTING이다"를 더한다. `text` 필드와 `MATERIAL_TEXT_TOO_SHORT`, `MATERIAL_TEXT_TOO_LONG`은 계약에 이미 있다.

## 데이터 변경
없음. 입력 방식 `TEXT`와 원본 파일 순번이 없는 파일별 글은 #97의 엔티티에 이미 있다.

## 정해야 할 것
없음.
