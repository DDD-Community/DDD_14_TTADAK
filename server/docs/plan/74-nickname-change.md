# Plan: 닉네임 바꾸기

- 상태: 승인
- spec: `docs/spec/74-nickname-change.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `Member.changeNickname(Nickname)`: 회원의 닉네임을 받은 닉네임으로 바꾼다 | 도메인 단위 테스트: AC-1의 상태 변화 (닉네임을 바꾸면 회원의 닉네임이 받은 닉네임이 됨). AC-2의 규칙은 `NicknameTest`가 이미 값마다 확인하므로 새 테스트를 쓰지 않고, 그 테스트의 `@Covers`에 `74:AC-2`를 더한다 |
| 2 | `MemberManager.changeNickname(memberId, nickname)`: 삭제 상태가 아닌 회원을 찾아 닉네임을 바꾸고 저장한다. `MemberRepository.findByIdAndStatus`를 더한다 | 구현 계층 테스트: AC-1 (바꾼 뒤 DB에서 다시 읽은 그 회원의 닉네임이 바뀜). AC-3 (다른 회원이 쓰는 닉네임으로 바뀌고 두 회원의 닉네임이 같음). AC-2의 저장 (규칙을 어긴 닉네임은 거절되고 DB의 닉네임이 그대로임. 대표 값 하나). AC-5 (삭제 상태인 회원은 `DEFAULT_NOT_FOUND`로 거절되고 DB의 닉네임이 그대로임) |
| 3 | `MemberService.changeNickname`과 입력 DTO `UpdateNickname` | 구현 계층 하나에 넘기기만 해서 응용 계층 통합 테스트를 쓰지 않는다 |
| 4 | `MemberController.changeNickname`, `MemberControllerDocs`, `MemberNicknameChangeRequest`, `MemberNicknameResponse`: 닉네임 변경 API | 표현 계층 테스트: AC-1의 응답 (바뀐 닉네임). 넘기는 값 (인증한 회원의 id와 `UpdateNickname`). AC-2 (2자와 10자는 통과. 1자, 11자, 한글 자모, 공백, 특수문자는 400, 필드 `nickname`, 사유이고 서비스를 부르지 않음) |
| 5 | E2E: 가입으로 받은 액세스 토큰으로 닉네임을 바꾸는 여정 | E2E 테스트 (Google은 fake): AC-1 (가입한 회원이 받은 액세스 토큰으로 닉네임을 바꾸면 응답의 닉네임이 바뀐 닉네임이고 DB의 그 회원의 닉네임이 바뀜) |
| 6 | `docs/api/openapi.yml`의 `PATCH /members/me/nickname`에 `400` 응답을 더하고, `200` 응답의 `data`에서 `memberId`를 뺀다 | AC-4 |
| 7 | `.claude/rules/conventions.md`의 "이름"에서 삭제되지 않은 것만 찾는 조건의 문장에 적용 범위를 적는다 | 문서: 이 문장을 적은 다른 곳을 검색해 맞춘다 |

- 계약 파일(`docs/api/openapi.yml`)은 `main`에만 있고 `feat/42-google-login`에는 없다. 작업 6은 이 브랜치가 `main`의 그 파일을 담은 뒤에 한다. 승인 ②의 보고 전까지 담지 못하면 사람에게 묻는다.
- 액세스 토큰의 회원이 DB에 없는 경우는 지금 만들 수 없는 상황이라 테스트를 쓰지 않는다.
- 삭제 상태인 회원은 지금 API로 만들 수 없다. 이 티켓이 더하는 조회 조건을 확인하려고 `Member.delete`로 만든 회원으로 AC-5를 테스트한다.

## 구조
```
MemberController.changeNickname(@AuthMember Long memberId, MemberNicknameChangeRequest)
  → MemberService.changeNickname(memberId, UpdateNickname)   트랜잭션 없음 (구현 계층의 호출이 하나)
      1. return memberManager.changeNickname(memberId, updateNickname.nickname())   @Transactional
  ← MemberNicknameResponse.from(Member)
```

| 계층 | 클래스 | 맡는 일 |
|---|---|---|
| 표현 (`member/presentation`) | `MemberController`, `MemberControllerDocs` | 닉네임 변경 API. 경로 `PATCH /members/me/nickname`. 인증한 회원의 id는 `@AuthMember`로 받는다 |
| 표현 (`member/presentation/dto`) | `MemberNicknameChangeRequest(nickname)` | 요청과 검증. 검증은 `MemberSignUpRequest`의 닉네임과 같다(필수, 같은 정규식과 메시지). `toUpdateNickname`으로 입력 DTO를 만든다 |
| 표현 (`member/presentation/dto`) | `MemberNicknameResponse(nickname)` | 응답. 바뀐 닉네임만 담는다. `from(Member)`로 만든다 |
| 응용 (`member/application`) | `MemberService.changeNickname` | 흐름. 회원 엔티티를 돌려준다 |
| 응용 (`member/application/dto`) | `UpdateNickname(nickname)` | 바꿀 닉네임. `from(String)`으로 만든다. 요청한 회원의 id는 담지 않고 따로 넘긴다 |
| 구현 (`member/implement`) | `MemberManager.changeNickname(Long memberId, String nickname)` | 하나의 트랜잭션. 삭제 상태가 아닌 회원을 id로 찾고(`findByIdAndStatus`에 `ACTIVE`를 넘긴다), 값 객체 `Nickname`을 만들어(R-MEMBER-1) `changeNickname`에 바로 넘긴다. 회원이 없거나 삭제 상태이면 `DEFAULT_NOT_FOUND`다. 변경은 트랜잭션이 끝날 때 저장된다 |
| 인프라 (`member/infrastructure`) | `MemberRepository.findByIdAndStatus(Long id, EntityStatus status)` | 상태가 같은 회원만 id로 찾는다 |
| 도메인 (`member/domain`) | `Member.changeNickname(Nickname)` | 받은 닉네임의 `null`을 막고 닉네임을 바꾼다 |

- 닉네임의 중복은 확인하지 않는다(R-MEMBER-2).
- 로그는 `[MemberManager] 닉네임 변경 - memberId={}`다. 닉네임은 남기지 않는다.
- 표현 계층 테스트의 인증한 회원은 Spring Security 테스트의 JWT 인증(`.with(jwt())`)으로 넣는다.
