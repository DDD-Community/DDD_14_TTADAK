# Plan: 운영 DB와 DB 계정 구성

- 상태: 승인
- spec: `docs/spec/261-prod-db-accounts.md`

| # | 작업 | 검증할 내용 |
|---|---|---|
| 1 | `server/infra/compose.yaml`의 `postgres`에 `command`로 `timezone`, `log_connections`, `log_disconnections`를 준다 | 로컬에서 실행으로 확인한다 (AC-1) |
| 2 | `server/infra/db/accounts.sql`을 쓴다. 한 트랜잭션으로 실행한다 | 로컬에서 실행으로 확인한다 (AC-2) |
| 3 | 시험용 마이그레이션을 만든다. 로컬의 빈 DB에 `ddl-auto=create`로 앱을 한 번 띄우고 `pg_dump --schema-only`로 뽑는다. 저장소에 넣지 않는다. `SPRING_FLYWAY_LOCATIONS`로 이미지에 넘겨 운영 프로필로 띄운다. #268이 먼저 병합되면 시험용 대신 실제 V1을 쓴다 | 로컬에서 실행으로 확인한다 (AC-3) |
| 4 | `server/infra/backup/backup.sh`를 쓴다. `pg_dump`와 `pg_dumpall`을 `.partial`로 받고, 둘 다 성공하면 이름을 바꾼다. 지우기는 파일 이름의 날짜로 판단하고, 백업의 성공과 상관없이 한다 | 로컬에서 실행으로 확인한다 (AC-6의 서버 기기, AC-7) |
| 5 | `server/infra/backup/pull-backup.sh`를 쓴다. 받은 묶음을 임시 폴더에 풀고, 끝까지 받았을 때만 없는 파일을 옮긴다 | 로컬에서 실행으로 확인한다 (AC-6의 노트북, AC-9의 덮어쓰지 않기) |
| 6 | launchd 설정 둘(서버 기기의 백업, 노트북의 가져오기)을 `server/infra/backup/`에 쓴다. 사용자 이름과 서버 기기의 이름은 넣지 않는다 | `plutil -lint`로 확인한다 |
| 7 | 런북에 복원 절차를 쓰고, 그대로 로컬의 새 볼륨에 복원한 뒤 앱을 띄운다 | 로컬에서 실행으로 확인한다 (AC-10) |
| 8 | 런북의 나머지(계정, 비밀 값, `api` 띄우기, 백업 켜기, 노트북의 사본, 읽기 계정, 장애 대응)를 쓴다. "이 단계는 #261이 더한다"는 문장을 지운다 | [문서] AC-11, AC-12 |
| 9 | 서버 기기에 반영한다. 병합 전이라 시험 폴더에 `server/infra/`를 복사한다. 비밀번호는 담당자가 넣는다 | 서버 기기에서 실행으로 확인한다 (AC-4, AC-5) |
| 10 | 노트북의 키를 서버 기기에 등록하고 가져오기를 실행한다. 키의 등록은 담당자의 확인을 받고 한다 | 서버 기기와 노트북에서 실행으로 확인한다 (AC-8, AC-9) |
| 11 | 시험 폴더와 로컬의 시험 컨테이너, 볼륨을 지운다. 병합 뒤에 런북대로 배포 폴더의 스크립트로 launchd를 다시 등록한다 | 없음 (정리) |

실행으로 확인한 결과는 일지에 적는다. Java 코드가 없어 Gradle 테스트는 바뀌지 않는다. `./gradlew build`는 커밋 전에 돌린다.

## 구조
Java 클래스, 서비스, DTO, 트랜잭션은 없다.

```
server/infra/
├── compose.yaml                 postgres에 command를 더함
├── README.md                    런북
├── db/accounts.sql              계정, 주인, 기본 권한 (비밀번호 없음)
└── backup/
    ├── backup.sh                서버 기기: 덤프, 7일이 된 파일 지우기
    ├── pull-backup.sh           노트북: 가져오기, 7일이 된 파일 지우기
    └── *.plist                  launchd 설정 둘

서버 기기  ~/ddadak/backup/       700
           ├── ddadak-YYYYMMDD.dump     600  pg_dump -Fc
           └── globals-YYYYMMDD.sql     600  pg_dumpall --globals-only
노트북     ~/ddadak-backup/       700, 같은 파일
```

- 백업 스크립트는 `docker exec`로 `ddadak-postgres-1`에 들어가 덤프한다. Compose 명령은 `DDADAK_API_TAG`가 있어야 돌아 쓰지 않는다.
- launchd의 PATH에는 OrbStack의 `docker`가 없다. 스크립트가 PATH를 더한다.
- 서버 기기의 `authorized_keys`는 노트북의 키에 `restrict`와 `command="tar ..."`를 건다. 노트북이 어떤 명령을 보내도 백업 폴더의 묶음만 나간다. `.partial`은 묶음에서 뺀다.
- 복원은 계정(`globals`)을 먼저 넣고, `pg_restore --clean --if-exists --create`로 DB를 다시 만든다. `--create`가 DB의 주인과 DB 권한을 되살린다. `globals`의 `role "postgres" already exists` 오류는 정상이다.
