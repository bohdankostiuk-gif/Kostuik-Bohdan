package com.ua.gamestore.repository.jpa;

import com.ua.gamestore.domain.Game;
import com.ua.gamestore.repository.GameRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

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
    public Page<Game> findByGenre(String genre, Pageable pageable) {
        return jpaRepository.findByGenreIgnoreCase(genre, pageable);
    }

    @Override
    public List<Game> findByGenre(String genre) {
        return jpaRepository.findByGenreIgnoreCase(genre);
    }

    @Override
    public List<Game> findByPlatform(String platform) {
        return jpaRepository.findByPlatformIgnoreCase(platform);
    }

    @Override
    public List<Game> findDiscounted() {
        return jpaRepository.findDiscounted();
    }

    @Override
    public long countByGenre(String genre) {
        return jpaRepository.countByGenre(genre);
    }

    @Override
    public List<Game> searchFullText(String query) {
        return jpaRepository.searchFullText(query);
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
        if (!jpaRepository.existsById(id)) {
            return false;
        }
        jpaRepository.deleteById(id);
        return true;
    }
}
