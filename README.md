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

```bash
./mvnw spring-boot:run
```

## Основные эндпоинты API

### Добавление ресторана

`POST /api/restaurants`

Запрос:

```json
{
  "externalId": "199990246",
  "posType": "RKEEPER",
  "totalTables": 12
}
```

Ответ:

```json
{
  "id": 10,
  "externalId": "34903487322",
  "posType": "RKEEPER",
  "totalTables": 10,
  "createdAt": "2026-04-03T01:28:58.570371"
}
```

### Получение статуса столов

`GET /api/restaurants/{id}/status`

Ответ:

```json
{
  "freeTables": 8,
  "restaurantId": 1,
  "occupiedTables": 2,
  "externalId": "199990001",
  "posType": "RKEEPER",
  "totalTables": 10
}
```

### Формат ошибок

```json
{
  "status": 409,
  "error": "Restaurant Already Exists",
  "message": "Ресторан с externalId = '199990001' уже существует",
  "timestamp": "2026-04-03T01:25:44.123456"
}
```
