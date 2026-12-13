package com.gamelog.domain;

import com.gamelog.domain.enums.BacklogStatus;
import com.gamelog.domain.enums.Priority;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.Objects;

/**
 * Representa a entrada de um jogo no backlog pessoal do usuário.
 */
@Entity
@Table(name = "backlog_items")
public class BacklogItem extends BaseEntity {

    @OneToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "game_id", nullable = false, unique = true)
    private Game game;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BacklogStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority;

    @Column(length = 1000)
    private String notes;

    protected BacklogItem() {
    }

    public BacklogItem(Game game, BacklogStatus status, Priority priority, String notes) {
        this.game = Objects.requireNonNull(game, "O jogo é obrigatório.");
        this.status = status != null ? status : BacklogStatus.WANT_TO_PLAY;
        this.priority = priority != null ? priority : Priority.MEDIUM;
        this.notes = notes;
    }

    public BacklogStatus changeStatus(BacklogStatus newStatus) {
        BacklogStatus previous = this.status;
        this.status = Objects.requireNonNull(newStatus, "O novo status não pode ser nulo.");
        return previous;
    }

    public void updateDetails(BacklogStatus status, Priority priority, String notes) {
        if (status != null) {
            this.status = status;
        }
        if (priority != null) {
            this.priority = priority;
        }
        this.notes = notes;
    }

    public Game getGame() {
        return game;
    }

    public BacklogStatus getStatus() {
        return status;
    }

    public Priority getPriority() {
        return priority;
    }

    public String getNotes() {
        return notes;
    }
}
