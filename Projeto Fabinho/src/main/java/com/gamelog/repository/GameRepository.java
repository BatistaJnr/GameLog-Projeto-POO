package com.gamelog.repository;

import com.gamelog.domain.Game;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GameRepository extends JpaRepository<Game, Long> {
    Optional<Game> findByIgdbId(Long igdbId);
    List<Game> findByTitleContainingIgnoreCaseOrderByTitleAsc(String title);
}
