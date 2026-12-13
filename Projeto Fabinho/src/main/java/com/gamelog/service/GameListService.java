package com.gamelog.service;

import com.gamelog.domain.DiaryEntry;
import com.gamelog.domain.Game;
import com.gamelog.domain.GameList;
import com.gamelog.domain.enums.DiaryEventType;
import com.gamelog.repository.DiaryEntryRepository;
import com.gamelog.repository.GameListRepository;
import jakarta.persistence.EntityNotFoundException;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GameListService {

    private final GameListRepository listRepository;
    private final DiaryEntryRepository diaryRepository;
    private final GameCatalogService gameCatalogService;

    public GameListService(GameListRepository listRepository,
                           DiaryEntryRepository diaryRepository,
                           GameCatalogService gameCatalogService) {
        this.listRepository = listRepository;
        this.diaryRepository = diaryRepository;
        this.gameCatalogService = gameCatalogService;
    }

    @Transactional(readOnly = true)
    public List<GameList> listAll() {
        return listRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public GameList createList(String name, String description) {
        return listRepository.save(new GameList(name, description));
    }

    @Transactional
    public GameList updateList(Long listId, String name, String description) {
        GameList list = findById(listId);
        list.rename(name, description);
        return listRepository.save(list);
    }

    @Transactional
    public void deleteList(Long listId) {
        if (!listRepository.existsById(listId)) {
            throw new EntityNotFoundException("Lista não encontrada: " + listId);
        }
        listRepository.deleteById(listId);
    }

    @Transactional
    public GameList addGameToList(Long listId, Long gameId) {
        GameList list = findById(listId);
        Game game = gameCatalogService.getById(gameId);
        boolean added = list.addGame(game);
        GameList saved = listRepository.save(list);

        if (added) {
            diaryRepository.save(new DiaryEntry(
                    game,
                    DiaryEventType.ADDED_TO_LIST,
                    "Adicionado à lista \"" + list.getName() + "\".",
                    LocalDateTime.now(),
                    null,
                    null
            ));
        }
        return saved;
    }

    @Transactional
    public GameList removeGameFromList(Long listId, Long gameId) {
        GameList list = findById(listId);
        list.removeGame(gameId);
        return listRepository.save(list);
    }

    private GameList findById(Long listId) {
        return listRepository.findById(listId)
                .orElseThrow(() -> new EntityNotFoundException("Lista não encontrada: " + listId));
    }
}
