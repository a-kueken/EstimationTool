package de.twinbait.schaetztool.identitaet.domain.model;

import de.twinbait.schaetztool.schaetzanforderung.domain.model.EmailAdresse;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Aggregate Root für Benutzer im Identitaet-Bounded-Context.
 */
public class Benutzer {

    private BenutzerId id;
    private EmailAdresse email;
    private String passwortHash;
    private Rolle rolle;
    private LocalDateTime erstelltAm;

    /**
     * Erstellt einen neuen Benutzer.
     */
    public Benutzer(EmailAdresse email, String passwortHash, Rolle rolle) {
        if (email == null) {
            throw new IllegalArgumentException("E-Mail darf nicht null sein");
        }
        if (passwortHash == null || passwortHash.isBlank()) {
            throw new IllegalArgumentException("PasswortHash darf nicht null oder leer sein");
        }
        if (rolle == null) {
            throw new IllegalArgumentException("Rolle darf nicht null sein");
        }
        this.id = new BenutzerId(UUID.randomUUID());
        this.email = email;
        this.passwortHash = passwortHash;
        this.rolle = rolle;
        this.erstelltAm = LocalDateTime.now();
    }

    /**
     * Rekonstruktions-Konstruktor für die Persistenz-Schicht.
     */
    public Benutzer(BenutzerId id, EmailAdresse email, String passwortHash, Rolle rolle, LocalDateTime erstelltAm) {
        this.id = id;
        this.email = email;
        this.passwortHash = passwortHash;
        this.rolle = rolle;
        this.erstelltAm = erstelltAm;
    }

    public BenutzerId getId() {
        return id;
    }

    public EmailAdresse getEmail() {
        return email;
    }

    public String getPasswortHash() {
        return passwortHash;
    }

    public Rolle getRolle() {
        return rolle;
    }

    public LocalDateTime getErstelltAm() {
        return erstelltAm;
    }
}
