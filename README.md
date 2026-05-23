# LIVe-airline ✈️

Платформа бронирования авиабилетов, реализованная на **микросервисной архитектуре**. Поддерживает поиск рейсов, бронирование мест, онлайн-оплату, генерацию посадочных талонов и отображение погоды в аэропортах.

---

## Архитектура системы

```
                        ┌──────────────────────────────────────┐
                        │           API Gateway :8080           │
                        │  Spring Cloud Gateway + Rate Limiter  │
                        └──┬───────┬────────┬────────┬──────┬──┘
                           │       │        │        │      │
               ┌───────────┘   ┌───┘    ┌───┘    ┌──┘   ┌──┘
               ▼               ▼        ▼        ▼      ▼
          AuthService     UserService  FlightService  PaymentService  WeatherService
            :8081           :8082       :8083          :8085           :8086
               │               │          │              │               │
               └───────────────┴──────────┴──────────────┴───────────────┘
                                        │
                              ┌─────────┴──────────┐
                              │    Apache Kafka     │
                              │      :9092          │
                              └─────────┬──────────┘
                                        │
                              NotificationService
```

---

## Микросервисы

| Сервис | Порт | Описание |
|---|---|---|
| **gateway** | 8080 | Spring Cloud Gateway — единая точка входа, маршрутизация, rate limiting |
| **authservice** | 8081 | Аутентификация, JWT (RSA), регистрация аккаунтов |
| **userservice** | 8082 | Профили клиентов, паспорта, загранпаспорта |
| **flightservice** | 8083 | Рейсы, бронирования, билеты, воздушные суда, аэропорты |
| **paymentservice** | 8085 | Обработка платежей через YooKassa |
| **weatherservice** | 8086 | Погода в аэропортах (Visual Crossing API) |
| **notificationservice** | — | Email-уведомления (Kafka consumer) |
| **logger** | — | Spring Boot Starter с AOP-логированием (общая библиотека) |

### Структура каждого сервиса

Каждый сервис разбит на три Maven-модуля:

```
<service>/
├── <service>-api/     # OpenAPI-интерфейсы (Swagger-аннотации, DTO)
├── <service>-db/      # Liquibase-миграции базы данных
└── <service>-impl/    # Реализация: контроллеры, сервисы, конфиги
```

---

## Технологический стек

| Категория | Технология |
|---|---|
| Язык / Фреймворк | Java 17, Spring Boot 3.5 |
| API Gateway | Spring Cloud Gateway (WebFlux) |
| База данных | PostgreSQL (отдельная БД на каждый сервис) |
| Миграции | Liquibase |
| Кэширование | Redis (Spring Cache, Lettuce) |
| Очереди сообщений | Apache Kafka 3.9 (KRaft, без Zookeeper) |
| Аутентификация | JWT с RSA-ключами (асимметричное шифрование) |
| Хранилище файлов | MinIO (посадочные талоны в PDF) |
| Платёжная система | YooKassa API |
| Погодный сервис | Visual Crossing Weather API |
| Маппинг DTO | MapStruct |
| Документация | SpringDoc OpenAPI / Swagger UI (агрегировано на Gateway) |
| Логирование | Кастомный Spring Boot Starter (AOP, `@NoLogging`) |
| Общие зависимости | `live-airline-common-library` (v1.3.3) |

---

## Требования

- **Java 17+**
- **Maven 3.8+**
- **PostgreSQL 14+** — по одной базе данных для каждого сервиса
- **Redis 7+**
- **Apache Kafka 3.9+** (KRaft)
- **MinIO** — для хранения PDF посадочных талонов
- **YooKassa** — аккаунт для обработки платежей
- **Visual Crossing** — API-ключ для получения погоды

---

## Установка и запуск

### 1. Клонирование репозитория

```bash
git clone https://gitlab.com/...
cd LIVe-airline
```

### 2. Запуск инфраструктуры (Kafka)

В репозитории есть `docker-compose.yml` с Kafka в KRaft-режиме и Kafka UI:

```bash
docker-compose up -d
```

| Сервис | URL |
|---|---|
| Kafka broker | `localhost:9092` |
| Kafka UI | `http://localhost:8080` |

> Остальную инфраструктуру (PostgreSQL, Redis, MinIO) нужно запустить отдельно.

### 3. Создание баз данных PostgreSQL

```sql
CREATE DATABASE auth_db;
CREATE DATABASE user_db;
CREATE DATABASE flight_db;
CREATE DATABASE payment_db;
CREATE DATABASE notification_db;
```

### 4. Генерация RSA-ключей для JWT

```bash
# Генерация приватного ключа
openssl genpkey -algorithm RSA -out private_key.pem -pkeyopt rsa_keygen_bits:2048

# Извлечение публичного ключа
openssl rsa -pubout -in private_key.pem -out public_key.pem
```

### 5. Настройка переменных окружения

#### Auth Service (`:8081`)
```env
DB_USERNAME=your_db_user
DB_PASSWORD=your_db_password
DB_AUTH_URL=jdbc:postgresql://localhost:5432/auth_db
REDIS_URL=redis://localhost:6379
KAFKA_ADDRESS=localhost:9092
JWT_PRIVATE_KEY=<содержимое private_key.pem>
JWT_PUBLIC_KEY=<содержимое public_key.pem>
```

#### User Service (`:8082`)
```env
DB_USERNAME=your_db_user
DB_PASSWORD=your_db_password
DB_USER_URL=jdbc:postgresql://localhost:5432/user_db
KAFKA_ADDRESS=localhost:9092
JWKS_URL=http://localhost:8081/.well-known/jwks.json
```

#### Flight Service (`:8083`)
```env
DB_USERNAME=your_db_user
DB_PASSWORD=your_db_password
DB_FLIGHT_URL=jdbc:postgresql://localhost:5432/flight_db
REDIS_URL=redis://localhost:6379
KAFKA_ADDRESS=localhost:9092
JWKS_URL=http://localhost:8081/.well-known/jwks.json
MINIO_URL=http://localhost:9000
MINIO_ACCESS_KEY=your_minio_access_key
MINIO_SECRET_KEY=your_minio_secret_key
MINIO_BUCKET=boarding-passes
USER_SERVICE_URL=http://localhost:8082
```

#### Payment Service (`:8085`)
```env
KAFKA_ADDRESS=localhost:9092
JWKS_URL=http://localhost:8081/.well-known/jwks.json
YOOKASSA_SHOP_ID=your_shop_id
YOOKASSA_SECRET_KEY=your_yookassa_secret_key
```

#### Weather Service (`:8086`)
```env
KAFKA_ADDRESS=localhost:9092
JWKS_URL=http://localhost:8081/.well-known/jwks.json
VISUAL_CROSSING_API_KEY=your_api_key
VISUAL_CROSSING_URL=https://weather.visualcrossing.com/VisualCrossingWebServices/rest/services/timeline
```

#### API Gateway (`:8080`)
```env
REDIS_URL=redis://localhost:6379
AUTH_SERVICE_URL=http://localhost:8081
USER_SERVICE_URL=http://localhost:8082
FLIGHT_SERVICE_URL=http://localhost:8083
PAYMENT_SERVICE_URL=http://localhost:8085
WEATHER_SERVICE_URL=http://localhost:8086
```

### 6. Сборка и запуск сервисов

```bash
mvn clean package -DskipTests

# Запускать в следующем порядке:
java -jar authservice/auth-impl/target/auth-impl-*.jar
java -jar userservice/user-impl/target/user-impl-*.jar
java -jar flightservice/flight-impl/target/flight-impl-*.jar
java -jar paymentservice/payment-impl/target/payment-impl-*.jar
java -jar weatherservice/weather-impl/target/weather-impl-*.jar
java -jar notificationservice/notification-impl/target/notification-impl-*.jar
java -jar gateway/target/gateway-*.jar
```

---

## API Gateway и маршрутизация

Единая точка входа: `http://localhost:8080`

| Маршрут | Сервис | Порт |
|---|---|---|
| `/auth/**`, `/api/account/**` | Auth Service | 8081 |
| `/api/client/**` | User Service | 8082 |
| `/api/flights/**`, `/api/bookings/**`, `/api/tickets/**`, `/api/airports/**`, `/api/aircrafts/**`, `/api/users/**` | Flight Service | 8083 |
| `/api/payments/**` | Payment Service | 8085 |
| `/api/weather/**` | Weather Service | 8086 |

**Rate Limiting** (через Redis): 10 запросов/сек, burst до 20 — применяется ко всем маршрутам, ключ — IP-адрес.

> `GET /api/client/{accountId}` — заблокирован на уровне Gateway (возвращает 403).

---

## Swagger UI

Агрегированная документация всех сервисов доступна через Gateway:

**`http://localhost:8080/swagger-ui.html`**

Отдельные API-доки:

| Сервис | URL |
|---|---|
| Auth Service | `http://localhost:8080/auth/v3/api-docs` |
| User Service | `http://localhost:8080/user/v3/api-docs` |
| Flight Service | `http://localhost:8080/flight/v3/api-docs` |
| Payment Service | `http://localhost:8080/payment/v3/api-docs` |
| Weather Service | `http://localhost:8080/weather/v3/api-docs` |

---

## Безопасность и аутентификация

### JWT с RSA-ключами

Auth Service генерирует токены с **асимметричным шифрованием (RSA)**. Публичный ключ публикуется через JWKS-эндпоинт, все остальные сервисы верифицируют токены без обращения к Auth Service.

| Параметр | Значение |
|---|---|
| Access Token TTL | 1 час |
| Refresh Token TTL | 7 дней |
| JWKS URL | `http://localhost:8081/.well-known/jwks.json` |
| Key ID | `auth-key-1` |

### Роли

| Роль | Описание |
|---|---|
| `CLIENT` | Обычный пользователь: поиск рейсов, бронирование |
| (расширяемо) | Структура поддерживает добавление ролей (например, `ADMIN`) |

---

## Основные API-эндпоинты

### Auth Service

| Метод | URL | Описание |
|---|---|---|
| `POST` | `/auth/register` | Регистрация клиента |
| `POST` | `/auth/login` | Вход (возвращает `accessToken` + `refreshToken`) |
| `POST` | `/auth/refresh` | Обновление access-токена |
| `POST` | `/auth/logout` | Выход (инвалидация refresh-токена) |
| `GET` | `/.well-known/jwks.json` | Публичный ключ (JWKS) |
| `GET` | `/api/account/me` | Информация о текущем аккаунте |

### User Service

| Метод | URL | Описание |
|---|---|---|
| `GET` | `/api/client/me` | Профиль текущего клиента |
| `PUT` | `/api/client/me` | Обновление профиля |
| `POST` | `/api/client/me/passport` | Добавление паспорта |
| `POST` | `/api/client/me/travel-passport` | Добавление загранпаспорта |

### Flight Service

| Метод | URL | Описание |
|---|---|---|
| `GET` | `/api/flights/search` | Поиск рейсов (фильтры: аэропорт, дата, класс) |
| `GET` | `/api/flights/{id}/seats` | Доступные места на рейсе |
| `POST` | `/api/flights` | Создание рейса (admin) |
| `PATCH` | `/api/flights/{id}` | Изменение рейса |
| `PATCH` | `/api/flights/{id}/cancel` | Отмена рейса |
| `POST` | `/api/bookings` | Создание бронирования |
| `GET` | `/api/bookings` | Мои бронирования |
| `GET` | `/api/bookings/{id}` | Бронирование по ID |
| `PATCH` | `/api/bookings/{id}/cancel` | Отмена бронирования |
| `GET` | `/api/tickets/{id}` | Билет по ID |
| `GET` | `/api/airports` | Список аэропортов |
| `GET` | `/api/aircrafts` | Список воздушных судов |

### Payment Service

| Метод | URL | Описание |
|---|---|---|
| `POST` | `/api/payments` | Инициировать оплату бронирования |
| `GET` | `/api/payments/{id}` | Статус платежа |

### Weather Service

| Метод | URL | Описание |
|---|---|---|
| `GET` | `/api/weather/{city}` | Прогноз погоды по городу |

---

## Kafka — топики и потоки событий

| Топик | Отправитель | Получатель | Описание |
|---|---|---|---|
| `airport-created` | Flight Service | Weather Service | Новый аэропорт добавлен — запустить получение погоды |
| `booking-created` | Flight Service | Notification, Payment | Бронирование создано |
| `booking-confirmed` | Flight Service | Notification | Бронирование подтверждено после оплаты |
| `booking-cancelled` | Flight Service | Notification, Payment | Бронирование отменено |
| `payment-succeeded` | Payment Service | Flight Service | Оплата прошла — подтвердить бронирование |
| `payment-refund` | Flight Service | Payment Service | Возврат средств при отмене |
| `flight-cancelled` | Flight Service | Notification | Рейс отменён |
| `flight-rescheduled` | Flight Service | Notification | Рейс перенесён |
| `flight-reminder` | Flight Service | Notification | Напоминание о рейсе (за 24ч, cron `0 0 6 * * *`) |
| `boarding-pass-generation` | Flight Service | Flight Service | Генерация PDF посадочного талона |

### Паттерн Transactional Outbox

Auth Service и Flight Service используют Outbox Pattern: события сохраняются в таблицу `outbox_events` в рамках той же транзакции, что и основное действие. Отдельный `@Scheduled`-джоб вычитывает и публикует их в Kafka с задержкой 3 секунды.

---

## Бронирование — жизненный цикл

```
PENDING ──(оплата)──► CONFIRMED ──(регистрация)──► COMPLETED
   │
   └──(отмена / истечение TTL)──► CANCELLED
```

- **TTL бронирования:** 15 минут в статусе `PENDING`
- **Проверка истечения:** каждую минуту
- Посадочный талон генерируется как PDF (FreeType шрифт DejaVuSans), сохраняется в MinIO

---

## Модели данных

### Auth Service

```
accounts
└── account_id (UUID), email, password, role, created_at, updated_at

outbox_events
└── event_id, payload, created_at, processed_at

refresh_tokens (Redis)
└── token → account_id
```

### User Service

```
clients
└── client_id (UUID), account_id, first_name, last_name, ...

passports
└── passport_id, client_id, series, number, issued_by, issued_at

travel_passports
└── travel_passport_id, client_id, number, country, expires_at
```

### Flight Service

```
aircraft
└── id, model, economy_seats, business_seats

aircraft_seat
└── id, aircraft_id, seat_number, seat_class (ECONOMY/BUSINESS)

airport
└── id, iata_code, name, city, city_en, timezone

flight
└── id, flight_number, departure_airport_id, arrival_airport_id, aircraft_id
    departure_time, arrival_time, status, base_price_economy, base_price_business

flight_seat
└── id, flight_id, aircraft_seat_id, is_available

booking
└── id, user_email, status, total_price, created_at, expires_at

ticket
└── id, booking_id, flight_id, flight_seat_id
    first_name, last_name, passport, passenger_category, seat_class, price

outbox_events
└── id, event_type, payload, created_at
```

### Payment Service

```
payment
└── id, booking_id, amount, status, yookassa_payment_id, created_at
```

---

## Погодный сервис

- При создании нового аэропорта Weather Service получает событие из Kafka и немедленно загружает прогноз погоды
- Ежедневное обновление погоды по расписанию (`cron: 0 0 0 * * *`)
- Данные получаются из Visual Crossing Weather API и кэшируются в Redis

---

## Модуль Logger (Spring Boot Starter)

Подключается как зависимость во все сервисы. Реализует:
- **AOP-логирование** всех публичных методов (вход/выход, аргументы, время выполнения)
- Аннотация **`@NoLogging`** — исключает метод/класс из логирования (используется в auth-чувствительных методах)
- Поддержка записи логов в файл (настраивается через `logger.file` и `logger.filePath`)
- Autoconfiguration через `META-INF/spring/...AutoConfiguration.imports`

---

## Переменные окружения — сводная таблица

| Переменная | Сервис | Описание |
|---|---|---|
| `DB_USERNAME` | все | Пользователь PostgreSQL |
| `DB_PASSWORD` | все | Пароль PostgreSQL |
| `DB_AUTH_URL` | auth | JDBC URL базы auth |
| `DB_USER_URL` | user | JDBC URL базы user |
| `DB_FLIGHT_URL` | flight | JDBC URL базы flight |
| `REDIS_URL` | auth, flight, gateway | URL Redis (`redis://host:port`) |
| `KAFKA_ADDRESS` | все | Адрес Kafka (`host:port`) |
| `JWKS_URL` | user, flight, payment, weather | URL JWKS-эндпоинта auth-сервиса |
| `JWT_PRIVATE_KEY` | auth | RSA приватный ключ (PEM) |
| `JWT_PUBLIC_KEY` | auth | RSA публичный ключ (PEM) |
| `MINIO_URL` | flight | URL MinIO |
| `MINIO_ACCESS_KEY` | flight | Access key MinIO |
| `MINIO_SECRET_KEY` | flight | Secret key MinIO |
| `MINIO_BUCKET` | flight | Название бакета |
| `USER_SERVICE_URL` | flight | URL User Service |
| `VISUAL_CROSSING_API_KEY` | weather | API-ключ Visual Crossing |
| `VISUAL_CROSSING_URL` | weather | Base URL Visual Crossing |
| `AUTH_SERVICE_URL` | gateway | URL Auth Service |
| `FLIGHT_SERVICE_URL` | gateway | URL Flight Service |
| `PAYMENT_SERVICE_URL` | gateway | URL Payment Service |
| `WEATHER_SERVICE_URL` | gateway | URL Weather Service |
