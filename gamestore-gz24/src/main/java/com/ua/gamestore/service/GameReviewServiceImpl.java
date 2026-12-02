package com.ua.gamestore.service;

import com.ua.gamestore.domain.GameReview;
import com.ua.gamestore.exception.GameNotFoundException;
import com.ua.gamestore.repository.GameRepository;
import com.ua.gamestore.repository.mongo.GameReviewRepository;
import com.ua.gamestore.web.dto.GameReviewDto;
import com.ua.gamestore.web.dto.GameReviewRequest;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class GameReviewServiceImpl implements GameReviewService {

    private final GameReviewRepository reviewRepository;
    private final GameRepository gameRepository;

    public GameReviewServiceImpl(GameReviewRepository reviewRepository, GameRepository gameRepository) {
        this.reviewRepository = reviewRepository;
        this.gameRepository = gameRepository;
    }

    @Override
    public List<GameReviewDto> findForGame(Long gameId) {
        return reviewRepository.findByGameIdOrderByCreatedAtDesc(gameId).stream()
                .map(GameReviewServiceImpl::toDto)
                .toList();
    }

    @Override
    public GameReviewDto add(Long gameId, GameReviewRequest request) {
        gameRepository.findById(gameId)
                .orElseThrow(() -> new GameNotFoundException(gameId));

        GameReview review = new GameReview(
                null,
                gameId,
                request.author(),
                request.rating(),
                request.text(),
                Instant.now()
        );
        return toDto(reviewRepository.save(review));
    }

    @Override
    public void delete(String reviewId) {
        reviewRepository.deleteById(reviewId);
    }

    private static GameReviewDto toDto(GameReview review) {
        return new GameReviewDto(
                review.getId(),
                review.getGameId(),
                review.getAuthor(),
                review.getRating(),
                review.getText(),
                review.getCreatedAt()
        );
    }
}
