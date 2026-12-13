package com.gamelog.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.Objects;

/**
 * Representa uma análise (review) de um jogo com nota de 1 a 5 estrelas.
 */
@Entity
@Table(name = "reviews")
public class Review extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    @Min(value = 1, message = "A nota mínima é 1 estrela.")
    @Max(value = 5, message = "A nota máxima é 5 estrelas.")
    @Column(nullable = false)
    private int rating;

    @Column(length = 150)
    private String headline;

    @Column(length = 3000)
    private String content;

    @Column(length = 100)
    private String playedPlatform;

    @Column(nullable = false)
    private boolean recommended;

    protected Review() {
    }

    public Review(Game game, int rating, String headline, String content,
                  String playedPlatform, boolean recommended) {
        this.game = Objects.requireNonNull(game, "O jogo é obrigatório.");
        setRating(rating);
        this.headline = headline;
        this.content = content;
        this.playedPlatform = playedPlatform;
        this.recommended = recommended;
    }

    public void update(int rating, String headline, String content,
                       String playedPlatform, boolean recommended) {
        setRating(rating);
        this.headline = headline;
        this.content = content;
        this.playedPlatform = playedPlatform;
        this.recommended = recommended;
    }

    public void setRating(int rating) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("A nota deve estar entre 1 e 5 estrelas.");
        }
        this.rating = rating;
    }

    public Game getGame() {
        return game;
    }

    public int getRating() {
        return rating;
    }

    public String getHeadline() {
        return headline;
    }

    public String getContent() {
        return content;
    }

    public String getPlayedPlatform() {
        return playedPlatform;
    }

    public boolean isRecommended() {
        return recommended;
    }
}
