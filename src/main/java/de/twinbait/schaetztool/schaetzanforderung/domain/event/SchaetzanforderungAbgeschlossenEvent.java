package de.twinbait.schaetztool.schaetzanforderung.domain.event;

import de.twinbait.schaetztool.schaetzanforderung.domain.model.SchaetzanforderungId;

import java.time.LocalDateTime;

/**
 * Domain Event: Eine Schätzanforderung wurde final abgeschlossen.
 * Wird publiziert, wenn eine Schätzanforderung von GESCHAETZT nach ABGESCHLOSSEN wechselt.
 * Löst die Archivierung aller zugehörigen Schätzdurchführungen aus.
 */
public record SchaetzanforderungAbgeschlossenEvent(
        SchaetzanforderungId schaetzanforderungId,
        LocalDateTime zeitpunkt
) {
}
