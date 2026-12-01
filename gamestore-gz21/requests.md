# Запити та команди БД (ГЗ 2.1 - PostgreSQL)

Запуск БД і сервера:

```bash
cd gamestore-gz21
docker compose up -d
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw spring-boot:run
```

## 1. Список ігор та фільтри

```bash
curl http://localhost:8080/api/games
```

```bash
curl "http://localhost:8080/api/games?genre=RPG&format=Disc"
```

## 2. Створити гру та перевірити персистентність

```bash
curl -i -X POST http://localhost:8080/api/games \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Hades",
    "studio": "Supergiant Games",
    "platform": "PC / Switch / PS5",
    "genre": "Roguelike",
    "format": "Digital",
    "releaseYear": 2020,
    "price": 515.00,
    "posterUrl": "/posters/hades.jpg",
    "description": "Екшн-рогалик про втечу з підземного світу за мотивами грецької міфології.",
    "ageRating": "12+"
  }'
```

Після перезапуску застосунку (`Ctrl+C` -> `./mvnw spring-boot:run`) запит `curl http://localhost:8080/api/games` знову поверне створену гру.

## 3. Перевірка даних напряму в PostgreSQL через psql

```bash
docker exec -it gamestore-postgres psql -U gamestore -d gamestore -c "SELECT id, title, genre, format, price FROM games;"
```

## 4. Скинути дані БД

```bash
docker compose down -v
docker compose up -d
```

## 5. Запуск без БД (профіль inmemory)

```bash
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw spring-boot:run -Dspring-boot.run.profiles=inmemory
```
