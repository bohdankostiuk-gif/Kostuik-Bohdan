package com.ua.gamestore.repository;

import com.ua.gamestore.domain.Game;
import com.ua.gamestore.web.dto.GameCardDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface GameRepository {

    List<Game> findAll();

    Page<Game> findAll(Pageable pageable);

    Page<Game> findFiltered(String genre, String format, Pageable pageable);

    List<Game> findByGenre(String genre);

    List<Game> findByFormat(String format);

    List<GameCardDto> findDiscounted();

    long countByGenre(String genre);

    List<Game> searchFullText(String q);

    Optional<Game> findById(Long id);

    Game save(Game game);

    boolean deleteById(Long id);

    void deleteAll();
}
