# Архитектура изменения CR-1

## Затронутый путь действия

```mermaid
flowchart TD
    Client[Клиент или HTTP-клиент]
    Controller[BookingController\nGET /api/barbers/{id}/slots]
    Service[BookingService\nfindAvailableSlots]
    Repository[BookingRepository\nактивные записи за день]
    Database[(PostgreSQL)]

    Client --> Controller
    Controller --> Service
    Service --> Repository
    Repository --> Database
    Service --> Controller
    Controller --> Client
```

Исходник схемы: [availability-architecture.mmd](diagrams/availability-architecture.mmd).

## Реальные компоненты и файлы

| Компонент | Файл или функция | Роль в изменении |
|---|---|---|
| HTTP API | `BookingController.availableSlots` | Принимает идентификатор барбера и дату, возвращает список `LocalDateTime` |
| Бизнес-логика | `BookingService.findAvailableSlots` | Проверяет барбера, дату, рабочий диапазон и исключает занятые интервалы |
| Запрос данных | `BookingRepository.findByBarberIdAndAppointmentAtGreaterThanEqualAndAppointmentAtLessThanAndStatus` | Выбирает активные записи выбранного барбера за рабочий день |
| Данные | `Booking` | Хранит время существующих записей |
| Ошибки | `ApiExceptionHandler` | Преобразует ошибки `404` и `400` в JSON-ответ |
| Проверка | `BarbershopApplicationTests` | Проверяет свободный слот и отказ для даты в прошлом |

## Изменение контракта

Контракт `POST /api/bookings` из ЛР3 не изменяется. Добавляется отдельная операция:

```http
GET /api/barbers/1/slots?date=2030-01-20
```

Успешный ответ:

```http
200 OK
Content-Type: application/json
```

```json
[
  "2030-01-20T09:00:00",
  "2030-01-20T09:30:00",
  "2030-01-20T11:00:00"
]
```

## Почему изменения ограничены этими файлами

Вариант с отдельной таблицей `TimeSlot` затронул бы модель данных, миграции и административные операции. В выбранном варианте существующая модель `Booking` остаётся источником занятости, поэтому меняются только контроллер, сервис, репозиторий и тесты. Это сохраняет границы текущего MVP.
