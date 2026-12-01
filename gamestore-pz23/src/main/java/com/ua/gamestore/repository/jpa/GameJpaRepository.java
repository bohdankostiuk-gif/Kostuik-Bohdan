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

    List<Game> findByFormatIgnoreCase(String format);

    @Query("""
            SELECT g FROM Game g
            WHERE (:genre IS NULL OR LOWER(g.genre) = LOWER(CAST(:genre AS string)))
              AND (:format IS NULL OR LOWER(g.format) = LOWER(CAST(:format AS string)))
            """)
    Page<Game> findFiltered(@Param("genre") String genre,
                            @Param("format") String format,
                            Pageable pageable);

    @Query(value = "SELECT id, title, platform, price, poster_url FROM games_discounted ORDER BY price ASC",
            nativeQuery = true)
    List<Object[]> findDiscountedRaw();

    @Query(value = "SELECT count_games_by_genre(:genre)", nativeQuery = true)
    long countByGenreFunction(@Param("genre") String genre);
}
