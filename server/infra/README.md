# 운영 런북

개발 기간의 운영 서버를 사람이 손으로 다루는 절차다. 결정과 이유는 ADR-0016(운영 환경과 배포)에 있다. 이 런북의 "서버 기기"와 "서버 전용 사용자"는 ADR-0016의 용어다.

- 저장소가 공개 저장소라, 이 런북은 서버 기기의 이름, 주소, 계정 이름을 적지 않는다. 명령의 `<서버 기기>`는 각자의 SSH 설정에 적은 호스트 이름이다.
- 명령은 서버 전용 사용자로 서버 기기에 SSH로 들어가 연 셸에서 실행한다. `ssh <서버 기기> '명령'`처럼 셸을 열지 않고 실행하면 OrbStack의 `docker`가 PATH에 없다.
- Compose 명령은 어느 폴더에서든 실행한다. 2단계에서 `~/.zprofile`에 넣는 `COMPOSE_FILE`이 운영 Compose 파일을 가리킨다.

```
~/ddadak/                  서버 전용 사용자의 홈 아래, 700
├── repo/                  배포 폴더 (저장소의 체크아웃)
│   └── server/infra/      compose.yaml, 이 런북
└── env/                   비밀 값, 700, 저장소 밖
    ├── api.env            600
    ├── postgres.env       600
    └── cloudflared.env    600
```

`compose.yaml`은 env 파일을 `../../../env/`로 읽는다. 폴더 구조를 바꾸면 `compose.yaml`도 함께 바꾼다.

## 처음 구축

### 1. 서버 기기 설정
서버 기기의 설정은 2026-12-14에 마쳤다. 아래 명령으로 설정이 그대로인지 확인한다.

| 항목 | 확인 명령 | 기대 결과 |
|---|---|---|
| 서버 전용 사용자는 관리자가 아니다 | `dseditgroup -o checkmember -m "$(whoami)" admin` | `no ... is NOT a member of admin` |
| FileVault를 껐다 | `fdesetup status` | `FileVault is Off.` |
| 서버 전용 사용자로 자동 로그인한다 | `defaults read /Library/Preferences/com.apple.loginwindow autoLoginUser` | 서버 전용 사용자의 이름 |
| 잠자기를 껐다 | `pmset -g \| grep -E '^ sleep '` | `sleep 0` |
| 정전 뒤에 자동으로 켜진다 | `pmset -g \| grep -E '^ autorestart '` | `autorestart 1` |
| macOS 업데이트를 자동으로 설치하지 않는다 | `defaults read /Library/Preferences/com.apple.SoftwareUpdate AutomaticallyInstallMacOSUpdates` | `0` |
| 보안 응답을 자동으로 설치한다 | `defaults read /Library/Preferences/com.apple.SoftwareUpdate CriticalUpdateInstall` | `1` |
| 시스템 데이터 파일을 자동으로 설치한다 | `defaults read /Library/Preferences/com.apple.SoftwareUpdate ConfigDataInstall` | `1` |
| 방화벽을 켰다 | `/usr/libexec/ApplicationFirewall/socketfilterfw --getglobalstate` | `Firewall is enabled. (State = 1)` |
| 스텔스 모드를 켰다 | `/usr/libexec/ApplicationFirewall/socketfilterfw --getstealthmode` | `Firewall stealth mode is on` |
| AirPlay 수신과 파일 공유를 껐다 | `netstat -an -p tcp \| grep LISTEN \| grep -E '\.(5000\|7000\|445\|548) '` | 출력이 없다 |
| SSH는 키로만 로그인을 받는다 | 노트북에서 `ssh -o PubkeyAuthentication=no -o PreferredAuthentications=password,keyboard-interactive <서버 기기> true` | `Permission denied (publickey).` |
| 원격 로그인을 켰다 | `launchctl print-disabled system \| grep openssh.sshd` | `enabled` |
| 원격 관리를 켰다 | `pgrep -lf ARDAgent` | `ARDAgent`의 경로가 한 줄 나온다 |
| Tailscale 키가 만료하지 않는다 | `/Applications/Tailscale.app/Contents/MacOS/Tailscale status --json \| jq '.Self.KeyExpiry'` | `null` |
| OrbStack VM의 메모리는 6GB다 | `orb config show \| grep '^memory_mib'` | `memory_mib: 6144` |
| OrbStack이 로그인할 때 뜬다 | `orb config show \| grep start_at_login` | `app.start_at_login: true` |
| 서버 전용 사용자는 iCloud에 로그인하지 않았다 | `defaults read MobileMeAccounts Accounts` | `Domain 'MobileMeAccounts' not found.` |
| Time Machine의 백업 대상이 없다 | `tmutil destinationinfo` | `No destinations configured.` |
| 서버 기기의 네트워크에 다른 기기가 없다 | `arp -a` | 공유기와 멀티캐스트 주소(`224.0.0.251`, `239.255.255.250`)만 있다 |
| 서버 기기에 Tailscale 태그가 붙어 있다 | `/Applications/Tailscale.app/Contents/MacOS/Tailscale status --json \| jq -c '.Self.Tags'` | `["tag:server"]` |
| 컨테이너에서 Tailscale의 다른 기기에 닿지 않는다 | `docker run --rm alpine:3.20 ping -c 2 -W 2 <노트북의 Tailscale 주소>` | `100% packet loss` |

명령으로 확인하지 못하는 아래 항목은 사람이 화면에서 확인한다.

| 항목 | 확인할 곳 | 기대 결과 |
|---|---|---|
| Tailscale 계정의 2단계 인증 | Tailscale 계정을 만든 ID 제공자(예: Google)의 보안 설정 | 2단계 인증이 켜져 있다 |
| 공유기의 포트 | 서버 기기가 붙은 공유기의 관리 화면 | 포트 포워딩과 DMZ가 없다 |
| 공유기의 UPnP | 서버 기기가 붙은 공유기의 관리 화면 | UPnP가 꺼져 있다 |
| Tailscale의 접근 규칙 | Tailscale 관리 화면의 Access controls | `tag:server`로 가는 규칙만 있고, `tag:server`에서 나가는 규칙이 없다 |

### 2. 배포 폴더 만들기

```sh
git clone https://github.com/DDD-Community/DDD_14_TTADAK.git ~/ddadak/repo
echo 'export COMPOSE_FILE="$HOME/ddadak/repo/server/infra/compose.yaml"' >> ~/.zprofile
exec zsh -l
```

`COMPOSE_FILE`이 있으면 `docker compose`는 지금 폴더와 상관없이 그 파일을 쓴다. `compose.yaml` 안의 상대 경로(`../../../env/`)는 여전히 `compose.yaml`이 있는 폴더 기준이다.

| 확인 명령 | 기대 결과 |
|---|---|
| `ls ~/ddadak/repo/server/infra/` | `README.md`와 `compose.yaml`이 있다 |
| `echo $COMPOSE_FILE` | `/Users/<서버 전용 사용자>/ddadak/repo/server/infra/compose.yaml` |

배포 폴더를 이미지와 같은 SHA로 맞추는 일은 배포 스크립트(#263)가 한다.

### 3. env 파일 만들기
`umask 077`은 새 폴더를 700, 새 파일을 600으로 만든다. 이미 있는 파일은 덮어쓰지 않는다.

```sh
umask 077
mkdir -p ~/ddadak/env && chmod 700 ~/ddadak ~/ddadak/env
cd ~/ddadak/env
[ -e postgres.env ] || printf 'POSTGRES_PASSWORD=%s\n' "$(openssl rand -hex 32)" > postgres.env
[ -e api.env ] || printf '%s\n' DB_USERNAME= DB_PASSWORD= DB_MIGRATION_USERNAME= DB_MIGRATION_PASSWORD= JWT_SECRET= GOOGLE_CLIENT_ID= ANTHROPIC_API_KEY= > api.env
[ -e cloudflared.env ] || printf 'TUNNEL_TOKEN=\n' > cloudflared.env
chmod 600 *.env
```

| 파일 | 값 |
|---|---|
| `postgres.env` | 위 명령이 마스터 비밀번호를 만든다. 마스터 계정의 이름은 이미지의 기본값 `postgres`다 |
| `api.env` | 이름만 있다. 값은 `api`를 띄우는 단계(#261)에서 넣는다 |
| `cloudflared.env` | 이름만 있다. 값은 Tunnel을 연결하는 단계(#262)에서 넣는다 |

| 확인 명령 | 기대 결과 |
|---|---|
| `ls -la ~/ddadak/env` | 폴더는 `drwx------`, 파일 셋은 `-rw-------`, 주인은 서버 전용 사용자다 |
| `cut -d= -f1 ~/ddadak/env/*.env` | 위 표의 이름이 나온다 (값은 출력하지 않는다) |

### 4. Compose 띄우기
Compose는 `DDADAK_API_TAG`가 없으면 모든 명령을 거절한다. `api`를 띄우지 않는 명령도 같다. 아래 명령은 `main`의 마지막 성공 빌드의 SHA를 태그로 쓴다.

```sh
export DDADAK_API_TAG=$(curl -s 'https://api.github.com/repos/DDD-Community/DDD_14_TTADAK/actions/workflows/server-cd.yml/runs?branch=main&status=success&per_page=1' | jq -r '.workflow_runs[0].head_sha')
docker compose config -q
docker compose up -d postgres nginx
```

`docker compose config`는 `-q` 없이 실행하면 env 파일의 비밀 값을 화면에 출력한다.

| 확인 명령 | 기대 결과 |
|---|---|
| `echo $DDADAK_API_TAG` | 40자의 SHA (`null`이 아니다) |
| `docker compose config -q; echo $?` | `0` |
| `docker compose ps` | `postgres`와 `nginx`가 `(healthy)`다. `PORTS`에 `->`가 없다 |
| `docker network inspect ddadak_edge --format '{{range .IPAM.Config}}{{.Subnet}}{{end}}'` | `172.30.0.0/24` |
| `docker run --rm --network ddadak_db alpine:3.20 wget -q -T 8 -O /dev/null https://www.google.com; echo $?` | `1` (`db` 네트워크는 인터넷으로 나가지 못한다) |
| `docker run --rm --network ddadak_app alpine:3.20 wget -q -T 8 -O /dev/null https://www.google.com; echo $?` | `0` |

`api`와 `cloudflared`를 띄우는 단계는 #261, #262가 더한다.

### 5. 재시동 시험
서버 전용 사용자는 관리자가 아니라 `sudo shutdown`을 쓰지 못한다. 사람이 원격 관리(화면 공유)로 서버 기기에 들어가 Apple 메뉴의 "재시동"을 누른다. 재시동 뒤에는 새로 연 셸에서 4단계의 `export`를 다시 실행한 뒤 확인한다.

| 확인 명령 | 기대 결과 |
|---|---|
| 재시동 뒤 노트북에서 `ssh <서버 기기>` | 사람이 서버 기기에서 아무것도 누르지 않아도 들어가진다 |
| `docker compose ps` | 4단계에서 띄운 서비스가 모두 `(healthy)`다 |

## 평소 운영
모든 Compose 명령은 `export DDADAK_API_TAG=...`를 먼저 실행한다. `api`가 떠 있으면 아래 명령으로 떠 있는 태그를 준다. 다른 태그를 주면 `up`이 `api`를 그 태그로 바꾼다. 되돌리거나 고정한 버전도 바뀐다. 4단계의 명령(`main`의 마지막 성공 빌드)은 `api`가 아직 없을 때만 쓴다.

```sh
export DDADAK_API_TAG=$(docker inspect ddadak-api-1 --format '{{.Config.Image}}' | cut -d: -f2)
```

| 할 일 | 명령 | 확인 명령과 기대 결과 |
|---|---|---|
| 상태 보기 | `docker compose ps` | 모든 서비스가 `Up`이고, healthcheck가 있는 서비스는 `(healthy)`다 |
| 로그 보기 | `docker compose logs --tail 100 <서비스>` | 마지막 로그 100줄이 나온다 |
| 서비스 하나 다시 띄우기 | `docker compose restart <서비스>` | `docker compose ps`에서 그 서비스가 다시 `(healthy)`다. healthcheck가 없는 서비스는 `Up`이다 |
| 디스크 보기 | `df -h /`, `docker system df` | 디스크 사용률이 80% 미만이다 |
| macOS 업데이트 설치 | UT 시간을 피해 원격 관리(화면 공유)로 "소프트웨어 업데이트"에서 설치한다 | 설치와 재시동 뒤 `docker compose ps`가 설치 전과 같다 |

## 장애 대응

| 증상 | 확인 명령 | 대응과 기대 결과 |
|---|---|---|
| 서비스가 `(healthy)`가 아니거나 계속 재시작한다 | `docker compose ps`, `docker compose logs --tail 200 <서비스>` | 로그로 원인을 본 뒤 `docker compose up -d <서비스>`. `docker compose ps`에서 `(healthy)`다. healthcheck가 없는 서비스는 `Up`이다 |
| 재시동 뒤 컨테이너가 없다 | `orb status` | `Running`이 아니면 `orb start` 뒤 `docker compose up -d <서비스>`. `docker compose ps`에서 `(healthy)`다. healthcheck가 없는 서비스는 `Up`이다 |
| `docker`를 찾지 못한다 | `echo $PATH` | 셸을 열어 다시 들어간다(`ssh <서버 기기>`). `~/.zprofile`이 OrbStack의 PATH를 더한다 |
| SSH로 들어가지 못한다 | 노트북에서 `tailscale status` | 서버 기기가 `offline`이면 원격 관리도 닿지 않는다. 사람이 서버 기기 앞에서 Tailscale과 네트워크를 확인한다 |
| 디스크가 부족하다 | `df -h /`, `docker system df` | `docker image prune`으로 쓰지 않는 이미지를 지운다. 볼륨은 지우지 않는다(아래 "하면 안 되는 것") |

## 하면 안 되는 것

| 하면 안 되는 것 | 이유 | 출처 |
|---|---|---|
| `docker compose down -v` | DB 볼륨(`ddadak-postgres-data`)이 지워진다 | ADR-0016 |
| `docker volume rm ddadak-postgres-data`, `docker volume prune`, `docker system prune --volumes` | `down -v`와 같이 DB 볼륨이 지워진다 | ADR-0016의 `down -v`와 같은 이유 |
| `compose.yaml`에 `ports`를 더하기 | 포트가 `0.0.0.0`에 열려 서버 기기 밖에서 닿는다 | ADR-0016 |
| 이미지에 `latest` 태그를 쓰기 | 재시작할 때 버전이 바뀐다 | ADR-0016 |
| 홈 폴더나 `docker.sock`을 컨테이너에 마운트하기 | 컨테이너가 서버 전용 사용자의 파일이나 Docker 전체에 닿는다 | ADR-0016 |
| env 파일을 저장소, 이미지, 클라우드 동기화 폴더에 두기 | 비밀 값이 밖으로 나간다 | ADR-0016 |
| 공유기의 포트를 열거나 UPnP를 켜기 | 밖에서 서버 기기에 닿는다 | ADR-0016 |
| macOS 업데이트의 자동 설치를 켜기 | 서버 기기가 새벽에 혼자 재시동한다 | ADR-0016 |
| UT 중에 `server/`의 PR을 병합하기 | 배포가 UT 중에 요청을 끊는다 | ADR-0016 |
| 저장소에 서버 기기의 이름, 주소, 계정 이름을 적기 | 저장소가 공개 저장소다 | #267 spec |
