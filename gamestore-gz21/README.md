# GameStore (ГЗ 2.1 - PostgreSQL, Spring Data JPA та Testcontainers)

Проєкт магазину ігор на Spring Boot 3.4.13 (Java 21) зі збереженням даних у PostgreSQL.

## Запуск PostgreSQL та застосунку

```bash
cd gamestore-gz21
docker compose up -d
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw spring-boot:run
```

Переключитись назад на in-memory сховище (демонстрація DIP):

```bash
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw spring-boot:run -Dspring-boot.run.profiles=inmemory
```

## Запуск тестів

Потрібен запущений Docker (для Testcontainers з `postgres:16-alpine`):

```bash
cd gamestore-gz21
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw test
```

## Що змінилось у 2.1

- Додано `docker-compose.yml` з `postgres:16-alpine`, томом `gamestore-pgdata` та healthcheck.
- `Game` перетворено на `@Entity` (`@Table(name = "games")`, `@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)`).
- Додано `GameJpaRepository` та адаптер `JpaGameRepositoryAdapter` (`@Primary`), який реалізує `GameRepository`; `InMemoryGameRepository` перенесено під `@Profile("inmemory")`.
- Контролер не змінювався, у `GameServiceImpl` додано `@Transactional(readOnly = true)` / `@Transactional` при `open-in-view: false`.
- `GameSeeder` наповнює таблицю лише якщо вона порожня.
- Інтеграційні тести (`GamestoreApplicationTests`, `GameApiIntegrationTest`) запускаються проти реального PostgreSQL через `AbstractIntegrationTest` (Testcontainers).
