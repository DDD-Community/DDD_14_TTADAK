-- DB의 기본 정렬(en_US.utf8)은 한글의 차례를 정하지 못한다. kn은 이름 속 숫자를 수의 크기로 견준다.
-- 로컬 실행은 이 파일을 앱이 뜰 때마다 실행하므로 여러 번 실행해도 되게 쓴다.
CREATE COLLATION IF NOT EXISTS korean_natural (provider = icu, locale = 'ko-u-kn');

ALTER TABLE material ALTER COLUMN title TYPE varchar(30) COLLATE korean_natural;
