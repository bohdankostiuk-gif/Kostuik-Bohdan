package com.ua.gamestore.service;

import com.ua.gamestore.web.dto.ReviewDto;
import com.ua.gamestore.web.dto.ReviewRequest;

import java.util.List;

public interface ReviewService {

    List<ReviewDto> findByGameId(Long gameId, Integer minRating);

    ReviewDto addReview(Long gameId, ReviewRequest request);

    void deleteReview(String reviewId);
}
