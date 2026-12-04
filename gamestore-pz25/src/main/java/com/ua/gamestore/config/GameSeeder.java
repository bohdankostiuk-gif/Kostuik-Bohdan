package com.ua.gamestore.config;

import com.ua.gamestore.domain.Game;
import com.ua.gamestore.repository.GameRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@Profile("inmemory")
public class GameSeeder implements ApplicationRunner {

    private final GameRepository gameRepository;

    public GameSeeder(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        gameRepository.save(new Game(null, "S.T.A.L.K.E.R. 2", "GSC Game World", "Шутер", "PC",
                new BigDecimal("1399.00"), 2024, "/img/stalker2.jpg",
                "Шутер про Чорнобильську зону"));
    }
}
