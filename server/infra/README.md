# 운영 런북

개발 기간의 운영 서버를 사람이 손으로 다루는 절차다. 결정과 이유는 ADR-0016(운영 환경과 배포)에 있다. 이 런북의 "서버 기기"와 "서버 전용 사용자"는 ADR-0016의 용어다.

- 저장소가 공개 저장소라, 이 런북은 서버 기기의 이름, 주소, 계정 이름을 적지 않는다. 명령의 `<서버 기기>`는 각자의 SSH 설정에 적은 호스트 이름이다.
- 명령은 서버 전용 사용자로 서버 기기에 SSH로 들어가 연 셸에서 실행한다. `ssh <서버 기기> '명령'`처럼 셸을 열지 않고 실행하면 OrbStack의 `docker`가 PATH에 없다.
- Compose 명령은 어느 폴더에서든 실행한다. 2단계에서 `~/.zprofile`에 넣는 `COMPOSE_FILE`이 운영 Compose 파일을 가리킨다.

```
~/ddadak/                  서버 전용 사용자의 홈 아래, 700
├── repo/                  배포 폴더 (저장소의 체크아웃)
│   └── server/infra/      compose.yaml, nginx/, db/, backup/, deploy/, 이 런북
├── env/                   비밀 값, 700, 저장소 밖
│   ├── api.env            600
│   ├── postgres.env       600
│   ├── cloudflared.env    600
│   └── deploy.env         600
├── deploy/                배포 스크립트의 상태, 700
│   ├── pinned             있으면 주기적인 확인이 쉰다
│   ├── failed             뜨지 않아 되돌린 SHA. 주기적인 확인이 배포하지 않는다
│   └── pull-failed        이미지를 받지 못해 이미 알린 SHA
└── backup/                DB와 계정의 백업, 700, 7일 보관
    ├── ddadak-YYYYMMDD.dump   600
    └── globals-YYYYMMDD.sql   600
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
| `ls ~/ddadak/repo/server/infra/` | `README.md`, `compose.yaml`, `nginx`, `db`, `backup`, `deploy`가 있다 |
| `echo $COMPOSE_FILE` | `/Users/<서버 전용 사용자>/ddadak/repo/server/infra/compose.yaml` |

배포 폴더를 이미지와 같은 SHA로 맞추는 일은 10단계에서 설치하는 배포 스크립트가 한다. 사람은 "`server/infra/`만 바뀐 병합 반영하기"에서만 배포 폴더를 바꾼다.

### 3. env 파일과 GHCR 토큰 만들기
`umask 077`은 새 폴더를 700, 새 파일을 600으로 만든다. 이미 있는 파일은 덮어쓰지 않는다.

```sh
umask 077
mkdir -p ~/ddadak/env && chmod 700 ~/ddadak ~/ddadak/env
cd ~/ddadak/env
[ -e postgres.env ] || printf 'POSTGRES_PASSWORD=%s\n' "$(openssl rand -hex 32)" > postgres.env
[ -e api.env ] || printf '%s\n' DB_USERNAME= DB_PASSWORD= DB_MIGRATION_USERNAME= DB_MIGRATION_PASSWORD= JWT_SECRET= GOOGLE_CLIENT_ID= ANTHROPIC_API_KEY= TTADAK_CORS_ALLOWED_ORIGINS= > api.env
[ -e cloudflared.env ] || printf 'TUNNEL_TOKEN=\n' > cloudflared.env
[ -e deploy.env ] || printf 'DISCORD_WEBHOOK_URL=\n' > deploy.env
chmod 600 *.env
```

| 파일 | 값 |
|---|---|
| `postgres.env` | 위 명령이 마스터 비밀번호를 만든다. 마스터 계정의 이름은 이미지의 기본값 `postgres`다 |
| `api.env` | 이름만 있다. 값은 6단계에서 넣는다 |
| `cloudflared.env` | 이름만 있다. 값은 7단계에서 넣는다 |
| `deploy.env` | 이름만 있다. 값은 10단계에서 넣는다 |

| 확인 명령 | 기대 결과 |
|---|---|
| `ls -la ~/ddadak/env` | 폴더는 `drwx------`, 파일 넷은 `-rw-------`, 주인은 서버 전용 사용자다 |
| `cut -d= -f1 ~/ddadak/env/*.env` | 위 표의 이름이 나온다 (값은 출력하지 않는다) |

GHCR의 이미지는 비공개라 토큰이 있어야 받는다.

1. GitHub의 Settings → Developer settings → Personal access tokens → Tokens (classic)에서 토큰을 만든다. 권한은 `read:packages` 하나만 고르고, 만료일을 정해 달력에 적는다. 만료되면 떠 있는 서버는 그대로 돌고 새 배포만 멈춘다.

2. Docker가 이 토큰을 키체인이 아니라 파일에 두게 한다. OrbStack의 Docker는 토큰을 키체인에 두는데, SSH로 들어간 셸에서는 키체인이 잠겨 있어 이미지를 받지 못한다. `credHelpers`의 빈 값은 `ghcr.io`의 토큰만 `~/.docker/config.json`에 두라는 뜻이다.

   ```sh
   umask 077
   mkdir -p ~/.docker
   [ -s ~/.docker/config.json ] || echo '{}' > ~/.docker/config.json
   jq '.credHelpers["ghcr.io"] = ""' ~/.docker/config.json > ~/.docker/config.json.new && mv ~/.docker/config.json.new ~/.docker/config.json
   ```

3. 로그인한다. `Password:`에 토큰을 붙여 넣는다. 토큰을 명령에 적으면 셸 기록에 남는다.

   ```sh
   docker login ghcr.io -u <토큰을 만든 GitHub 아이디>
   ```

| 확인 명령 | 기대 결과 |
|---|---|
| 3의 출력 | `Login Succeeded`. 토큰을 암호화하지 않고 둔다는 경고도 나온다. 정상이다 |
| `ls -l ~/.docker/config.json` | `-rw-------` |
| `jq '.auths["ghcr.io"] \| has("auth")' ~/.docker/config.json` | `true` (토큰이 파일에 있다. 값은 출력하지 않는다) |
| `jq -r '.auths["ghcr.io"].auth \| @base64d \| "user = \"\(.)\""' ~/.docker/config.json \| curl -sI -K - https://api.github.com/user \| grep -iE '^(x-oauth-scopes\|github-authentication-token-expiration)'` | `x-oauth-scopes: read:packages`와 만료일. 다른 권한이 있으면 토큰을 지우고 다시 만든다 |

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
| `docker compose pull -q api; echo $?` | `0`. `unauthorized`나 `denied`가 나오면 3단계의 GHCR 로그인을 다시 한다 |
| `docker compose ps` | `postgres`와 `nginx`가 `(healthy)`다. `PORTS`에 `->`가 없다 |
| `docker network inspect ddadak_edge --format '{{range .IPAM.Config}}{{.Subnet}}{{end}}'` | `172.30.0.0/24` |
| `docker run --rm --network ddadak_db alpine:3.20 wget -q -T 8 -O /dev/null https://www.google.com; echo $?` | `1` (`db` 네트워크는 인터넷으로 나가지 못한다) |
| `docker run --rm --network ddadak_app alpine:3.20 wget -q -T 8 -O /dev/null https://www.google.com; echo $?` | `0` |

### 5. DB 계정 만들기
DB 계정은 처음 한 번 만든다. 백업으로 되살린 DB에는 계정이 이미 있어 이 단계를 건너뛴다.

```sh
docker exec -i ddadak-postgres-1 psql -U postgres -d ddadak < ~/ddadak/repo/server/infra/db/accounts.sql
```

| 계정 | 쓰는 것 | 비밀번호 |
|---|---|---|
| `postgres` | 사람. 계정을 만들 때와 비상시 | `postgres.env` |
| `ddadak_migrator` | Flyway | 6단계에서 넣는다 |
| `ddadak_app` | 앱의 연결 풀 | 6단계에서 넣는다 |
| `kwakseobang_ro`, `yezanee_ro` | 사람이 데이터를 볼 때 | 만들지 않는다. 비밀번호가 없는 계정은 네트워크로 접속하지 못한다 |

| 확인 명령 | 기대 결과 |
|---|---|
| 위 명령의 출력 | `ERROR`가 없고 마지막 줄이 `COMMIT`이다. 오류가 나면 아무것도 바뀌지 않는다 |
| `docker exec ddadak-postgres-1 psql -U postgres -d ddadak -c '\du'` | 위 표의 계정 다섯이 있다 |
| `docker exec ddadak-postgres-1 psql -U ddadak_app -d ddadak -c 'CREATE TABLE t(a int)'` | `permission denied for schema public` |
| `docker exec ddadak-postgres-1 psql -U postgres -d ddadak -c 'SHOW timezone'` | `Asia/Seoul` |

### 6. 비밀 값을 넣고 api 띄우기
비밀 값은 편집기와 `\password`로만 넣는다. `echo`나 `psql -c`로 넣으면 셸 기록에 남는다.

1. 비밀 값 셋을 만든다. 아래 명령을 세 번 실행해 `DB_PASSWORD`, `DB_MIGRATION_PASSWORD`, `JWT_SECRET`에 하나씩 쓴다.

   ```sh
   openssl rand -hex 32
   ```

2. `nano ~/ddadak/env/api.env`로 값을 넣는다. 파일에 없는 이름은 줄을 더한다.

   | 이름 | 값 |
   |---|---|
   | `DB_USERNAME` | `ddadak_app` |
   | `DB_PASSWORD` | 1에서 만든 값 |
   | `DB_MIGRATION_USERNAME` | `ddadak_migrator` |
   | `DB_MIGRATION_PASSWORD` | 1에서 만든 값 |
   | `JWT_SECRET` | 1에서 만든 값 |
   | `GOOGLE_CLIENT_ID` | 프론트가 쓰는 웹용 OAuth 클라이언트 ID |
   | `ANTHROPIC_API_KEY` | Anthropic 콘솔에서 만든 키 |
   | `TTADAK_CORS_ALLOWED_ORIGINS` | `https://www.ddadak.cloud`. 비어 있으면 `api`는 떠도 프론트의 요청이 모두 403이다 |

3. DB에 같은 비밀번호를 넣는다. 아래 명령으로 `psql`을 열고, `\password ddadak_app`에 `DB_PASSWORD`를, `\password ddadak_migrator`에 `DB_MIGRATION_PASSWORD`를 붙여 넣는다. `\q`로 나온다.

   ```sh
   docker exec -it ddadak-postgres-1 psql -U postgres -d ddadak
   ```

4. `api`를 띄운다. `DDADAK_API_TAG`는 4단계의 명령으로 준다.

   ```sh
   docker compose up -d api
   ```

| 확인 명령 | 기대 결과 |
|---|---|
| `ls -l ~/ddadak/env/api.env` | `-rw-------` |
| `grep -c '=$' ~/ddadak/env/api.env` | `0` (빈 값이 없다) |
| `grep -c '=.' ~/ddadak/env/api.env` | `8` (위 표의 이름이 모두 있다) |
| `docker compose exec nginx wget -q -O - http://api:8080/actuator/health` | 90초 안에 `{"status":"UP"}` |
| `docker exec ddadak-postgres-1 psql -U postgres -d ddadak -c '\dt'` | 모든 테이블의 `Owner`가 `ddadak_migrator`다 |
| `docker compose logs postgres \| grep 'connection authorized: user=ddadak_app'` | 앱의 접속 기록이 나온다 |
| `netstat -an -p tcp \| grep LISTEN \| grep '\.5432 '` | 출력이 없다 |

### 7. 바깥 연결
Cloudflare Tunnel이 `https://api.ddadak.cloud`의 요청을 `nginx`에 넘긴다. `api`가 없어도 이 단계를 할 수 있다. 그때 앱의 경로는 503을 돌려준다.

1. Cloudflare 관리 화면의 설정을 확인한다. 도메인은 프론트와 함께 쓰는 Cloudflare 계정에 있다. 설정은 2026-12-15에 마쳤다.

   | 설정 | 값 |
   |---|---|
   | 네임서버 | 도메인을 산 곳(가비아)에 Cloudflare가 준 네임서버 둘을 넣는다 |
   | 레코드 `api` | Tunnel `ddadak-server`. 프록시 켬 |
   | 레코드 `www` | 프론트의 Workers. 프록시 켬 |
   | 레코드 `ddadak.cloud` | `A` `192.0.2.1`(문서용 주소). 프록시 켬 |
   | 리다이렉트 규칙 | `ddadak.cloud`의 모든 경로를 `https://www.ddadak.cloud`의 같은 경로로 301. 쿼리 문자열을 유지한다 |
   | Always Use HTTPS | 켬 |
   | Minimum TLS Version | 1.2 |
   | Bot Fight Mode | 끔 |
   | Tunnel `ddadak-server`의 주소 연결 | `api.ddadak.cloud` → `http://nginx:8080` |

2. Google OAuth 클라이언트(`GOOGLE_CLIENT_ID`)의 "승인된 JavaScript 원본"에 `https://www.ddadak.cloud`를 넣는다. 없으면 프론트의 Google 로그인이 `origin_mismatch`로 실패한다.

3. Tunnel `ddadak-server`의 토큰을 Cloudflare 관리 화면에서 복사해 `nano ~/ddadak/env/cloudflared.env`로 `TUNNEL_TOKEN`에 넣는다. 관리 화면이 보여 주는 설치 명령에서 `eyJ`로 시작하는 긴 값이 토큰이다. 토큰을 가진 사람은 `api.ddadak.cloud`의 요청을 자기 컴퓨터로 받을 수 있으므로, 설치 명령을 그대로 실행하거나 메신저로 보내지 않는다.

4. `nginx`와 `cloudflared`를 띄운다. `DDADAK_API_TAG`는 4단계의 명령으로 준다.

   ```sh
   docker compose up -d nginx cloudflared
   ```

| 확인 명령 | 기대 결과 |
|---|---|
| `dig +short NS ddadak.cloud` | `ns.cloudflare.com`으로 끝나는 이름 둘 |
| `grep -c '=.' ~/ddadak/env/cloudflared.env` | `1` (토큰이 들어 있다. 값은 출력하지 않는다) |
| `docker compose ps nginx cloudflared` | `nginx`가 `(healthy)`, `cloudflared`가 `Up`이다 |
| `docker compose logs cloudflared \| grep -c 'Registered tunnel connection'` | `4` 이상 |

명령으로 확인하지 못하는 아래 항목은 사람이 화면에서 확인한다.

| 항목 | 확인할 곳 | 기대 결과 |
|---|---|---|
| Google OAuth의 승인된 출처 | Google Cloud 콘솔의 OAuth 클라이언트(`GOOGLE_CLIENT_ID`) | "승인된 JavaScript 원본"에 `https://www.ddadak.cloud`가 있다 |
| Bot Fight Mode | Cloudflare 관리 화면 | 꺼져 있다 |

아래 명령은 노트북에서 실행한다.

| 확인 명령 | 기대 결과 |
|---|---|
| `curl -s -w ' %{http_code}\n' https://api.ddadak.cloud/` | `DEFAULT_NOT_FOUND`가 든 JSON과 `404` |
| `curl -s -w ' %{http_code}\n' https://api.ddadak.cloud/actuator/health` | `api`가 떠 있으면 `{"status":"UP"}`과 `200`, 없으면 `DEFAULT_SERVICE_UNAVAILABLE`이 든 JSON과 `503` |
| `curl -sI http://api.ddadak.cloud/ \| grep -iE '^(http\|location)'` | `301`과 `https://api.ddadak.cloud/` |
| `curl -sI 'https://ddadak.cloud/a?b=1' \| grep -iE '^(http\|location)'` | `301`과 `https://www.ddadak.cloud/a?b=1` |
| `curl -s --tls-max 1.1 https://api.ddadak.cloud/; echo $?` | `35` (TLS 1.1은 연결되지 않는다) |
| `curl -s -H 'X-Forwarded-For: 6.6.6.6' https://api.ddadak.cloud/ip-check`를 실행한 뒤, 서버 기기에서 `docker compose logs nginx \| grep ip-check` | `remote_addr`가 노트북의 공인 IP(`curl -s https://api.ddadak.cloud/cdn-cgi/trace \| grep ^ip=`)다. `6.6.6.6`이 아니다 |

### 8. 백업 켜기
서버 기기의 launchd가 매일 03:00에 `backup.sh`를 실행한다. `backup.sh`는 DB와 계정을 `~/ddadak/backup/`에 백업하고, 7일이 된 백업을 지운다(처리방침 제5조). 배포 폴더는 배포할 때마다 이미지의 SHA로 바뀌므로, 스크립트를 배포 폴더 밖에 복사해 실행한다.

```sh
mkdir -p ~/.local/bin ~/Library/LaunchAgents
cp ~/ddadak/repo/server/infra/backup/backup.sh ~/.local/bin/ddadak-backup
cp ~/ddadak/repo/server/infra/backup/cloud.ddadak.backup.plist ~/Library/LaunchAgents/
launchctl bootstrap gui/$(id -u) ~/Library/LaunchAgents/cloud.ddadak.backup.plist
launchctl kickstart gui/$(id -u)/cloud.ddadak.backup
```

마지막 명령은 백업을 바로 한 번 실행한다. `backup.sh`가 바뀌면 첫 두 줄을 다시 실행한다. launchd 설정 파일이 바뀌면 `launchctl bootout gui/$(id -u)/cloud.ddadak.backup` 뒤에 위 명령을 모두 다시 실행한다.

| 확인 명령 | 기대 결과 |
|---|---|
| `tail -1 ~/Library/Logs/ddadak-backup.log` | 방금 시각과 `백업 성공` |
| `ls -la ~/ddadak/backup` | 폴더는 `drwx------`다. 오늘 날짜의 `ddadak-*.dump`와 `globals-*.sql`이 `-rw-------`로 있다 |

### 9. 노트북의 사본 켜기
서버 개발자 `kwakseobang`의 노트북이 매일 10:00과 로그인할 때 백업을 가져간다. 이 단계의 명령은 모두 노트북에서, 저장소의 최상위 폴더에서 실행한다.

1. 백업 전용 키를 만들어 서버 기기에 등록한다. launchd가 사람 없이 쓰는 키라 암호를 걸지 않는다. 서버 기기는 이 키로 온 접속에 백업 폴더의 파일만 보낸다.

   ```sh
   ssh-keygen -t ed25519 -N '' -C ddadak-backup -f ~/.ssh/ddadak_backup
   printf '%s %s\n' "restrict,command=\"tar -C ddadak/backup --exclude '*.partial' -cf - .\"" "$(cat ~/.ssh/ddadak_backup.pub)" | ssh <서버 기기> 'cat >> ~/.ssh/authorized_keys'
   ```

2. 노트북의 `~/.ssh/config`에 아래를 더한다. `pull-backup.sh`는 `ddadak-backup`이라는 이름으로 접속한다.

   ```
   Host ddadak-backup
     HostName <서버 기기의 Tailscale 주소>
     User <서버 전용 사용자>
     IdentityFile ~/.ssh/ddadak_backup
     IdentitiesOnly yes
   ```

3. 손으로 한 번 접속한다. 호스트 키를 물으면 `yes`를 입력한다. launchd의 실행은 물음에 답하지 못해, 처음 보는 호스트 키이면 실패한다.

   ```sh
   ssh -T ddadak-backup | tar -tf -
   ```

4. 사본 폴더를 만들고 Time Machine에서 뺀다. Time Machine에 들어가면 7일 뒤에도 사본이 남는다. 사본 폴더는 클라우드 동기화 폴더 밖에 둔다.

   ```sh
   mkdir -p ~/ddadak-backup && chmod 700 ~/ddadak-backup
   tmutil addexclusion ~/ddadak-backup
   ```

5. 스크립트를 복사하고 launchd에 등록한다. 등록하면 바로 한 번 실행한다. `pull-backup.sh`가 바뀌면 첫 두 줄을 다시 실행한다.

   ```sh
   mkdir -p ~/.local/bin ~/Library/LaunchAgents
   cp server/infra/backup/pull-backup.sh ~/.local/bin/ddadak-pull-backup
   cp server/infra/backup/cloud.ddadak.pull-backup.plist ~/Library/LaunchAgents/
   launchctl bootstrap gui/$(id -u) ~/Library/LaunchAgents/cloud.ddadak.pull-backup.plist
   ```

| 확인 명령 | 기대 결과 |
|---|---|
| `ssh ddadak-backup 'cat ddadak/env/api.env' \| tar -tf -` | 백업 파일의 이름만 나온다. 다른 명령을 보내도 같다 |
| `ssh -W localhost:22 ddadak-backup` | `open failed: administratively prohibited` |
| `tail -1 ~/Library/Logs/ddadak-pull-backup.log` | 방금 시각과 `가져오기 성공` |
| `cd ~/ddadak-backup && shasum *`, 서버 기기에서 `cd ~/ddadak/backup && shasum *` | 같은 이름의 파일은 값이 같다 |
| `tmutil isexcluded ~/ddadak-backup` | `[Excluded]` |

새 서버 기기로 바꿨으면 노트북에서 `ssh-keygen -R <서버 기기의 Tailscale 주소>`로 옛 호스트 키를 지운다. 그 뒤 1의 둘째 명령(키 등록), 2의 주소 확인, 3을 하고, `launchctl kickstart gui/$(id -u)/cloud.ddadak.pull-backup`을 실행한다.

노트북은 이미 가진 파일을 덮어쓰지 않는다. 노트북이 가져간 뒤에 서버 기기에서 그날의 백업을 다시 실행하면 두 파일의 값이 다르다.

### 10. 배포 켜기
서버 기기의 launchd가 2분마다 `ddadak-deploy --auto`를 실행한다. `main`의 마지막 성공 빌드가 떠 있는 버전보다 새것이면 배포하고, 새 버전이 90초 안에 뜨지 않으면 직전 버전으로 되돌린 뒤 Discord로 알린다. 배포 폴더는 배포할 때마다 바뀌므로, 스크립트를 배포 폴더 밖에 복사해 실행한다.

1. Discord에서 알림을 받을 채널의 설정 → 연동 → 웹후크에서 웹훅을 만들고 주소를 복사한다. `nano ~/ddadak/env/deploy.env`로 `DISCORD_WEBHOOK_URL`에 넣는다. 주소를 가진 사람은 누구나 그 채널에 글을 쓸 수 있으므로 메신저로 보내지 않는다.

2. 스크립트를 설치한다.

   ```sh
   mkdir -p ~/.local/bin ~/Library/LaunchAgents
   cp ~/ddadak/repo/server/infra/deploy/deploy.sh ~/.local/bin/ddadak-deploy
   cp ~/ddadak/repo/server/infra/deploy/cloud.ddadak.deploy.plist ~/Library/LaunchAgents/
   echo 'export PATH="$HOME/.local/bin:$PATH"' >> ~/.zprofile
   exec zsh -l
   ```

3. 손으로 한 번 배포한다. `DDADAK_API_TAG`는 4단계의 명령으로 준다.

   ```sh
   ddadak-deploy $DDADAK_API_TAG
   ```

4. 주기적인 확인을 켠다.

   ```sh
   launchctl bootstrap gui/$(id -u) ~/Library/LaunchAgents/cloud.ddadak.deploy.plist
   ```

| 확인 명령 | 기대 결과 |
|---|---|
| `sed -n 's/^DISCORD_WEBHOOK_URL=\(.*\)/url = "\1"/p' ~/ddadak/env/deploy.env \| curl -s -o /dev/null -w '%{http_code}\n' -K - -H 'Content-Type: application/json' -d '{"content":"배포 알림 시험"}'` | `204`. 채널에 "배포 알림 시험"이 온다 |
| 3의 출력 | 마지막 줄이 `배포했다: <SHA>` |
| `git -C ~/ddadak/repo rev-parse HEAD` | 3에서 배포한 SHA |
| 4를 하고 2분 뒤 `launchctl print gui/$(id -u)/cloud.ddadak.deploy \| grep -E 'runs =\|last exit code'` | `runs`가 `1` 이상이고 `last exit code = 0`이다 |

`deploy.sh`가 바뀌면 `ddadak-deploy --pin`으로 확인을 쉬게 하고, 2의 첫 `cp`를 다시 실행한 뒤 `ddadak-deploy --unpin`을 실행한다. 이 절차 전에 이미 고정되어 있었으면 풀지 않는다. launchd 설정 파일이 바뀌면 2의 둘째 `cp`를 다시 실행하고, `launchctl bootout gui/$(id -u)/cloud.ddadak.deploy` 뒤에 4를 다시 실행한다.

### 11. 재시동 시험
서버 전용 사용자는 관리자가 아니라 `sudo shutdown`을 쓰지 못한다. 사람이 원격 관리(화면 공유)로 서버 기기에 들어가 Apple 메뉴의 "재시동"을 누른다. 재시동 뒤에는 새로 연 셸에서 4단계의 `export`를 다시 실행한 뒤 확인한다.

| 확인 명령 | 기대 결과 |
|---|---|
| 재시동 뒤 노트북에서 `ssh <서버 기기>` | 사람이 서버 기기에서 아무것도 누르지 않아도 들어가진다 |
| `docker compose ps` | 띄운 서비스가 모두 `(healthy)`다. healthcheck가 없는 서비스는 `Up`이다 |
| `launchctl print gui/$(id -u)/cloud.ddadak.backup \| grep 'runs ='` | 한 줄이 나온다 (백업이 launchd에 등록되어 있다) |
| 재시동하고 2분 뒤 `launchctl print gui/$(id -u)/cloud.ddadak.deploy \| grep -E 'runs =\|last exit code'` | `runs`가 `1` 이상이고 `last exit code = 0`이다 |

## 평소 운영
모든 Compose 명령은 `export DDADAK_API_TAG=...`를 먼저 실행한다. `api`가 떠 있으면 아래 명령으로 떠 있는 태그를 준다. 다른 태그를 주면 `up`이 `api`를 그 태그로 바꾼다. 되돌리거나 고정한 버전도 바뀐다. 4단계의 명령(`main`의 마지막 성공 빌드)은 `api`가 아직 없을 때와 "운영 DB 비우기"에서만 쓴다.

```sh
export DDADAK_API_TAG=$(docker inspect ddadak-api-1 --format '{{.Config.Image}}' | cut -d: -f2)
```

| 할 일 | 명령 | 확인 명령과 기대 결과 |
|---|---|---|
| 상태 보기 | `docker compose ps` | 모든 서비스가 `Up`이고, healthcheck가 있는 서비스는 `(healthy)`다 |
| 로그 보기 | `docker compose logs --tail 100 <서비스>` | 마지막 로그 100줄이 나온다 |
| 서비스 하나 다시 띄우기 | `docker compose restart <서비스>` | `docker compose ps`에서 그 서비스가 다시 `(healthy)`다. healthcheck가 없는 서비스는 `Up`이다 |
| Nginx 설정 반영 | 배포 폴더의 `server/infra/nginx/`가 바뀐 뒤 `docker compose exec nginx nginx -t && docker compose exec nginx nginx -s reload` | `nginx -t`가 `test is successful`이고, 노트북에서 `curl -s https://api.ddadak.cloud/`가 `DEFAULT_NOT_FOUND` JSON이다. `nginx -t`가 실패하면 옛 설정으로 계속 돈다 |
| 접속 기록 보기 | `docker compose logs --tail 100 --no-log-prefix nginx` | 요청마다 JSON 한 줄이다. 시각은 UTC다 |
| 디스크 보기 | `df -h /`, `docker system df` | 디스크 사용률이 80% 미만이다 |
| 데이터 보기 | `docker exec -it ddadak-postgres-1 psql -U <GitHub 아이디>_ro -d ddadak` | 조회만 된다. 저장, 수정, 삭제는 `permission denied`다 |
| 백업 보기 | `tail -3 ~/Library/Logs/ddadak-backup.log`, `ls -l ~/ddadak/backup` | 마지막 줄이 오늘 03:00의 `백업 성공`이다. 오늘 날짜의 파일 둘이 있고, 7일 전 날짜의 파일이 없다 |
| 노트북의 사본 보기 | 노트북에서 `tail -3 ~/Library/Logs/ddadak-pull-backup.log`, `ls -l ~/ddadak-backup` | 마지막 줄이 `가져오기 성공`이다. 가져온 날짜의 파일 둘이 있다 |
| macOS 업데이트 설치 | UT 시간을 피해 원격 관리(화면 공유)로 "소프트웨어 업데이트"에서 설치한다 | 설치와 재시동 뒤 `docker compose ps`가 설치 전과 같다 |

### 배포하기
`main`에 앱의 변경을 병합하면, 빌드가 성공하고 2분 안에 서버 기기가 배포를 시작한다. 배포하는 동안 요청이 끊긴다. 아래 명령은 사람이 끼어들 때 쓴다.

| 할 일 | 명령 | 확인 명령과 기대 결과 |
|---|---|---|
| 배포 기록 보기 | `grep -E '배포했다\|되돌렸다\|뜨지 않\|못했다\|거절' ~/Library/Logs/ddadak-deploy.log \| tail` | 마지막 배포의 시각과 SHA가 나온다. `tail -50 ~/Library/Logs/ddadak-deploy.log`는 Docker의 오류까지 보여 준다 |
| 떠 있는 버전 보기 | `docker inspect ddadak-api-1 --format '{{.Config.Image}}'` | 콜론 뒤가 SHA다 |
| 배포할 수 있는 버전 보기 | `curl -s 'https://api.github.com/repos/DDD-Community/DDD_14_TTADAK/actions/workflows/server-cd.yml/runs?branch=main&event=push&status=success&per_page=10' \| jq -r '.workflow_runs[] \| .head_sha + " " + .display_title'` | 최근 빌드의 SHA와 제목이 새것부터 나온다 |
| 손으로 배포하기 | `ddadak-deploy <40자의 SHA>` | 마지막 줄이 `배포했다: <SHA>`다. 마지막 성공 빌드보다 옛 버전은 고정하지 않으면 2분 안에 주기적인 확인이 바꾼다 |
| 고정 여부 보기 | `ls ~/ddadak/deploy/pinned` | 고정했으면 경로가, 아니면 `No such file or directory`가 나온다 |

손으로 한 배포를 `Ctrl+C`로 끊지 않는다. 헬스 체크와 되돌리기가 함께 멈춘다. SSH가 끊기면 스크립트는 끝까지 돌고 결과를 로그에 남긴다.

### 되돌리고 고정하기
새 버전이 떴지만 기능이 고장 났을 때 쓴다. 고정하지 않으면 2분 안에 주기적인 확인이 고장 난 버전을 다시 배포한다.

1. 고정한다. 이미 시작한 배포가 있으면 명령이 그 배포가 끝날 때까지 기다린다.

   ```sh
   ddadak-deploy --pin
   ```

2. 직전 버전의 SHA를 찾아 배포한다. 배포 기록의 `배포한다: <직전 SHA> -> <지금 SHA>`에 있다.

   ```sh
   grep '배포한다' ~/Library/Logs/ddadak-deploy.log | tail -3
   ddadak-deploy <직전 SHA>
   ```

3. 손으로 반영한 설정이 배포 폴더에서 빠졌는지 본다. 배포 폴더도 직전 SHA로 돌아가므로, 그 뒤에 반영한 Nginx와 Compose의 변경이 빠진다. 떠 있는 `nginx`는 새 설정으로 계속 돌다가 다시 뜰 때 옛 설정을 읽는다.

   ```sh
   git -C ~/ddadak/repo fetch -q origin
   git -C ~/ddadak/repo diff --stat HEAD origin/main -- server/infra/nginx server/infra/compose.yaml
   ```

   출력이 있으면 "`server/infra/`만 바뀐 병합 반영하기"의 2와 3을 한다. 고정은 풀지 않는다. 고장의 원인이 그 설정이면 하지 않는다.

4. 고친 버전의 빌드가 성공하면 고정을 푼다. 그 전에 풀면 고장 난 버전이 다시 배포된다.

   ```sh
   ddadak-deploy --unpin
   ```

| 확인 명령 | 기대 결과 |
|---|---|
| 1 뒤에 `ls ~/ddadak/deploy/pinned` | 경로가 나온다 |
| 2의 출력 | 마지막 줄이 `배포했다: <직전 SHA>` |
| 4를 하고 5분 뒤 `docker inspect ddadak-api-1 --format '{{.Config.Image}}'` | 고친 버전의 SHA다 |

DB는 되돌아가지 않는다. "되돌릴 수 있게 마이그레이션 쓰기"를 따르지 않은 마이그레이션이 있었으면 직전 버전이 뜨지 않는 경우가 있다.

### `server/infra/`만 바뀐 병합 반영하기
배포 스크립트는 `api`만 바꾼다. `nginx`, `postgres`, `cloudflared`, 스크립트의 변경은 앱의 변경과 같은 병합에 있어도 사람이 반영한다.

도는 빌드가 있으면 그 빌드가 배포된 뒤에 시작한다. 먼저 반영하면, 나중에 배포되는 그 빌드의 SHA로 배포 폴더가 돌아가 반영한 변경이 빠진다. 아래 명령이 `completed`를 출력하면 도는 빌드가 없다.

```sh
curl -s 'https://api.github.com/repos/DDD-Community/DDD_14_TTADAK/actions/workflows/server-cd.yml/runs?branch=main&event=push&per_page=1' | jq -r '.workflow_runs[0].status'
```

1. 고정하고, 떠 있는 태그를 준다. 이미 고정되어 있었으면 4를 하지 않는다.

   ```sh
   ddadak-deploy --pin
   export DDADAK_API_TAG=$(docker inspect ddadak-api-1 --format '{{.Config.Image}}' | cut -d: -f2)
   ```

2. 바뀐 파일을 보고 배포 폴더를 `main`으로 맞춘다. 앱과 함께 병합한 변경은 배포 스크립트가 이미 폴더에 받아 두어 `diff`에 나오지 않는다. 그때는 PR의 바뀐 파일을 본다.

   ```sh
   git -C ~/ddadak/repo fetch -q origin
   git -C ~/ddadak/repo diff --stat HEAD origin/main -- server/infra
   git -C ~/ddadak/repo checkout -q --detach origin/main
   docker compose config -q; echo $?
   ```

   `0`이 나와야 다음으로 간다.

3. 바뀐 파일에 맞는 일을 한다.

   | 바뀐 파일 | 할 일 | 확인 명령과 기대 결과 |
   |---|---|---|
   | `nginx/` | "평소 운영" 표의 "Nginx 설정 반영" | 그 표와 같다 |
   | `compose.yaml` | `docker compose up -d <바뀐 서비스>` | `docker compose ps`에서 그 서비스가 `(healthy)`다. healthcheck가 없는 서비스는 `Up`이다 |
   | `deploy/` | `deploy.sh`면 10단계 2의 첫 `cp`만 실행한다. launchd 설정이면 둘째 `cp` 뒤에 `launchctl bootout gui/$(id -u)/cloud.ddadak.deploy`와 10단계의 4를 실행한다 | `cmp ~/ddadak/repo/server/infra/deploy/deploy.sh ~/.local/bin/ddadak-deploy`의 출력이 없다 |
   | `backup/backup.sh`와 그 launchd 설정 | 8단계의 마지막 문단 | `cmp ~/ddadak/repo/server/infra/backup/backup.sh ~/.local/bin/ddadak-backup`의 출력이 없다 |
   | `backup/pull-backup.sh`와 그 launchd 설정 | 노트북에서 9단계의 5 | 9단계의 표와 같다 |
   | `db/accounts.sql` | 파일을 다시 실행하지 않는다. 바뀐 문장만 `psql`로 실행한다 | `docker exec ddadak-postgres-1 psql -U postgres -d ddadak -c '\du'`의 계정이 파일과 같다 |

4. 고정을 푼다.

   ```sh
   ddadak-deploy --unpin
   ```

| 확인 명령 | 기대 결과 |
|---|---|
| 2 뒤에 `git -C ~/ddadak/repo rev-parse HEAD origin/main` | 두 줄이 같다 |
| 3 뒤에 `docker inspect ddadak-api-1 --format '{{.Config.Image}}'` | 1에서 준 태그다 |

### GHCR 토큰 바꾸기
토큰이 만료되기 전이나, 토큰 때문에 이미지를 받지 못할 때 한다.

1. 3단계의 방법으로 새 토큰을 만든다.

2. 새 토큰으로 로그인한다. 옛 토큰을 덮어쓴다.

   ```sh
   docker login ghcr.io -u <토큰을 만든 GitHub 아이디>
   ```

3. GitHub의 같은 화면에서 옛 토큰을 지운다.

| 확인 명령 | 기대 결과 |
|---|---|
| `docker pull -q $(docker inspect ddadak-api-1 --format '{{.Config.Image}}')` | 이미지의 이름이 나온다 |
| 3단계의 GHCR 확인 명령 | 3단계와 같고, 만료일이 새 날짜다 |

### 되돌릴 수 있게 마이그레이션 쓰기
배포 스크립트는 이미지를 되돌리지만 DB는 되돌리지 않는다. 그래서 새 마이그레이션을 적용한 DB에서 바로 앞 버전의 앱도 돌아야 한다(ADR-0016). 앱은 뜰 때 자기가 쓰는 테이블과 컬럼이 DB에 있는지 확인하고, 없으면 뜨지 않는다.

| 하려는 것 | 배포 한 번에 하면 | 쓰는 방법 |
|---|---|---|
| 컬럼 더하기 | 기본값이 없는 `NOT NULL` 컬럼이면 앞 버전의 저장이 실패한다 | `NULL`을 받거나 기본값을 준다. `NOT NULL`은 다음 배포에서 더한다 |
| 컬럼이나 테이블 지우기 | 앞 버전이 뜨지 않는다 | 첫 배포에서 앱이 쓰지 않게 하고, 다음 배포에서 지운다. 지울 컬럼이 기본값 없는 `NOT NULL`이면 첫 배포에서 `NULL`을 받게 바꾼다 |
| 컬럼의 이름이나 타입 바꾸기 | 앞 버전이 뜨지 않거나 저장이 실패한다 | 배포를 넷으로 나눈다. ① 새 컬럼을 더하고 앱이 두 컬럼에 쓴다. ② 옛 값을 새 컬럼으로 옮기고 앱이 새 컬럼을 읽는다. 쓰기는 여전히 두 컬럼에 한다. ③ 앱이 새 컬럼만 쓴다. ④ 옛 컬럼을 지운다 |
| `UNIQUE`, `CHECK`, 외래 키 더하기 | 앞 버전이 어기는 값을 저장하면 실패한다 | 첫 배포에서 앱이 조건을 지키게 하고, 다음 배포에서 제약을 더한다 |

| 확인할 것 | 기대 결과 |
|---|---|
| 새 마이그레이션을 적용한 로컬 DB에 `main`의 앱을 `prod` 프로필로 띄운다 | 앱이 뜨고 저장이 된다 |

UT를 시작하기 전에 첫 마이그레이션 파일을 고치는 것은 예외다(아래 "운영 DB 비우기").

### 복원 연습
운영 DB를 건드리지 않고, 백업 파일이 실제로 되살아나는지 임시 컨테이너에서 확인한다. `DAY`에는 확인할 백업의 날짜를 넣는다.

```sh
DAY=$(date +%Y%m%d)
DB=ddadak-restore-test
docker run -d --rm --name $DB --network none -e POSTGRES_PASSWORD=restore-test "$(docker inspect ddadak-postgres-1 --format '{{.Config.Image}}')"
until docker exec $DB pg_isready -q -h 127.0.0.1 -U postgres; do sleep 1; done
docker exec -i $DB psql -q -U postgres -d postgres < ~/ddadak/backup/globals-$DAY.sql
docker exec -i $DB pg_restore -U postgres -d postgres --create --exit-on-error < ~/ddadak/backup/ddadak-$DAY.dump; echo $?
```

| 확인 명령 | 기대 결과 |
|---|---|
| `psql` 줄의 출력 | `role "postgres" already exists` 오류 하나만 나온다. 정상이다 |
| `pg_restore` 줄의 출력 | `0` |
| `docker exec $DB psql -U kwakseobang_ro -d ddadak -c 'SELECT count(*) FROM member'` | 운영 DB의 그날 회원 수와 비슷한 수가 나온다 |
| `docker exec $DB psql -U ddadak_app -d ddadak -c 'DROP TABLE member'` | `must be owner of table member` |

확인이 끝나면 `docker stop $DB`로 지운다. 컨테이너와 데이터가 함께 지워진다.

### 운영 DB 비우기
UT(2026-12-19)를 시작하기 전까지만 쓴다(ADR-0016). 첫 마이그레이션 파일(`V202612151602__init.sql`)을 고친 이미지는 DB를 비우기 전까지 뜨지 않는다. `api`의 로그에 `Migration checksum mismatch for migration version 202612151602`가 나온다. DB를 비우면 회원과 자료가 모두 사라진다. UT를 시작한 뒤에는 적용한 파일을 고치지 않고 새 마이그레이션 파일을 더한다.

첫 파일을 고친 빌드가 성공하면 주기적인 확인이 그 버전을 배포했다가 되돌리고 Discord로 알린다. 이 절차에서는 정상이다.

1. 고정한다. 고정하지 않으면 테이블을 지우는 동안 주기적인 확인이 `api`를 다시 띄우는 경우가 있다.

   ```sh
   ddadak-deploy --pin
   ```

2. 첫 파일을 고친 이미지의 태그를 준다. 4단계의 첫 명령은 `main`의 마지막 성공 빌드를 준다. 옛 태그로 띄우면 옛 테이블이 다시 생긴다.

   ```sh
   export DDADAK_API_TAG=$(curl -s 'https://api.github.com/repos/DDD-Community/DDD_14_TTADAK/actions/workflows/server-cd.yml/runs?branch=main&status=success&per_page=1' | jq -r '.workflow_runs[0].head_sha')
   git -C ~/ddadak/repo fetch -q origin
   git -C ~/ddadak/repo diff --stat $DDADAK_API_TAG origin/main -- server/src/main/resources/db/migration
   ```

   마지막 명령의 출력이 없어야 다음으로 간다. 출력이 있으면 첫 파일을 고친 이미지의 빌드가 끝나지 않은 것이다. 빌드가 끝난 뒤 2를 다시 한다.

3. `api`를 멈추고 테이블을 모두 지운다. Flyway의 기록 테이블(`flyway_schema_history`)도 지워진다. `DROP SCHEMA`는 쓰지 않는다. 스키마를 지우면 `ddadak_app`과 `_ro` 계정에 권한을 주는 설정도 사라진다.

   ```sh
   docker compose stop api
   docker exec -i ddadak-postgres-1 psql -v ON_ERROR_STOP=1 -U ddadak_migrator -d ddadak <<'SQL'
   SELECT 'DROP TABLE ' || string_agg(format('%I', tablename), ', ') FROM pg_tables WHERE schemaname = 'public' \gexec
   SQL
   docker exec ddadak-postgres-1 psql -U postgres -d ddadak -c '\dt'
   ```

   마지막 명령이 `Did not find any tables.`를 출력해야 다음으로 간다.

4. 배포 폴더를 새 태그로 맞추고 `api`를 띄운다. Flyway가 테이블을 다시 만든다.

   ```sh
   git -C ~/ddadak/repo checkout -q --detach $DDADAK_API_TAG
   docker compose up -d api
   ```

5. `api`가 `UP`이면 백업을 바로 한 번 실행한다. 비우기 전에 만든 백업으로 되살리면 옛 첫 파일의 기록도 되살아나, 지금 이미지가 `Migration checksum mismatch`로 뜨지 않는다.

   ```sh
   launchctl kickstart gui/$(id -u)/cloud.ddadak.backup
   ```

6. 아래 확인이 끝나면 고정을 푼다. 이 절차 전에 이미 고정되어 있었으면 풀지 않는다.

   ```sh
   ddadak-deploy --unpin
   ```

| 확인 명령 | 기대 결과 |
|---|---|
| `docker inspect ddadak-api-1 --format '{{.Config.Image}}'` | 2에서 준 태그다 |
| `docker compose exec nginx wget -q -O - http://api:8080/actuator/health` | 90초 안에 `{"status":"UP"}` |
| `docker exec ddadak-postgres-1 psql -U postgres -d ddadak -c '\dt'` | 테이블 9개와 `flyway_schema_history`가 있고, `Owner`가 모두 `ddadak_migrator`다 |
| `docker exec ddadak-postgres-1 psql -U kwakseobang_ro -d ddadak -c 'SELECT count(*) FROM member'` | `0` |
| `docker exec ddadak-postgres-1 psql -U ddadak_app -d ddadak -c 'DELETE FROM member'` | `DELETE 0` (`ddadak_app`의 권한이 남아 있다) |
| `docker exec ddadak-postgres-1 psql -U ddadak_app -d ddadak -c 'DROP TABLE member'` | `must be owner of table member` |
| `tail -1 ~/Library/Logs/ddadak-backup.log` | 방금 시각과 `백업 성공` |

## 장애 대응

| 증상 | 확인 명령 | 대응과 기대 결과 |
|---|---|---|
| 서비스가 `(healthy)`가 아니거나 계속 재시작한다 | `docker compose ps`, `docker compose logs --tail 200 <서비스>` | 로그로 원인을 본 뒤 `docker compose up -d <서비스>`. `docker compose ps`에서 `(healthy)`다. healthcheck가 없는 서비스는 `Up`이다 |
| 브라우저나 `curl`에 Cloudflare 오류 1033(HTTP 530)이 나온다 | `docker compose ps cloudflared`, `docker compose logs --tail 50 cloudflared` | Cloudflare에 이어진 `cloudflared`가 없다. `docker compose up -d cloudflared` 뒤 로그에 `Registered tunnel connection`이 나온다. 로그에 `Provided Tunnel token is not valid`가 있으면 처음 구축 7단계의 3과 4를 다시 한다 |
| 브라우저나 `curl`에 Cloudflare의 502 화면(HTML)이 나온다 | `docker compose ps nginx`, `docker compose logs cloudflared` | `cloudflared`는 떠 있고 `nginx`에 닿지 못한다. `docker compose up -d nginx` 뒤 `docker compose ps`에서 `(healthy)`다 |
| API가 503 `DEFAULT_SERVICE_UNAVAILABLE`을 돌려준다 | `docker compose ps api`, `docker compose logs --no-log-prefix nginx \| grep '"status":"503"' \| tail -5` | 앱이 답하지 못했다. `upstream_status`가 비어 있으면 `api` 컨테이너가 없거나 멈춰 있다. `502`면 앱이 뜨는 중이거나 연결을 거절했다. `504`면 앱이 60초 안에 답하지 않았거나 연결되지 않았다. `docker compose logs --tail 200 api`로 원인을 본 뒤 `docker compose up -d api`. 90초 안에 `/actuator/health`가 `UP`이다 |
| 재시동 뒤 컨테이너가 없다 | `orb status` | `Running`이 아니면 `orb start` 뒤 `docker compose up -d <서비스>`. `docker compose ps`에서 `(healthy)`다. healthcheck가 없는 서비스는 `Up`이다 |
| `docker`를 찾지 못한다 | `echo $PATH` | 셸을 열어 다시 들어간다(`ssh <서버 기기>`). `~/.zprofile`이 OrbStack의 PATH를 더한다 |
| SSH로 들어가지 못한다 | 노트북에서 `tailscale status` | 서버 기기가 `offline`이면 원격 관리도 닿지 않는다. 사람이 서버 기기 앞에서 Tailscale과 네트워크를 확인한다 |
| 디스크가 부족하다 | `df -h /`, `docker system df` | `docker image prune`으로 쓰지 않는 이미지를 지운다. 볼륨은 지우지 않는다(아래 "하면 안 되는 것") |
| Discord에 "배포에 실패해 되돌렸습니다"가 왔다 | `tail -50 ~/Library/Logs/ddadak-deploy.log` | 서버는 직전 버전으로 돌고 있다. 되돌릴 때 새 버전의 컨테이너 로그가 사라지므로, 배포 기록에 원인이 없으면 그 SHA를 로컬에서 `prod` 프로필로 띄워 본다. 고친 버전을 병합하면 서버 기기가 배포한다. 원인이 서버 기기에 있었으면 고친 뒤 `ddadak-deploy <실패한 SHA>`를 실행한다. 마지막 줄이 `배포했다`다 |
| Discord에 "서버가 멈춰 있습니다"가 왔다 | `docker compose ps`, `docker compose logs --tail 200 api`, `df -h /` | `ddadak-deploy --pin` 뒤 로그로 원인을 고친다. `postgres`가 멈췄으면 먼저 살린다. `ddadak-deploy <뜨던 SHA>`의 마지막 줄이 `배포했다`면 `ddadak-deploy --unpin`을 실행한다. 이 절차 전에 이미 고정되어 있었으면 풀지 않는다. 원인이 새 버전이 아니었으면(예: `postgres`가 멈춤) `ddadak-deploy <실패한 SHA>`로 새 버전을 다시 배포한다. 주기적인 확인은 실패한 SHA를 배포하지 않는다. 새 마이그레이션 때문에 앞 버전이 뜨지 않으면 고친 새 버전을 병합해 배포한다 |
| Discord에 "이미지를 받지 못했습니다"가 왔다 | `tail -20 ~/Library/Logs/ddadak-deploy.log`, `df -h /` | 서버는 지금 버전으로 돌고 있다. 로그가 `unauthorized`나 `denied`면 토큰이 만료됐거나 지워진 것이라 "GHCR 토큰 바꾸기"를 한다. `not found`면 그 SHA의 이미지가 없다. 디스크가 찼으면 "디스크가 부족하다"를 따른다. 고치면 2분 안에 주기적인 확인이 배포하고 로그에 `배포했다`가 나온다 |
| 병합했는데 배포되지 않고 알림도 없다 | `ls ~/ddadak/deploy/pinned`, `cat ~/ddadak/deploy/failed`, `tail -5 ~/Library/Logs/ddadak-deploy.log`, `launchctl print gui/$(id -u)/cloud.ddadak.deploy \| grep -E 'state =\|last exit code'` | GitHub Actions에서 `server-cd`가 성공했는지 먼저 본다. `pinned`가 있으면 고정 중이다. `failed`에 그 SHA가 있으면 되돌린 버전이다. 로그에 `GitHub에 마지막 성공 빌드를 묻지 못했다`가 이어지면 서버 기기의 인터넷을 확인한다. `state = running`이 10분 넘게 이어지면 `launchctl kickstart -k gui/$(id -u)/cloud.ddadak.deploy`로 끊고 다시 실행한다. 배포하던 중에 끊었으면 새 버전이 헬스 체크 없이 떠 있으므로, 바로 아래 줄의 확인과 대응을 한다. `launchctl`이 찾지 못하면 10단계의 4를 다시 한다. 고치면 로그에 `배포했다`가 나온다 |
| 배포하는 도중에 서버 기기가 꺼졌다 | 재시동 뒤 `tail -5 ~/Library/Logs/ddadak-deploy.log`, `docker compose exec nginx wget -q -O - http://api:8080/actuator/health` | 새 버전이 헬스 체크 없이 뜬다. 90초 안에 `UP`이 아니면 로그의 `배포한다: <직전 SHA> -> <새 SHA>`에 있는 직전 SHA로 "되돌리고 고정하기"를 한다 |
| 백업이 실패하거나 오늘의 백업이 없다 | `tail -20 ~/Library/Logs/ddadak-backup.log`, `docker ps`, `df -h /` | 로그의 오류를 고친 뒤 `launchctl kickstart gui/$(id -u)/cloud.ddadak.backup`. 로그의 마지막 줄이 `백업 성공`이다. 로그에 오늘의 줄이 없으면 `launchctl print gui/$(id -u)/cloud.ddadak.backup`으로 등록을 확인하고, 없으면 8단계를 다시 한다. `state = running`이면 앞의 백업이 멈춰 있는 것이라 `launchctl kickstart -k gui/$(id -u)/cloud.ddadak.backup`으로 끊고 다시 실행한다. 7일 넘게 실패하면 백업이 하나도 남지 않는다 |
| 노트북의 가져오기가 실패한다 | 노트북에서 `tail -20 ~/Library/Logs/ddadak-pull-backup.log`, `tailscale status` | 오류를 고친 뒤 `launchctl kickstart gui/$(id -u)/cloud.ddadak.pull-backup`. 로그의 마지막 줄이 `가져오기 성공`이다 |
| DB의 데이터가 사라졌거나 `postgres`가 뜨지 않는다 | `docker compose logs --tail 200 postgres` | 아래 "백업으로 되살리기"를 따른다 |

### 백업으로 되살리기
되살리면 지금 DB의 내용은 모두 사라지고 백업한 때의 내용으로 돌아간다. 그 뒤의 변경은 잃고, 그 사이에 지운 정보는 되살아난다. 지운 정보를 다시 지우는 절차는 정하지 않았다(ADR-0016). 데이터가 사라진 DB에서 백업을 손으로 실행하면 그날의 정상 백업을 덮어쓴다.

1. 고정한다. 고정하지 않으면 되살리는 동안 주기적인 확인이 `api`를 다시 띄워 복원이 실패하는 경우가 있다. 새 서버 기기라 `ddadak-deploy`가 아직 없으면 건너뛴다.

   ```sh
   ddadak-deploy --pin
   ```

2. 되살릴 백업을 고른다. 파일 둘이 모두 있는 날짜여야 한다.

   ```sh
   ls -l ~/ddadak/backup
   DAY=YYYYMMDD
   ```

   서버 기기를 통째로 잃었으면 새 서버 기기에서 처음 구축의 1~4단계를 먼저 한다. 그 뒤 새 서버 기기에서 `mkdir -p -m 700 ~/ddadak/backup`을 실행하고, 노트북에서 `scp ~/ddadak-backup/*-YYYYMMDD.* <서버 기기>:ddadak/backup/`로 사본을 보낸다.

3. 앱과 DB를 멈추고 지금 볼륨을 복사해 둔다. 날짜를 잘못 골랐거나 일부 데이터만 사라졌을 때 돌아갈 원본이다.

   ```sh
   docker compose stop api postgres
   OLD=ddadak-postgres-old-$(date +%Y%m%d-%H%M)
   docker run --rm -v ddadak-postgres-data:/from:ro -v $OLD:/to alpine:3.20 cp -a /from/. /to/; echo $?
   ```

   `0`이 나와야 다음으로 간다.

4. DB를 띄운다. 3을 하기 전에 `postgres`가 떴으면 아래 명령만 실행한다.

   ```sh
   docker compose up -d --wait postgres
   ```

   `postgres`가 뜨지 않던 때만 새 볼륨으로 띄운다. "하면 안 되는 것"의 `docker volume rm`을 쓰는 예외는 이 단계와 아래의 복사본 지우기뿐이다.

   ```sh
   docker compose rm -sf api postgres
   docker volume rm ddadak-postgres-data
   docker compose up -d --wait postgres
   ```

5. 계정을 먼저, DB를 다음에 복원한다.

   ```sh
   docker exec -i ddadak-postgres-1 psql -q -U postgres -d postgres < ~/ddadak/backup/globals-$DAY.sql
   docker exec -i ddadak-postgres-1 pg_restore -U postgres -d postgres --clean --if-exists --create --exit-on-error < ~/ddadak/backup/ddadak-$DAY.dump; echo $?
   ```

6. 앱을 띄운다. 서버 기기를 통째로 잃었으면 `api.env`의 값도 없으므로 처음 구축의 6단계를 하고, 7단계로 바깥 연결을 다시 하고, 8단계로 백업을 다시 켜고, 노트북은 9단계의 "새 서버 기기로 바꿨으면"을 따르고, 10단계로 배포를 켠다.

   ```sh
   docker compose up -d api
   ```

7. 아래 확인이 끝나면 고정을 푼다. 1을 건너뛰었으면 이것도 건너뛴다. 이 절차 전에 이미 고정되어 있었으면 풀지 않는다. 풀면 고장 나서 되돌린 버전이 다시 배포된다.

   ```sh
   ddadak-deploy --unpin
   ```

| 확인 명령 | 기대 결과 |
|---|---|
| 5의 `psql` 줄의 출력 | `role "..." already exists` 오류만 나온다. 정상이다 |
| 5의 `pg_restore` 줄의 출력 | `0` |
| `docker compose exec nginx wget -q -O - http://api:8080/actuator/health` | 90초 안에 `{"status":"UP"}`. 로그에 `password authentication failed`가 있으면 백업한 뒤에 비밀번호를 바꾼 것이다. 6단계의 3으로 `api.env`의 비밀번호를 다시 넣는다. `Migration checksum mismatch`가 있으면 DB를 비우기 전의 백업이다. 비운 뒤의 백업으로 다시 되살린다 |
| `docker exec ddadak-postgres-1 psql -U kwakseobang_ro -d ddadak -c 'SELECT count(*) FROM member'` | 백업한 때의 회원 수 |
| `docker exec ddadak-postgres-1 psql -U ddadak_app -d ddadak -c 'DROP TABLE member'` | `must be owner of table member` |

3에서 복사한 볼륨은 7일 안에 `docker volume rm <복사한 볼륨의 이름>`으로 지운다. 이 볼륨에도 회원의 정보가 있다. 이름은 `docker volume ls`에서 `ddadak-postgres-old-`로 시작한다.

## 하면 안 되는 것

| 하면 안 되는 것 | 이유 | 출처 |
|---|---|---|
| `docker compose down -v` | DB 볼륨(`ddadak-postgres-data`)이 지워진다 | ADR-0016 |
| `docker volume rm ddadak-postgres-data`, `docker volume prune`, `docker system prune --volumes` | `down -v`와 같이 DB 볼륨이 지워진다. 예외는 "백업으로 되살리기"에 적은 것뿐이다 | ADR-0016의 `down -v`와 같은 이유 |
| `compose.yaml`에 `ports`를 더하기 | 포트가 `0.0.0.0`에 열려 서버 기기 밖에서 닿는다 | ADR-0016 |
| 이미지에 `latest` 태그를 쓰기 | 재시작할 때 버전이 바뀐다 | ADR-0016 |
| 홈 폴더나 `docker.sock`을 컨테이너에 마운트하기 | 컨테이너가 서버 전용 사용자의 파일이나 Docker 전체에 닿는다 | ADR-0016 |
| env 파일을 저장소, 이미지, 클라우드 동기화 폴더에 두기 | 비밀 값이 밖으로 나간다 | ADR-0016 |
| 백업 파일을 `~/ddadak/backup/`, `~/ddadak-backup/` 밖에 복사하기 | 7일 뒤에도 지워지지 않는다 | 처리방침 제5조 |
| 공유기의 포트를 열거나 UPnP를 켜기 | 밖에서 서버 기기에 닿는다 | ADR-0016 |
| macOS 업데이트의 자동 설치를 켜기 | 서버 기기가 새벽에 혼자 재시동한다 | ADR-0016 |
| GHCR 토큰에 `read:packages` 밖의 권한을 주기 | 서버 기기가 뚫리면 저장소나 이미지까지 바뀐다 | ADR-0016 |
| UT 중에 `server/`의 PR을 병합하기 | 배포가 UT 중에 요청을 끊는다 | ADR-0016 |
| 저장소에 서버 기기의 이름, 주소, 계정 이름을 적기 | 저장소가 공개 저장소다 | #267 spec |
