package com.gamelog.controller;

import com.gamelog.domain.BacklogItem;
import com.gamelog.domain.enums.BacklogStatus;
import com.gamelog.domain.enums.Priority;
import com.gamelog.service.BacklogService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/backlog")
public class BacklogController {

    private final BacklogService backlogService;

    public BacklogController(BacklogService backlogService) {
        this.backlogService = backlogService;
    }

    @GetMapping
    public List<BacklogItem> list(@RequestParam(required = false) BacklogStatus status) {
        return backlogService.listBacklog(status);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BacklogItem add(@Valid @RequestBody AddBacklogRequest req) {
        return backlogService.addToBacklog(req.gameId(), req.status(), req.priority(), req.notes());
    }

    @PatchMapping("/{id}")
    public BacklogItem update(@PathVariable Long id, @RequestBody UpdateBacklogRequest req) {
        return backlogService.updateBacklogItem(id, req.status(), req.priority(), req.notes());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable Long id) {
        backlogService.removeFromBacklog(id);
    }

    public record AddBacklogRequest(
            @NotNull(message = "gameId é obrigatório.") Long gameId,
            BacklogStatus status,
            Priority priority,
            String notes
    ) {
    }

    public record UpdateBacklogRequest(
            BacklogStatus status,
            Priority priority,
            String notes
    ) {
    }
}
