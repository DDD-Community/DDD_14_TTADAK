# Spec: 회원 닉네임 삭제

- 상태: 승인
- 관련: `docs/domain/member.md`, ACC-11 계정 정보, `docs/spec/41-google-signup.md`, `docs/spec/73-my-profile.md`, `docs/spec/74-nickname-change.md`, 티켓 #138

## 목표
1사이클 계정은 닉네임을 받지 않는다(ACC-11 계정 정보). 회원의 닉네임과 닉네임을 다루는 API를 지워, 서버가 닉네임 없이 가입을 받고 프로필에 이메일을 준다.

## 범위
- 할 것:
  - 가입 요청(`POST /api/members`)에서 `nickname`을 지운다.
  - 프로필 응답(`GET /api/members/me`)에서 `nickname`을 지운다.
  - 닉네임 변경 API(`PATCH /api/members/me/nickname`)를 지운다.
  - 회원의 닉네임과 닉네임 규칙(R-MEMBER-1, R-MEMBER-2)을 지운다. 남는 규칙의 번호는 바꾸지 않는다.
  - `docs/api/openapi.yml`과 `docs/domain/member.md`에서 닉네임을 지운다.
  - `.claude/rules/conventions.md`의 예 둘이 지우는 코드와 규칙(`changeNickname`, R-MEMBER-1)을 가리킨다. 두 예를 남는 코드와 규칙의 예로 바꾼다.
- 안 할 것:
  - 가입 API의 삭제, 첫 로그인의 계정 생성, 탈퇴 계약의 삭제. 티켓 #138의 일이다.
  - 약관 동의(`member_consent`, `Consent`)의 변경. 약관 동의 기록을 남길지는 ACC-12 약관이 정해진 뒤에 정한다.
  - 예전 모양대로 `nickname`을 함께 보낸 가입 요청의 거절. 서버는 `nickname`을 읽지 않고 나머지 값으로 가입을 받는다.
  - 지운 경로(`PATCH /api/members/me/nickname`)에 온 요청의 응답. 다른 없는 경로와 같은 응답이고, 따로 정하지 않는다.
  - 이미 저장된 닉네임의 정리. 첫 배포 전이라 운영 데이터가 없다.
  - ADR-0009의 `상황`에 있는 닉네임 단계의 설명. 가입 흐름의 변경은 티켓 #138이 다룬다.
  - `docs/guide/documents.md`와 `work` 스킬의 양식 예시에 있는 닉네임. 양식을 보이는 예시이고 지금의 규칙을 적은 글이 아니다.
- 먼저 필요: 없음

## 수용 기준
| 번호 | 상황 | 결과 |
|---|---|---|
| AC-1 | 처음 온 사람이 `nickname` 없이 로그인 종류, ID 토큰, 필수 약관 동의로 가입을 요청한다 | 가입되고 액세스 토큰과 리프레시 토큰을 받는다. 회원은 로그인 계정과 이메일로 저장된다 |
| AC-2 | 로그인한 회원이 내 정보를 조회한다 | 응답에 회원 id, 이메일, 로그인 종류, 가입한 시각이 있고 `nickname`이 없다 |
| AC-3 | [문서] `docs/api/openapi.yml`을 읽는다 | `/members/me/nickname` 경로와 `UpdateNicknameRequest`가 없다. `SignUpRequest`와 `MemberProfile`에 `nickname`이 없다 |
| AC-4 | [문서] `docs/domain/member.md`를 읽는다 | 닉네임 용어, 닉네임 속성, 닉네임 바꾸기 행위, R-MEMBER-1, R-MEMBER-2가 없다 |

## API
계약은 `docs/api/openapi.yml`이다. 아래 부분을 고친다.

| 계약의 부분 | 바뀌는 것 |
|---|---|
| `/members` 가입, `SignUpRequest` | `nickname`과 닉네임 규칙 위반의 설명을 지운다 |
| `/members/me` 내 정보 조회, `MemberProfile` | `nickname`을 지운다 |
| `/members/me/nickname` 닉네임 변경, `UpdateNicknameRequest` | 지운다 |
| `Member` 태그의 설명 | 닉네임을 지운다 |

프론트는 닉네임 자리에 프로필의 `email`을 보여 준다.

## 데이터 변경
첫 배포 전이라 JPA가 스키마를 만든다. 마이그레이션 파일은 없다.

| 테이블 | 바뀌는 것 |
|---|---|
| `member` | `nickname` 칼럼을 지운다 |

로컬 DB의 `ddl-auto=update`는 칼럼을 지우지 않는다. 남은 `nickname` 칼럼은 not null이라 가입의 저장이 실패한다. 개발자는 이 변경을 받은 뒤 로컬 DB를 새로 만든다.
