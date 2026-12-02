package com.ua.gamestore.repository.mongo;

import com.ua.gamestore.domain.GameReview;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface GameReviewRepository extends MongoRepository<GameReview, String> {

    List<GameReview> findByGameIdOrderByCreatedAtDesc(Long gameId);
}
