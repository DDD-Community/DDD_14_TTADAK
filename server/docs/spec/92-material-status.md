# Spec: 자료 처리 상태 조회하기

- 상태: 승인
- 관련: `docs/domain/material.md`, `docs/api/openapi.yml`의 `getMaterialStatus`, SEC-07 나누기 실패, LOG-508 결과 검사

## 목표
회원이 자기 자료의 처리 상태와 실패 이유를 본다. 회차 나누는 중 화면(Figma 3.1)이 이 API를 되풀이해 부른다.

## 범위
- 할 것:
  - 처리 상태 조회 API
  - 처리 상태와 실패 이유로 마지막 나누기 성공 여부를 정하는 자료의 질의
- 안 할 것:
  - 처리 상태를 바꾸는 자료의 행위(`failExtraction`, `completeSplitting`, `failSplitting`, `failResplit`, `resplit`, `confirm`). 각 행위가 필요한 티켓이 만든다. 이 티켓의 테스트는 Fixture로 상태를 만든다.
  - 글 뽑기에 실패한 원본 파일의 저장. 서버는 `failedFileName`을 늘 `null`로 응답한다. 저장 방법은 글 뽑기 실패를 만드는 자료 쪽 티켓이 정한다(2026-12-08 사용자 결정).
  - 읽은 쪽 수와 찾은 회차 수. API 계약이 주지 않는다.
  - 같은 자료의 처리 상태가 조회하는 중에 바뀌는 경우. 서버는 읽은 때의 값을 응답한다.
- 먼저 필요: #97(자료 엔티티와 리포지토리, 병합됨)

## 수용 기준
| 번호 | 상황 | 결과 |
|---|---|---|
| AC-1 | 회원이 처리 상태가 EXTRACTING이나 SPLITTING인 자기 자료를 조회한다 | 그 처리 상태를 응답한다. `isSplitSucceeded`와 `failureReason`은 `null`이다 |
| AC-2 | 회원이 실패 이유가 없는 DRAFT인 자기 자료나 CONFIRMED인 자기 자료를 조회한다 | 그 처리 상태를 응답한다. `isSplitSucceeded`는 `true`이고 `failureReason`은 `null`이다 |
| AC-3 | 회원이 실패 이유가 SPLIT_FAILED인 DRAFT인 자기 자료를 조회한다 | DRAFT를 응답한다. `isSplitSucceeded`는 `false`이고 `failureReason`은 `null`이다 |
| AC-4 | 회원이 FAILED인 자기 자료를 조회한다 | FAILED를 응답한다. `isSplitSucceeded`는 `false`이고 `failureReason`은 자료의 실패 이유다 |
| AC-5 | 회원이 자기 자료를 조회한다 | `failedFileName`은 `null`이다 |
| AC-6 | 회원이 없는 자료, 삭제된 자료, 다른 회원의 자료를 조회한다 | 404 `DEFAULT_NOT_FOUND`로 거절한다 |

## API
`docs/api/openapi.yml`의 `GET /materials/{materialId}/status`(`getMaterialStatus`)를 따른다.

## 데이터 변경
없음. #97이 만든 `material` 테이블을 읽기만 한다.

## 검토 중 정책
| 번호와 이름 | 이 spec이 따르는 내용 |
|---|---|
| SEC-07 나누기 실패 | 다시 나누기가 실패한 자료는 앞의 초안을 남긴 DRAFT다. 이 자료의 `isSplitSucceeded`는 `false`다(AC-3) |
