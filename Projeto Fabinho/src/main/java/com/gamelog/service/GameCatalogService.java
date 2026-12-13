package com.gamelog.service;

import com.gamelog.domain.Game;
import com.gamelog.repository.GameRepository;
import com.gamelog.service.provider.ExternalGameDto;
import com.gamelog.service.provider.GameCatalogProvider;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GameCatalogService {

    private final GameRepository gameRepository;
    private final GameCatalogProvider catalogProvider;

    public GameCatalogService(GameRepository gameRepository, GameCatalogProvider catalogProvider) {
        this.gameRepository = gameRepository;
        this.catalogProvider = catalogProvider;
    }

    public boolean isExternalProviderConfigured() {
        return catalogProvider.isConfigured();
    }

    public List<ExternalGameDto> searchExternalGames(String query, int limit) {
        return catalogProvider.searchGames(query, limit);
    }

    @Transactional(readOnly = true)
    public List<Game> listLocalGames(String query) {
        if (query != null && !query.isBlank()) {
            return gameRepository.findByTitleContainingIgnoreCaseOrderByTitleAsc(query.trim());
        }
        return gameRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Game getById(Long id) {
        return gameRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Jogo não encontrado com id: " + id));
    }

    @Transactional
    public Game importFromExternal(ExternalGameDto dto) {
        if (dto.igdbId() != null) {
            return gameRepository.findByIgdbId(dto.igdbId())
                    .orElseGet(() -> gameRepository.save(toEntity(dto)));
        }
        return gameRepository.save(toEntity(dto));
    }

    @Transactional
    public Game importByIgdbId(Long igdbId) {
        return gameRepository.findByIgdbId(igdbId)
                .orElseGet(() -> {
                    ExternalGameDto dto = catalogProvider.findByExternalId(igdbId)
                            .orElseThrow(() -> new EntityNotFoundException("Jogo não encontrado na IGDB: " + igdbId));
                    return gameRepository.save(toEntity(dto));
                });
    }

    @Transactional
    public Game createManualGame(String title, String coverUrl, String summary,
                                 Integer releaseYear, String genres, String platforms) {
        Game game = new Game(null, title, coverUrl, summary, releaseYear, genres, platforms);
        return gameRepository.save(game);
    }

    private Game toEntity(ExternalGameDto dto) {
        return new Game(
                dto.igdbId(),
                dto.title(),
                dto.coverUrl(),
                dto.summary(),
                dto.releaseYear(),
                dto.genres(),
                dto.platforms()
        );
    }
}
