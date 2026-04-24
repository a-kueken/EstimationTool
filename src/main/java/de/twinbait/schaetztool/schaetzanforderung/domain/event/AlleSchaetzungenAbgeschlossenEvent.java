package de.twinbait.schaetztool.schaetzanforderung.domain.event;

import de.twinbait.schaetztool.schaetzanforderung.domain.model.SchaetzanforderungId;

import java.time.LocalDateTime;

/**
 * Domain Event: Alle Schätzer haben ihre Schätzdurchführungen abgeschlossen.
 * Wird publiziert, wenn die letzte Schätzdurchführung einer Schätzanforderung
 * abgeschlossen wird und der Status automatisch auf GESCHAETZT wechselt.
 */
public record AlleSchaetzungenAbgeschlossenEvent(
        SchaetzanforderungId schaetzanforderungId,
        LocalDateTime zeitpunkt
) {
}
