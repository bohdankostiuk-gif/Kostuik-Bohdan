# Приклади запитів (ПЗ 2.6 - MongoDB)

Запуск баз:
```bash
docker compose down -v
docker compose up -d
./mvnw spring-boot:run
```

Додати відгук (201):
```bash
curl -i -X POST http://localhost:8080/api/games/1/reviews \
  -H "Content-Type: application/json" \
  -d '{"author":"Олег","rating":5,"text":"Дуже атмосферна гра"}'
```

Перелік відгуків (найновіші спершу) і фільтр за мінімальною оцінкою:
```bash
curl http://localhost:8080/api/games/1/reviews
curl "http://localhost:8080/api/games/1/reviews?minRating=4"
```

Гри з таким id немає (404):
```bash
curl -i -X POST http://localhost:8080/api/games/99999/reviews \
  -H "Content-Type: application/json" \
  -d '{"author":"Іван","rating":5,"text":"Тест"}'
```

Порожній текст і оцінка поза межами (400):
```bash
curl -i -X POST http://localhost:8080/api/games/1/reviews \
  -H "Content-Type: application/json" \
  -d '{"author":"Іван","rating":9,"text":""}'
```

Видалити відгук (id взяти з відповіді на додавання):
```bash
curl -i -X DELETE http://localhost:8080/api/reviews/<reviewId>
```

Перевірка документів у MongoDB:
```bash
docker exec -it gamestore-mongo mongosh gamestore --eval 'db.reviews.find().pretty()'
```
