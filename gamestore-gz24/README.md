# GameStore (ГЗ 2.4 - FTS-пошук у PostgreSQL та відгуки в MongoDB)

Проєкт магазину ігор на Spring Boot 3.4.13 (Java 21) з двома сховищами даних: PostgreSQL 16 (каталог ігор + FTS) і MongoDB 7 (відгуки гравців).

## Запуск БД та застосунку

```bash
cd gamestore-gz24
docker compose down -v
docker compose up -d
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw spring-boot:run
```

## Запуск тестів

Потрібен запущений Docker (Testcontainers піднімає обидва контейнери: `postgres:16-alpine` і `mongo:7`):

```bash
cd gamestore-gz24
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw test
```

## Що реалізовано в 2.4

- Повнотекстовий пошук (FTS) у PostgreSQL:
  - міграція `005-fts-search-vector.yaml` додає стовпець `search_vector` (`tsvector`), заповнює його через `to_tsvector('simple', ...)`, створює GIN-індекс `idx_games_search_vector` і тригер `trg_games_search_vector` на `INSERT/UPDATE`;
  - ендпоінт `GET /api/games/search?q=...` шукає через `@@ plainto_tsquery('simple', :q)` і ранжує результати через `ts_rank(...) DESC`.
- Відгуки гравців у MongoDB (`@Document("game_reviews")`, `GameReviewRepository extends MongoRepository`):
  - `GET /api/games/{gameId}/reviews` - список відгуків гри (найновіші спершу);
  - `POST /api/games/{gameId}/reviews` - додати відгук (201; перед збереженням перевіряється існування гри у PostgreSQL, інакше 404; валідація рейтингу 1..5);
  - `DELETE /api/games/{gameId}/reviews/{reviewId}` - видалити відгук (204).
- Автономні інтеграційні тести проти реальних PostgreSQL і MongoDB (`GameApiIntegrationTest`, `GameReviewApiIntegrationTest`, `LiquibaseMigrationIntegrationTest`).

## Чому відгуки винесено у MongoDB, а каталог ігор лишився в PostgreSQL

Це приклад підходу polyglot persistence, коли для різних даних обирають найбільш доречне сховище:

- Каталог ігор (`games`) має чітку фіксовану структуру (назва, ціна, жанр, формат), потребує строгих обмежень, транзакцій, пагінації, фільтрів та міграцій схеми - для цього найкраще підходить реляційна БД PostgreSQL.
- Відгуки гравців (`game_reviews`) - це користувацький контент, який легко розширювати новими полями (наприклад, теги, плюси/мінуси, реакції, вкладені відповіді) без зміни схеми таблиць і міграцій. Вони читаються і записуються як окремі документи за `gameId`, без складних JOIN і транзакцій між таблицями, тому документна БД MongoDB тут зручніша. Узгодженість (щоб не було відгуків до неіснуючої гри) перевіряється в сервісі на рівні застосунку.
