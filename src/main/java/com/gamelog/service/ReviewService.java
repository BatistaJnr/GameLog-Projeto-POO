package com.gamelog.service;

import com.gamelog.domain.DiaryEntry;
import com.gamelog.domain.Game;
import com.gamelog.domain.Review;
import com.gamelog.domain.enums.DiaryEventType;
import com.gamelog.repository.DiaryEntryRepository;
import com.gamelog.repository.ReviewRepository;
import jakarta.persistence.EntityNotFoundException;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final DiaryEntryRepository diaryRepository;
    private final GameCatalogService gameCatalogService;

    public ReviewService(ReviewRepository reviewRepository,
                         DiaryEntryRepository diaryRepository,
                         GameCatalogService gameCatalogService) {
        this.reviewRepository = reviewRepository;
        this.diaryRepository = diaryRepository;
        this.gameCatalogService = gameCatalogService;
    }

    @Transactional(readOnly = true)
    public List<Review> listReviews(Long gameId) {
        if (gameId != null) {
            return reviewRepository.findByGameIdOrderByCreatedAtDesc(gameId);
        }
        return reviewRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public Review createReview(Long gameId, int rating, String headline, String content,
                               String playedPlatform, boolean recommended) {
        Game game = gameCatalogService.getById(gameId);
        Review review = new Review(game, rating, headline, content, playedPlatform, recommended);
        Review saved = reviewRepository.save(review);

        String summary = (headline != null && !headline.isBlank())
                ? "Avaliado com " + rating + "/5 estrelas: \"" + headline.trim() + "\""
                : "Avaliado com " + rating + "/5 estrelas.";

        diaryRepository.save(new DiaryEntry(
                game,
                DiaryEventType.REVIEWED,
                summary,
                LocalDateTime.now(),
                null,
                rating
        ));
        return saved;
    }

    @Transactional
    public Review updateReview(Long reviewId, int rating, String headline, String content,
                               String playedPlatform, boolean recommended) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new EntityNotFoundException("Análise não encontrada: " + reviewId));
        review.update(rating, headline, content, playedPlatform, recommended);
        return reviewRepository.save(review);
    }

    @Transactional
    public void deleteReview(Long reviewId) {
        if (!reviewRepository.existsById(reviewId)) {
            throw new EntityNotFoundException("Análise não encontrada: " + reviewId);
        }
        reviewRepository.deleteById(reviewId);
    }
}
