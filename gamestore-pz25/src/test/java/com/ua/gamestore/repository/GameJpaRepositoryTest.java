package com.ua.gamestore.repository;

import com.ua.gamestore.domain.Game;
import com.ua.gamestore.repository.jpa.GameJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class GameJpaRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private GameJpaRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    private Game save(String title, String genre, String description, String price) {
        Game game = new Game(null, title, "Studio", genre, "PC",
                new BigDecimal(price), 2020, "/img/test.jpg", description);
        return repository.saveAndFlush(game);
    }

    @Test
    void pageReturnsRequestedSize() {
        for (int i = 1; i <= 25; i++) {
            save("Game " + i, "RPG", "Опис", "100.00");
        }

        Page<Game> page = repository.findAll(PageRequest.of(0, 10));

        assertThat(page.getContent()).hasSize(10);
        assertThat(page.getTotalElements()).isEqualTo(25);
        assertThat(page.getTotalPages()).isEqualTo(3);
    }

    @Test
    void pageIsSortedByPriceDesc() {
        save("Cheap", "RPG", "Опис", "100.00");
        save("Expensive", "RPG", "Опис", "900.00");
        save("Middle", "RPG", "Опис", "500.00");

        Page<Game> page = repository.findAll(PageRequest.of(0, 3, Sort.by("price").descending()));

        assertThat(page.getContent()).extracting(Game::getTitle)
                .containsExactly("Expensive", "Middle", "Cheap");
    }

    @Test
    void filterByGenreIgnoresCase() {
        save("Witcher", "RPG", "Опис", "300.00");
        save("Doom", "Шутер", "Опис", "300.00");

        Page<Game> page = repository.findByGenreIgnoreCase("rpg", PageRequest.of(0, 10));

        assertThat(page.getContent()).hasSize(1);
        assertThat(page.getContent().get(0).getTitle()).isEqualTo("Witcher");
    }

    @Test
    void searchFindsByWordNotBySubstring() {
        save("Witcher Adventure", "RPG", "Рольова гра", "300.00");
        save("Doom", "Шутер", "Швидкий шутер", "300.00");

        assertThat(repository.searchFullText("witcher")).hasSize(1);
        assertThat(repository.searchFullText("witch")).isEmpty();
    }

    @Test
    void searchWithSeveralWordsNarrowsResult() {
        save("Space Shooter", "Шутер", "Бої у космосі", "300.00");
        save("Space Farm", "Симулятор", "Ферма у космосі", "300.00");

        assertThat(repository.searchFullText("space")).hasSize(2);
        assertThat(repository.searchFullText("space shooter")).hasSize(1);
    }

    @Test
    void searchPutsMoreRelevantGameFirst() {
        save("Dragon Quest", "RPG", "Пригоди", "300.00");
        save("Dragon Slayer", "RPG", "dragon dragon dragon", "300.00");

        List<Game> result = repository.searchFullText("dragon");

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getTitle()).isEqualTo("Dragon Slayer");
    }
}
