package com.ua.gamestore.repository.jpa;

import com.ua.gamestore.domain.Game;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface GameJpaRepository extends JpaRepository<Game, Long> {

    List<Game> findByGenreIgnoreCase(String genre);

    List<Game> findByPlatformIgnoreCase(String platform);

    Page<Game> findByGenreIgnoreCase(String genre, Pageable pageable);

    @Query(value = "SELECT * FROM games_discounted ORDER BY price ASC", nativeQuery = true)
    List<Game> findDiscounted();

    @Query(value = "SELECT count_games_by_genre(:genre)", nativeQuery = true)
    long countByGenre(@Param("genre") String genre);

    @Query(value = "SELECT * FROM games "
            + "WHERE search_vector @@ plainto_tsquery('simple', :q) "
            + "ORDER BY ts_rank(search_vector, plainto_tsquery('simple', :q)) DESC, id",
            nativeQuery = true)
    List<Game> searchFullText(@Param("q") String q);
}
