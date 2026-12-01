# Запити та команди БД (ГЗ 2.2 - Liquibase та пагінація)

Запуск на чистій базі:

```bash
cd gamestore-gz22
docker compose down -v
docker compose up -d
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw spring-boot:run
```

## 1. Список усіх ігор (16 записів із міграцій 002 + 003)

```bash
curl http://localhost:8080/api/games
```

## 2. Пагінація та сортування

Перша сторінка по 5 ігор:

```bash
curl "http://localhost:8080/api/games/page?page=0&size=5"
```

Друга сторінка з сортуванням за ціною за спаданням:

```bash
curl "http://localhost:8080/api/games/page?page=0&size=4&sort=price,desc"
```

Сортування за назвою за зростанням:

```bash
curl "http://localhost:8080/api/games/page?page=0&size=5&sort=title,asc"
```

## 3. Створити нову гру (перевірка RESTART WITH 17)

```bash
curl -i -X POST http://localhost:8080/api/games \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Dead Cells",
    "studio": "Motion Twin",
    "platform": "PC / Switch / PS4",
    "genre": "Roguelike",
    "format": "Digital",
    "releaseYear": 2018,
    "price": 349.00,
    "posterUrl": "/posters/dead-cells.jpg",
    "description": "Рогалик-платформер із динамічними боями.",
    "ageRating": "12+"
  }'
```

Очікувано `HTTP/1.1 201` і новий `id = 17`.

## 4. Перевірка журналу Liquibase у PostgreSQL

```bash
docker exec -it gamestore-postgres psql -U gamestore -d gamestore \
  -c "SELECT id, author, filename, orderexecuted FROM databasechangelog ORDER BY orderexecuted;"
```

```bash
docker exec -it gamestore-postgres psql -U gamestore -d gamestore -c "\dt"
```

```bash
docker exec -it gamestore-postgres psql -U gamestore -d gamestore \
  -c "SELECT id, title, price FROM games ORDER BY id;"
```
