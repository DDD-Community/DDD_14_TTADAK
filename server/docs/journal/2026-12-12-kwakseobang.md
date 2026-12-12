# 작업 일지 — 2026-12-12

## #208 환경별 로그 설정 추가
- 한 일:
  - spec과 plan을 승인받고 TDD로 구현했다. `./gradlew build`가 통과했다.
  - 프로필마다 `logback-local.xml`, `logback-prod.xml`을 두고 각 `application-*.yml`의 `logging.config`로 연결했다. prod는 루트 INFO, 색 코드 없음, UTF-8이다.
  - 허용한 출처의 응답에 `X-Trace-Id`를 노출했다. 헤더 이름은 `TraceIdHeader` 상수로 모았다.
  - `MaterialFile.toString()`과 `format()` 메시지에서 파일 이름을 빼서, 비동기 예외 처리기의 로그에 이름이 남지 않게 했다.
  - 글과 JWT 비밀 값이 로그에 없는지 E2E로 확인했다. 오류 코드의 상태와 로그 수준을 확인하는 테스트를 더했다.
  - `code-reviewer`의 리뷰를 받았다(차단 0, 권고 2). 설명 문서를 게시하고 승인 ②를 받았다.
- 사람이 정한 것:
  - 로그를 stdout 평문으로 내고, 로그 설정은 RandSome-back처럼 프로필마다 xml 파일을 둔다. 처음에는 속성(yml)으로 구현했다가 리뷰 뒤에 xml로 바꾸고 승인 ①을 다시 받았다.
  - prod에서 `org.springframework`는 WARN, `com.ttadak`는 INFO로 둔다. 루트는 INFO다.
  - `logging.config`는 프로필마다 한 줄씩 명시한다. `${spring.profiles.active}` 방식은 쓰지 않는다.
  - 파일 이름을 개인정보로 보고 로그에서 뺀다. 다만 `MaterialExtractor`의 버그 메시지(`fileName=`)는 평소에 닿지 않는 분기이고 병합한 spec 129와 부딪혀 고치지 않는다.
- AI가 정한 것:
  - test 프로필은 `logback-local.xml`을 쓴다. 파일을 가리키지 않으면 `traceId`가 빠진 기본 패턴이 되어 로그 테스트가 깨진다.
  - prod는 색을 끄는 속성이 아니라 패턴에서 `%clr`를 뺀다.
  - `application-test.yml`에서 `com.ttadak`, SQL, 바인딩 로거를 INFO로 고정했다. 슬라이스 테스트가 켠 local의 TRACE가 JVM 전역으로 남아, 전체 실행에서 "글이 로그에 없다"는 E2E 확인이 순서에 따라 깨졌다.
  - 리뷰의 권고 1(`MaterialExtractor`)은 위처럼 반영하지 않았다. 권고 2(`@Covers`)는 반영했다.
- 막혔거나 교정받은 것:
  - 로그 설정을 속성으로 하는 것이 맞는지 사람이 물었고, 팀의 방식(프로필별 xml)을 따르기로 했다. spec을 쓸 때 참고 저장소의 파일 구성까지 보지 못했다. 승인 ①을 다시 받아 구현 일부를 다시 했다.
  - 이 컴퓨터에 lefthook이 없어 커밋 훅이 실행되지 않았다.
  - 워크트리 세션이 `$(…)`나 `;`로 이은 git 명령을 거절했다. git 명령을 하나씩 실행했다.
- 남은 일:
  - 실제 prod 프로필로 서버를 띄워 로그가 이 모양으로 나오는지는 확인하지 못했다(DB 필요).
  - PR 본문으로 프론트에 `X-Trace-Id` 노출을 알린다. `docs/api/openapi.yml`에는 이 헤더가 없다.
  - 병합한 spec 129의 AC-3(메시지에 파일 이름)은 이제 거짓이다. 병합한 spec은 고치지 않는다.
  - `MaterialExtractor`의 `fileName=` 메시지가 남아 있다. 필요하면 후속 티켓으로 다룬다.
