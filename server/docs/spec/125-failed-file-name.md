# Spec: 글 뽑기에 실패한 파일 이름 저장

- 상태: 승인
- 관련: `docs/domain/material.md`의 R-MAT-9, `docs/api/openapi.yml`의 `getMaterialStatus`, LOG-208 실패, LOG-202 인코딩

## 목표
파일 문제로 글 뽑기가 실패하면 서버는 그 원본 파일을 글 뽑기 실패로 표시해 저장한다. 처리 상태 조회의 `failedFileName`은 그 파일의 이름을 준다. 화면은 "어느 파일을 읽지 못했는지"를 회원에게 보인다(LOG-208 실패).

## 범위
- 할 것:
  - 인코딩을 판별하지 못해 글 뽑기가 실패하면, 그 원본 파일을 글 뽑기 실패로 표시해 저장한다
  - 처리 상태 조회의 `failedFileName`에 글 뽑기 실패로 표시한 원본 파일의 이름을 준다
  - 처리 상태 조회의 API 문서(`MaterialControllerDocs`, `MaterialStatusResponse`)에서 "늘 null" 설명을 지운다
- 안 할 것:
  - SCANNED_PDF, ENCRYPTED_PDF의 파일 표시. PDF 글 뽑기 티켓이 이 spec의 표시를 쓴다
  - 파일 둘 이상이 파일 문제를 가진 경우. 글 뽑기는 순번 순서로 하다가 첫 실패에서 멈추므로(#53, 2026-12-09 결정) 순번이 가장 앞선 파일 하나만 표시된다. 따로 확인하지 않는다
  - 글 뽑기에 실패한 자료를 다시 나누는 경우. 원문이 없어 다시 나눌 수 없다. 표시를 지우는 일은 하지 않는다
  - 원본 파일에 없는 순번으로 실패를 표시하는 경우. 지금의 코드로 만들 수 없다
  - "빼고 계속하기"(LOG-208의 일부 파일만 실패). 파일 하나라도 실패하면 자료 전체가 FAILED다(#53, 2026-12-09 결정)
- 먼저 필요: #53, #92(병합됨), #129(PR #130, 열림. 이 브랜치는 #129의 브랜치에서 갈라졌다)

## 수용 기준
| 번호 | 상황 | 결과 |
|---|---|---|
| AC-1 | `1주차.txt`, `2주차.txt`를 올렸고 `2주차.txt`의 인코딩을 판별하지 못한다 | 자료는 FAILED이고 실패 이유는 ENCODING_FAILED다. 처리 상태 조회의 `failedFileName`은 `2주차.txt`다 |
| AC-2 | AC-1의 자료를 저장한 뒤 다시 읽는다 | `2주차.txt`만 글 뽑기 실패로 표시되어 있다. `1주차.txt`는 표시가 없다 |
| AC-3 | 파일 하나를 가리킬 수 없는 실패로 자료가 FAILED다. 조건: (a) 글 뽑기 오류가 두 번 난 EXTRACTION_FAILED, (b) 3분 넘게 글을 뽑는 중이라 정리된 EXTRACTION_FAILED, (c) TOO_SHORT, (d) TOO_LONG | 처리 상태 조회의 `failedFileName`은 `null`이다 |
| AC-4 | 처리 상태가 FAILED가 아닌 자료(EXTRACTING, SPLITTING, DRAFT, CONFIRMED)를 조회한다 | `failedFileName`은 `null`이다 |

## API
`docs/api/openapi.yml`의 `GET /materials/{materialId}/status`(`getMaterialStatus`)를 따른다. 계약의 `failedFileName`("파일 하나를 가리킬 수 없으면 null")은 바뀌지 않는다.

## 데이터 변경
`material` 테이블의 칼럼은 바뀌지 않는다. `file_infos`(jsonb)의 원본 파일 값에 `failed` 키가 생긴다. 글 뽑기 실패로 표시한 원본 파일에만 `"failed": true`가 있고, 다른 원본 파일에는 키가 없다.

```json
[
  {"seq": 1, "name": "1주차.txt", "type": "TXT"},
  {"seq": 2, "name": "2주차.txt", "type": "TXT", "failed": true}
]
```

마이그레이션은 없다. 첫 배포 전이라 JPA가 스키마를 만들고, 키가 없는 기존 값은 표시가 없는 원본 파일로 읽는다.
