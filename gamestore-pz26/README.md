# GameStore (ПЗ 2.6 - MongoDB)

Запуск:
```bash
docker compose down -v
docker compose up -d
./mvnw spring-boot:run
```

Тести (потрібен Docker, Testcontainers піднімає PostgreSQL і MongoDB):
```bash
./mvnw test
```

Що зроблено:
- У `docker-compose.yml` додано `mongo:7`, підключено `spring-boot-starter-data-mongodb`.
- Документ `Review` (`@Document("reviews")`): `id`, `gameId`, `author`, `rating`, `text`, `createdAt`. Поле `gameId` це звичайне поле, зовнішнього ключа між PostgreSQL і MongoDB немає.
- `ReviewRepository extends MongoRepository` з похідними методами `findByGameIdOrderByCreatedAtDesc` і `findByGameIdAndRatingGreaterThanEqualOrderByCreatedAtDesc`.
- Ендпоінти: `GET` і `POST /api/games/{gameId}/reviews`, `DELETE /api/reviews/{reviewId}`. Перед додаванням відгуку сервіс перевіряє, що гра є в PostgreSQL (інакше `404`), оцінка валідується в межах 1-5 (`400`).
- Тести `ReviewIntegrationTest` працюють з реальними контейнерами, перед кожним тестом обидва сховища чистяться.

Чому відгуки в MongoDB, а ігри в PostgreSQL:
Каталог ігор має фіксовану структуру, фільтри, сортування, пагінацію та міграції Liquibase, тому йому підходить PostgreSQL. Відгуки це окремі записи користувачів, які читаються за `gameId` і не потребують JOIN. До них можна додавати нові поля (наприклад відповіді чи теги) без зміни схеми та міграцій, тому для них зручніша документна база MongoDB. Щоб не було відгуків до неіснуючої гри, наявність гри перевіряє застосунок.
