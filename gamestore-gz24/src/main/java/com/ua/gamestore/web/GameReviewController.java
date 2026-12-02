package com.ua.gamestore.web;

import com.ua.gamestore.service.GameReviewService;
import com.ua.gamestore.web.dto.GameReviewDto;
import com.ua.gamestore.web.dto.GameReviewRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/games/{gameId}/reviews")
public class GameReviewController {

    private final GameReviewService reviewService;

    public GameReviewController(GameReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping
    public List<GameReviewDto> list(@PathVariable Long gameId) {
        return reviewService.findForGame(gameId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GameReviewDto add(@PathVariable Long gameId, @Valid @RequestBody GameReviewRequest request) {
        return reviewService.add(gameId, request);
    }

    @DeleteMapping("/{reviewId}")
    public ResponseEntity<Void> delete(@PathVariable Long gameId, @PathVariable String reviewId) {
        reviewService.delete(reviewId);
        return ResponseEntity.noContent().build();
    }
}
