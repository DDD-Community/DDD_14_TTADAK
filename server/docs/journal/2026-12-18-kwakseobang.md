# 작업 일지 — 2026-12-18

## #289 NUL 문자가 있는 자료의 저장 실패 수정
- 한 일:
  - 뽑은 글, 붙여넣은 글, 자료 이름, 확정 요청에서 NUL 문자를 지우게 고쳤다.
  - AI 리뷰를 받고(차단 0건, 권고 1건), PDF가 NUL 문자를 지우기 전에 글자 수를 세던 것을 고쳤다. 리뷰어는 이 수정을 보지 않았다.
  - 설명 문서를 만들었다: https://claude.ai/artifact/X1vbKrNHNcsxULgmXGY17f
- 사람이 정한 것:
  - PDF에서 글자가 NUL 문자로 읽히면 깨진 글자로 세지 않고 빼고 받는다.
- AI가 정한 것:
  - 리뷰 지적은 승인한 R-MAT-14에 코드를 맞추는 것이라 묻지 않고 반영했다.
  - 풀어 쓴 자모 사이의 NUL 문자는 처리하지 않는다고 spec의 `안 할 것`에 적었다.
  - 테스트 시간을 줄이려고 scratchpad의 Gradle init 스크립트로 테스트 JVM을 4개로 나눠 돌렸다. 빌드 설정 파일은 바꾸지 않았다.
- 막혔거나 교정받은 것:
  - `/var/run/docker.sock`이 Docker Desktop을 가리켜 Testcontainers가 Docker를 찾지 못했다. 실행할 때만 `DOCKER_HOST`를 OrbStack 소켓으로 지정했다.
  - 커밋할 때 `lefthook`이 PATH에 없어 git 훅이 돌지 않았다. 커밋 메시지 검사는 직접 돌렸다. 2026-12-09부터 반복된다.
- 남은 일:
  - PR의 CI 확인과 리뷰, 병합.
  - 설명 문서를 claude.ai의 Share에서 공개로 바꾼다. 담당자가 해야 한다.
