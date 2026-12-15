# Spec: 운영 서버 실행 환경 구성

- 상태: 승인
- 관련: 티켓 #267, 에픽 #212, ADR-0016(운영 환경과 배포)의 "서버 기기", "컨테이너", "런북"

## 목표
서버 기기의 설정을 런북에 적고, 운영용 Compose의 공통 뼈대를 만든다. 서버 기기를 다시 켜면 사람이 손대지 않아도 컨테이너가 다시 뜬다. 서비스마다의 설정은 뒤의 티켓이 이 뼈대에 더한다.

## 범위
- 할 것:
  - 운영용 Compose `server/infra/compose.yaml`을 더한다. 프로젝트 이름은 `ddadak`이고, 서비스는 `cloudflared`, `nginx`, `api`, `postgres` 넷이다.
  - Compose는 ADR-0016의 "컨테이너"를 따른다.
    - 네트워크는 `edge`(cloudflared, nginx), `app`(nginx, api), `db`(api, postgres)다. `db`는 `internal`이다.
    - `edge`의 주소 대역은 `172.30.0.0/24`다(2026-12-15 승인 ①). OrbStack의 기본 대역(`192.168.215.0/24`), 서버 기기의 공유기 대역, Tailscale의 대역(`100.64.0.0/10`)과 겹치지 않는다.
    - 이미지는 버전 태그로 고정한다: `cloudflare/cloudflared:2026.12.0`, `nginxinc/nginx-unprivileged:1.30.6-alpine`(stable), `postgres:18.7`. `api`는 `ghcr.io/ddd-community/ttadak-server:${DDADAK_API_TAG}`이고, 태그는 Compose를 실행하는 사람이나 배포 스크립트(#263)가 커밋 SHA로 준다. 태그가 없으면 Compose는 실행을 거절한다.
    - 모든 서비스에 `restart: unless-stopped`, `stop_grace_period: 40s`, `no-new-privileges`를 건다. `postgres`를 뺀 서비스는 리눅스 권한(capabilities)을 모두 뺀다.
    - 메모리 한도는 `api` 1,400MB, `postgres` 768MB, `nginx`와 `cloudflared` 각 128MB다. `api`는 `JAVA_TOOL_OPTIONS=-XX:MaxRAMPercentage=70`으로 뜬다.
    - Docker 로그는 컨테이너마다 10MB 파일 3개까지 남긴다(2026-12-15 승인 ①). 로그를 30일 보관하는 일은 #265다.
    - `postgres`의 데이터는 이름 붙은 볼륨 `ddadak-postgres-data`에 둔다. DB 이름은 `ddadak`이다.
    - 비밀 값이 아닌 운영 값(`SPRING_PROFILES_ACTIVE=prod`, `DB_HOST=postgres`, `DB_NAME=ddadak`, `DB_SSL_MODE=disable`)은 Compose에 적는다.
    - healthcheck는 `postgres`(`pg_isready`)와 `nginx`(컨테이너 안에서 `wget`으로 `8080` 포트)에 둔다.
  - 비밀 값은 서비스마다의 env 파일(`api.env`, `postgres.env`, `cloudflared.env`)로 넣는다. env 파일은 배포 폴더 밖의 `~/ddadak/env/`에 두고, Compose는 그 파일을 저장소 기준의 상대 경로로 읽는다. 폴더의 권한은 700, 파일의 권한은 600이다.
  - 배포 폴더는 서버 전용 사용자의 `~/ddadak/repo/`(저장소의 체크아웃)다. 체크아웃을 SHA로 맞추는 일은 #263이다.
  - 런북 `server/infra/README.md`를 더한다. 런북은 처음 구축, 평소 운영, 장애 대응, 하면 안 되는 것으로 나누고, 단계마다 확인하는 명령과 기대하는 결과를 적는다.
    - 처음 구축: 서버 기기 설정, 배포 폴더 만들기, env 파일 만들기, Compose 띄우기, 재시동 시험.
    - 이 티켓의 처음 구축은 `postgres`와 `nginx`만 띄운다. `api`와 `cloudflared`를 띄우는 단계는 #261, #262가 더한다.
  - 런북에는 서버 기기의 이름, 주소, 계정 이름을 적지 않는다. 저장소가 공개 저장소다.
  - ADR-0016을 고친다: 네트워크 분리 방법(다른 공유기), 원격 관리, 보안 응답의 자동 설치.
- 안 할 것:
  - Nginx의 설정 파일과 Tunnel의 연결. #262의 일이다. 이 티켓의 `nginx`는 이미지의 기본 설정으로 뜬다.
  - DB의 `timezone`, 접속 기록 설정, DB 계정, 백업. #261의 일이다.
  - 배포 스크립트와 체크아웃을 SHA로 맞추는 일. #263의 일이다.
  - 서비스 사이의 기동 순서(`depends_on`). `api`를 띄우는 #261과 `nginx`의 설정을 넣는 #262가 정한다.
  - `api`와 `cloudflared`의 healthcheck. `api` 이미지에는 `curl`이 없고, ADR-0016은 배포 스크립트가 Nginx 컨테이너 안에서 헬스 경로를 확인하게 정했다. `cloudflared` 이미지에는 셸이 없다.
  - 컨테이너의 루트 파일 시스템을 읽기 전용으로 두는 것(ADR-0016에서 정하지 않음).
  - 서버 기기의 포트를 밖에서 두드려 보는 시험. 서버 기기의 네트워크에는 다른 기기가 없다.
- 먼저 필요: 없음. 서버 기기 설정은 2026-12-14에 사람이 마쳤다.

## 수용 기준
| 번호 | 상황 | 결과 |
|---|---|---|
| AC-1 | 런북의 "서버 기기 설정"에 적은 확인 명령을 서버 기기에서 실행한다 | 모든 항목이 런북의 기대 결과와 같다. 사람이 확인하는 항목(Tailscale 2단계 인증, 공유기 UPnP)은 사람이 확인했다고 답한다 |
| AC-2 | 서버 기기에서 같은 네트워크에 보이는 기기를 본다 | 공유기 말고 다른 기기가 없다 |
| AC-3 | [문서] `server/infra/compose.yaml` | "할 것"의 Compose 항목을 모두 따른다. `ports`, `latest` 태그, 홈 폴더와 `docker.sock`의 마운트, 비밀 값이 없다 |
| AC-4 | 서버 기기에서 `docker compose config`로 Compose를 검사한다 | 오류가 없다. `DDADAK_API_TAG`가 없으면 실행을 거절한다 |
| AC-5 | `db` 네트워크와 `app` 네트워크에 붙인 임시 컨테이너에서 인터넷의 HTTPS 주소를 부른다 | `db`에서는 실패하고, `app`에서는 성공한다 |
| AC-6 | 런북대로 `postgres`와 `nginx`를 띄우고 서버 기기를 다시 켠다 | 사람이 손대지 않아도 두 컨테이너가 다시 떠서 healthy가 된다 |
| AC-7 | 서버 기기의 env 폴더와 파일을 본다 | 폴더는 700, 파일은 600이고 주인은 서버 전용 사용자다. 서버 전용 사용자는 iCloud에 로그인하지 않았고, Time Machine의 백업 대상이 없다 |
| AC-8 | [문서] 저장소에 이 티켓이 더한 파일 | 비밀 값과 서버 기기의 이름, 주소, 계정 이름이 없다 |
| AC-9 | [문서] `server/infra/README.md` | 처음 구축, 평소 운영, 장애 대응, 하면 안 되는 것 네 절이 있고, 단계마다 확인 명령과 기대 결과가 있다. 하면 안 되는 것에 `down -v`가 있다 |

## API
없음.

## 데이터 변경
없음. 이 티켓은 운영 DB의 볼륨을 처음 만든다. 지킬 데이터가 없어, 뒤의 티켓이 볼륨을 다시 만들어도 된다.

## 정해야 할 것
없음.
