#!/bin/sh
# 서버 기기: DB와 계정을 ~/ddadak/backup/에 백업하고, 7일이 된 백업을 지운다.
# launchd(cloud.ddadak.backup.plist)가 매일 실행한다. 사용법은 ../README.md(런북)에 있다.
set -eu
umask 077
# launchd의 PATH에는 OrbStack의 docker가 없다
PATH="$HOME/.orbstack/bin:$PATH"

dir="$HOME/ddadak/backup"
today=$(date +%Y%m%d)
expired=$(date -v-7d +%Y%m%d)

finish() {
  code=$?
  rm -f "$dir"/*.partial
  if [ "$code" -eq 0 ]; then result=성공; else result="실패 (exit $code)"; fi
  echo "$(date '+%Y-%m-%d %H:%M:%S') 백업 $result"
}
trap finish EXIT

mkdir -p "$dir"
chmod 700 "$dir"

# 백업이 실패해도 지우도록 먼저 지운다
for file in "$dir"/ddadak-[0-9]*.dump "$dir"/globals-[0-9]*.sql; do
  [ -e "$file" ] || continue
  day=${file##*-}
  if [ "${day%%.*}" -le "$expired" ]; then
    rm -f "$file"
  fi
done

docker exec ddadak-postgres-1 pg_dump -U postgres -Fc ddadak > "$dir/ddadak-$today.dump.partial"
docker exec ddadak-postgres-1 pg_dumpall -U postgres --globals-only > "$dir/globals-$today.sql.partial"

# 둘 다 받은 뒤에만 그날의 백업으로 바꾼다
mv -f "$dir/ddadak-$today.dump.partial" "$dir/ddadak-$today.dump"
mv -f "$dir/globals-$today.sql.partial" "$dir/globals-$today.sql"
