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
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class GameServiceImpl implements GameService {

    private final GameRepository gameRepository;
    private final GameMapper gameMapper;

    public GameServiceImpl(GameRepository gameRepository, GameMapper gameMapper) {
        this.gameRepository = gameRepository;
        this.gameMapper = gameMapper;
    }

    @Override
    public List<GameCardDto> findAll(String genre, String format) {
        boolean hasGenre = genre != null && !genre.isBlank();
        boolean hasFormat = format != null && !format.isBlank();

        List<Game> games;
        if (hasGenre && hasFormat) {
            games = gameRepository.findByGenre(genre)
                    .stream()
                    .filter(game -> format.equalsIgnoreCase(game.getFormat()))
                    .toList();
        } else if (hasGenre) {
            games = gameRepository.findByGenre(genre);
        } else if (hasFormat) {
            games = gameRepository.findByFormat(format);
        } else {
            games = gameRepository.findAll();
        }

        return games.stream()
                .map(gameMapper::toCard)
                .toList();
    }

    @Override
    public PageDto<GameCardDto> findPage(String genre, String format, Pageable pageable) {
        String normalizedGenre = (genre == null || genre.isBlank()) ? null : genre;
        String normalizedFormat = (format == null || format.isBlank()) ? null : format;
        Page<Game> page = gameRepository.findFiltered(normalizedGenre, normalizedFormat, pageable);
        List<GameCardDto> content = page.getContent().stream()
                .map(gameMapper::toCard)
                .toList();
        return new PageDto<>(
                content,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    @Override
    public List<GameCardDto> findDiscounted() {
        return gameRepository.findDiscounted();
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
    @Transactional
    public GameDetailDto create(GameRequest request) {
        Game game = gameMapper.toDomain(request);
        game.setId(null);
        return gameMapper.toDetail(gameRepository.save(game));
    }

    @Override
    @Transactional
    public GameDetailDto update(Long id, GameRequest request) {
        gameRepository.findById(id)
                .orElseThrow(() -> new GameNotFoundException(id));
        Game game = gameMapper.toDomain(request);
        game.setId(id);
        return gameMapper.toDetail(gameRepository.save(game));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!gameRepository.deleteById(id)) {
            throw new GameNotFoundException(id);
        }
    }
}
