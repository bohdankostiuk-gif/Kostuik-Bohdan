package com.ua.gamestore.service;

import com.ua.gamestore.domain.Game;
import com.ua.gamestore.exception.GameNotFoundException;
import com.ua.gamestore.repository.GameRepository;
import com.ua.gamestore.service.mapper.GameMapper;
import com.ua.gamestore.web.dto.GameCardDto;
import com.ua.gamestore.web.dto.GameDetailDto;
import com.ua.gamestore.web.dto.GameRequest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GameServiceImplTest {

    private final GameRepository repository = mock(GameRepository.class);
    private final GameMapper mapper = new GameMapper();
    private final GameService service = new GameServiceImpl(repository, mapper);

    private Game testGame(Long id, String title) {
        return new Game(id, title, "CD Projekt Red", "RPG", "PC",
                new BigDecimal("699.00"), 2015, "/img/w3.jpg", "Опис");
    }

    private GameRequest testRequest() {
        return new GameRequest("Hades", "Supergiant", "Roguelike", "PC",
                new BigDecimal("515.00"), 2020, "/img/hades.jpg", "Опис");
    }

    @Test
    void findAllReturnsAllGames() {
        when(repository.findAll()).thenReturn(List.of(testGame(1L, "The Witcher 3")));

        List<GameCardDto> list = service.findAll(null, null);

        assertThat(list).hasSize(1);
        verify(repository).findAll();
    }

    @Test
    void findAllFiltersByGenre() {
        when(repository.findByGenre("RPG")).thenReturn(List.of(testGame(1L, "The Witcher 3")));

        List<GameCardDto> list = service.findAll("RPG", null);

        assertThat(list).hasSize(1);
        verify(repository).findByGenre("RPG");
    }

    @Test
    void findByIdReturnsGame() {
        when(repository.findById(1L)).thenReturn(Optional.of(testGame(1L, "The Witcher 3")));

        GameDetailDto result = service.findById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.title()).isEqualTo("The Witcher 3");
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(GameNotFoundException.class);
    }

    @Test
    void createSavesGame() {
        when(repository.save(any(Game.class))).thenAnswer(inv -> {
            Game g = inv.getArgument(0);
            g.setId(5L);
            return g;
        });

        GameDetailDto created = service.create(testRequest());

        assertThat(created.id()).isEqualTo(5L);
        assertThat(created.title()).isEqualTo("Hades");
    }

    @Test
    void updateExistingGame() {
        when(repository.findById(1L)).thenReturn(Optional.of(testGame(1L, "Old")));
        when(repository.save(any(Game.class))).thenAnswer(inv -> inv.getArgument(0));

        GameDetailDto updated = service.update(1L, testRequest());

        assertThat(updated.id()).isEqualTo(1L);
        assertThat(updated.title()).isEqualTo("Hades");
    }

    @Test
    void updateMissingThrowsException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(99L, testRequest()))
                .isInstanceOf(GameNotFoundException.class);
    }

    @Test
    void deleteExistingAndMissing() {
        when(repository.deleteById(1L)).thenReturn(true);
        when(repository.deleteById(99L)).thenReturn(false);

        service.delete(1L);
        verify(repository).deleteById(1L);

        assertThatThrownBy(() -> service.delete(99L))
                .isInstanceOf(GameNotFoundException.class);
    }
}
