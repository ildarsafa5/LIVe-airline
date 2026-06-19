# LIVe-airline ✈️

Платформа бронирования авиабилетов и трансфера, реализованная на **микросервисной архитектуре**. Поддерживает поиск рейсов, бронирование мест, онлайн-оплату, генерацию посадочных талонов, заказ трансфера до/из аэропорта и отображение погоды в аэропортах.

---

## Архитектура системы

```
                        ┌──────────────────────────────────────────┐
                        │           API Gateway :8080               │
                        │  Spring Cloud Gateway + Rate Limiter      │
                        └──┬───────┬────────┬────────┬──────┬──┬───┘
                           │       │        │        │      │  │
               ┌───────────┘   ┌───┘    ┌───┘    ┌──┘   ┌──┘  └───────────────┐
               ▼               ▼        ▼        ▼      ▼                      ▼
          AuthService     UserService  FlightService  PaymentService  WeatherService  TransferService
            :8081           :8082       :8083          :8085           :8086           :8087
               │               │          │              │               │               │
               └───────────────┴──────────┴──────────────┴───────────────┴───────────────┘
                                        │
                              ┌─────────┴──────────┐
                              │    Apache Kafka     │
                              │      :9092          │
                              └─────────┬──────────┘
                                        │
                              NotificationService :8084
```

---

## Микросервисы

| Сервис | Порт | Описание |
|---|---|---|
| **gateway** | 8080 | Spring Cloud Gateway — единая точка входа, маршрутизация, rate limiting |
| **authservice** | 8081 | Аутентификация, JWT (RSA), регистрация аккаунтов |
| **userservice** | 8082 | Профили клиентов, паспорта, загранпаспорта |
| **flightservice** | 8083 | Рейсы, бронирования, билеты, воздушные суда, аэропорты |
| **notificationservice** | 8084 | Email-уведомления (Kafka consumer) |
| **paymentservice** | 8085 | Обработка платежей через YooKassa |
| **weatherservice** | 8086 | Погода в аэропортах (Visual Crossing API) |
| **transferservice** | 8087 | Заказ трансфера до/из аэропорта, управление водителями |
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
| Язык / Фреймворк | Java 17, Spring Boot 3.5.9 |
| API Gateway | Spring Cloud Gateway (WebFlux) |
| База данных | PostgreSQL 15 (отдельная БД на каждый сервис) |
| Миграции | Liquibase |
| Кэширование | Redis 7.2 (Spring Cache, Lettuce) |
| Очереди сообщений | Apache Kafka 3.9 (KRaft, без Zookeeper) |
| Аутентификация | JWT с RSA-ключами (асимметричное шифрование) |
| Хранилище файлов | MinIO (посадочные талоны в PDF) |
| Платёжная система | YooKassa API |
| Погодный сервис | Visual Crossing Weather API |
| Email-рассылка | Spring Mail (SMTP/SMTPS, Yandex) |
| Маппинг DTO | MapStruct |
| Документация | SpringDoc OpenAPI / Swagger UI (агрегировано на Gateway) |
| Логирование | Кастомный Spring Boot Starter (AOP, `@NoLogging`) |
| Общие зависимости | `live-airline-common-library` (v1.4.6) |
| Контейнеризация | Docker / Docker Compose |

---

## Требования

- **Java 17+**
- **Maven 3.8+**
- **Docker** и **Docker Compose** — для запуска всей инфраструктуры и сервисов одной командой
- **RSA-ключи** для JWT (генерация описана ниже)
- **YooKassa** — аккаунт для обработки платежей
- **Visual Crossing** — API-ключ для получения погоды

---

## Установка и запуск

### 1. Клонирование репозитория

```bash
git clone https://gitlab.com/...
cd LIVe-airline
```

### 2. Генерация RSA-ключей для JWT

Ключи должны лежать в корне проекта (`private.pem` и `public.pem`) — docker-compose монтирует их в контейнер auth-service как read-only volume.

```bash
# Генерация приватного ключа
openssl genpkey -algorithm RSA -out private.pem -pkeyopt rsa_keygen_bits:2048

# Извлечение публичного ключа
openssl rsa -pubout -in private.pem -out public.pem
```

### 3. Настройка переменных окружения

Создайте файл `.env` в корне проекта на основе следующего шаблона. Все сервисы читают его через `env_file` в docker-compose.

```env
# === PostgreSQL ===
DB_USERNAME=postgres
DB_PASSWORD=your_db_password

AUTH_DB_NAME=airline_accounts
USER_DB_NAME=airline_clients
FLIGHT_DB_NAME=airline_flights
PAYMENT_DB_NAME=airline_payments
TRANSFER_DB_NAME=airline_transfers
NOTIFICATION_DB_NAME=airline_notifications

DB_AUTH_URL=jdbc:postgresql://auth-db:5432/airline_accounts
DB_USER_URL=jdbc:postgresql://user-db:5432/airline_clients
DB_FLIGHT_URL=jdbc:postgresql://flight-db:5432/airline_flights
DB_PAYMENT_URL=jdbc:postgresql://payment-db:5432/airline_payments
DB_TRANSFER_URL=jdbc:postgresql://transfer-db:5432/airline_transfers
DB_NOTIFICATION_URL=jdbc:postgresql://notification-db:5432/airline_notifications

# === Redis ===
REDIS_URL=redis://redis-cache:6379

# === Kafka ===
KAFKA_ADDRESS=kafka:9092

# === JWT (пути к смонтированным PEM-файлам) ===
JWT_PRIVATE_KEY=private.pem
JWT_PUBLIC_KEY=public.pem
JWKS_URL=http://auth-service:8081/.well-known/jwks.json

# === MinIO ===
MINIO_ROOT_USER=admin
MINIO_ROOT_PASSWORD=your_minio_password
MINIO_URL=http://minio:9000
MINIO_ACCESS_KEY=admin
MINIO_SECRET_KEY=your_minio_password
MINIO_BUCKET=boarding-passes

# === Внутренние URL сервисов ===
AUTH_SERVICE_URL=http://auth-service:8081
USER_SERVICE_URL=http://user-service:8082
FLIGHT_SERVICE_URL=http://flight-service:8083
PAYMENT_SERVICE_URL=http://payment-service:8085
WEATHER_SERVICE_URL=http://weather-service:8086
TRANSFER_SERVICE_URL=http://transfer-service:8087

# === YooKassa ===
YOUKASSA_URL=https://api.yookassa.ru/v3
YOUKASSA_SHOP_ID=your_shop_id
YOUKASSA_SECRET_KEY=your_yookassa_secret_key

# === Email (SMTP) ===
MAIL_HOST=smtp.yandex.ru
MAIL_PORT=465
MAIL_USERNAME=your_email@yandex.ru
MAIL_PASSWORD=your_app_password

# === Visual Crossing ===
VISUAL_CROSSING_API_KEY=your_api_key
VISUAL_CROSSING_URL=https://weather.visualcrossing.com/VisualCrossingWebServices/rest/services/timeline

# === Ссылки в письмах ===
BOOKING_URL=http://your-domain.com/api/bookings
TRANSFER_URL=http://your-domain.com/api/transfers
```

### 4. Запуск всего стека

Docker Compose поднимает всю инфраструктуру (Kafka, Redis, MinIO, PostgreSQL для каждого сервиса) и все приложения одной командой. Порядок старта и health-check'и настроены автоматически через `depends_on`.

```bash
# Собрать все образы и запустить стек
docker-compose up --build -d
```

После успешного старта gateway будет доступен на `http://localhost:8080`.

#### Доступные внешние порты

| Сервис | URL |
|---|---|
| API Gateway | `http://localhost:8080` |
| Kafka broker | `localhost:9092` |
| MinIO S3 API | `http://localhost:9000` |
| MinIO Console | `http://localhost:9001` |

> Redis и PostgreSQL работают во внутренней сети Docker и снаружи не экспонированы.

### 5. Запуск без Docker (ручной режим)

Если нужно запустить сервисы вне Docker, поднимите инфраструктуру отдельно, создайте базы данных и запустите JAR-файлы в нужном порядке.

#### Создание баз данных PostgreSQL

```sql
CREATE DATABASE airline_accounts;
CREATE DATABASE airline_clients;
CREATE DATABASE airline_flights;
CREATE DATABASE airline_payments;
CREATE DATABASE airline_transfers;
CREATE DATABASE airline_notifications;
```

#### Сборка и запуск

```bash
mvn clean package -DskipTests

# Запускать в следующем порядке:
java -jar authservice/auth-impl/target/auth-impl-*.jar
java -jar userservice/user-impl/target/user-impl-*.jar
java -jar flightservice/flight-impl/target/flight-impl-*.jar
java -jar paymentservice/payment-impl/target/payment-impl-*.jar
java -jar weatherservice/weather-impl/target/weather-impl-*.jar
java -jar transferservice/transfer-impl/target/transfer-impl-*.jar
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
| `/api/transfers/**`, `/api/cabbie/**` | Transfer Service | 8087 |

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
| Transfer Service | `http://localhost:8080/transfer/v3/api-docs` |

---

## Безопасность и аутентификация

### JWT с RSA-ключами

Auth Service генерирует токены с **асимметричным шифрованием (RSA)**. Публичный ключ публикуется через JWKS-эндпоинт, все остальные сервисы верифицируют токены независимо, без обращения к Auth Service.

| Параметр | Значение |
|---|---|
| Access Token TTL | 1 час |
| Refresh Token TTL | 7 дней |
| JWKS URL | `http://localhost:8081/.well-known/jwks.json` |
| Key ID | `auth-key-1` |

### Роли

| Роль | Описание |
|---|---|
| `CLIENT` | Обычный пользователь: поиск рейсов, бронирование, заказ трансфера |
| `CABBIE` | Водитель трансфера: управление профилем, машиной и рабочим расписанием |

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

### Transfer Service

| Метод | URL | Описание |
|---|---|---|
| `POST` | `/api/transfers` | Заказать трансфер для бронирования (водитель назначается автоматически) |
| `GET` | `/api/transfers` | Мои трансферы |
| `PATCH` | `/api/transfers/{id}/cancel` | Отмена трансфера |
| `GET` | `/api/cabbie` | Профиль текущего водителя |
| `PUT` | `/api/cabbie` | Обновление профиля водителя |
| `POST` | `/api/cabbie/car` | Привязка автомобиля к водителю |
| `DELETE` | `/api/cabbie/car` | Удаление автомобиля |
| `POST` | `/api/cabbie/working-hours` | Добавление рабочих часов на день |

---

## Kafka — топики и потоки событий

| Топик | Отправитель | Получатель | Описание |
|---|---|---|---|
| `airport-created` | Flight Service | Weather Service | Новый аэропорт добавлен — запустить получение погоды |
| `booking-created` | Flight Service | Notification, Payment | Бронирование создано |
| `booking-confirmed` | Flight Service | Notification | Бронирование подтверждено после оплаты |
| `booking-cancelled` | Flight Service | Notification, Payment | Бронирование отменено |
| `payment-succeeded` | Payment Service | Flight Service, Transfer Service | Оплата прошла — подтвердить бронирование / трансфер |
| `payment-refund` | Flight/Transfer Service | Payment Service | Возврат средств при отмене |
| `flight-cancelled` | Flight Service | Notification, Transfer Service | Рейс отменён |
| `flight-rescheduled` | Flight Service | Notification, Transfer Service | Рейс перенесён |
| `flight-reminder` | Flight Service | Notification | Напоминание о рейсе (за 24ч, cron `0 0 6 * * *`) |
| `boarding-pass-generation` | Flight Service | Flight Service | Генерация PDF посадочного талона |
| `cabbie-registered` | Auth Service | Transfer Service | Новый аккаунт с ролью CABBIE — создать профиль водителя |
| `transfer-confirmed` | Transfer Service | Notification | Трансфер подтверждён |
| `transfer-cancelled` | Transfer Service | Notification | Трансфер отменён |
| `transfer-rescheduled` | Transfer Service | Notification | Трансфер перенесён (из-за изменения рейса) |

### Паттерн Transactional Outbox

Auth Service, Flight Service, Payment Service и Transfer Service используют Outbox Pattern: события сохраняются в таблицу `outbox_events` в рамках той же транзакции, что и основное действие. Отдельный `@Scheduled`-джоб вычитывает и публикует их в Kafka.

### Паттерн Inbox (Idempotent Consumer)

Notification Service использует Inbox Pattern: входящие сообщения сохраняются в таблицу `inbox_events` перед обработкой, что гарантирует идемпотентность при повторной доставке.

---

## Бронирование — жизненный цикл

```
PENDING ──(оплата)──► CONFIRMED ──(регистрация)──► COMPLETED
   │
   └──(отмена / истечение TTL)──► CANCELLED
```

- **TTL бронирования:** 15 минут в статусе `PENDING`
- **Проверка истечения:** каждую минуту (`BookingExpirationScheduler`)
- Посадочный талон генерируется как PDF (FreeType шрифт DejaVuSans), сохраняется в MinIO

## Трансфер — жизненный цикл

```
PENDING ──(оплата)──► CONFIRMED ──► COMPLETED
   │
   └──(отмена)──► CANCELLED
```

- Водитель назначается автоматически при создании трансфера по доступности и городу
- Направление: `TO_AIRPORT` (клиент едет в аэропорт) или `FROM_AIRPORT` (из аэропорта)
- При отмене подтверждённого трансфера автоматически инициируется возврат средств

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

outbox_events
└── id, event_type, payload, created_at
```

### Transfer Service

```
cabbie
└── id (UUID, == account_id), first_name, last_name, middle_name,
    phone, city, price, status (ACTIVE/INACTIVE)

car
└── id, cabbie_id, brand, model, color, plate_number, car_class (ECONOMY/COMFORT/BUSINESS)

working_hours
└── id, cabbie_id, day_of_week, start_time, end_time

transfer_order
└── id, client_account_id, user_email, booking_id, cabbie_id, car_id,
    direction (TO_AIRPORT/FROM_AIRPORT), address, city, airport_code,
    scheduled_offset, car_class, price, status, created_at

outbox_events
└── id, event_type, payload, created_at
```

### Notification Service

```
inbox_events
└── id, event_type, payload, created_at, processed_at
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
- Запись логов в файл (настраивается через `logger.file` и `logger.filePath`)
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
| `DB_PAYMENT_URL` | payment | JDBC URL базы payment |
| `DB_TRANSFER_URL` | transfer | JDBC URL базы transfer |
| `DB_NOTIFICATION_URL` | notification | JDBC URL базы notification |
| `REDIS_URL` | auth, flight, transfer, gateway | URL Redis (`redis://host:port`) |
| `KAFKA_ADDRESS` | все | Адрес Kafka (`host:port`) |
| `JWKS_URL` | user, flight, payment, weather, transfer | URL JWKS-эндпоинта auth-сервиса |
| `JWT_PRIVATE_KEY` | auth | Путь к файлу RSA приватного ключа (PEM) |
| `JWT_PUBLIC_KEY` | auth | Путь к файлу RSA публичного ключа (PEM) |
| `MINIO_URL` | flight | URL MinIO |
| `MINIO_ACCESS_KEY` | flight | Access key MinIO |
| `MINIO_SECRET_KEY` | flight | Secret key MinIO |
| `MINIO_BUCKET` | flight | Название бакета |
| `MINIO_ROOT_USER` | minio (docker) | Root пользователь MinIO |
| `MINIO_ROOT_PASSWORD` | minio (docker) | Root пароль MinIO |
| `USER_SERVICE_URL` | flight | URL User Service |
| `FLIGHT_SERVICE_URL` | transfer | URL Flight Service |
| `VISUAL_CROSSING_API_KEY` | weather | API-ключ Visual Crossing |
| `VISUAL_CROSSING_URL` | weather | Base URL Visual Crossing |
| `YOUKASSA_URL` | payment | Base URL YooKassa API |
| `YOUKASSA_SHOP_ID` | payment | ID магазина YooKassa |
| `YOUKASSA_SECRET_KEY` | payment | Секретный ключ YooKassa |
| `MAIL_HOST` | notification | SMTP-хост |
| `MAIL_PORT` | notification | SMTP-порт |
| `MAIL_USERNAME` | notification | Email-адрес отправителя |
| `MAIL_PASSWORD` | notification | Пароль приложения SMTP |
| `BOOKING_URL` | notification | Внешняя ссылка на бронирование (для писем) |
| `TRANSFER_URL` | notification | Внешняя ссылка на трансфер (для писем) |
| `AUTH_SERVICE_URL` | gateway | URL Auth Service |
| `FLIGHT_SERVICE_URL` | gateway | URL Flight Service |
| `PAYMENT_SERVICE_URL` | gateway | URL Payment Service |
| `WEATHER_SERVICE_URL` | gateway | URL Weather Service |
| `TRANSFER_SERVICE_URL` | gateway | URL Transfer Service |