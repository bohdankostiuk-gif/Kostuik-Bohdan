# GameStore (ГЗ 2.2 - міграції Liquibase, пагінація та сортування)

Проєкт магазину ігор на Spring Boot 3.4.13 (Java 21), PostgreSQL 16 і Liquibase.

## Запуск на чистій БД

```bash
cd gamestore-gz22
docker compose down -v
docker compose up -d
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw spring-boot:run
```

## Запуск тестів

```bash
cd gamestore-gz22
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw test
```

## Що реалізовано в 2.2

- Підключено `liquibase-core`, Hibernate переведено в режим `ddl-auto: validate` (схему створює лише Liquibase, Hibernate тільки перевіряє відповідність сутності `Game`).
- Головний файл міграцій: `src/main/resources/db/changelog/db.changelog-master.yaml`.
- Три окремі changeSet'и:
  1. `001-create-games` - створення таблиці `games` (`createTable`).
  2. `002-seed-games` - перші 12 стартових ігор (`insert`) та зсув лічильника `id`.
  3. `003-seed-more-games` - ще 4 гри (всього 16) і зсув лічильника `RESTART WITH 17`.
- Додано пагінований ендпоінт `GET /api/games/page` (`Pageable` -> `PageDto<GameCardDto>`) із підтримкою `?page=`, `?size=` та `?sort=price,desc`.
- Додано `LiquibaseMigrationIntegrationTest` та тести пагінації/сортування.

## Що відбувається при зміні вже застосованого changeSet (контрольна сума)

Для кожного застосованого changeSet Liquibase рахує контрольну суму (`md5sum`) і зберігає її у службовій таблиці `databasechangelog`.

Якщо змінити файл уже виконаного changeSet (наприклад, змінити ціну або назву гри у `002-seed-games.yaml`) і перезапустити застосунок, Liquibase при старті виявить розбіжність між збереженою та новою контрольною сумою і зупинить запуск із помилкою `ValidationFailedException` (`change sets check sum ... was ... but is now ...`).

Це зроблено навмисно, щоб історія міграцій на всіх середовищах залишалась однаковою і відтворюваною. Вже застосовані changeSet'и редагувати не можна: будь-які зміни схеми або даних додаються новим окремим changeSet'ом.
