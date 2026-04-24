package de.twinbait.schaetztool.schaetzanforderung.presentation.api;

import java.time.Instant;

/**
 * Standardisiertes Fehler-Response-Format für die REST-API.
 *
 * @param fehlerCode Eindeutiger Fehlercode (z.B. UNGUELTIGE_EINGABE)
 * @param nachricht  Menschenlesbare Fehlerbeschreibung
 * @param zeitpunkt  Zeitpunkt des Fehlers
 */
public record ErrorResponse(
        String fehlerCode,
        String nachricht,
        Instant zeitpunkt
) {
}
