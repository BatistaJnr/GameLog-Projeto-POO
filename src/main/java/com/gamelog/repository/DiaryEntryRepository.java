package com.gamelog.repository;

import com.gamelog.domain.DiaryEntry;
import com.gamelog.domain.enums.DiaryEventType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiaryEntryRepository extends JpaRepository<DiaryEntry, Long> {
    List<DiaryEntry> findAllByOrderByOccurredAtDesc();
    List<DiaryEntry> findByGameIdOrderByOccurredAtDesc(Long gameId);
    List<DiaryEntry> findByEventTypeOrderByOccurredAtDesc(DiaryEventType eventType);
}
