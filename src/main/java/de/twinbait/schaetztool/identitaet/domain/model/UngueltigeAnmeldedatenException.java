package de.twinbait.schaetztool.identitaet.domain.model;

import de.twinbait.schaetztool.schaetzanforderung.domain.model.SchaetztoolDomainException;

/**
 * Exception bei ungültigen Anmeldedaten (falsches Passwort oder Benutzer nicht gefunden).
 */
public class UngueltigeAnmeldedatenException extends SchaetztoolDomainException {

    public UngueltigeAnmeldedatenException(String message) {
        super(message);
    }

    @Override
    public String getFehlerCode() {
        return "UNGUELTIGE_ANMELDEDATEN";
    }
}
