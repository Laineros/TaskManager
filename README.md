# Project: TaskManager

## Запуск

```bash
./gradlew bootRun
```

## Эндпоинты

| Метод | Путь | Описание |
| --- | --- | --- |
| POST | `/api/users` | Создать пользователя |
| GET | `/api/users/{id}` | Получить пользователя |
| GET | `/api/users/{id}/dashboard` | Сводка пользователя и задач (параллельно через async) |
| POST | `/api/tasks` | Создать задачу |
| GET | `/api/tasks/{id}` | Получить задачу |
| PATCH | `/api/tasks/{id}/complete` | Отметить задачу выполненной |
| DELETE | `/api/tasks/{id}` | Удалить задачу |
| GET | `/api/tasks/user/{id}/dashboard` | Альтернативный dashboard-маршрут из примеров проверки |
| GET | `/api/tasks/user/{id}/stream` | Поток задач пользователя (`text/event-stream`) |

## Что использовано из Kotlin

- data class для DTO: `CreateUserRequest`, `CreateTaskRequest`, `UserResponse`, `TaskResponse`, `DashboardResponse`
- sealed class: `UserResult`, `TaskResult`
- Extension functions: `User.toResponse()`, `Task.toResponse()`
- Корутины:
  - suspend эндпоинты в контроллерах
  - `async` + `await` в `getDashboard()`
  - `Flow` в `streamTasks()`

## Примеры запросов

```bash
# Создать пользователя
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"name":"Алексей","email":"alex@mail.ru"}'

# Создать задачу
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"title":"Изучить корутины","deadline":"2026-12-31"}'

# Dashboard
curl http://localhost:8080/api/tasks/user/1/dashboard

# Flow stream
curl -N http://localhost:8080/api/tasks/user/1/stream
```

## Тесты в проекте

- Запуск всех тестов: `./gradlew test` (или в IntelliJ: правый клик по `src/test` → Run Tests).
- `TaskManagerApplicationTests` - поднимает контекст Spring Boot (`@SpringBootTest`), проверяет, что приложение собирается.
- `AssignmentCurlScenariosIntegrationTest` - интеграционные сценарии в порядке, близком к проверке из задания:
  - создание пользователя `POST /api/users`;
  - создание задачи `POST /api/tasks` (дедлайн в будущем из‑за `@FutureOrPresent`);
  - отдельный кейс: тело с `deadline: "2024-12-31"` даёт **400**, если дата уже в прошлом;
  - `GET /api/tasks/user/1/dashboard`;
  - `GET /api/tasks/user/1/stream` (`text/event-stream`, проверка первого чанка через Reactor);
  - валидация `POST /api/tasks` с `userId: -1` и пустым `title` → **400** и поле `errors`.
- Тесты поднимают сервер на **случайном порту** (`RANDOM_PORT`), внешний Postman к ним не подключается — только Gradle/IDE.

## Проверка в Postman

- Убедись, что приложение запущено (`./gradlew bootRun` или Run в IDE), базовый URL: `http://localhost:8080`.
- Создай коллекцию (например, **TaskManager**) и заведи запросы по таблице эндпоинтов выше; для каждого с телом укажи **Headers** → `Content-Type: application/json`.
- Рекомендуемый порядок вручную: сначала **Create user**, затем **Create task** (в JSON подставь актуальный `userId` и дедлайн **сегодня или в будущем**, иначе валидация вернёт 400).
- **Create user** - Body → raw → JSON, пример: `{"name":"Алексей","email":"alex@mail.ru"}`.
- **Create task** - пример: `{"userId":1,"title":"Изучить корутины","deadline":"2026-12-31"}` (дату подставь под свою проверку).
- **Dashboard** - обычный GET без тела, например `GET http://localhost:8080/api/tasks/user/1/dashboard`.
- **Stream** - GET на `/api/tasks/user/1/stream`; в Postman ответ может «висеть» и дополняться событиями — это нормально для `text/event-stream`; при необходимости останови запрос кнопкой **Cancel**.
- **Валидация** - `POST /api/tasks` с `{"userId":-1,"title":""}`; ожидай статус **400** и JSON с `message` / `errors`.
- Экспорт/импорт коллекции: в Postman **Collection → ⋮ → Export** и **File → Import**, чтобы сохранить запросы в JSON и не собирать их заново на другой машине.
