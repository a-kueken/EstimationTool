package de.twinbait.schaetztool.schaetzanforderung.domain.model;

/**
 * Status-Enum für den Lebenszyklus einer Schätzanforderung.
 * Erlaubte Übergänge: NEU → IN_SCHAETZUNG → GESCHAETZT → ABGESCHLOSSEN
 */
public enum SchaetzanforderungStatus {
    NEU,
    IN_SCHAETZUNG,
    GESCHAETZT,
    ABGESCHLOSSEN
}
