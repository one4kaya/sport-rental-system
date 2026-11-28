# YouRent — система автоматизации пункта проката спортивного инвентаря

Веб-платформа для учёта парка снаряжения, онлайн-бронирования, приёма платежей и контроля выдачи и возврата инвентаря с разграничением прав доступа (`Гость`, `Клиент`, `Сотрудник`, `Администратор`).

## Архитектура и ключевые решения

- **Конкурентная выдача инвентаря**: пессимистическая блокировка строк БД (`PESSIMISTIC_WRITE`) в момент выдачи исключает двойную выдачу одной единицы при параллельных запросах.
- **Фиксация условий аренды**: при оформлении выдачи в карточке сохраняется снимок часового тарифа и залога (`hourlyRateSnapshot`, `depositSnapshot`); стоимость аренды и пеня при просрочке (50% часовой ставки за каждый начатый час) рассчитываются на `BigDecimal`.
- **Платёжный контур (ЮKassa)**: интеграция с API ЮKassa с ключами идемпотентности и автоматическим возвратом средств при отмене оплаченной брони до выдачи, а также встроенный демонстрационный шлюз для автономного запуска.
- **Безопасность**: хэширование паролей `BCrypt` (strength 12), CSRF-защита, строгий `Content-Security-Policy` (`script-src 'self'`, `style-src 'self'`), параметризованные запросы JPA и экранирование вывода в Thymeleaf.

## Стек технологий

- **Backend**: Java 21, Spring Boot 4.1 (Spring MVC, Spring Data JPA, Hibernate, Spring Security, Bean Validation)
- **Базы данных и миграции**: PostgreSQL 18 (production), H2 в памяти в режиме совместимости с PostgreSQL (demo/test), Flyway
- **Frontend**: автономная SPA-витрина [`frontend/`](frontend/index.html) (HTML5, CSS3, ES6+, SVG-аналитика, локальные шрифты `Manrope` и `Tenor Sans`) + серверные шаблоны Thymeleaf и Bootstrap 5
- **Сборка и тестирование**: Maven, JUnit 5, Spring Boot Test, MockMvc

## Быстрый запуск

### 1. Запуск в Docker (демо-режим без внешней БД)

Образ собирается многоэтапно и по умолчанию стартует с профилем `demo` на базе H2 в памяти с предзаполненными данными:

```bash
docker build -t yourent .
docker run -p 8080:8080 yourent
```

Для подключения к внешнему PostgreSQL передайте профиль `default` и переменные окружения:

```bash
docker run -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=default \
  -e DB_URL=jdbc:postgresql://host.docker.internal:5432/sport_rental \
  -e DB_USERNAME=sport_app \
  -e DB_PASSWORD=sport_app \
  yourent
```

### 2. Локальный запуск (демо-профиль H2)

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=demo
```

Приложение откроется на `http://localhost:8080`.

Учётные записи демо-пользователей (`DemoDataInitializer`):

| Роль | Логин | Пароль |
|---|---|---|
| Администратор | `admin` | `Admin123!` |
| Сотрудник | `employee` | `Employee123!` |
| Клиент | `client` | `Client123!` |

### 3. Локальный запуск с PostgreSQL 18

1. Создайте базу данных и пользователя:

```sql
CREATE USER sport_app WITH PASSWORD 'sport_app';
CREATE DATABASE sport_rental OWNER sport_app;
```

2. Задайте переменные окружения (при необходимости) и запустите приложение:

```bash
mvn spring-boot:run
```

Поддерживаемые переменные окружения: `PORT` / `SERVER_PORT`, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `APP_BASE_URL`, `NO_SHOW_GRACE`, `PAY_MODE`, `YOOKASSA_SHOP_ID`, `YOOKASSA_SECRET_KEY`, `YOOKASSA_API_BASE`.

### 4. Автономная фронтенд-витрина (без Java и БД)

```bash
python -m http.server 8080 --directory frontend
```

## Тестирование

```bash
mvn clean verify
```

Команда выполняет полную сборку и запускает 23 интеграционных и модульных теста (`PricingServiceTest`, `RentalServiceIntegrationTest`, `BookingPaymentIntegrationTest`, `SecurityIntegrationTest`).
