package de.twinbait.schaetztool.schaetzanforderung.application.port.in;

import de.twinbait.schaetztool.schaetzanforderung.domain.model.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Anwendungsschicht-DTO für die vollständigen Details einer Schätzdurchführung.
 * Enthält die Gruppenstruktur der zugehörigen Schätzanforderung sowie die Schaetzpositionen.
 */
public record SchaetzdurchfuehrungDetails(
        SchaetzdurchfuehrungId id,
        EmailAdresse schaetzerEmail,
        SchaetzdurchfuehrungStatus status,
        String schaetzanforderungBezeichnung,
        SchaetzanforderungStatus schaetzanforderungStatus,
        List<Anforderungsgruppe> gruppen,
        Map<AnforderungId, Schaetzposition> schaetzpositionen
) {}
