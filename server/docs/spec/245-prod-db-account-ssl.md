# Spec: 운영 DB의 마이그레이션 계정 분리와 인증서 확인

- 상태: 승인
- 관련: 티켓 #245, 에픽 #212, ADR-0016(운영 환경과 배포)의 "DB", `docs/architecture.md`의 "배포"

## 목표
운영 서버는 Flyway와 연결 풀이 서로 다른 DB 계정으로 접속한다. 운영 서버는 DB 연결의 확인 수준을 환경 변수로 받고, 값이 없으면 인증서를 확인한 연결로만 DB에 접속한다. 그래서 앱 계정에 테이블을 바꾸는 권한이 없어도 첫 기동의 마이그레이션이 돈다. DB가 네트워크를 건너는 환경에서는 설정을 빠뜨려도 DB인 척하는 상대에게 접속하지 않는다.

## 범위
- 할 것:
  - 운영 프로필에서 Flyway가 마이그레이션 계정으로 접속하게 한다. 연결 풀은 앱 계정을 그대로 쓴다.
  - 운영 프로필이 DB 주소를 DB 호스트와 DB 이름으로 만든다. 주소의 `sslmode`는 환경 변수 `DB_SSL_MODE`의 값이고, 값이 없으면 `verify-full`이다. 주소에는 이미지 안의 RDS 인증서 묶음 경로가 늘 붙는다. TLS가 없는 DB를 쓰는 개발 기간의 운영 환경은 `disable`을 적는다(ADR-0016). 운영의 환경 변수 `DB_URL`은 `DB_HOST`와 `DB_NAME`으로 바뀐다(2026-12-14 사용자 결정). 포트는 PostgreSQL의 기본값 5432다.
  - Flyway는 연결 풀과 같은 주소를 쓴다.
  - 이미지를 만들 때 AWS가 공개한 RDS 인증서 묶음(전 리전용)을 받아 넣는다. 받은 파일은 정한 체크섬과 같아야 하고, 다르면 빌드가 실패한다. 이 묶음은 AWS로 옮긴 뒤에 쓴다.
  - `.env.example`에 바뀐 환경 변수와 접속 값의 예를 적는다.
  - `docs/architecture.md`의 "배포"에 계정 분리와 연결의 확인 수준을 적는다.
- 안 할 것:
  - DB 계정을 만드는 SQL과 권한(`ALTER DEFAULT PRIVILEGES`). #261이 인프라 런북(`server/infra/README.md`)에 적는다.
  - DB 컨테이너, 운영용 Compose, env 파일. #261과 #267의 일이다.
  - 실제 RDS에 접속하는 확인과 AWS의 DB 설정. AWS로 옮길 때 한다.
  - Flyway 첫 마이그레이션과 `out-of-order` 설정. #268 등 뒤의 티켓이 맡는다.
  - 인증서 묶음의 자동 갱신. 묶음이 바뀌면 체크섬과 함께 고친다. AWS의 지금 루트 인증서는 2061년까지 유효하다.
  - `local` 프로필의 DB 설정. `compose.yaml`의 PostgreSQL에 그대로 접속한다.
  - `DB_SSL_MODE`의 값 검사. 빈 값을 적으면 기본값이 적용되지 않고, 빈 값과 PostgreSQL JDBC 드라이버가 모르는 값은 드라이버가 거절해 서버가 기동하지 않는다. `prefer`처럼 인증서를 확인하지 않는 값을 적으면 확인하지 않는다.
- 먼저 필요: #244(ADR-0016).

## 수용 기준
| 번호 | 상황 | 결과 |
|---|---|---|
| AC-1 | `prod` 프로필의 설정 | DB 주소는 `DB_HOST`와 `DB_NAME`으로 만든다. `sslmode`는 `DB_SSL_MODE`이고 값이 없으면 `verify-full`이다. 이미지 안의 인증서 묶음 경로가 붙는다. 연결 풀은 `DB_USERNAME`과 `DB_PASSWORD`로 접속한다 |
| AC-2 | `prod` 프로필의 설정 | Flyway는 `DB_MIGRATION_USERNAME`과 `DB_MIGRATION_PASSWORD`로 접속하고, 주소를 따로 정하지 않아 연결 풀과 같은 주소를 쓴다 |
| AC-3 | `docker build`로 이미지를 만든다 | 이미지의 AC-1 경로에 RDS 인증서 묶음이 있고, 서버를 실행하는 사용자 `ttadak`이 읽을 수 있다. 이미지에 더한 파일은 이 공개 인증서 묶음 하나다 |
| AC-4 | 받은 인증서 묶음의 체크섬이 정한 값과 다르다 | 이미지 빌드가 실패한다 |
| AC-5 | AC-3의 이미지를 `DB_SSL_MODE` 없이 `prod` 프로필로 띄우고, `DB_HOST`가 TLS를 받지 않는 PostgreSQL을 가리킨다 | 서버는 그 DB에 접속하지 않고 기동에 실패한다 |
| AC-6 | [문서] `server/.env.example` | `DB_URL`이 없고 `DB_HOST`, `DB_NAME`, `DB_MIGRATION_USERNAME`, `DB_MIGRATION_PASSWORD`가 값 없이 있다. `DB_SSL_MODE`는 주석 줄에 있다. 개발 기간의 운영 환경에 쓰는 접속 값의 예가 있다 |
| AC-7 | [문서] `docs/architecture.md`의 "배포" | 계정 분리와 연결의 확인 수준이 이 spec과 같고 ADR-0016을 가리킨다 |
| AC-8 | AC-5의 DB를 그대로 두고 `DB_SSL_MODE=disable`로 띄운다 | Flyway가 그 DB에 접속한다 |

## API
없음.

## 데이터 변경
없음.

## 정해야 할 것
없음.
