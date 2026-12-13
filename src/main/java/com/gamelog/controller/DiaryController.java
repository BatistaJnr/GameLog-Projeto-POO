package com.gamelog.controller;

import com.gamelog.domain.DiaryEntry;
import com.gamelog.domain.enums.DiaryEventType;
import com.gamelog.service.DiaryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/diary")
public class DiaryController {

    private final DiaryService diaryService;

    public DiaryController(DiaryService diaryService) {
        this.diaryService = diaryService;
    }

    @GetMapping
    public List<DiaryEntry> list(
            @RequestParam(required = false) DiaryEventType eventType,
            @RequestParam(required = false) Long gameId) {
        return diaryService.listEntries(eventType, gameId);
    }

    @PostMapping("/sessions")
    @ResponseStatus(HttpStatus.CREATED)
    public DiaryEntry logSession(@Valid @RequestBody LogSessionRequest req) {
        return diaryService.logPlaySession(
                req.gameId(),
                req.description(),
                req.hoursPlayed(),
                req.occurredAt()
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        diaryService.deleteEntry(id);
    }

    public record LogSessionRequest(
            @NotNull(message = "gameId é obrigatório.") Long gameId,
            String description,
            @Positive(message = "As horas jogadas devem ser positivas.") Double hoursPlayed,
            LocalDateTime occurredAt
    ) {
    }
}
