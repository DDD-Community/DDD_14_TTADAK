# Spec: 닉네임 바꾸기

- 상태: 승인
- 관련: `docs/domain/member.md`, `docs/spec/41-google-signup.md`, `docs/spec/42-google-login.md`, `docs/api/openapi.yml`, ACC-04 회원가입 항목, ACC-05 설정, ACC-07 닉네임 중복, 에픽 #72

## 목표
로그인한 회원이 자기 닉네임을 바꾼다. 닉네임의 규칙은 가입 때와 같다.

## 범위
- 할 것:
  - 닉네임 변경 API. 액세스 토큰의 회원의 닉네임을 바꾸고, 바뀐 닉네임을 돌려준다.
  - 닉네임의 규칙 검사. 가입과 같은 규칙(R-MEMBER-1)을 쓴다. 다른 회원이 쓰는 닉네임도 받는다(R-MEMBER-2).
  - 삭제 상태인 회원(탈퇴한 회원)의 닉네임 변경 거절. 액세스 토큰의 회원을 찾을 때 삭제 상태인 회원은 없는 회원으로 본다(2026-12-07 사용자 결정).
  - API 계약의 닉네임 변경에 400 응답을 더하고, 200 응답에서 회원 id(`memberId`)를 뺀다(2026-12-07 사용자 결정).
- 안 할 것:
  - 내 정보 조회(#73), 탈퇴
  - 닉네임의 욕설 검사. 1사이클에서는 하지 않는다(ACC-04 회원가입 항목).
  - "닉네임을 바꿨어요" 안내. 프론트가 보여 준다.
  - 닉네임을 바꾸는 횟수와 간격의 제한. 기획에 없다.
  - 지금 닉네임과 같은 닉네임으로 바꾸는 요청을 가리는 일. 서버는 성공으로 응답하고, 닉네임은 그대로다.
  - 같은 회원의 변경 요청 둘이 동시에 오는 경우. 나중에 저장된 닉네임이 남는다.
  - 닉네임의 앞뒤 공백을 다듬는 일. 공백이 있는 닉네임은 규칙 위반으로 거절된다.
  - 액세스 토큰의 회원이 DB에 없는 경우. 서버는 404 `DEFAULT_NOT_FOUND`로 응답하고, 이 경우의 테스트는 쓰지 않는다. 삭제 상태인 회원은 AC-5가 정한다.
  - 탈퇴한 회원의 액세스 토큰 자체를 거절하는 일. 탈퇴 티켓이 정한다.
  - 가입과 로그인의 회원 조회에서 삭제 상태인 회원을 거르는 일. `docs/spec/42-google-login.md`의 AC-9와 AC-10이 이미 정했다.
  - 액세스 토큰이 없거나 맞지 않는 요청의 새 확인. 닉네임 변경은 보호된 경로이고, 보호된 경로의 401은 `docs/spec/42-google-login.md`의 AC-5가 정했다.
- 먼저 필요: #42 (PR #60). 이 티켓의 브랜치는 #42의 브랜치(`feat/42-google-login`)에서 만들었다. #60이 병합되기 전에 PR을 만들면 PR의 base는 `feat/42-google-login`이고, #60이 병합되면 base를 `main`으로 바꾼다(2026-12-07 사용자 결정).

## 수용 기준
| 번호 | 상황 | 결과 |
|---|---|---|
| AC-1 | 로그인한 회원이 규칙에 맞는 닉네임으로 바꾼다 | 200. 응답에 바뀐 닉네임이 있다. 저장된 그 회원의 닉네임이 바뀐다 |
| AC-2 | 닉네임이 1자, 11자이거나, 한글 자모, 공백, 특수문자를 담는다. 2자와 10자는 바뀐다 | 400 `DEFAULT_VALIDATION_FAILED`, 필드 `nickname`. 저장된 닉네임은 그대로다 |
| AC-3 | 다른 회원이 쓰는 닉네임으로 바꾼다 | 바뀐다. 두 회원의 닉네임이 같다 |
| AC-4 | [문서] `docs/api/openapi.yml`의 `PATCH /members/me/nickname` | `400` 응답이 `#/components/responses/BadRequest`를 가리킨다. `200` 응답의 `data`에는 `nickname`만 있다 |
| AC-5 | 삭제 상태인 회원의 액세스 토큰으로 닉네임을 바꾼다 | 404 `DEFAULT_NOT_FOUND`. 저장된 닉네임은 그대로다 |

## API
`docs/api/openapi.yml`의 `PATCH /members/me/nickname`(`updateNickname`)과 `UpdateNicknameRequest`를 따른다. 보호된 경로다(`docs/spec/42-google-login.md`의 "보호된 경로의 액세스 토큰").

이 티켓은 계약의 이 경로를 두 곳 고친다.

`400` 응답을 더한다. 모양은 가입(`POST /members`)의 400과 같다.

```yaml
'400':
  $ref: '#/components/responses/BadRequest'
```

`200` 응답의 `data`에서 `memberId`를 뺀다. 응답 200:

```json
{
  "result": "SUCCESS",
  "data": {
    "nickname": "새따닥이"
  },
  "error": null
}
```

오류:
| 상황 | 상태 | 코드 | 메시지 |
|---|---|---|---|
| 닉네임 규칙 위반, `nickname`이 없거나 `null` | 400 | `DEFAULT_VALIDATION_FAILED` | 요청 값이 올바르지 않습니다. |
| 액세스 토큰이 없거나 맞지 않음 | 401 | `DEFAULT_UNAUTHENTICATED` | 로그인이 필요합니다. |
| 액세스 토큰의 회원이 삭제 상태이거나 없음 | 404 | `DEFAULT_NOT_FOUND` | 요청한 리소스를 찾을 수 없습니다. |

404 응답은 `docs/api/openapi.yml`의 이 경로에 적지 않는다. 같은 `/members/me` 경로의 계약도 404를 적지 않는다.

닉네임 규칙 위반의 `field`는 `nickname`이고, `reason`은 가입과 같은 "닉네임은 한글, 영문, 숫자로 2~10자까지 쓸 수 있어요."다.

## 데이터 변경
없다. `member` 테이블의 닉네임을 그대로 쓴다.

## 검토 중 정책
| 번호와 이름 | 이 spec이 따르는 내용 |
|---|---|
| ACC-07 닉네임 중복 | 닉네임은 다른 회원과 겹쳐도 된다. 가입(`docs/spec/41-google-signup.md`)과 같다 |
