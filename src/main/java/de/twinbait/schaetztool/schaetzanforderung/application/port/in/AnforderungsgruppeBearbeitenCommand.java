package de.twinbait.schaetztool.schaetzanforderung.application.port.in;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.AnforderungsgruppeId;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.SchaetzanforderungId;

public record AnforderungsgruppeBearbeitenCommand(AnforderungsgruppeId id, SchaetzanforderungId schaetzanforderungId, BenutzerId projektmanagerId, String bezeichnung, String beschreibung) {
}
