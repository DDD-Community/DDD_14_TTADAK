# 운영 런북

개발 기간의 운영 서버를 사람이 손으로 다루는 절차다. 결정과 이유는 ADR-0016(운영 환경과 배포)에 있다. 이 런북의 "서버 기기"와 "서버 전용 사용자"는 ADR-0016의 용어다.

- 저장소가 공개 저장소라, 이 런북은 서버 기기의 이름, 주소, 계정 이름을 적지 않는다. 명령의 `<서버 기기>`는 각자의 SSH 설정에 적은 호스트 이름이다.
- 명령은 서버 전용 사용자로 서버 기기에 SSH로 들어가 연 셸에서 실행한다. `ssh <서버 기기> '명령'`처럼 셸을 열지 않고 실행하면 OrbStack의 `docker`가 PATH에 없다.
- Compose 명령은 어느 폴더에서든 실행한다. 2단계에서 `~/.zprofile`에 넣는 `COMPOSE_FILE`이 운영 Compose 파일을 가리킨다.

```
~/ddadak/                  서버 전용 사용자의 홈 아래, 700
├── repo/                  배포 폴더 (저장소의 체크아웃)
│   └── server/infra/      compose.yaml, nginx/, db/, backup/, 이 런북
├── env/                   비밀 값, 700, 저장소 밖
│   ├── api.env            600
│   ├── postgres.env       600
│   └── cloudflared.env    600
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
| `ls ~/ddadak/repo/server/infra/` | `README.md`, `compose.yaml`, `nginx`, `db`, `backup`이 있다 |
| `echo $COMPOSE_FILE` | `/Users/<서버 전용 사용자>/ddadak/repo/server/infra/compose.yaml` |

배포 폴더를 이미지와 같은 SHA로 맞추는 일은 배포 스크립트(#263)가 한다.

### 3. env 파일 만들기
`umask 077`은 새 폴더를 700, 새 파일을 600으로 만든다. 이미 있는 파일은 덮어쓰지 않는다.

```sh
umask 077
mkdir -p ~/ddadak/env && chmod 700 ~/ddadak ~/ddadak/env
cd ~/ddadak/env
[ -e postgres.env ] || printf 'POSTGRES_PASSWORD=%s\n' "$(openssl rand -hex 32)" > postgres.env
[ -e api.env ] || printf '%s\n' DB_USERNAME= DB_PASSWORD= DB_MIGRATION_USERNAME= DB_MIGRATION_PASSWORD= JWT_SECRET= GOOGLE_CLIENT_ID= ANTHROPIC_API_KEY= TTADAK_CORS_ALLOWED_ORIGINS= > api.env
[ -e cloudflared.env ] || printf 'TUNNEL_TOKEN=\n' > cloudflared.env
chmod 600 *.env
```

| 파일 | 값 |
|---|---|
| `postgres.env` | 위 명령이 마스터 비밀번호를 만든다. 마스터 계정의 이름은 이미지의 기본값 `postgres`다 |
| `api.env` | 이름만 있다. 값은 6단계에서 넣는다 |
| `cloudflared.env` | 이름만 있다. 값은 7단계에서 넣는다 |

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

### 10. 재시동 시험
서버 전용 사용자는 관리자가 아니라 `sudo shutdown`을 쓰지 못한다. 사람이 원격 관리(화면 공유)로 서버 기기에 들어가 Apple 메뉴의 "재시동"을 누른다. 재시동 뒤에는 새로 연 셸에서 4단계의 `export`를 다시 실행한 뒤 확인한다.

| 확인 명령 | 기대 결과 |
|---|---|
| 재시동 뒤 노트북에서 `ssh <서버 기기>` | 사람이 서버 기기에서 아무것도 누르지 않아도 들어가진다 |
| `docker compose ps` | 띄운 서비스가 모두 `(healthy)`다. healthcheck가 없는 서비스는 `Up`이다 |
| `launchctl print gui/$(id -u)/cloud.ddadak.backup \| grep 'runs ='` | 한 줄이 나온다 (백업이 launchd에 등록되어 있다) |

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

1. 첫 파일을 고친 이미지의 태그를 준다. 4단계의 첫 명령은 `main`의 마지막 성공 빌드를 준다. 옛 태그로 띄우면 옛 테이블이 다시 생긴다.

   ```sh
   export DDADAK_API_TAG=$(curl -s 'https://api.github.com/repos/DDD-Community/DDD_14_TTADAK/actions/workflows/server-cd.yml/runs?branch=main&status=success&per_page=1' | jq -r '.workflow_runs[0].head_sha')
   git -C ~/ddadak/repo fetch -q origin
   git -C ~/ddadak/repo diff --stat $DDADAK_API_TAG origin/main -- server/src/main/resources/db/migration
   ```

   마지막 명령의 출력이 없어야 다음으로 간다. 출력이 있으면 첫 파일을 고친 이미지의 빌드가 끝나지 않은 것이다. 빌드가 끝난 뒤 1을 다시 한다.

2. `api`를 멈추고 테이블을 모두 지운다. Flyway의 기록 테이블(`flyway_schema_history`)도 지워진다. `DROP SCHEMA`는 쓰지 않는다. 스키마를 지우면 `ddadak_app`과 `_ro` 계정에 권한을 주는 설정도 사라진다.

   ```sh
   docker compose stop api
   docker exec -i ddadak-postgres-1 psql -v ON_ERROR_STOP=1 -U ddadak_migrator -d ddadak <<'SQL'
   SELECT 'DROP TABLE ' || string_agg(format('%I', tablename), ', ') FROM pg_tables WHERE schemaname = 'public' \gexec
   SQL
   docker exec ddadak-postgres-1 psql -U postgres -d ddadak -c '\dt'
   ```

   마지막 명령이 `Did not find any tables.`를 출력해야 다음으로 간다.

3. `api`를 띄운다. Flyway가 테이블을 다시 만든다.

   ```sh
   docker compose up -d api
   ```

4. `api`가 `UP`이면 백업을 바로 한 번 실행한다. 비우기 전에 만든 백업으로 되살리면 옛 첫 파일의 기록도 되살아나, 지금 이미지가 `Migration checksum mismatch`로 뜨지 않는다.

   ```sh
   launchctl kickstart gui/$(id -u)/cloud.ddadak.backup
   ```

| 확인 명령 | 기대 결과 |
|---|---|
| `docker inspect ddadak-api-1 --format '{{.Config.Image}}'` | 1에서 준 태그다 |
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
| 백업이 실패하거나 오늘의 백업이 없다 | `tail -20 ~/Library/Logs/ddadak-backup.log`, `docker ps`, `df -h /` | 로그의 오류를 고친 뒤 `launchctl kickstart gui/$(id -u)/cloud.ddadak.backup`. 로그의 마지막 줄이 `백업 성공`이다. 로그에 오늘의 줄이 없으면 `launchctl print gui/$(id -u)/cloud.ddadak.backup`으로 등록을 확인하고, 없으면 8단계를 다시 한다. `state = running`이면 앞의 백업이 멈춰 있는 것이라 `launchctl kickstart -k gui/$(id -u)/cloud.ddadak.backup`으로 끊고 다시 실행한다. 7일 넘게 실패하면 백업이 하나도 남지 않는다 |
| 노트북의 가져오기가 실패한다 | 노트북에서 `tail -20 ~/Library/Logs/ddadak-pull-backup.log`, `tailscale status` | 오류를 고친 뒤 `launchctl kickstart gui/$(id -u)/cloud.ddadak.pull-backup`. 로그의 마지막 줄이 `가져오기 성공`이다 |
| DB의 데이터가 사라졌거나 `postgres`가 뜨지 않는다 | `docker compose logs --tail 200 postgres` | 아래 "백업으로 되살리기"를 따른다 |

### 백업으로 되살리기
되살리면 지금 DB의 내용은 모두 사라지고 백업한 때의 내용으로 돌아간다. 그 뒤의 변경은 잃고, 그 사이에 지운 정보는 되살아난다. 지운 정보를 다시 지우는 절차는 정하지 않았다(ADR-0016). 데이터가 사라진 DB에서 백업을 손으로 실행하면 그날의 정상 백업을 덮어쓴다.

1. 되살릴 백업을 고른다. 파일 둘이 모두 있는 날짜여야 한다.

   ```sh
   ls -l ~/ddadak/backup
   DAY=YYYYMMDD
   ```

   서버 기기를 통째로 잃었으면 새 서버 기기에서 처음 구축의 1~4단계를 먼저 한다. 그 뒤 새 서버 기기에서 `mkdir -p -m 700 ~/ddadak/backup`을 실행하고, 노트북에서 `scp ~/ddadak-backup/*-YYYYMMDD.* <서버 기기>:ddadak/backup/`로 사본을 보낸다.

2. 앱과 DB를 멈추고 지금 볼륨을 복사해 둔다. 날짜를 잘못 골랐거나 일부 데이터만 사라졌을 때 돌아갈 원본이다.

   ```sh
   docker compose stop api postgres
   OLD=ddadak-postgres-old-$(date +%Y%m%d-%H%M)
   docker run --rm -v ddadak-postgres-data:/from:ro -v $OLD:/to alpine:3.20 cp -a /from/. /to/; echo $?
   ```

   `0`이 나와야 다음으로 간다.

3. DB를 띄운다. 2를 하기 전에 `postgres`가 떴으면 아래 명령만 실행한다.

   ```sh
   docker compose up -d --wait postgres
   ```

   `postgres`가 뜨지 않던 때만 새 볼륨으로 띄운다. "하면 안 되는 것"의 `docker volume rm`을 쓰는 예외는 이 단계와 아래의 복사본 지우기뿐이다.

   ```sh
   docker compose rm -sf api postgres
   docker volume rm ddadak-postgres-data
   docker compose up -d --wait postgres
   ```

4. 계정을 먼저, DB를 다음에 복원한다.

   ```sh
   docker exec -i ddadak-postgres-1 psql -q -U postgres -d postgres < ~/ddadak/backup/globals-$DAY.sql
   docker exec -i ddadak-postgres-1 pg_restore -U postgres -d postgres --clean --if-exists --create --exit-on-error < ~/ddadak/backup/ddadak-$DAY.dump; echo $?
   ```

5. 앱을 띄운다. 서버 기기를 통째로 잃었으면 `api.env`의 값도 없으므로 처음 구축의 6단계를 하고, 7단계로 바깥 연결을 다시 하고, 8단계로 백업을 다시 켜고, 노트북은 9단계의 "새 서버 기기로 바꿨으면"을 따른다.

   ```sh
   docker compose up -d api
   ```

| 확인 명령 | 기대 결과 |
|---|---|
| 4의 `psql` 줄의 출력 | `role "..." already exists` 오류만 나온다. 정상이다 |
| 4의 `pg_restore` 줄의 출력 | `0` |
| `docker compose exec nginx wget -q -O - http://api:8080/actuator/health` | 90초 안에 `{"status":"UP"}`. 로그에 `password authentication failed`가 있으면 백업한 뒤에 비밀번호를 바꾼 것이다. 6단계의 3으로 `api.env`의 비밀번호를 다시 넣는다. `Migration checksum mismatch`가 있으면 DB를 비우기 전의 백업이다. 비운 뒤의 백업으로 다시 되살린다 |
| `docker exec ddadak-postgres-1 psql -U kwakseobang_ro -d ddadak -c 'SELECT count(*) FROM member'` | 백업한 때의 회원 수 |
| `docker exec ddadak-postgres-1 psql -U ddadak_app -d ddadak -c 'DROP TABLE member'` | `must be owner of table member` |

2에서 복사한 볼륨은 7일 안에 `docker volume rm <복사한 볼륨의 이름>`으로 지운다. 이 볼륨에도 회원의 정보가 있다. 이름은 `docker volume ls`에서 `ddadak-postgres-old-`로 시작한다.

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
| UT 중에 `server/`의 PR을 병합하기 | 배포가 UT 중에 요청을 끊는다 | ADR-0016 |
| 저장소에 서버 기기의 이름, 주소, 계정 이름을 적기 | 저장소가 공개 저장소다 | #267 spec |
