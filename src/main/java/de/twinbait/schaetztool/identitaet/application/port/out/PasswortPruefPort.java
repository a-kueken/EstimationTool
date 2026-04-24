package de.twinbait.schaetztool.identitaet.application.port.out;

/**
 * Output Port für die Passwort-Überprüfung.
 * Hält Framework-Abhängigkeiten (z.B. BCrypt) aus der Application-Schicht heraus.
 */
public interface PasswortPruefPort {
    boolean stimmenUeberein(String rohPasswort, String passwortHash);
}
