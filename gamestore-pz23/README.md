# GameStore (ПЗ 2.3 - PostgreSQL, Liquibase, пагінація, фільтри, VIEW та функція)

Проєкт магазину ігор на Spring Boot 3.4.13 (Java 21), PostgreSQL 16 та Liquibase.

## Запуск на чистій БД

```bash
cd gamestore-pz23
docker compose down -v
docker compose up -d
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw spring-boot:run
```

## Запуск тестів

```bash
cd gamestore-pz23
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw test
```

## Що реалізовано в ПЗ 2.3

- Повний CRUD сутності `Game` на PostgreSQL (`@Entity`, `GameJpaRepository`, адаптер `JpaGameRepositoryAdapter` із `@Primary`; `InMemoryGameRepository` під `@Profile("inmemory")`).
- Схему, стартові дані (16 ігор), SQL-view і збережену функцію веде Liquibase (`ddl-auto: validate`):
  - `001-create-games` - таблиця `games`;
  - `002-seed-games` і `003-seed-more-games` - 16 стартових ігор;
  - `004-view-and-function` - SQL-view `games_discounted` (`price < 700`) і збережена функція `count_games_by_genre(text)`.
- Пагінація, сортування та опційні фільтри на `GET /api/games/page` (`?genre=&format=&page=&size=&sort=`) через `Pageable` -> `PageDto<GameCardDto>` і JPQL `@Query`.
- Ендпоінти для VIEW та функції: `GET /api/games/discounted` і `GET /api/games/count?genre=RPG`.
- Автономні інтеграційні тести через Testcontainers (`postgres:16-alpine`), зокрема тест пагінації на 25 записах (`size=10`, `totalElements=25`), фільтрації, VIEW та збереженої функції.
