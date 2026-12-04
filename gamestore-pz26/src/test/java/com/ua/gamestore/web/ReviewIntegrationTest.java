package com.ua.gamestore.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ua.gamestore.BaseIntegrationTest;
import com.ua.gamestore.repository.jpa.GameJpaRepository;
import com.ua.gamestore.repository.mongo.ReviewRepository;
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
class ReviewIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private GameJpaRepository gameJpaRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @BeforeEach
    void setUp() {
        gameJpaRepository.deleteAll();
        reviewRepository.deleteAll();
    }

    private long saveGame(String title) throws Exception {
        GameRequest req = new GameRequest(title, "Studio", "RPG", "PC",
                new BigDecimal("599.00"), 2023, "/img/test.jpg", "Опис");
        String response = mockMvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(response).get("id").asLong();
    }

    private String addReview(long gameId, String author, int rating, String text) throws Exception {
        String json = "{\"author\":\"" + author + "\",\"rating\":" + rating
                + ",\"text\":\"" + text + "\"}";
        String response = mockMvc.perform(post("/api/games/" + gameId + "/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(response).get("id").asText();
    }

    @Test
    void addTwoReviewsAndListNewestFirst() throws Exception {
        long gameId = saveGame("Hades");
        addReview(gameId, "Олег", 5, "Перший відгук");
        addReview(gameId, "Ірина", 4, "Другий відгук");

        mockMvc.perform(get("/api/games/" + gameId + "/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].author").value("Ірина"))
                .andExpect(jsonPath("$[1].author").value("Олег"));
    }

    @Test
    void filterReviewsByMinRating() throws Exception {
        long gameId = saveGame("Hades");
        addReview(gameId, "Олег", 5, "Супер");
        addReview(gameId, "Ірина", 2, "Не сподобалось");

        mockMvc.perform(get("/api/games/" + gameId + "/reviews").param("minRating", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].author").value("Олег"));
    }

    @Test
    void reviewsOfOtherGameAreNotMixed() throws Exception {
        long first = saveGame("Game One");
        long second = saveGame("Game Two");
        addReview(first, "Олег", 5, "Відгук");

        mockMvc.perform(get("/api/games/" + second + "/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void addReviewToMissingGameReturns404() throws Exception {
        String json = "{\"author\":\"Іван\",\"rating\":4,\"text\":\"Норм\"}";

        mockMvc.perform(post("/api/games/99999/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void addReviewWithEmptyTextReturns400() throws Exception {
        long gameId = saveGame("Hades");
        String json = "{\"author\":\"Іван\",\"rating\":9,\"text\":\"\"}";

        mockMvc.perform(post("/api/games/" + gameId + "/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    void deleteReviewAndDeleteMissing() throws Exception {
        long gameId = saveGame("Hades");
        String reviewId = addReview(gameId, "Олег", 5, "Відгук");

        mockMvc.perform(delete("/api/reviews/" + reviewId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/games/" + gameId + "/reviews"))
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(delete("/api/reviews/" + reviewId))
                .andExpect(status().isNotFound());
    }
}
