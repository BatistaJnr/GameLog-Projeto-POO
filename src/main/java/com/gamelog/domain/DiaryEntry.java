package com.gamelog.domain;

import com.gamelog.domain.enums.DiaryEventType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Registro cronológico no diário de jogos (histórico de catalogação, análises e sessões).
 */
@Entity
@Table(name = "diary_entries")
public class DiaryEntry extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DiaryEventType eventType;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(nullable = false)
    private LocalDateTime occurredAt;

    private Double hoursPlayed;

    private Integer ratingSnapshot;

    protected DiaryEntry() {
    }

    public DiaryEntry(Game game, DiaryEventType eventType, String description,
                      LocalDateTime occurredAt, Double hoursPlayed, Integer ratingSnapshot) {
        this.game = Objects.requireNonNull(game, "O jogo é obrigatório.");
        this.eventType = Objects.requireNonNull(eventType, "O tipo de evento é obrigatório.");
        this.description = (description == null || description.isBlank())
                ? eventType.getLabel()
                : description.trim();
        this.occurredAt = occurredAt != null ? occurredAt : LocalDateTime.now();
        this.hoursPlayed = hoursPlayed;
        this.ratingSnapshot = ratingSnapshot;
    }

    public Game getGame() {
        return game;
    }

    public DiaryEventType getEventType() {
        return eventType;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    public Double getHoursPlayed() {
        return hoursPlayed;
    }

    public Integer getRatingSnapshot() {
        return ratingSnapshot;
    }
}
