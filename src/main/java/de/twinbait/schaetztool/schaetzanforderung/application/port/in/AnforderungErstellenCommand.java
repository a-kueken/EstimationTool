package de.twinbait.schaetztool.schaetzanforderung.application.port.in;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.AnforderungsgruppeId;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.SchaetzanforderungId;

public record AnforderungErstellenCommand(SchaetzanforderungId schaetzanforderungId, AnforderungsgruppeId gruppeId, BenutzerId projektmanagerId, String bezeichnung, String beschreibung, int reihenfolge) {
}
