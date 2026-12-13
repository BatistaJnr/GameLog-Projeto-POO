package com.gamelog.controller;

import com.gamelog.domain.Review;
import com.gamelog.service.ReviewService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping
    public List<Review> list(@RequestParam(required = false) Long gameId) {
        return reviewService.listReviews(gameId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Review create(@Valid @RequestBody CreateReviewRequest req) {
        return reviewService.createReview(
                req.gameId(),
                req.rating(),
                req.headline(),
                req.content(),
                req.playedPlatform(),
                req.recommended()
        );
    }

    @PutMapping("/{id}")
    public Review update(@PathVariable Long id, @Valid @RequestBody UpdateReviewRequest req) {
        return reviewService.updateReview(
                id,
                req.rating(),
                req.headline(),
                req.content(),
                req.playedPlatform(),
                req.recommended()
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        reviewService.deleteReview(id);
    }

    public record CreateReviewRequest(
            @NotNull(message = "gameId é obrigatório.") Long gameId,
            @Min(value = 1, message = "A nota mínima é 1 estrela.")
            @Max(value = 5, message = "A nota máxima é 5 estrelas.") int rating,
            String headline,
            String content,
            String playedPlatform,
            boolean recommended
    ) {
    }

    public record UpdateReviewRequest(
            @Min(value = 1, message = "A nota mínima é 1 estrela.")
            @Max(value = 5, message = "A nota máxima é 5 estrelas.") int rating,
            String headline,
            String content,
            String playedPlatform,
            boolean recommended
    ) {
    }
}
