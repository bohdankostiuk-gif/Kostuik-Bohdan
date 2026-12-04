package com.ua.gamestore.service.mapper;

import com.ua.gamestore.domain.Game;
import com.ua.gamestore.web.dto.GameCardDto;
import com.ua.gamestore.web.dto.GameDetailDto;
import com.ua.gamestore.web.dto.GameRequest;
import org.springframework.stereotype.Component;

@Component
public class GameMapper {

    public GameCardDto toCard(Game g) {
        return new GameCardDto(
                g.getId(),
                g.getTitle(),
                g.getDeveloper(),
                g.getPrice(),
                g.getImageUrl()
        );
    }

    public GameDetailDto toDetail(Game g) {
        return new GameDetailDto(
                g.getId(),
                g.getTitle(),
                g.getDeveloper(),
                g.getGenre(),
                g.getPlatform(),
                g.getPrice(),
                g.getReleaseYear(),
                g.getImageUrl(),
                g.getDescription()
        );
    }

    public Game toDomain(GameRequest req) {
        Game game = new Game();
        game.setTitle(req.title());
        game.setDeveloper(req.developer());
        game.setGenre(req.genre());
        game.setPlatform(req.platform());
        game.setPrice(req.price());
        game.setReleaseYear(req.releaseYear());
        game.setImageUrl(req.imageUrl());
        game.setDescription(req.description());
        return game;
    }
}
