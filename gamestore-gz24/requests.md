# Запити та команди БД (ГЗ 2.4 - FTS + MongoDB)

Запуск PostgreSQL, MongoDB і сервера:

```bash
cd gamestore-gz24
docker compose down -v
docker compose up -d
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw spring-boot:run
```

## 1. Повнотекстовий пошук (FTS)

```bash
curl "http://localhost:8080/api/games/search?q=witcher"
```

```bash
curl "http://localhost:8080/api/games/search?q=шутер%20зони"
```

Перевірка `search_vector` у PostgreSQL:

```bash
docker exec -it gamestore-postgres psql -U gamestore -d gamestore \
  -c "SELECT id, title, search_vector FROM games LIMIT 3;"
```

## 2. Відгуки на гру (MongoDB)

Список відгуків (спочатку порожній):

```bash
curl http://localhost:8080/api/games/1/reviews
```

Додати відгук (201 Created):

```bash
curl -i -X POST http://localhost:8080/api/games/1/reviews \
  -H "Content-Type: application/json" \
  -d '{ "author": "Олена", "rating": 5, "text": "Класна атмосфера і графіка." }'
```

Неіснуюча гра -> 404:

```bash
curl -i -X POST http://localhost:8080/api/games/999999/reviews \
  -H "Content-Type: application/json" \
  -d '{ "author": "Іван", "rating": 5, "text": "Тест" }'
```

Невалідний рейтинг -> 400:

```bash
curl -i -X POST http://localhost:8080/api/games/1/reviews \
  -H "Content-Type: application/json" \
  -d '{ "author": "", "rating": 9, "text": "" }'
```

Перевірка документів напряму в MongoDB:

```bash
docker exec -it gamestore-mongo mongosh gamestore \
  --eval 'db.game_reviews.find().sort({createdAt:-1}).pretty()'
```
