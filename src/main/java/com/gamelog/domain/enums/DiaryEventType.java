package com.gamelog.domain.enums;

/**
 * Tipos de eventos registrados automaticamente ou manualmente no diário de jogos.
 */
public enum DiaryEventType {
    ADDED_TO_BACKLOG("Adicionado ao Backlog"),
    STATUS_CHANGED("Status Atualizado"),
    REVIEWED("Análise Publicada"),
    ADDED_TO_LIST("Adicionado à Lista"),
    PLAY_SESSION("Sessão de Jogo");

    private final String label;

    DiaryEventType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
