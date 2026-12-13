package com.gamelog.controller;

import com.gamelog.domain.Game;
import com.gamelog.service.GameCatalogService;
import com.gamelog.service.provider.ExternalGameDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/games")
public class GameController {

    private final GameCatalogService gameCatalogService;

    public GameController(GameCatalogService gameCatalogService) {
        this.gameCatalogService = gameCatalogService;
    }

    @GetMapping("/provider-status")
    public Map<String, Object> providerStatus() {
        return Map.of("twitchConfigured", gameCatalogService.isExternalProviderConfigured());
    }

    @GetMapping("/search")
    public List<ExternalGameDto> searchExternal(
            @RequestParam("q") String query,
            @RequestParam(defaultValue = "12") int limit) {
        return gameCatalogService.searchExternalGames(query, limit);
    }

    @GetMapping
    public List<Game> listLocal(@RequestParam(required = false) String q) {
        return gameCatalogService.listLocalGames(q);
    }

    @GetMapping("/{id}")
    public Game getById(@PathVariable Long id) {
        return gameCatalogService.getById(id);
    }

    @PostMapping("/import")
    @ResponseStatus(HttpStatus.CREATED)
    public Game importFromExternal(@RequestBody ExternalGameDto dto) {
        return gameCatalogService.importFromExternal(dto);
    }

    @PostMapping("/import/{igdbId}")
    @ResponseStatus(HttpStatus.CREATED)
    public Game importByIgdbId(@PathVariable Long igdbId) {
        return gameCatalogService.importByIgdbId(igdbId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Game createManual(@Valid @RequestBody ManualGameRequest req) {
        return gameCatalogService.createManualGame(
                req.title(),
                req.coverUrl(),
                req.summary(),
                req.releaseYear(),
                req.genres(),
                req.platforms()
        );
    }

    public record ManualGameRequest(
            @NotBlank(message = "O título é obrigatório.") String title,
            String coverUrl,
            String summary,
            Integer releaseYear,
            String genres,
            String platforms
    ) {
    }
}
