# 작업 일지 — 2026-12-13

## #239 환경 변수 예시 파일 .env.example 하나로 통합
- 한 일:
  - `server/.env.sample`(#156)과 `server/.env.example`(#210)이 함께 있던 것을 `.env.example` 하나로 합쳤다. `.gitignore`의 `!.env.sample` 줄을 지웠다.
  - `.env.example`에 `.env`를 셸에 올리는 방법, 따옴표, 빈 CORS 값, Claude API 키가 필수라는 안내를 적었다. `./gradlew build`가 통과했다.
  - 설명 문서: https://claude.ai/artifact/9X9Z94BRXovZoGqoyKx8Vk
- 사람이 정한 것:
  - 모음 티켓에 넣지 않고 티켓 #239를 따로 만든다.
- AI가 정한 것:
  - `.env.example`을 남긴다. spec 209의 AC-5와 `.dockerignore`가 이 파일을 기준으로 삼는다.
  - `.claude/hooks/pre-commit`의 허용 목록에 있는 `.env.sample`은 지우지 않는다. `.gitignore`가 이 파일을 이미 무시한다.
- 남은 일:
  - PR 리뷰와 병합
