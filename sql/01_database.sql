-- Vykdo DB administratorius (XAMPP root). Pakeiskite slaptažodžio vietaženklį!
-- CREATE IF NOT EXISTS neperrašo esamų duomenų ar esamo naudotojo slaptažodžio.
CREATE DATABASE IF NOT EXISTS kursinis_mkam CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'kursinis_app'@'localhost' IDENTIFIED BY 'CHANGE_ME';
GRANT SELECT, INSERT, UPDATE, DELETE ON kursinis_mkam.* TO 'kursinis_app'@'localhost';
-- Jei paskyra jau egzistavo, slaptažodį pakeičia administratorius:
-- ALTER USER 'kursinis_app'@'localhost' IDENTIFIED BY 'JUSU_SLAPTAZODIS';
