package de.twinbait.schaetztool.identitaet.application.port.in;

/**
 * Command für die Benutzer-Anmeldung.
 */
public record AnmeldenCommand(String email, String passwort) {
}
