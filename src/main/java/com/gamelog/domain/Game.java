package com.gamelog.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

/**
 * Representa um jogo catalogado localmente (importado da IGDB/Twitch ou cadastrado manualmente).
 */
@Entity
@Table(name = "games")
public class Game extends BaseEntity {

    @Column(unique = true)
    private Long igdbId;

    @NotBlank(message = "O título do jogo é obrigatório.")
    @Column(nullable = false)
    private String title;

    @Column(length = 500)
    private String coverUrl;

    @Column(length = 2500)
    private String summary;

    private Integer releaseYear;

    @Column(length = 500)
    private String genres;

    @Column(length = 500)
    private String platforms;

    protected Game() {
    }

    public Game(Long igdbId, String title, String coverUrl, String summary,
                Integer releaseYear, String genres, String platforms) {
        this.igdbId = igdbId;
        setTitle(title);
        this.coverUrl = coverUrl;
        this.summary = summary;
        this.releaseYear = releaseYear;
        this.genres = genres;
        this.platforms = platforms;
    }

    public void updateMetadata(String title, String coverUrl, String summary,
                               Integer releaseYear, String genres, String platforms) {
        if (title != null && !title.isBlank()) {
            this.title = title.trim();
        }
        this.coverUrl = coverUrl;
        this.summary = summary;
        this.releaseYear = releaseYear;
        this.genres = genres;
        this.platforms = platforms;
    }

    public Long getIgdbId() {
        return igdbId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("O título do jogo não pode ser vazio.");
        }
        this.title = title.trim();
    }

    public String getCoverUrl() {
        return coverUrl;
    }

    public String getSummary() {
        return summary;
    }

    public Integer getReleaseYear() {
        return releaseYear;
    }

    public String getGenres() {
        return genres;
    }

    public String getPlatforms() {
        return platforms;
    }
}
