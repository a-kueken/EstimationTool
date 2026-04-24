package de.twinbait.schaetztool.schaetzanforderung.application.port.in;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.projekt.domain.model.ProjektId;

public record SchaetzanforderungErstellenCommand(ProjektId projektId, BenutzerId projektmanagerId, String bezeichnung) {
}
