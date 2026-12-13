package com.gamelog.repository;

import com.gamelog.domain.Review;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findAllByOrderByCreatedAtDesc();
    List<Review> findByGameIdOrderByCreatedAtDesc(Long gameId);
}
