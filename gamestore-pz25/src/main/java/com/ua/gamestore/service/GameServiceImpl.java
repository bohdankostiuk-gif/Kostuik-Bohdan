package com.ua.gamestore.service;

import com.ua.gamestore.domain.Game;
import com.ua.gamestore.exception.GameNotFoundException;
import com.ua.gamestore.repository.GameRepository;
import com.ua.gamestore.service.mapper.GameMapper;
import com.ua.gamestore.web.dto.GameCardDto;
import com.ua.gamestore.web.dto.GameDetailDto;
import com.ua.gamestore.web.dto.GameRequest;
import com.ua.gamestore.web.dto.PageDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GameServiceImpl implements GameService {

    private final GameRepository gameRepository;
    private final GameMapper gameMapper;

    public GameServiceImpl(GameRepository gameRepository, GameMapper gameMapper) {
        this.gameRepository = gameRepository;
        this.gameMapper = gameMapper;
    }

    @Override
    public List<GameCardDto> findAll(String genre, String platform) {
        List<Game> games;
        if (genre != null && !genre.isBlank()) {
            games = gameRepository.findByGenre(genre);
        } else if (platform != null && !platform.isBlank()) {
            games = gameRepository.findByPlatform(platform);
        } else {
            games = gameRepository.findAll();
        }

        if (genre != null && !genre.isBlank() && platform != null && !platform.isBlank()) {
            games = games.stream()
                    .filter(g -> platform.equalsIgnoreCase(g.getPlatform()))
                    .toList();
        }

        return games.stream()
                .map(gameMapper::toCard)
                .toList();
    }

    @Override
    public PageDto<GameCardDto> findPage(String genre, Pageable pageable) {
        Page<Game> page;
        if (genre == null || genre.isBlank()) {
            page = gameRepository.findAll(pageable);
        } else {
            page = gameRepository.findByGenre(genre, pageable);
        }
        List<GameCardDto> items = page.getContent().stream()
                .map(gameMapper::toCard)
                .toList();
        return new PageDto<>(
                items,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    @Override
    public List<GameCardDto> findDiscounted() {
        return gameRepository.findDiscounted().stream()
                .map(gameMapper::toCard)
                .toList();
    }

    @Override
    public long countByGenre(String genre) {
        return gameRepository.countByGenre(genre);
    }

    @Override
    public List<GameCardDto> search(String q) {
        if (q == null || q.isBlank()) {
            return List.of();
        }
        return gameRepository.searchFullText(q).stream()
                .map(gameMapper::toCard)
                .toList();
    }

    @Override
    public GameDetailDto findById(Long id) {
        Game game = gameRepository.findById(id)
                .orElseThrow(() -> new GameNotFoundException(id));
        return gameMapper.toDetail(game);
    }

    @Override
    public GameDetailDto create(GameRequest request) {
        Game game = gameMapper.toDomain(request);
        game.setId(null);
        return gameMapper.toDetail(gameRepository.save(game));
    }

    @Override
    public GameDetailDto update(Long id, GameRequest request) {
        gameRepository.findById(id)
                .orElseThrow(() -> new GameNotFoundException(id));
        Game game = gameMapper.toDomain(request);
        game.setId(id);
        return gameMapper.toDetail(gameRepository.save(game));
    }

    @Override
    public void delete(Long id) {
        if (!gameRepository.deleteById(id)) {
            throw new GameNotFoundException(id);
        }
    }
}
