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

## #241 업로드 한도 초과 요청의 연결 끊김 수정
- 한 일:
  - `server.tomcat.max-swallow-size`를 50MB로 설정하고 30MB 업로드의 재현 테스트를 더했다. 설정 전에는 `IOException`으로 실패했고, 설정 후 `./gradlew build`가 통과했다.
  - AI 리뷰는 차단 0건, 권고 0건이다.
  - 설명 문서: https://claude.ai/artifact/YTTvxUY99DDRbP7QQ482Jf
- 사람이 정한 것:
  - `max-swallow-size`는 50MB다. AI의 처음 안은 100MB였다.
- 남은 일:
  - PR 리뷰와 병합
  - 50MB를 넘는 요청은 연결이 끊길 수 있다(실행해 확인하지 않은 추정).
  - 배포의 nginx `client_max_body_size`(기본 1MB) 확인. #212에 적을지 정하지 않았다.
## #205 자료 여정의 E2E 추가
- 한 일:
  - 자료 삭제와 정리, AI 나누기 실패, 나누지 않음, 여러 파일 올리기, 목록 버튼, 목록·삭제의 접근을 E2E에 더했다. 제품 코드는 고치지 않았다.
  - 리뷰 지적 4건을 고치고 추가 리뷰를 받았다. 추가 리뷰의 지적은 0건이다.
  - 30MB를 올리면 연결이 끊기는 것을 확인해 #241로 옮겼다.
  - 설명 문서: https://claude.ai/artifact/GebK8DxxhKuBWvnEf6EKqV
- 사람이 정한 것:
  - 남은 항목은 새 티켓으로 옮기지 않고 #205 본문에서 뺀다. 담당자가 나중에 확인한다.
- AI가 정한 것:
  - 테스트만 더하는 티켓이라 spec과 승인 ①을 건너뛰었다.
  - `R-MAT-2`는 단언을 늘리지 않고 `@Covers`에서 뺐다.
- 남은 일:
  - PR 리뷰와 병합
  - 담당자가 확인할 것(#205에서 뺀 것): 따라 쓰기 여정, 탈퇴 여정, 슬라이스 테스트의 `local` 프로필 때문에 뒤에 도는 테스트의 로그에 원문이 찍히는 것으로 보이는 문제(원인은 추정이고 재현하지 않았다)
