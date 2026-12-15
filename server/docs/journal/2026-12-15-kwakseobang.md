# 작업 일지 — 2026-12-15

## #267 운영 서버 실행 환경 구성
- 한 일:
  - 운영 Compose(`server/infra/compose.yaml`)와 런북(`server/infra/README.md`)을 더하고 ADR-0016을 고쳤다. 승인 ②를 받고 PR을 만든다.
  - 서버 기기에서 확인한 결과
    - AC-1: 런북 1단계의 확인 명령이 모두 기대 결과와 같았다. 비밀번호 로그인은 `Permission denied (publickey)`로 거절됐다. 담당자가 Tailscale 2단계 인증, 공유기의 포트 포워딩·DMZ 없음, UPnP 꺼짐을 확인했다.
    - AC-2: `arp -a`에 공유기 하나와 멀티캐스트 주소 둘만 있었다.
    - AC-4: 태그 변수가 없으면 `config -q`가 exit 1, 있으면 exit 0이었다.
    - AC-5: `postgres`와 `nginx`가 healthy로 떴고 `PORTS`에 `->`가 없었다. `db` 네트워크의 임시 컨테이너는 인터넷 호출에 실패했고(`Network unreachable`), `app`은 성공했다.
    - AC-6: 담당자가 원격 관리로 재시동했고, 켜진 지 2분 만에 두 컨테이너가 사람 손 없이 healthy가 됐다(재시작 횟수 0). 이름을 바꾸기 전의 Compose로 시험했다.
    - AC-7: env 폴더 700, 파일 600, 주인은 서버 전용 사용자였다. iCloud 계정과 Time Machine 대상이 없었다.
  - 시험 컨테이너, 네트워크, 시험 폴더를 지웠다. 볼륨 `ddadak-postgres-data`와 env 파일 셋은 남겼다.
  - #261 본문의 DB 계정 이름을 바꾸고, #262 본문에 nginx healthcheck를 바꾸는 할 일을 더했다.
- 사람이 정한 것:
  - 서비스 이름은 `ddadak`이다. 이 티켓이 만드는 이름(폴더, Compose 프로젝트, 볼륨, DB, 태그 변수)과 ADR의 DB 계정 이름을 `ddadak`으로 바꾼다. 이미지 `ttadak-server`는 그대로 둔다.
  - `server/infra/`만 바꾼 병합을 반영하는 절차는 #263에 맡긴다.
  - spec에서 공유기 대역의 숫자를 지운다.
- AI가 정한 것:
  - Compose 파일은 `server/infra/`에 두고, 서버 기기의 `~/.zprofile`에 `COMPOSE_FILE`을 넣어 어느 폴더에서든 실행하게 했다. 담당자가 매번 `cd`하는 것을 걱정했다.
  - 마스터 계정의 이름은 이미지의 기본값 `postgres`로 두었다.
- 막혔거나 교정받은 것:
  - AI는 담당자의 "공유기 그건 껐어"를 UPnP만으로 읽고 포트 포워딩을 다시 물었다.
  - SSH로 명령 하나를 실행하면 OrbStack의 `docker`가 PATH에 없다. 로그인 셸(`zsh -l`)로 실행했고 런북에 적었다.
  - 커밋할 때 `lefthook`이 PATH에 없어 git 훅이 돌지 않았다. 2026-12-09부터 반복된다.
- 남은 일:
  - PR 리뷰를 받고 병합한다. 병합 뒤 런북의 처음 구축 2단계(배포 폴더, `COMPOSE_FILE`)부터 서버 기기에 반영한다.
  - 리뷰 뒤의 변경(이름 바꾸기, `COMPOSE_FILE`, 지적 반영 2건)은 리뷰어가 보지 않았다.
  - 컨테이너는 서버 기기 자체(원격 로그인, 원격 관리 포트)와 Tailscale의 다른 기기에 닿는다. 새 티켓을 제안했다.
  - 서버 기기에 쓰지 않는 Homebrew판 Tailscale 데몬이 root로 돈다. 관리자 계정으로 지울 때 정리한다.
