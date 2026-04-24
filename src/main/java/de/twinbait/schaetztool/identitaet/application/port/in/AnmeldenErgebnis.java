package de.twinbait.schaetztool.identitaet.application.port.in;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.identitaet.domain.model.Rolle;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.EmailAdresse;

/**
 * Ergebnis einer erfolgreichen Anmeldung.
 */
public record AnmeldenErgebnis(BenutzerId benutzerId, EmailAdresse email, Rolle rolle) {
}
