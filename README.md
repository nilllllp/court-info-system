# Информационно-справочная система суда

Курсовая работа по дисциплине «Современные технологии программирования».

Клиент-серверное приложение:

- **Spring Boot REST API** — серверная часть, бизнес-логика, JWT-аутентификация;
- **JavaFX 21** — десктопный клиент;
- **PostgreSQL 16** — база данных;
- **JPA / Hibernate** — доступ к данным;
- **JUnit 5 / MockMvc / Spring Boot Test** — тестирование.

---

## Архитектура

```
JavaFX-клиент
   └─ HTTP/JSON → Spring Boot (REST API, порт 8080)
                     └─ @RestController → @Service → Spring Data JPA → PostgreSQL
```

- Клиент не имеет прямого доступа к БД.
- Все запросы, кроме `POST /api/auth/login`, требуют JWT:
  ```
  Authorization: Bearer <token>
  ```
- Пароли хранятся в БД в виде BCrypt-хэша.
- Роли: `ADMIN`, `SECRETARY`, `JUDGE`, `CITIZEN`.
- Разграничение доступа реализовано в UI и на сервере через JWT.

---

## Стек технологий

| Слой | Технологии |
|---|---|
| Сервер | Spring Boot 3.2, Spring Web, Spring Data JPA, Spring Security |
| Аутентификация | JWT (`jjwt`), BCrypt |
| БД | PostgreSQL 16, H2 (тесты) |
| Клиент | JavaFX 21, `java.net.http.HttpClient`, Jackson |
| Тесты | JUnit 5, MockMvc, Mockito, `@SpringBootTest` |
| Сборка | Maven 3.8+ (multi-module) |
| Документация | Javadoc |
| Покрытие | JaCoCo |

---

## Требования

- JDK 17
- Maven 3.8+
- PostgreSQL 15+ (для PostgreSQL 15+ нужен `GRANT` на схему `public`)

Проверка:

```bash
java -version
mvn -version
```

В `mvn -version` строка `Java version` должна показывать `17.x`, а путь — вести к JDK, а не к JRE.

---

## Структура проекта

```
court-info-system/
├── pom.xml                         ← родительский multi-module POM
├── README.md
├── db/
│   └── init.sql                    ← создание БД, роли и прав
├── server/
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/ru/university/court/server/
│       │   │   ├── ServerApplication.java
│       │   │   ├── config/DataInitializer.java
│       │   │   ├── controller/     ← REST-контроллеры
│       │   │   ├── entity/         ← JPA-сущности и enums
│       │   │   ├── repository/     ← Spring Data JPA
│       │   │   ├── security/       ← JwtUtil, JwtFilter, SecurityConfig
│       │   │   └── service/        ← бизнес-логика
│       │   └── resources/
│       │       └── application.yml
│       └── test/
│           ├── java/ru/university/court/server/
│           │   ├── controller/     ← @WebMvcTest + MockMvc
│           │   └── service/        ← @SpringBootTest + H2
│           └── resources/
│               └── application-test.yml
└── client/
    ├── pom.xml
    └── src/main/
        ├── java/ru/university/court/client/
        │   ├── CourtClientApplication.java
        │   ├── ApiClient.java
        │   ├── dto/                ← DTO для JSON
        │   └── ui/                 ← LoginView, MainView, вкладки
        └── resources/
```

---

## Установка и запуск

### 1. Создать базу данных

Вариант 1 — через `db/init.sql`:

```bash
psql -U postgres -f db/init.sql
```

Вариант 2 — вручную в SQL Shell (`psql`):

```sql
CREATE USER court_user WITH PASSWORD 'court_pass';
CREATE DATABASE court_db OWNER court_user;
\c court_db
GRANT USAGE, CREATE ON SCHEMA public TO court_user;
```

> Для PostgreSQL 15+ выдача `GRANT` на схему `public` обязательна, иначе Hibernate получит `permission denied for schema public`.

### 2. Проверить настройки подключения

Файл:

```
server/src/main/resources/application.yml
```

Должно быть:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/court_db
    username: court_user
    password: court_pass
    driver-class-name: org.postgresql.Driver
```

Если пароль другой — исправьте `password`.

### 3. Запустить сервер

В первом окне Git Bash:

```bash
cd server
mvn spring-boot:run
```

Или из корня:

```bash
mvn -pl server spring-boot:run
```

Сервер слушает:

```
http://localhost:8080
```

В логе должно быть:

```
Tomcat started on port 8080 (http)
Started ServerApplication in ...
```

При первом запуске Hibernate создаст таблицы, а `DataInitializer` создаст администратора:

| Поле | Значение |
|---|---|
| Логин | `admin` |
| Пароль | `admin` |

### 4. Запустить клиент

Во втором окне Git Bash:

```bash
cd client
mvn javafx:run
```

Или из корня:

```bash
mvn -pl client javafx:run
```

### 5. Войти

| Поле | Значение |
|---|---|
| Логин | `admin` |
| Пароль | `admin` |

---

## REST API

| Метод | Путь | Описание |
|---|---|---|
| `POST` | `/api/auth/login` | Аутентификация, возвращает JWT |
| `GET` | `/api/cases?q=&sort=&asc=` | Поиск дел |
| `GET` | `/api/cases/{id}` | Дело по id |
| `POST` | `/api/cases` | Создание дела |
| `PUT` | `/api/cases/{id}` | Обновление дела |
| `DELETE` | `/api/cases/{id}` | Удаление дела |
| `GET` | `/api/participants?q=&asc=` | Поиск участников |
| `GET` | `/api/participants/{id}` | Участник по id |
| `POST` | `/api/participants` | Создание участника |
| `PUT` | `/api/participants/{id}` | Обновление участника |
| `DELETE` | `/api/participants/{id}` | Удаление участника |
| `GET` | `/api/hearings?q=&asc=` | Поиск заседаний |
| `GET` | `/api/hearings/{id}` | Заседание по id |
| `POST` | `/api/hearings` | Создание заседания |
| `PUT` | `/api/hearings/{id}` | Обновление заседания |
| `DELETE` | `/api/hearings/{id}` | Удаление заседания |
| `GET` | `/api/decisions?q=&asc=` | Поиск решений |
| `GET` | `/api/decisions/{id}` | Решение по id |
| `POST` | `/api/decisions` | Создание решения |
| `PUT` | `/api/decisions/{id}` | Обновление решения |
| `DELETE` | `/api/decisions/{id}` | Удаление решения |
| `GET` | `/api/users?q=` | Поиск пользователей |
| `GET` | `/api/users/{id}` | Пользователь по id |
| `POST` | `/api/users` | Создание пользователя |
| `PUT` | `/api/users/{id}/role` | Смена роли |
| `PUT` | `/api/users/{id}/enabled` | Блокировка/разблокировка |
| `DELETE` | `/api/users/{id}` | Удаление пользователя |
| `GET` | `/api/judges` | Список судей |
| `GET` | `/api/statistics/users` | Количество пользователей |
| `GET` | `/api/statistics/cases-by-status` | Дела по статусам |
| `GET` | `/api/statistics/average-days` | Среднее время до первого заседания |

Все эндпоинты, кроме `/api/auth/login`, требуют заголовок:

```
Authorization: Bearer <JWT>
```

### Пример запроса

```bash
# Логин
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin"}'

# Ответ:
# {"token":"eyJ...","role":"ADMIN","fullName":"Администратор системы"}

# Поиск дел
curl "http://localhost:8080/api/cases?q=A-001" \
  -H "Authorization: Bearer eyJ..."
```

---

## Роли и интерфейс

| Роль | Возможности |
|---|---|
| `CITIZEN` | Просмотр дел, участников, заседаний, решений |
| `SECRETARY` | CRUD дел и участников, назначение заседаний |
| `JUDGE` | Ведение заседаний и судебных актов |
| `ADMIN` | Управление пользователями и ролями, полный доступ |

Состав вкладок JavaFX-клиента зависит от роли, полученной из ответа `POST /api/auth/login`.

---

## Тестирование

### Серверные тесты

```bash
cd server
mvn test
```

Используются:

- `@WebMvcTest` + `MockMvc` — для контроллеров;
- `@SpringBootTest` + `@Transactional` — для сервисов;
- H2 in-memory (`application-test.yml`, `ddl-auto: create-drop`) — изоляция от боевой БД;
- `@MockBean` — заглушки для зависимостей;
- `@AutoConfigureMockMvc(addFilters = false)` — отключение фильтров безопасности в тестах контроллеров.

Ожидаемый результат:

```
Tests run: 18, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### Покрытие

```bash
cd server
mvn test jacoco:report
```

Отчёт:

```
server/target/site/jacoco/index.html
```

---

## Javadoc

Для сервера:

```bash
cd server
mvn javadoc:javadoc
```

Для клиента:

```bash
cd client
mvn javadoc:javadoc
```

Результат:

```
server/target/site/apidocs/index.html
client/target/site/apidocs/index.html
```

---

## Возможные проблемы

| Ошибка | Причина | Решение |
|---|---|---|
| `Connection refused` | PostgreSQL не запущен | Запустить службу PostgreSQL |
| `password authentication failed` | Неверный пароль в `application.yml` | Сверить с `CREATE USER` |
| `database "court_db" does not exist` | БД не создана | Выполнить `db/init.sql` |
| `permission denied for schema public` | Нет `GRANT` | `GRANT USAGE, CREATE ON SCHEMA public TO court_user;` |
| `Port 8080 is already in use` | Порт занят | Завершить старый процесс или сменить `server.port` |
| `No plugin found for prefix 'javafx'` | Запуск не из `client/` | `cd client && mvn javafx:run` |
| `JavaFX runtime components are missing` | Запуск через `Run`, а не `mvn javafx:run` | Использовать Maven |
| `HTTP 403` после логина | `JwtFilter` не устанавливает аутентификацию | Проверить `SecurityContextHolder.getContext().setAuthentication(...)` |
| `HTTP 403` на логин | CSRF или `permitAll` не работает | В `SecurityConfig`: `.csrf(csrf -> csrf.disable())`, `.requestMatchers("/api/auth/login").permitAll()` |
| `HTTP 500` + `Name for argument ... -parameters` | Компиляция без `-parameters` | В `pom.xml`: `<parameters>true</parameters>` |
| `Document nesting depth (1001)` | Циклические ссылки JPA-сущностей | `@JsonIgnore` на обратных связях или DTO |
| `Unrecognized field "secretary"` | Сервер вернул поле, которого нет в DTO | В `ApiClient`: `FAIL_ON_UNKNOWN_PROPERTIES = false` |
| `NoSuchMethodError: BufferRecycler.releaseToPool()` | Разные версии Jackson | В `client/pom.xml` явно указать `jackson-core`, `jackson-databind`, `jackson-datatype-jsr310` одной версии |

---

## Безопасность

- Пароли хранятся в виде BCrypt-хэша.
- JWT подписывается HMAC-SHA256; секрет задаётся в `application.yml`:
  ```yaml
  jwt:
    secret: mySecretKeyForJwtTokenSigningMustBeAtLeast32BytesLong
    expiration-ms: 7200000
  ```
- Секрет должен быть не короче 32 байт.
- Для учебного проекта используется демо-пароль `court_pass`; в production пароль БД и JWT-секрет следует вынести в переменные окружения.
- `passwordHash` не должен попадать в JSON-ответы (`@JsonIgnore` на `User.passwordHash`).
- CSRF отключён, так как REST API не использует сессии; аутентификация — stateless JWT.


---

## Автор

ФИО, группа, учебное заведение — см. страницу «Об авторе» в приложении.