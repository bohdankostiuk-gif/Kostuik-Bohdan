# Запити та команди БД (ПЗ 2.3 - пагінація, фільтри, VIEW, функція)

Запуск на чистій базі:

```bash
cd gamestore-pz23
docker compose down -v
docker compose up -d
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw spring-boot:run
```

## 1. Пагінація: дві різні сторінки

Перша сторінка (`page=0`, по 5 записів):

```bash
curl "http://localhost:8080/api/games/page?page=0&size=5"
```

Друга сторінка (`page=1`, по 5 записів):

```bash
curl "http://localhost:8080/api/games/page?page=1&size=5"
```

## 2. Сортування та фільтр із пагінацією

Сортування за ціною за спаданням:

```bash
curl "http://localhost:8080/api/games/page?page=0&size=5&sort=price,desc"
```

Фільтр за жанром + пагінація + сортування:

```bash
curl "http://localhost:8080/api/games/page?genre=RPG&page=0&size=2&sort=price,desc"
```

## 3. SQL VIEW та збережена функція

Ігри зі знижкою (читання SQL-view `games_discounted`, де `price < 700`):

```bash
curl http://localhost:8080/api/games/discounted
```

Підрахунок ігор за жанром (виклик збереженої функції `count_games_by_genre`):

```bash
curl "http://localhost:8080/api/games/count?genre=RPG"
```

## 4. CRUD (створення, оновлення, видалення)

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

```bash
curl -i -X DELETE http://localhost:8080/api/games/17
```

## 5. Перевірка міграцій у PostgreSQL

```bash
docker exec -it gamestore-postgres psql -U gamestore -d gamestore \
  -c "SELECT id, author, orderexecuted FROM databasechangelog ORDER BY orderexecuted;"
```
