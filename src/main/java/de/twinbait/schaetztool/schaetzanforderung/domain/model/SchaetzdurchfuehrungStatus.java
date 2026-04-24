package de.twinbait.schaetztool.schaetzanforderung.domain.model;

/**
 * Status-Enum für den Lebenszyklus einer Schätzdurchführung.
 * Erlaubte Übergänge: OFFEN → IN_BEARBEITUNG → ABGESCHLOSSEN ↔ IN_BEARBEITUNG,
 * ABGESCHLOSSEN → ARCHIVIERT, sowie forced: OFFEN/IN_BEARBEITUNG → ABGESCHLOSSEN.
 */
public enum SchaetzdurchfuehrungStatus {
    OFFEN,
    IN_BEARBEITUNG,
    ABGESCHLOSSEN,
    ARCHIVIERT
}
