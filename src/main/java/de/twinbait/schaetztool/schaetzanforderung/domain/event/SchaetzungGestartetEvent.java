package de.twinbait.schaetztool.schaetzanforderung.domain.event;

import de.twinbait.schaetztool.schaetzanforderung.domain.model.EmailAdresse;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.SchaetzanforderungId;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Domain Event: Eine Schätzung wurde gestartet.
 * Wird publiziert, wenn eine Schätzanforderung von NEU nach IN_SCHAETZUNG wechselt.
 */
public record SchaetzungGestartetEvent(
        SchaetzanforderungId schaetzanforderungId,
        List<EmailAdresse> schaetzerEmails,
        LocalDateTime zeitpunkt
) {
}
