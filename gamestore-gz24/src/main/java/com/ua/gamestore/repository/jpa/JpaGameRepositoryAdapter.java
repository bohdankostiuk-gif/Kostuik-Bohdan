package com.ua.gamestore.repository.jpa;

import com.ua.gamestore.domain.Game;
import com.ua.gamestore.repository.GameRepository;
import com.ua.gamestore.web.dto.GameCardDto;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
@Primary
public class JpaGameRepositoryAdapter implements GameRepository {

    private final GameJpaRepository jpaRepository;

    public JpaGameRepositoryAdapter(GameJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<Game> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public Page<Game> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable);
    }

    @Override
    public Page<Game> findFiltered(String genre, String format, Pageable pageable) {
        return jpaRepository.findFiltered(genre, format, pageable);
    }

    @Override
    public List<Game> findByGenre(String genre) {
        return jpaRepository.findByGenreIgnoreCase(genre);
    }

    @Override
    public List<Game> findByFormat(String format) {
        return jpaRepository.findByFormatIgnoreCase(format);
    }

    @Override
    public List<GameCardDto> findDiscounted() {
        return jpaRepository.findDiscountedRaw().stream()
                .map(row -> new GameCardDto(
                        ((Number) row[0]).longValue(),
                        (String) row[1],
                        (String) row[2],
                        (BigDecimal) row[3],
                        (String) row[4]
                ))
                .toList();
    }

    @Override
    public long countByGenre(String genre) {
        return jpaRepository.countByGenreFunction(genre);
    }

    @Override
    public List<Game> searchFullText(String q) {
        return jpaRepository.searchFullText(q);
    }

    @Override
    public Optional<Game> findById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Game save(Game game) {
        return jpaRepository.save(game);
    }

    @Override
    public boolean deleteById(Long id) {
        if (jpaRepository.existsById(id)) {
            jpaRepository.deleteById(id);
            return true;
        }
        return false;
    }

    @Override
    public void deleteAll() {
        jpaRepository.deleteAll();
    }
}
