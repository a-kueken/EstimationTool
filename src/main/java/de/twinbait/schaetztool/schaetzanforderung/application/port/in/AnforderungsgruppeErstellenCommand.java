package de.twinbait.schaetztool.schaetzanforderung.application.port.in;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.SchaetzanforderungId;

public record AnforderungsgruppeErstellenCommand(SchaetzanforderungId schaetzanforderungId, BenutzerId projektmanagerId, String bezeichnung, String beschreibung, int reihenfolge) {
}
