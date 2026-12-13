package com.gamelog.service.provider;

import java.util.List;
import java.util.Optional;

/**
 * Contrato para provedores externos de catálogo de jogos (Inversão de Dependência / Polimorfismo).
 */
public interface GameCatalogProvider {

    boolean isConfigured();

    List<ExternalGameDto> searchGames(String query, int limit);

    Optional<ExternalGameDto> findByExternalId(Long externalId);
}
