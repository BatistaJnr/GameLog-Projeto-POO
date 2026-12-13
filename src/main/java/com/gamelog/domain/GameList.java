package com.gamelog.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Representa uma lista personalizada de jogos (ex: "Melhores RPGs", "Para jogar em co-op").
 */
@Entity
@Table(name = "game_lists")
public class GameList extends BaseEntity {

    @NotBlank(message = "O nome da lista é obrigatório.")
    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 1000)
    private String description;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "game_list_items",
        joinColumns = @JoinColumn(name = "list_id"),
        inverseJoinColumns = @JoinColumn(name = "game_id")
    )
    @OrderBy("title ASC")
    private List<Game> games = new ArrayList<>();

    protected GameList() {
    }

    public GameList(String name, String description) {
        setName(name);
        this.description = description;
    }

    public void rename(String name, String description) {
        setName(name);
        this.description = description;
    }

    public boolean addGame(Game game) {
        Objects.requireNonNull(game, "O jogo não pode ser nulo.");
        if (!this.games.contains(game)) {
            this.games.add(game);
            return true;
        }
        return false;
    }

    public boolean removeGame(Long gameId) {
        return this.games.removeIf(g -> Objects.equals(g.getId(), gameId));
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("O nome da lista não pode ser vazio.");
        }
        this.name = name.trim();
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public List<Game> getGames() {
        return Collections.unmodifiableList(games);
    }
}
