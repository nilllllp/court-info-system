-- Информационно-справочная система суда
-- Скрипт инициализации базы данных PostgreSQL
--
-- Выполнить от имени суперпользователя postgres:
--   psql -U postgres -f db/init.sql
--
-- После выполнения:
--   - создан пользователь court_user с паролем court_pass
--   - создана БД court_db
--   - выданы права на схему public (для PostgreSQL 15+)

-- 1. Пользователь
CREATE USER court_user WITH PASSWORD 'court_pass';

-- 2. База данных
CREATE DATABASE court_db OWNER court_user;

-- 3. Права на схему public (PostgreSQL 15+)
\c court_db
GRANT USAGE, CREATE ON SCHEMA public TO court_user;