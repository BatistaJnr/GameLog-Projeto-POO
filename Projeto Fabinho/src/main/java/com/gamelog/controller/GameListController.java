package com.gamelog.controller;

import com.gamelog.domain.GameList;
import com.gamelog.service.GameListService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/lists")
public class GameListController {

    private final GameListService gameListService;

    public GameListController(GameListService gameListService) {
        this.gameListService = gameListService;
    }

    @GetMapping
    public List<GameList> listAll() {
        return gameListService.listAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GameList create(@Valid @RequestBody GameListRequest req) {
        return gameListService.createList(req.name(), req.description());
    }

    @PutMapping("/{id}")
    public GameList update(@PathVariable Long id, @Valid @RequestBody GameListRequest req) {
        return gameListService.updateList(id, req.name(), req.description());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        gameListService.deleteList(id);
    }

    @PostMapping("/{id}/games/{gameId}")
    public GameList addGame(@PathVariable Long id, @PathVariable Long gameId) {
        return gameListService.addGameToList(id, gameId);
    }

    @DeleteMapping("/{id}/games/{gameId}")
    public GameList removeGame(@PathVariable Long id, @PathVariable Long gameId) {
        return gameListService.removeGameFromList(id, gameId);
    }

    public record GameListRequest(
            @NotBlank(message = "O nome da lista é obrigatório.") String name,
            String description
    ) {
    }
}
