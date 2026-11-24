# Логическая модель данных

В прототипе карта хранится в памяти, но логическая модель показывает данные, которые понадобятся при дальнейшем развитии приложения.

```mermaid
erDiagram
    CAMPUS_POINT ||--o{ CONNECTION : first_endpoint
    CAMPUS_POINT ||--o{ CONNECTION : second_endpoint
    CAMPUS_POINT ||--o{ ROUTE_REQUEST : start
    CAMPUS_POINT ||--o{ ROUTE_REQUEST : destination
    ROUTE_REQUEST ||--o{ ROUTE_STEP : contains
    CAMPUS_POINT ||--o{ ROUTE_STEP : used_in

    CAMPUS_POINT {
        long id PK
        string name
        int floor
        string type
    }
    CONNECTION {
        long id PK
        long first_point_id FK
        long second_point_id FK
    }
    ROUTE_REQUEST {
        long id PK
        long start_point_id FK
        long destination_point_id FK
        string status
        string[] blocked_points
    }
    ROUTE_STEP {
        long route_request_id PK,FK
        long point_id FK
        int step_number PK
    }
```

В Java вершины представлены строками в `CampusGraph`, переходы — симметричными множествами соседей, вход — `RouteRequest`, а упорядоченные шаги и статус — `RouteResult`. Числовые ID, отдельные таблицы, история запросов, учетные записи и роли не реализованы. Этаж и тип пока закодированы в названиях точек. `blockedPoints` — множество временно закрытых точек в текущем запросе, а не постоянное свойство карты.

Обе конечные точки каждого перехода ссылаются на `CAMPUS_POINT`. Запрос содержит от нуля шагов при ошибке до нескольких при успехе. Пара `(route_request_id, step_number)` уникальна. Неверный ввод проверяется до создания ссылки на существующую точку. При ошибке `RouteResult` содержит пустой список шагов; API возвращает `data = null` и явный код.
