# Запуск и демонстрация выпуска

## Требования

- Docker Desktop;
- Docker Compose v2;
- свободный порт `8080`.

Все команды выполняются из корня репозитория.

## Проверка Compose

```bash
docker compose --profile test config --quiet
```

Если команда завершилась без вывода и ошибки, конфигурация Compose корректна.

## Запуск автотестов

```bash
docker compose run --build --rm -T tests
```

Сервис `tests` собирается из того же исходного кода, запускает `mvn -B test`, выводит итог тестов и завершается с кодом 0 при успехе.

## Штатный запуск приложения

```bash
docker compose up --build app
```

Compose автоматически запускает PostgreSQL и ждёт, пока healthcheck базы перейдёт в состояние `healthy`. После запуска приложение доступно по адресу:

```text
http://localhost:8080
```

Если порт `8080` занят, используйте другой внешний порт:

```bash
APP_PORT=8081 docker compose up --build app
```

Проверка:

```bash
curl http://localhost:8080/api/health
```

Ожидаемый ответ:

```json
{"status":"ok","service":"barbershop-booking"}
```

## Данные для демонстрации

Получить справочники:

```bash
curl http://localhost:8080/api/services
curl http://localhost:8080/api/barbers
```

Получить свободные слоты:

```bash
curl 'http://localhost:8080/api/barbers/1/slots?date=2030-01-20'
```

Создать запись:

```bash
curl -X POST http://localhost:8080/api/bookings \
  -H 'Content-Type: application/json' \
  -d '{"clientName":"Алексей","barberId":1,"serviceId":1,"appointmentAt":"2030-01-20T15:00:00"}'
```

Получить записи клиента:

```bash
curl 'http://localhost:8080/api/bookings?clientName=Алексей'
```

Для демонстрации конфликта повторите создание с теми же `barberId` и `appointmentAt`: ожидается `409 Conflict`.

## Остановка

```bash
docker compose down
```

Команда останавливает контейнеры, а volume `postgres_data` сохраняет данные между запусками.
