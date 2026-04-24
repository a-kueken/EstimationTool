package de.twinbait.schaetztool.identitaet.application.port.in;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;

/**
 * Input Port für die Benutzer-Abmeldung.
 */
public interface AbmeldenUseCase {
    void abmelden(BenutzerId benutzerId);
}
