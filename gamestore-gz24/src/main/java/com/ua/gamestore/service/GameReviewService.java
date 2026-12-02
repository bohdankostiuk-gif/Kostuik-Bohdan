package com.ua.gamestore.service;

import com.ua.gamestore.web.dto.GameReviewDto;
import com.ua.gamestore.web.dto.GameReviewRequest;

import java.util.List;

public interface GameReviewService {

    List<GameReviewDto> findForGame(Long gameId);

    GameReviewDto add(Long gameId, GameReviewRequest request);

    void delete(String reviewId);
}
