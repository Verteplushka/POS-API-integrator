# POS API Integrator

Система интеграции с POS-системами **iiko Cloud** и **R-Keeper White Server** для получения актуальной информации о статусе столов в ресторанах.

## Возможности

- Поддержка двух POS-систем: **iiko** и **R-Keeper**
- Хранение конфигураций ресторанов в PostgreSQL
- Корректная обработка ошибок внешних API

## Запуск

### 1. Запуск базы данных

```bash
docker-compose up -d
```

Креды указываются в переменных окружения:

```bash
${DB_USERNAME}
${DB_PASSWORD}
```

### 2. Запуск мок-сервисов

- **iiko-mock** — http://localhost:8081
- **rkeeper-mock** — http://localhost:8082

или конфигурация API реальных систем в application.properties:

```
pos.iiko.base-url=<iiko-url>
pos.rkeeper.base-url=<rkeeper-url>
```

### 3. Запуск основного приложения

Необходимо указать ключ шифрования длиной в 16 символов в переменной окружения:

```bash
${ENCRYPTION_KEY}
```

Им будут зашифрованы токены для аутентификации в POS-системах. Далее для запуска приложения необходимо выполнить команду:

```bash
./mvnw spring-boot:run
```

## API документация

[![Swagger UI](https://img.shields.io/badge/API-Swagger-green)](https://verteplushka.github.io/POS-API-integrator/)
