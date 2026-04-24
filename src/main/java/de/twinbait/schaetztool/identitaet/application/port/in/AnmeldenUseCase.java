package de.twinbait.schaetztool.identitaet.application.port.in;

/**
 * Input Port für die Benutzer-Anmeldung.
 */
public interface AnmeldenUseCase {
    AnmeldenErgebnis anmelden(AnmeldenCommand command);
}
