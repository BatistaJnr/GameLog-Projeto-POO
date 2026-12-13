package com.gamelog.repository;

import com.gamelog.domain.GameList;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GameListRepository extends JpaRepository<GameList, Long> {
    List<GameList> findAllByOrderByCreatedAtDesc();
}
