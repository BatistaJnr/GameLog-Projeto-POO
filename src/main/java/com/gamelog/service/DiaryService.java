package com.gamelog.service;

import com.gamelog.domain.DiaryEntry;
import com.gamelog.domain.Game;
import com.gamelog.domain.enums.DiaryEventType;
import com.gamelog.repository.DiaryEntryRepository;
import jakarta.persistence.EntityNotFoundException;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DiaryService {

    private final DiaryEntryRepository diaryRepository;
    private final GameCatalogService gameCatalogService;

    public DiaryService(DiaryEntryRepository diaryRepository, GameCatalogService gameCatalogService) {
        this.diaryRepository = diaryRepository;
        this.gameCatalogService = gameCatalogService;
    }

    @Transactional(readOnly = true)
    public List<DiaryEntry> listEntries(DiaryEventType eventType, Long gameId) {
        if (gameId != null) {
            return diaryRepository.findByGameIdOrderByOccurredAtDesc(gameId);
        }
        if (eventType != null) {
            return diaryRepository.findByEventTypeOrderByOccurredAtDesc(eventType);
        }
        return diaryRepository.findAllByOrderByOccurredAtDesc();
    }

    @Transactional
    public DiaryEntry logPlaySession(Long gameId, String description, Double hoursPlayed, LocalDateTime occurredAt) {
        Game game = gameCatalogService.getById(gameId);
        DiaryEntry entry = new DiaryEntry(
                game,
                DiaryEventType.PLAY_SESSION,
                description,
                occurredAt,
                hoursPlayed,
                null
        );
        return diaryRepository.save(entry);
    }

    @Transactional
    public void deleteEntry(Long id) {
        if (!diaryRepository.existsById(id)) {
            throw new EntityNotFoundException("Registro do diário não encontrado: " + id);
        }
        diaryRepository.deleteById(id);
    }
}
