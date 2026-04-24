package de.twinbait.schaetztool.schaetzanforderung.application.port.in;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.SchaetzanforderungId;

public record SchaetzanforderungBearbeitenCommand(SchaetzanforderungId id, BenutzerId projektmanagerId, String bezeichnung) {
}
