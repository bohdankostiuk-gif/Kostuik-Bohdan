package com.ua.gamestore.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ua.gamestore.exception.GameNotFoundException;
import com.ua.gamestore.service.GameService;
import com.ua.gamestore.web.dto.GameCardDto;
import com.ua.gamestore.web.dto.GameDetailDto;
import com.ua.gamestore.web.dto.GameRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(GameController.class)
class GameControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private GameService gameService;

    private GameDetailDto sampleDto() {
        return new GameDetailDto(1L, "Hades", "Supergiant", "Roguelike", "PC",
                new BigDecimal("515.00"), 2020, "/img/hades.jpg", "Опис");
    }

    private GameRequest sampleReq() {
        return new GameRequest("Hades", "Supergiant", "Roguelike", "PC",
                new BigDecimal("515.00"), 2020, "/img/hades.jpg", "Опис");
    }

    @Test
    void getAllReturnsList() throws Exception {
        when(gameService.findAll(null, null)).thenReturn(List.of(
                new GameCardDto(1L, "Hades", "Supergiant", new BigDecimal("515.00"), "/img/hades.jpg")
        ));

        mockMvc.perform(get("/api/games"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Hades"));
    }

    @Test
    void getByIdReturns200And404() throws Exception {
        when(gameService.findById(1L)).thenReturn(sampleDto());
        when(gameService.findById(999L)).thenThrow(new GameNotFoundException(999L));

        mockMvc.perform(get("/api/games/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Hades"));

        mockMvc.perform(get("/api/games/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Гру з id=999 не знайдено"));
    }

    @Test
    void createValidReturns201() throws Exception {
        when(gameService.create(any(GameRequest.class))).thenReturn(sampleDto());

        mockMvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleReq())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void createInvalidReturns400WithDetails() throws Exception {
        String badJson = "{\"title\":\"\",\"developer\":\"\",\"genre\":\"RPG\",\"platform\":\"PC\",\"price\":-10}";

        mockMvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    void updateReturns200And404() throws Exception {
        when(gameService.update(eq(1L), any(GameRequest.class))).thenReturn(sampleDto());
        when(gameService.update(eq(999L), any(GameRequest.class))).thenThrow(new GameNotFoundException(999L));

        mockMvc.perform(put("/api/games/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleReq())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Hades"));

        mockMvc.perform(put("/api/games/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleReq())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void deleteReturns204And404() throws Exception {
        doThrow(new GameNotFoundException(999L)).when(gameService).delete(999L);

        mockMvc.perform(delete("/api/games/1"))
                .andExpect(status().isNoContent());
        verify(gameService).delete(1L);

        mockMvc.perform(delete("/api/games/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
