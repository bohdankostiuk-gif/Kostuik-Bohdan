package com.ua.gamestore.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ua.gamestore.BaseIntegrationTest;
import com.ua.gamestore.repository.jpa.GameJpaRepository;
import com.ua.gamestore.web.dto.GameRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class GameIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private GameJpaRepository gameJpaRepository;

    @BeforeEach
    void setUp() {
        gameJpaRepository.deleteAll();
    }

    private long saveTestGame(String title, String description) throws Exception {
        GameRequest req = new GameRequest(title, "Studio", "RPG", "PC",
                new BigDecimal("599.00"), 2023, "/img/test.jpg", description);
        String response = mockMvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(response).get("id").asLong();
    }

    @Test
    void fullTextSearchFindsGameByWord() throws Exception {
        saveTestGame("Witcher Adventure", "Рольова гра про відьмака");
        saveTestGame("Metro Exodus", "Шутер про подорож поїздом");

        mockMvc.perform(get("/api/games/search").param("q", "witcher"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Witcher Adventure"));
    }
}
