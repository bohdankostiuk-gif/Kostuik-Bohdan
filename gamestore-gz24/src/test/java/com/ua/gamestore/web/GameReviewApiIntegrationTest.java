package com.ua.gamestore.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ua.gamestore.AbstractIntegrationTest;
import com.ua.gamestore.repository.GameRepository;
import com.ua.gamestore.repository.mongo.GameReviewRepository;
import com.ua.gamestore.web.dto.GameRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class GameReviewApiIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private GameReviewRepository reviewRepository;

    @BeforeEach
    void clearBothStorages() {
        gameRepository.deleteAll();
        reviewRepository.deleteAll();
    }

    private long givenGame(String title) throws Exception {
        GameRequest request = new GameRequest(
                title,
                "Test Studio",
                "PC",
                "RPG",
                "Digital",
                2024,
                new BigDecimal("599.00"),
                "/posters/test.jpg",
                "Опис гри",
                "12+"
        );
        String body = mockMvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(body).get("id").asLong();
    }

    private String addReview(long gameId, String author, int rating, String text) throws Exception {
        String json = """
                { "author": "%s", "rating": %d, "text": "%s" }
                """.formatted(author, rating, text);
        String body = mockMvc.perform(post("/api/games/" + gameId + "/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(body).get("id").asText();
    }

    @Test
    void addAndListReviews_returnsNewestFirst() throws Exception {
        long gameId = givenGame("Hades");

        addReview(gameId, "Олена", 5, "Дуже сподобалась гра");
        addReview(gameId, "Максим", 4, "Хороший геймплей");

        mockMvc.perform(get("/api/games/" + gameId + "/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].author").value("Максим"))
                .andExpect(jsonPath("$[0].rating").value(4))
                .andExpect(jsonPath("$[1].author").value("Олена"));
    }

    @Test
    void addReview_toMissingGame_returns404() throws Exception {
        String json = """
                { "author": "Іван", "rating": 5, "text": "Супер" }
                """;

        mockMvc.perform(post("/api/games/999999/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void addReview_invalidPayload_returns400() throws Exception {
        long gameId = givenGame("Hades");
        String json = """
                { "author": "", "rating": 8, "text": "" }
                """;

        mockMvc.perform(post("/api/games/" + gameId + "/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    void reviews_areIsolatedPerGame_andCanBeDeleted() throws Exception {
        long firstGame = givenGame("Game One");
        long secondGame = givenGame("Game Two");

        String reviewId = addReview(firstGame, "Олег", 5, "Класна гра");

        mockMvc.perform(get("/api/games/" + secondGame + "/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(delete("/api/games/" + firstGame + "/reviews/" + reviewId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/games/" + firstGame + "/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
