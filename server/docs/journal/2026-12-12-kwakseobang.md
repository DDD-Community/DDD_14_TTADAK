# 작업 일지 — 2026-12-12

## #209 운영 실행 시 위험한 설정의 거절과 환경 변수 예시
- 한 일:
  - plan의 작업 4개를 구현했다. 프로필 기본값 제거, `bootRun`의 `local` 기본값, `prod`의 API 문서 끄기, JWT 비밀 값 32바이트 검사, `.env.example`이다. `./gradlew build`가 통과했다.
  - `code-reviewer`의 리뷰를 받았다(차단 0, 권고 1). 권고를 반영하고 설명 문서를 게시해 승인 ②를 받았다.
  - plan이 정한 실행 확인을 했다. 임시 PostgreSQL 컨테이너를 직접 띄워 확인하고 지웠다.
    - `SPRING_PROFILES_ACTIVE` 없이 `./gradlew bootRun`: `local`로 뜬다. 빈 값이어도 같다.
    - `SPRING_PROFILES_ACTIVE=prod`로 띄운 서버의 `GET /v3/api-docs`: 404다. (AC-2)
    - 프로필 없이 `java -jar`: `default` 프로필로 뜨고 기동하지 못한다. 먼저 나는 실패는 DB 설정 부족이다. (AC-1)
    - `local`에서 `JWT_SECRET=`(빈 값): "JWT 비밀 값(JWT_SECRET)은 32바이트 이상이어야 합니다."로 기동하지 못한다.
- 사람이 정한 것:
  - `docs/architecture.md`의 API 문서 항목에 "운영(`prod`)에서는 문서를 끈다"를 덧붙인다(리뷰 권고 1).
  - `ANTHROPIC_API_KEY`의 이름을 `.env.example`에 미리 적는다. 개발용 키와 운영용 키는 값이 다르다.
- AI가 정한 것:
  - `bootRun`은 빈 `SPRING_PROFILES_ACTIVE`도 정하지 않은 것으로 보고 `local`로 실행한다.
  - `.env.example`의 안내는 "local은 그 줄을 지우면 개발용 값을 쓴다"로 적는다. 빈 값은 `${JWT_SECRET:기본값}`의 기본값을 쓰지 못한다.
  - 진짜 `SecurityConfig`를 읽는 표현 계층 테스트 세 개(`SecurityConfigTest`, `CorsConfigTest`, `FirewallRejectionTest`)에 `@ActiveProfiles("test")`를 붙였다.
  - 리뷰어가 AC-5 근거로 적은 `.env.example:1-24`가 파일 밖이라 한 번 다시 요청했다. 정정된 응답은 `1-18`이다.
- 막혔거나 교정받은 것:
  - 프로필 기본값을 지우자 표현 계층 테스트 세 개가 `local`의 개발용 비밀 값을 잃고 실패했다. 테스트가 `local` 프로필에 기대고 있었다.
  - 사용자가 `ANTHROPIC_API_KEY`가 `.env.example`에 없다고 짚었다. spec이 제외한 것은 기동 거절이고 이름 적기는 제외 목록에 없었다. 이름은 AC-5의 기준(설정 파일이 읽는 변수)을 따르다 빠졌다.
  - 이 컴퓨터에 lefthook이 없어 커밋 훅이 실행되지 않았다.
  - 워크트리 세션이 `$(…)`와 `;`로 이은 git 명령, `sed -i`를 거절했다. 명령을 나눠 실행했다.
- 남은 일:
  - `ANTHROPIC_API_KEY`가 비었을 때의 기동 거절은 AI 연결(#156)이 병합된 뒤에 따로 한다. #156이 병합되기 전에는 `.env.example`의 이 이름을 서버가 읽지 않는다.
  - 설명 문서는 게시했지만 나만 볼 수 있는 상태다. 리뷰어가 열려면 claude.ai의 Share에서 공개로 바꿔야 한다.
