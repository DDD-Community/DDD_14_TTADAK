# 작업 일지 — 2026-12-05

## #44 서버 CI 워크플로 추가
- 한 일: `.github/workflows/server.yml`을 추가했다. `server/`가 바뀐 PR과 `main` push에서 `./gradlew build`를 실행한다. `application-prod.yml` 첫 줄 주석에서 "(CI와 같은 설정)"을 뺐다.
- 사람이 정한 것: CI는 `./gradlew build` 한 단계로 충분하다. `concurrency`와 테스트 리포트 업로드는 넣지 않는다.
- AI가 정한 것:
  - 브랜치 종류에 `ci`가 없어 브랜치 이름을 `chore/44-server-ci`로 했다.
  - action은 최신 major(`checkout@v7`, `setup-java@v6`, `setup-gradle@v6`)를 썼다.
  - 변경이 모두 `server/` 밖이라 리뷰어에게 저장소 최상위 기준의 diff를 넘겼다.
- 막혔거나 교정받은 것:
  - actionlint를 Docker로 실행하는 것이 권한 검사에서 막혔다. 워크플로는 PR의 CI 실행으로 확인한다.
  - 사용자에게 영어로 보고해 "한글로 말해라"라는 교정을 받았다.
- 남은 일:
  - PR에서 서버 CI의 첫 실행 결과를 확인한다.
  - `server / build`를 브랜치 보호의 필수 검사로 지정하면, `server/`를 바꾸지 않은 PR이 대기 중으로 남는다. 지정할 때 처리 방법을 정해야 한다.
