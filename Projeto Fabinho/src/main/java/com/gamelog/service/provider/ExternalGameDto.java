package com.gamelog.service.provider;

/**
 * Representa um jogo retornado por um provedor externo (ex: IGDB / Twitch).
 */
public record ExternalGameDto(
        Long igdbId,
        String title,
        String coverUrl,
        String summary,
        Integer releaseYear,
        String genres,
        String platforms
) {
}
