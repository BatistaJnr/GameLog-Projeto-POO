package com.gamelog.domain.enums;

/**
 * Status possíveis de um jogo no backlog do usuário.
 */
public enum BacklogStatus {
    WANT_TO_PLAY("Quero Jogar", false),
    PLAYING("Jogando", false),
    ON_HOLD("Em Pausa", false),
    COMPLETED("Zerado", true),
    DROPPED("Abandonado", true);

    private final String label;
    private final boolean finished;

    BacklogStatus(String label, boolean finished) {
        this.label = label;
        this.finished = finished;
    }

    public String getLabel() {
        return label;
    }

    public boolean isFinished() {
        return finished;
    }
}
