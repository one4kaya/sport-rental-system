<div align="center">

# 🏔️ YouRent — Система автоматизации пункта проката спортивного инвентаря

**Полнофункциональная веб-платформа для учёта парка снаряжения, онлайн-бронирования, приёма платежей (ЮKassa) и контроля выдачи и возврата инвентаря**

[![Live Demo](https://img.shields.io/badge/Live_Demo-Yandex_Cloud-E0651F?style=for-the-badge&logo=yandexcloud&logoColor=white)](https://bbameu1352vapap6ftfr.containers.yandexcloud.net/)
[![Java 21](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot 4.1](https://img.shields.io/badge/Spring_Boot-4.1-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![PostgreSQL 18](https://img.shields.io/badge/PostgreSQL-18-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Flyway](https://img.shields.io/badge/Flyway-Migrations-CC0200?style=for-the-badge&logo=flyway&logoColor=white)](https://flywaydb.org/)
[![Docker](https://img.shields.io/badge/Docker-AppCDS-2496ED?style=for-the-badge&logo=docker&logoColor=white)](https://www.docker.com/)
[![JUnit 5](https://img.shields.io/badge/Tests-23_Passed-1D1A1C?style=for-the-badge&logo=junit5&logoColor=white)](src/test/java/ru/fa/sportrental)

👉 **[Открыть живое демо (без VPN) — Yandex Cloud Serverless](https://bbameu1352vapap6ftfr.containers.yandexcloud.net/)**

</div>

---

## ⚡ О проекте

**YouRent** объединяет современную клиентскую витрину (SPA-интерфейс с поиском, календарём и онлайн-оплатой) и защищённый серверный контур учёта пункта проката на **Java 21 + Spring Boot 4.1**. Система автоматизирует весь жизненный цикл инвентаря: от онлайн-бронирования и предоплаты до выдачи под залог, расчёта пени при просрочке и аналитики загрузки парка.

### 🔑 Демо-аккаунты (быстрый вход в 1 клик)

| Роль | Логин | Пароль | Доступные сценарии |
| :--- | :--- | :--- | :--- |
| **Администратор** | `admin` | `Admin123!` | Управление парком инвентаря, пользователями, ролями, выдача/возврат, аналитика и экспорт CSV |
| **Сотрудник** | `employee` | `Employee123!` | Оформление выдачи по брони или на стойке, приём возврата с расчётом пени, отметка неявок, база клиентов |
| **Клиент** | `client` | `Client123!` | Каталог, бронирование, оплата через шлюз ЮKassa, отмена с автовозвратом, история аренд |

---

## 🎯 Ключевые инженерные решения

- 🔒 **Защита от конкурентной выдачи (`PESSIMISTIC_WRITE`)**: пессимистическая блокировка строк БД в транзакции выдачи гарантирует, что одну и ту же единицу инвентаря невозможно выдать двум клиентам одновременно.
- 💰 **Точный финансовый расчёт на `BigDecimal`**: при выдаче сохраняется снимок почасового тарифа и залога (`hourlyRateSnapshot`, `depositSnapshot`), начатый час аренды округляется вверх, а при задержке возврата автоматически начисляется пеня **50% часовой ставки за каждый час просрочки**.
- 💳 **Платёжный контур (ЮKassa API + Demo Gateway)**: поддержка реального API ЮKassa с ключами идемпотентности и автоматическим возвратом средств при отмене оплаченной брони до выдачи, а также встроенный демонстрационный шлюз.
- 🛡️ **Безопасность уровня production**: хэширование паролей `BCrypt` (strength 12), CSRF-защита, строгий `Content-Security-Policy`, параметризованные запросы JPA и белый список полей сортировки (`SortParser`).
- 🚀 **Оптимизация холодного старта (AppCDS + Gzip)**: многоэтапный `Dockerfile` со слоями Spring Boot и предгенерированным архивом классов JVM (`app.jsa`), ленивой инициализацией бинов, Gzip-сжатием и оптимизированными медиа-ресурсами.
- ✅ **23 интеграционных и модульных теста**: покрытие расчётов тарифов/пени, конкурентных сценариев выдачи/возврата, платежей и ролевой модели безопасности (`PricingServiceTest`, `RentalServiceIntegrationTest`, `BookingPaymentIntegrationTest`, `SecurityIntegrationTest`).

---

## 🛠️ Стек технологий

| Слой | Технологии |
| :--- | :--- |
| **Backend** | Java 21, Spring Boot 4.1 (Spring MVC, Spring Data JPA, Hibernate, Spring Security, Bean Validation) |
| **Базы данных и миграции** | PostgreSQL 18 (production), H2 in-memory в режиме PostgreSQL (demo/test), Flyway |
| **Frontend** | HTML5, CSS3, ES6+ SPA (`src/main/resources/static/`), SVG-аналитика, локальные шрифты `Manrope` и `Tenor Sans` + Thymeleaf / Bootstrap 5 |
| **Инфраструктура и тесты** | Docker (AppCDS), Yandex Cloud Serverless Containers, GitHub Actions CI/CD, Maven, JUnit 5, MockMvc |

---

## 🚀 Быстрый старт

### 1. Запуск в Docker (demo-профиль на H2 без внешней БД)

```bash
docker build -t yourent .
docker run -p 8080:8080 yourent
```

Для подключения к внешнему PostgreSQL:

```bash
docker run -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=default \
  -e DB_URL=jdbc:postgresql://host.docker.internal:5432/sport_rental \
  -e DB_USERNAME=sport_app \
  -e DB_PASSWORD=sport_app \
  yourent
```

### 2. Локальный запуск с PostgreSQL 18

```sql
CREATE USER sport_app WITH PASSWORD 'sport_app';
CREATE DATABASE sport_rental OWNER sport_app;
```

```bash
mvn spring-boot:run
```

Переменные окружения: `PORT` / `SERVER_PORT`, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `APP_BASE_URL`, `NO_SHOW_GRACE`, `PAY_MODE`, `YOOKASSA_SHOP_ID`, `YOOKASSA_SECRET_KEY`, `YOOKASSA_API_BASE`.

---

## 🧪 Тестирование

```bash
mvn clean verify
```

Команда выполняет полную сборку и запускает все 23 теста на профиле `test`.
