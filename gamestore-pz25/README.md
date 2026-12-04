# GameStore (ПЗ 2.5)

Запуск:
```bash
docker compose down -v
docker compose up -d
./mvnw spring-boot:run
```

Тести:
```bash
./mvnw test
```

Що є в проєкті:
- Пагінація і сортування `GET /api/games/page` (`?page=&size=&sort=`), фільтр за жанром `?genre=`.
- Повнотекстовий пошук `GET /api/games/search?q=...` (міграція `005-fts-search.yaml`: `tsvector`, GIN-індекс, тригер; нативний запит з `@@` і `ts_rank`).
- Тести репозиторію `GameJpaRepositoryTest` на `@DataJpaTest` з реальним PostgreSQL у Testcontainers (`replace = NONE`): розмір сторінки, сортування, фільтр, пошук за словом, пошук кількох слів, порядок за релевантністю. Перед кожним тестом таблиця чиститься, а `@DataJpaTest` відкочує транзакцію.
- Інтеграційні тести через `MockMvc` у `GameIntegrationTest`.
