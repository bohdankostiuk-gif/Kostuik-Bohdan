# Приклади запитів (ПЗ 2.5)

Дві різні сторінки переліку:
```bash
curl "http://localhost:8080/api/games/page?page=0&size=5&sort=price,desc"
curl "http://localhost:8080/api/games/page?page=1&size=5&sort=price,desc"
```

Фільтр за жанром разом із пагінацією:
```bash
curl "http://localhost:8080/api/games/page?genre=RPG&size=5"
```

Повнотекстовий пошук (одне слово і кілька слів):
```bash
curl "http://localhost:8080/api/games/search?q=witcher"
curl "http://localhost:8080/api/games/search?q=шутер зони"
```
