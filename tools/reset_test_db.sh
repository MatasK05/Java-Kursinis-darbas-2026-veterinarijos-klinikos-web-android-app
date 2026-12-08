#!/bin/sh
# recreates kursinis_mkam_test (schema + demo data); the real kursinis_mkam is not touched
# usage: MYSQL="C:/xampp/mysql/bin/mysql.exe" sh tools/reset_test_db.sh
# optional: MYSQL_ROOT_PASSWORD (XAMPP root has no password by default)
HERE="$(cd "$(dirname "$0")" && pwd)"
SQL="$HERE/../sql"
M="${MYSQL:-C:/xampp/mysql/bin/mysql.exe}"
ROOT="-u root -h 127.0.0.1 -P 3306"
[ -n "$MYSQL_ROOT_PASSWORD" ] && ROOT="$ROOT -p$MYSQL_ROOT_PASSWORD"
"$M" $ROOT -e "DROP DATABASE IF EXISTS kursinis_mkam_test; CREATE DATABASE kursinis_mkam_test CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci; GRANT SELECT, INSERT, UPDATE, DELETE ON kursinis_mkam_test.* TO 'kursinis_app'@'localhost';" || exit 1
"$M" $ROOT --default-character-set=utf8mb4 kursinis_mkam_test < "$SQL/02_schema.sql" || exit 1
"$M" $ROOT --default-character-set=utf8mb4 kursinis_mkam_test < "$SQL/03_demo.sql" || exit 1
echo "test db ready"
