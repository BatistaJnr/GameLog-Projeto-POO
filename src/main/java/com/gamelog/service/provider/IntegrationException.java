package com.gamelog.service.provider;

/**
 * Exceção lançada quando a integração com a API da Twitch/IGDB não está configurada ou falha.
 */
public class IntegrationException extends RuntimeException {

    private final boolean configurationMissing;

    public IntegrationException(String message, boolean configurationMissing) {
        super(message);
        this.configurationMissing = configurationMissing;
    }

    public IntegrationException(String message, Throwable cause) {
        super(message, cause);
        this.configurationMissing = false;
    }

    public boolean isConfigurationMissing() {
        return configurationMissing;
    }
}
