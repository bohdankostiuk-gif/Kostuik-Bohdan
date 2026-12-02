package com.ua.gamestore.repository;

import com.ua.gamestore.domain.Game;
import com.ua.gamestore.web.dto.GameCardDto;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Profile("inmemory")
public class InMemoryGameRepository implements GameRepository {

    private final Map<Long, Game> storage = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    @Override
    public List<Game> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public Page<Game> findAll(Pageable pageable) {
        return findFiltered(null, null, pageable);
    }

    @Override
    public Page<Game> findFiltered(String genre, String format, Pageable pageable) {
        List<Game> games = storage.values().stream()
                .filter(g -> genre == null || genre.equalsIgnoreCase(g.getGenre()))
                .filter(g -> format == null || format.equalsIgnoreCase(g.getFormat()))
                .sorted(buildComparator(pageable.getSort()))
                .toList();

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), games.size());
        List<Game> slice = start >= games.size() ? List.of() : games.subList(start, end);
        return new PageImpl<>(slice, pageable, games.size());
    }

    private Comparator<Game> buildComparator(Sort sort) {
        Comparator<Game> comparator = Comparator.comparing(Game::getId, Comparator.nullsLast(Long::compareTo));
        if (sort.isUnsorted()) {
            return comparator;
        }
        Sort.Order order = sort.iterator().next();
        Comparator<Game> fieldComparator = switch (order.getProperty()) {
            case "price" -> Comparator.comparing(Game::getPrice, Comparator.nullsLast(Comparator.naturalOrder()));
            case "title" -> Comparator.comparing(Game::getTitle, Comparator.nullsLast(String::compareToIgnoreCase));
            case "releaseYear" -> Comparator.comparing(Game::getReleaseYear, Comparator.nullsLast(Integer::compareTo));
            default -> comparator;
        };
        return order.isDescending() ? fieldComparator.reversed() : fieldComparator;
    }

    @Override
    public List<Game> findByGenre(String genre) {
        return storage.values()
                .stream()
                .filter(game -> genre.equalsIgnoreCase(game.getGenre()))
                .toList();
    }

    @Override
    public List<Game> findByFormat(String format) {
        return storage.values()
                .stream()
                .filter(game -> format.equalsIgnoreCase(game.getFormat()))
                .toList();
    }

    @Override
    public List<GameCardDto> findDiscounted() {
        BigDecimal limit = new BigDecimal("700");
        return storage.values().stream()
                .filter(g -> g.getPrice() != null && g.getPrice().compareTo(limit) < 0)
                .sorted(Comparator.comparing(Game::getPrice))
                .map(g -> new GameCardDto(g.getId(), g.getTitle(), g.getPlatform(), g.getPrice(), g.getPosterUrl()))
                .toList();
    }

    @Override
    public long countByGenre(String genre) {
        return storage.values().stream()
                .filter(g -> genre != null && genre.equalsIgnoreCase(g.getGenre()))
                .count();
    }

    @Override
    public List<Game> searchFullText(String q) {
        if (q == null || q.isBlank()) {
            return List.of();
        }
        String query = q.toLowerCase();
        return storage.values().stream()
                .filter(g -> (g.getTitle() != null && g.getTitle().toLowerCase().contains(query))
                        || (g.getDescription() != null && g.getDescription().toLowerCase().contains(query)))
                .toList();
    }

    @Override
    public Optional<Game> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Game save(Game game) {
        if (game.getId() == null) {
            game.setId(idGenerator.incrementAndGet());
        }
        storage.put(game.getId(), game);
        return game;
    }

    @Override
    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }

    @Override
    public void deleteAll() {
        storage.clear();
        idGenerator.set(0);
    }
}
