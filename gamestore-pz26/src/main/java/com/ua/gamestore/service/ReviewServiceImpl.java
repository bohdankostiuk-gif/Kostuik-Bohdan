package com.ua.gamestore.service;

import com.ua.gamestore.domain.Review;
import com.ua.gamestore.exception.GameNotFoundException;
import com.ua.gamestore.exception.ReviewNotFoundException;
import com.ua.gamestore.repository.GameRepository;
import com.ua.gamestore.repository.mongo.ReviewRepository;
import com.ua.gamestore.web.dto.ReviewDto;
import com.ua.gamestore.web.dto.ReviewRequest;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final GameRepository gameRepository;

    public ReviewServiceImpl(ReviewRepository reviewRepository, GameRepository gameRepository) {
        this.reviewRepository = reviewRepository;
        this.gameRepository = gameRepository;
    }

    @Override
    public List<ReviewDto> findByGameId(Long gameId, Integer minRating) {
        List<Review> reviews;
        if (minRating == null) {
            reviews = reviewRepository.findByGameIdOrderByCreatedAtDesc(gameId);
        } else {
            reviews = reviewRepository
                    .findByGameIdAndRatingGreaterThanEqualOrderByCreatedAtDesc(gameId, minRating);
        }
        return reviews.stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public ReviewDto addReview(Long gameId, ReviewRequest request) {
        // перевіряємо що гра є у Postgres
        gameRepository.findById(gameId)
                .orElseThrow(() -> new GameNotFoundException(gameId));

        Review review = new Review(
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
    public void deleteReview(String reviewId) {
        if (!reviewRepository.existsById(reviewId)) {
            throw new ReviewNotFoundException(reviewId);
        }
        reviewRepository.deleteById(reviewId);
    }

    private ReviewDto toDto(Review r) {
        return new ReviewDto(
                r.getId(),
                r.getGameId(),
                r.getAuthor(),
                r.getRating(),
                r.getText(),
                r.getCreatedAt()
        );
    }
}
