# YouRent — информационно-справочная система пункта проката спортивного инвентаря

Веб-приложение для учёта и онлайн-бронирования спортивного инвентаря с четырьмя ролями доступа: **гость**, **клиент**, **сотрудник** и **администратор**.

## Стек технологий

- **Язык и платформа**: Java 21, Spring Boot 4.1 (Spring MVC, Spring Data JPA, Hibernate, Spring Security, Bean Validation)
- **Представление**: Thymeleaf, Bootstrap 5, Chart.js, локальные шрифты `Manrope` и `Onest`
- **Базы данных и миграции**: PostgreSQL 18 (основная), H2 (тестовый и демонстрационный профиль), Flyway
- **Сборка и тестирование**: Maven, JUnit 5, Spring Boot Test, MockMvc

## Ключевые архитектурные решения

- **Конкурентная выдача инвентаря**: пессимистическая блокировка строк БД (`PESSIMISTIC_WRITE`) в момент выдачи предотвращает двойную выдачу одной единицы.
- **Фиксация условий**: при выдаче сохраняется снимок почасового тарифа и залога (`hourlyRateSnapshot`, `depositSnapshot`), а все расчёты стоимости и пени (50% часовой ставки за каждый начатый час просрочки) выполняются на `BigDecimal`.
- **Платёжный контур**: интеграция с API ЮKassa (с ключами идемпотентности и поддержкой возвратов при отмене брони до выдачи) и встроенный демонстрационный шлюз для автономной работы.
- **Безопасность**: хэширование паролей `BCrypt` (strength 12), защита от CSRF, строгая политика `Content-Security-Policy` (`script-src 'self'`, `style-src 'self'`), параметризованные запросы JPA и экранирование вывода в Thymeleaf.

## Запуск

### 1. Демо-режим без настройки PostgreSQL

Запускает приложение на встроенной базе H2 и демонстрационном платёжном шлюзе:

```bash
mvn spring-boot:test-run -Dspring-boot.run.profiles=demo
```

Приложение будет доступно по адресу `http://localhost:8080`.

Тестовые учётные записи (`DemoDataInitializer`):

| Роль | Логин | Пароль |
|---|---|---|
| Администратор | `admin` | `Admin123!` |
| Сотрудник | `employee` | `Employee123!` |
| Клиент | `client` | `Client123!` |

### 2. Рабочий режим с PostgreSQL 18

1. Создайте базу данных и пользователя:

```sql
CREATE USER sport_app WITH PASSWORD 'sport_app';
CREATE DATABASE sport_rental OWNER sport_app;
```

2. Задайте переменные окружения (при необходимости) и запустите приложение:

```bash
mvn spring-boot:run
```

Поддерживаемые переменные окружения: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `SERVER_PORT`, а также параметры магазина ЮKassa.

### 3. Запуск автотестов

```bash
mvn clean verify
```

Команда выполняет полную сборку и запускает 23 автоматических теста (`PricingServiceTest`, `RentalServiceIntegrationTest`, `BookingPaymentIntegrationTest`, `SecurityIntegrationTest`).
