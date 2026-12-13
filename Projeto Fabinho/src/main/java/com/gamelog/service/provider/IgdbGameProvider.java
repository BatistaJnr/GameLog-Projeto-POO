package com.gamelog.service.provider;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Implementação de {@link GameCatalogProvider} que consome a API da IGDB usando autenticação OAuth2 da Twitch.
 */
@Component
public class IgdbGameProvider implements GameCatalogProvider {

    private final RestClient restClient;
    private final String clientId;
    private final String clientSecret;
    private final String oauthUrl;
    private final String igdbApiUrl;

    private String cachedToken;
    private Instant tokenExpiresAt = Instant.EPOCH;

    public IgdbGameProvider(
            RestClient.Builder restClientBuilder,
            @Value("${twitch.client-id:}") String clientId,
            @Value("${twitch.client-secret:}") String clientSecret,
            @Value("${twitch.oauth-url:https://id.twitch.tv/oauth2/token}") String oauthUrl,
            @Value("${igdb.api-url:https://api.igdb.com/v4}") String igdbApiUrl) {
        this.restClient = restClientBuilder.build();
        this.clientId = clientId != null ? clientId.trim() : "";
        this.clientSecret = clientSecret != null ? clientSecret.trim() : "";
        this.oauthUrl = oauthUrl;
        this.igdbApiUrl = igdbApiUrl;
    }

    @Override
    public boolean isConfigured() {
        return !clientId.isBlank() && !clientSecret.isBlank();
    }

    @Override
    public List<ExternalGameDto> searchGames(String query, int limit) {
        ensureConfigured();
        if (query == null || query.isBlank()) {
            return List.of();
        }
        String sanitized = query.replace("\"", "").replace(";", "").trim();
        int safeLimit = Math.max(1, Math.min(limit, 25));

        String apicalypse = String.format(
                "search \"%s\"; fields id,name,summary,first_release_date,cover.image_id,genres.name,platforms.name; limit %d;",
                sanitized, safeLimit
        );

        List<IgdbGamePayload> response = executeIgdbQuery(apicalypse);
        return response.stream().map(this::toDto).toList();
    }

    @Override
    public Optional<ExternalGameDto> findByExternalId(Long externalId) {
        ensureConfigured();
        if (externalId == null) {
            return Optional.empty();
        }
        String apicalypse = String.format(
                "fields id,name,summary,first_release_date,cover.image_id,genres.name,platforms.name; where id = %d; limit 1;",
                externalId
        );
        List<IgdbGamePayload> response = executeIgdbQuery(apicalypse);
        return response.stream().findFirst().map(this::toDto);
    }

    private List<IgdbGamePayload> executeIgdbQuery(String apicalypseBody) {
        String token = getAccessToken();
        try {
            List<IgdbGamePayload> result = restClient.post()
                    .uri(igdbApiUrl + "/games")
                    .header("Client-ID", clientId)
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.TEXT_PLAIN)
                    .body(apicalypseBody)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            return result != null ? result : List.of();
        } catch (RestClientException ex) {
            throw new IntegrationException("Erro ao consultar a API da IGDB/Twitch: " + ex.getMessage(), ex);
        }
    }

    private synchronized String getAccessToken() {
        if (cachedToken != null && Instant.now().isBefore(tokenExpiresAt.minusSeconds(60))) {
            return cachedToken;
        }
        try {
            String url = String.format("%s?client_id=%s&client_secret=%s&grant_type=client_credentials",
                    oauthUrl, clientId, clientSecret);

            TwitchTokenPayload tokenResponse = restClient.post()
                    .uri(url)
                    .retrieve()
                    .body(TwitchTokenPayload.class);

            if (tokenResponse == null || tokenResponse.accessToken() == null) {
                throw new IntegrationException("Resposta inválida ao autenticar na Twitch.", false);
            }
            this.cachedToken = tokenResponse.accessToken();
            long expiresIn = tokenResponse.expiresIn() != null ? tokenResponse.expiresIn() : 3600L;
            this.tokenExpiresAt = Instant.now().plusSeconds(expiresIn);
            return cachedToken;
        } catch (RestClientException ex) {
            throw new IntegrationException(
                    "Falha na autenticação OAuth2 da Twitch. Verifique TWITCH_CLIENT_ID e TWITCH_CLIENT_SECRET.", ex);
        }
    }

    private void ensureConfigured() {
        if (!isConfigured()) {
            throw new IntegrationException(
                    "Credenciais da Twitch não configuradas. Defina TWITCH_CLIENT_ID e TWITCH_CLIENT_SECRET no ambiente ou em application.properties.",
                    true);
        }
    }

    private ExternalGameDto toDto(IgdbGamePayload payload) {
        String coverUrl = (payload.cover() != null && payload.cover().imageId() != null)
                ? "https://images.igdb.com/igdb/image/upload/t_cover_big/" + payload.cover().imageId() + ".jpg"
                : null;

        Integer releaseYear = payload.firstReleaseDate() != null
                ? Instant.ofEpochSecond(payload.firstReleaseDate()).atZone(ZoneOffset.UTC).getYear()
                : null;

        String genres = payload.genres() != null
                ? Arrays.stream(payload.genres())
                        .map(NamedItem::name)
                        .filter(n -> n != null && !n.isBlank())
                        .collect(Collectors.joining(", "))
                : "";

        String platforms = payload.platforms() != null
                ? Arrays.stream(payload.platforms())
                        .map(NamedItem::name)
                        .filter(n -> n != null && !n.isBlank())
                        .collect(Collectors.joining(", "))
                : "";

        String summary = payload.summary();
        if (summary != null && summary.length() > 2400) {
            summary = summary.substring(0, 2397) + "...";
        }

        return new ExternalGameDto(
                payload.id(),
                payload.name(),
                coverUrl,
                summary,
                releaseYear,
                genres,
                platforms
        );
    }

    private record TwitchTokenPayload(
            @JsonProperty("access_token") String accessToken,
            @JsonProperty("expires_in") Long expiresIn,
            @JsonProperty("token_type") String tokenType
    ) {
    }

    private record IgdbGamePayload(
            Long id,
            String name,
            String summary,
            @JsonProperty("first_release_date") Long firstReleaseDate,
            CoverPayload cover,
            NamedItem[] genres,
            NamedItem[] platforms
    ) {
    }

    private record CoverPayload(@JsonProperty("image_id") String imageId) {
    }

    private record NamedItem(String name) {
    }
}
