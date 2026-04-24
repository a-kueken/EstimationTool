package de.twinbait.schaetztool.schaetzanforderung.application.port.in;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.AnforderungId;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.Personentage;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.SchaetzanforderungId;

import java.util.Map;

public record FinaleWerteCommand(SchaetzanforderungId id, BenutzerId projektmanagerId, Map<AnforderungId, Personentage> finaleWerte) {
}
