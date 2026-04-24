package de.twinbait.schaetztool.identitaet.application.port.out;

import de.twinbait.schaetztool.identitaet.domain.model.Benutzer;
import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.EmailAdresse;

import java.util.Optional;

/**
 * Output Port für die Benutzer-Persistenz.
 */
public interface BenutzerPersistenzPort {
    Optional<Benutzer> findeMitEmail(EmailAdresse email);
    Optional<Benutzer> findeMitId(BenutzerId id);
    void speichern(Benutzer benutzer);
}
