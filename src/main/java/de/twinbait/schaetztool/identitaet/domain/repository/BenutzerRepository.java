package de.twinbait.schaetztool.identitaet.domain.repository;

import de.twinbait.schaetztool.identitaet.domain.model.Benutzer;
import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.EmailAdresse;

import java.util.Optional;

/**
 * Repository-Interface für das Benutzer-Aggregate.
 */
public interface BenutzerRepository {

    Optional<Benutzer> findeMitId(BenutzerId id);

    Optional<Benutzer> findeMitEmail(EmailAdresse email);

    void speichern(Benutzer benutzer);
}
