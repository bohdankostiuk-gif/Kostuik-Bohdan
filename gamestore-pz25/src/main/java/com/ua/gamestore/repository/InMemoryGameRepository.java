package com.ua.gamestore.repository;

import com.ua.gamestore.domain.Game;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.ArrayList;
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
        List<Game> all = findAll();
        int start = (int) Math.min(pageable.getOffset(), all.size());
        int end = Math.min(start + pageable.getPageSize(), all.size());
        return new PageImpl<>(all.subList(start, end), pageable, all.size());
    }

    @Override
    public Page<Game> findByGenre(String genre, Pageable pageable) {
        List<Game> filtered = findByGenre(genre);
        int start = (int) Math.min(pageable.getOffset(), filtered.size());
        int end = Math.min(start + pageable.getPageSize(), filtered.size());
        return new PageImpl<>(filtered.subList(start, end), pageable, filtered.size());
    }

    @Override
    public List<Game> findByGenre(String genre) {
        List<Game> result = new ArrayList<>();
        for (Game game : storage.values()) {
            if (game.getGenre() != null && game.getGenre().equalsIgnoreCase(genre)) {
                result.add(game);
            }
        }
        return result;
    }

    @Override
    public List<Game> findByPlatform(String platform) {
        List<Game> result = new ArrayList<>();
        for (Game game : storage.values()) {
            if (game.getPlatform() != null && game.getPlatform().equalsIgnoreCase(platform)) {
                result.add(game);
            }
        }
        return result;
    }

    @Override
    public List<Game> findDiscounted() {
        BigDecimal limit = new BigDecimal("700");
        return storage.values().stream()
                .filter(g -> g.getPrice() != null && g.getPrice().compareTo(limit) < 0)
                .toList();
    }

    @Override
    public long countByGenre(String genre) {
        return findByGenre(genre).size();
    }

    @Override
    public List<Game> searchFullText(String query) {
        String q = query.toLowerCase();
        return storage.values().stream()
                .filter(g -> (g.getTitle() != null && g.getTitle().toLowerCase().contains(q))
                        || (g.getDescription() != null && g.getDescription().toLowerCase().contains(q)))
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
}
