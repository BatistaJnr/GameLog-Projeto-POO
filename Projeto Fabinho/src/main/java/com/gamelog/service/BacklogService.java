package com.gamelog.service;

import com.gamelog.domain.BacklogItem;
import com.gamelog.domain.DiaryEntry;
import com.gamelog.domain.Game;
import com.gamelog.domain.enums.BacklogStatus;
import com.gamelog.domain.enums.DiaryEventType;
import com.gamelog.domain.enums.Priority;
import com.gamelog.repository.BacklogItemRepository;
import com.gamelog.repository.DiaryEntryRepository;
import jakarta.persistence.EntityNotFoundException;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BacklogService {

    private final BacklogItemRepository backlogRepository;
    private final DiaryEntryRepository diaryRepository;
    private final GameCatalogService gameCatalogService;

    public BacklogService(BacklogItemRepository backlogRepository,
                          DiaryEntryRepository diaryRepository,
                          GameCatalogService gameCatalogService) {
        this.backlogRepository = backlogRepository;
        this.diaryRepository = diaryRepository;
        this.gameCatalogService = gameCatalogService;
    }

    @Transactional(readOnly = true)
    public List<BacklogItem> listBacklog(BacklogStatus status) {
        if (status != null) {
            return backlogRepository.findByStatusOrderByUpdatedAtDesc(status);
        }
        return backlogRepository.findAllByOrderByUpdatedAtDesc();
    }

    @Transactional
    public BacklogItem addToBacklog(Long gameId, BacklogStatus status, Priority priority, String notes) {
        if (backlogRepository.existsByGameId(gameId)) {
            throw new IllegalStateException("Este jogo já está no seu backlog.");
        }
        Game game = gameCatalogService.getById(gameId);
        BacklogItem item = new BacklogItem(game, status, priority, notes);
        BacklogItem saved = backlogRepository.save(item);

        diaryRepository.save(new DiaryEntry(
                game,
                DiaryEventType.ADDED_TO_BACKLOG,
                "Adicionado ao backlog como \"" + saved.getStatus().getLabel() + "\".",
                LocalDateTime.now(),
                null,
                null
        ));
        return saved;
    }

    @Transactional
    public BacklogItem updateBacklogItem(Long id, BacklogStatus newStatus, Priority priority, String notes) {
        BacklogItem item = backlogRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Item de backlog não encontrado: " + id));

        BacklogStatus previousStatus = item.getStatus();
        item.updateDetails(newStatus, priority, notes);
        BacklogItem saved = backlogRepository.save(item);

        if (newStatus != null && newStatus != previousStatus) {
            diaryRepository.save(new DiaryEntry(
                    item.getGame(),
                    DiaryEventType.STATUS_CHANGED,
                    "Status alterado de \"" + previousStatus.getLabel() + "\" para \"" + newStatus.getLabel() + "\".",
                    LocalDateTime.now(),
                    null,
                    null
            ));
        }
        return saved;
    }

    @Transactional
    public void removeFromBacklog(Long id) {
        if (!backlogRepository.existsById(id)) {
            throw new EntityNotFoundException("Item de backlog não encontrado: " + id);
        }
        backlogRepository.deleteById(id);
    }
}
