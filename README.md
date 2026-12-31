# URL Shortener

REST API для скорочення посилань зі статистикою переходів.

Стек: Java 25 (LTS), Gradle, Spring Boot 4, Spring Data JPA, Spring Security (JWT), PostgreSQL,
Flyway, OpenAPI 3.0, JUnit 5, Mockito, Testcontainers, Docker, GitHub Actions.

## Вимоги

- JDK 25
- Docker і Docker Compose (для БД та інтеграційних тестів)

## Змінні оточення

| Змінна | Обов'язкова | Типове значення | Опис |
|---|---|---|---|
| `DB_USERNAME` | так | — | користувач БД |
| `DB_PASSWORD` | так | — | пароль БД |
| `JWT_SECRET` | так | — | ключ підпису JWT, щонайменше 32 символи |
| `DB_URL` | ні | `jdbc:postgresql://localhost:5432/url_shortener` | адреса БД |
| `JWT_TTL` | ні | `1h` | час життя токена |
| `APP_BASE_URL` | ні | `http://localhost:8080` | базова адреса коротких посилань |
| `LINK_DEFAULT_TTL` | ні | `30d` | типовий термін дії посилання |

## Запуск з IntelliJ IDEA

1. Скопіюйте `.env.example` у `.env` і задайте власні значення. Застосунок читає цей файл
   з кореня проєкту. Значення пишіть без лапок.
2. Запустіть БД: `docker compose up -d db`
3. Відкрийте проєкт як Gradle-проєкт і запустіть `com.example.urlshortener.AppLauncher`.

## Запуск у Docker

```bash
cp .env.example .env   # задайте власні значення
docker compose up --build
```

## Документація API

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI: http://localhost:8080/v3/api-docs

Щоб викликати захищені методи, отримайте токен через `register` або `login`
і вставте його в кнопку **Authorize**.

## Ендпоінти

| Метод | Шлях | Доступ | Дія |
|---|---|---|---|
| POST | `/api/v1/auth/register` | усі | реєстрація |
| POST | `/api/v1/auth/login` | усі | отримання JWT |
| POST | `/api/v1/links` | JWT | створити посилання |
| GET | `/api/v1/links` | JWT | усі свої посилання зі статистикою |
| GET | `/api/v1/links/active` | JWT | лише активні |
| GET | `/api/v1/links/{shortCode}` | JWT | одне посилання |
| PUT | `/api/v1/links/{shortCode}` | JWT | редагувати |
| DELETE | `/api/v1/links/{shortCode}` | JWT | видалити |
| GET | `/{shortCode}` | усі | перехід (302; 404 якщо немає, 410 якщо прострочене) |

Версія API вказується в шляху (`/api/v1`). Адреса переходу не версіонується, щоб лишатися короткою.

## Тести

```bash
./gradlew build
```

Потрібен запущений Docker (Testcontainers). Збірка падає, якщо покриття рядків менше 80%.
Звіт: `build/reports/jacoco/test/html/index.html`.

## Структура (package-by-feature)

```
com.example.urlshortener
├── AppLauncher
├── auth       реєстрація та вхід
├── user       користувач
├── link       керування посиланнями та статистика
├── redirect   перехід за коротким посиланням
├── security   JWT і правила доступу
├── openapi    налаштування документації
└── common     обробка помилок
```
