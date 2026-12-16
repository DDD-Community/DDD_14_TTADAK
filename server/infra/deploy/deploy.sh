#!/bin/sh
# 서버 기기: api를 커밋 SHA의 이미지로 바꾸고, 뜨지 않으면 직전 버전으로 되돌린다.
# launchd(cloud.ddadak.deploy.plist)가 2분마다 --auto로 실행한다. 사용법은 ../README.md(런북)에 있다.
set -eu
# 600으로 체크아웃한 Nginx 설정은 컨테이너의 사용자가 읽지 못한다
umask 022
# launchd의 PATH에는 OrbStack의 docker가 없다
PATH="$HOME/.orbstack/bin:$PATH"
# 배포하는 도중에 SSH가 끊겨도 헬스 체크와 되돌리기까지 마친다
trap '' HUP

repo="$HOME/ddadak/repo"
state="$HOME/ddadak/deploy"
env_file="$HOME/ddadak/env/deploy.env"
log_file="$HOME/Library/Logs/ddadak-deploy.log"
image=ghcr.io/ddd-community/ttadak-server
builds_url='https://api.github.com/repos/DDD-Community/DDD_14_TTADAK/actions/workflows/server-cd.yml/runs?branch=main&event=push&status=success&per_page=1'
health_timeout=90
keep_images=5

# 로그와 화면에 함께 남긴다. 디스크가 가득 차 남기지 못해도 되돌리기를 멈추지 않는다
say() {
  line="$(date '+%Y-%m-%d %H:%M:%S') $1"
  echo "$line" || :
  (exec >&3 && echo "$line") 2> /dev/null || :
}

usage() {
  echo "사용법: ddadak-deploy <40자의 커밋 SHA> | --auto | --pin | --unpin" >&2
  exit 1
}

notify() {
  webhook=$(sed -n 's/^DISCORD_WEBHOOK_URL=//p' "$env_file" 2> /dev/null) || webhook=
  if [ -z "$webhook" ]; then
    say "Discord에 알리지 못했다: 웹훅 주소가 없다"
    return 1
  fi
  body=$(jq -n --arg content "$1" '{content: $content}')
  # 주소는 인자로 넘기면 프로세스 목록에, curl의 오류를 남기면 로그에 보인다
  code=0
  status=$(printf 'url = "%s"\n' "$webhook" |
    curl -sf -m 10 -K - -H 'Content-Type: application/json' -d "$body" -o /dev/null -w '%{http_code}' 2> /dev/null) || code=$?
  if [ "$code" -ne 0 ]; then
    say "Discord에 알리지 못했다: curl exit $code, HTTP $status"
    return 1
  fi
}

# api 컨테이너가 없으면 빈 값
running_sha() {
  id=$(docker ps -aq --filter 'name=^/ddadak-api-1$') || return 1
  [ -n "$id" ] || return 0
  ref=$(docker inspect "$id" --format '{{.Config.Image}}') || return 1
  echo "${ref##*:}"
}

latest_build_sha() {
  runs=$(curl -sSf -m 10 "$builds_url") || return 1
  # macOS의 sh에서 echo는 JSON 안의 \n을 실제 줄바꿈으로 바꾼다
  printf '%s\n' "$runs" | jq -er '.workflow_runs[0].head_sha'
}

is_sha() {
  echo "$1" | grep -Eqx '[0-9a-f]{40}'
}

is_failed() {
  grep -qx "$1" "$state/failed" 2> /dev/null
}

mark_failed() {
  is_failed "$1" || echo "$1" >> "$state/failed"
}

clear_failed() {
  is_failed "$1" || return 0
  grep -vx "$1" "$state/failed" > "$state/failed.partial" || :
  mv -f "$state/failed.partial" "$state/failed"
}

start_api() {
  DDADAK_API_TAG="$1" docker compose -f "$repo/server/infra/compose.yaml" up -d --no-deps api
}

is_healthy() {
  deadline=$(($(date +%s) + health_timeout))
  while :; do
    if docker exec ddadak-nginx-1 wget -q -T 3 -O - http://api:8080/actuator/health 2> /dev/null | grep -q '"status":"UP"'; then
      return 0
    fi
    [ "$(date +%s)" -lt "$deadline" ] || return 1
    sleep 2
  done
}

pull() {
  if ! docker image inspect "$image:$1" > /dev/null 2>&1; then
    say "이미지를 받는다: $1"
    if ! docker pull -q "$image:$1"; then
      say "이미지를 받지 못했다: $1"
      # 알린 뒤에만 적는다. 알리지 못했으면 다음 확인이 다시 알린다
      if ! grep -qx "$1" "$state/pull-failed" 2> /dev/null &&
        notify "⚠️ 배포하지 못했습니다. 이미지를 받지 못했습니다: $1. 서버는 지금 버전으로 돌고 있습니다."; then
        echo "$1" > "$state/pull-failed"
      fi
      return 1
    fi
  fi
  rm -f "$state/pull-failed"
}

roll_back() {
  say "뜨지 않았다: $1. 되돌린다: ${3:-없음}"
  mark_failed "$1" || say "되돌린 SHA를 적지 못했다: $1"
  # 배포 폴더를 되돌리지 못해도 api는 되살린다
  git -C "$repo" checkout -q --detach "$2" || say "배포 폴더를 되돌리지 못했다: $2"
  if [ -n "$3" ] && start_api "$3" && is_healthy; then
    say "되돌렸다: $3"
    notify "⚠️ 배포에 실패해 되돌렸습니다. 실패한 버전: $1, 지금 버전: $3" || :
  else
    say "되돌린 버전도 뜨지 않는다: ${3:-없음}"
    notify "🚨 서버가 멈춰 있습니다. 바로 확인해 주세요. 실패한 버전: $1, 되돌린 버전: ${3:-없음}" || :
  fi
}

# 떠 있는 이미지를 지우면 다음 배포가 실패할 때 되돌릴 수 없다
remove_old_images() {
  docker images "$image" --format '{{.CreatedAt}} {{.Tag}}' | sort -r | tail -n +$((keep_images + 1)) |
    while read -r created; do
      tag=${created##* }
      case "$tag" in "$1" | '<none>') continue ;; esac
      docker rmi "$image:$tag" || say "이미지를 지우지 못했다: $tag"
    done
}

deploy() {
  sha=$1
  if ! is_sha "$sha"; then
    say "거절: 40자의 커밋 SHA가 아니다"
    return 1
  fi
  if ! git -C "$repo" fetch -q origin main; then
    say "거절: 저장소에서 main을 가져오지 못했다"
    return 1
  fi
  if ! git -C "$repo" merge-base --is-ancestor "$sha" origin/main 2> /dev/null; then
    say "거절: main에 없는 커밋이다: $sha"
    return 1
  fi
  if [ "$(docker inspect ddadak-nginx-1 --format '{{.State.Status}}' 2> /dev/null)" != running ]; then
    say "거절: nginx가 떠 있지 않아 헬스 체크를 할 수 없다"
    return 1
  fi
  pull "$sha" || return 1

  before_commit=$(git -C "$repo" rev-parse HEAD)
  before_sha=$(running_sha)
  say "배포한다: ${before_sha:-없음} -> $sha"
  if git -C "$repo" checkout -q --detach "$sha" && start_api "$sha" && is_healthy; then
    say "배포했다: $sha"
    clear_failed "$sha"
    remove_old_images "$sha"
  else
    roll_back "$sha" "$before_commit" "$before_sha"
    return 1
  fi
}

# 할 일이 없으면 로그를 남기지 않는다
auto() {
  [ ! -e "$state/pinned" ] || return 0
  if ! now=$(running_sha); then
    say "떠 있는 버전을 읽지 못했다"
    return 1
  fi
  [ -n "$now" ] || return 0
  if ! latest=$(latest_build_sha); then
    say "GitHub에 마지막 성공 빌드를 묻지 못했다"
    return 1
  fi
  if [ "$latest" = "$now" ] || is_failed "$latest"; then
    return 0
  fi
  # 성공한 빌드를 GitHub에서 다시 실행하면 도는 동안 그 앞의 빌드가 마지막 성공이 된다
  if git -C "$repo" merge-base --is-ancestor "$latest" "$now" 2> /dev/null; then
    return 0
  fi
  deploy "$latest"
}

[ $# -eq 1 ] || usage
case "$1" in
  --auto | --pin | --unpin) ;;
  -*) usage ;;
esac

mkdir -p "$state" "$HOME/Library/Logs"
chmod 700 "$state"

case "$1" in
  --pin)
    touch "$state/pinned"
    # 이미 시작한 배포가 있으면 끝날 때까지 기다린다
    lockf -k "$state/lock" true
    echo "고정했다. 주기적인 확인이 배포하지 않는다"
    exit 0
    ;;
  --unpin)
    rm -f "$state/pinned"
    echo "고정을 풀었다. 2분 안에 주기적인 확인이 돈다"
    exit 0
    ;;
esac

if [ -z "${DDADAK_DEPLOY_LOCKED:-}" ]; then
  code=0
  DDADAK_DEPLOY_LOCKED=1 lockf -k -s -t 0 "$state/lock" "$0" "$1" || code=$?
  if [ "$code" -eq 75 ]; then
    echo "다른 배포나 확인이 돌고 있다. 끝난 뒤에 다시 실행한다" >&2
  fi
  exit "$code"
fi

exec 3>&1 >> "$log_file" 2>&1
if [ "$1" = --auto ]; then auto; else deploy "$1"; fi
