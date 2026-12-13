package com.gamelog.repository;

import com.gamelog.domain.BacklogItem;
import com.gamelog.domain.enums.BacklogStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BacklogItemRepository extends JpaRepository<BacklogItem, Long> {
    Optional<BacklogItem> findByGameId(Long gameId);
    List<BacklogItem> findByStatusOrderByUpdatedAtDesc(BacklogStatus status);
    List<BacklogItem> findAllByOrderByUpdatedAtDesc();
    boolean existsByGameId(Long gameId);
}
