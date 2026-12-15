#!/bin/sh
# 노트북: 서버 기기의 백업을 ~/ddadak-backup/으로 가져오고, 7일이 된 사본을 지운다.
# launchd(cloud.ddadak.pull-backup.plist)가 실행한다. 사용법은 ../README.md(런북)에 있다.
set -eu
umask 077

dir="$HOME/ddadak-backup"
expired=$(date -v-7d +%Y%m%d)
incoming=

finish() {
  code=$?
  [ -z "$incoming" ] || rm -rf "$incoming"
  if [ "$code" -eq 0 ]; then result=성공; else result="실패 (exit $code)"; fi
  echo "$(date '+%Y-%m-%d %H:%M:%S') 가져오기 $result"
}
trap finish EXIT

mkdir -p "$dir"
chmod 700 "$dir"
# 지난 실행이 강제로 끝나 남은 임시 폴더
rm -rf "$dir"/.incoming.*

# 가져오기가 실패해도 지우도록 먼저 지운다
for file in "$dir"/ddadak-[0-9]*.dump "$dir"/globals-[0-9]*.sql; do
  [ -e "$file" ] || continue
  day=${file##*-}
  if [ "${day%%.*}" -le "$expired" ]; then
    rm -f "$file"
  fi
done

incoming=$(mktemp -d "$dir/.incoming.XXXXXX")
mkdir "$incoming/files"
# 서버 기기는 이 키로 온 접속에 백업 폴더의 tar만 보낸다
# 노트북이 깨어난 직후에는 네트워크가 없는 경우가 있어 1분 간격으로 5번까지 시도한다
attempt=1
until ssh -T -o BatchMode=yes -o ConnectTimeout=20 -o ServerAliveInterval=15 ddadak-backup > "$incoming/backup.tar"; do
  [ "$attempt" -lt 5 ] || exit 1
  attempt=$((attempt + 1))
  sleep 60
done
tar -xf "$incoming/backup.tar" -C "$incoming/files"

# 이미 가진 파일은 덮어쓰지 않는다. 서버 기기가 뚫려도 지난 사본은 바뀌지 않는다
for file in "$incoming"/files/ddadak-[0-9]*.dump "$incoming"/files/globals-[0-9]*.sql; do
  [ -f "$file" ] && [ ! -L "$file" ] || continue
  day=${file##*-}
  copy="$dir/${file##*/}"
  if [ "${day%%.*}" -gt "$expired" ] && [ ! -e "$copy" ]; then
    chmod 600 "$file"
    mv "$file" "$copy"
  fi
done
