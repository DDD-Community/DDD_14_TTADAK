-- 운영 DB의 계정. 마스터(postgres)로 DB ddadak에 접속해 처음 한 번 실행한다. 사용법은 ../README.md(런북)에 있다.
-- 비밀번호는 이 파일에 적지 않는다. 사람이 psql의 \password로 넣는다.
\set ON_ERROR_STOP on

BEGIN;

CREATE ROLE ddadak_migrator LOGIN;
CREATE ROLE ddadak_app LOGIN;
-- _ro 계정에는 비밀번호를 만들지 않는다. 컨테이너 안의 psql로만 접속한다.
CREATE ROLE kwakseobang_ro LOGIN;
CREATE ROLE yezanee_ro LOGIN;

-- PostgreSQL은 모든 계정(PUBLIC)에 접속과 임시 테이블 권한을 기본으로 준다.
REVOKE ALL ON DATABASE ddadak FROM PUBLIC;
GRANT CONNECT ON DATABASE ddadak TO ddadak_app, kwakseobang_ro, yezanee_ro;

-- public 스키마에 테이블을 만드는 권한은 DB의 주인에게 있다.
ALTER DATABASE ddadak OWNER TO ddadak_migrator;

-- ddadak_migrator가 앞으로 만드는 테이블에 걸리는 권한
ALTER DEFAULT PRIVILEGES FOR ROLE ddadak_migrator IN SCHEMA public
    GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO ddadak_app;
ALTER DEFAULT PRIVILEGES FOR ROLE ddadak_migrator IN SCHEMA public
    GRANT SELECT ON TABLES TO kwakseobang_ro, yezanee_ro;

COMMIT;
