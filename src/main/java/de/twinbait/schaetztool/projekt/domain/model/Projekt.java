package de.twinbait.schaetztool.projekt.domain.model;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Aggregate Root für Projekte.
 */
public class Projekt {

    private ProjektId id;
    private String name;
    private String beschreibung;
    private String kunde;
    private BenutzerId projektmanagerId;
    private LocalDateTime erstelltAm;

    /**
     * Rekonstruktions-Konstruktor für die Persistenz-Schicht.
     */
    public Projekt(ProjektId id, String name, String beschreibung, String kunde,
                   BenutzerId projektmanagerId, LocalDateTime erstelltAm) {
        this.id = id;
        this.name = name;
        this.beschreibung = beschreibung;
        this.kunde = kunde;
        this.projektmanagerId = projektmanagerId;
        this.erstelltAm = erstelltAm;
    }

    /**
     * Erstellt ein neues Projekt.
     */
    public Projekt(String name, String beschreibung, String kunde, BenutzerId projektmanagerId) {
        validiereName(name);
        this.id = new ProjektId(UUID.randomUUID());
        this.name = name;
        this.beschreibung = beschreibung;
        this.kunde = kunde;
        this.projektmanagerId = projektmanagerId;
        this.erstelltAm = LocalDateTime.now();
    }

    public ProjektId getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getBeschreibung() {
        return beschreibung;
    }

    public String getKunde() {
        return kunde;
    }

    public BenutzerId getProjektmanagerId() {
        return projektmanagerId;
    }

    public LocalDateTime getErstelltAm() {
        return erstelltAm;
    }

    /**
     * Bearbeitet die Projektdaten.
     */
    public void bearbeiten(String name, String beschreibung, String kunde) {
        validiereName(name);
        this.name = name;
        this.beschreibung = beschreibung;
        this.kunde = kunde;
    }

    /**
     * Validiert, dass der übergebene Benutzer der Projektmanager dieses Projekts ist.
     * Wirft ProjektZugriffVerweigertException bei fremdem Projektmanager.
     */
    public void validiereZugehoerigkeit(BenutzerId projektmanagerId) {
        if (!this.projektmanagerId.equals(projektmanagerId)) {
            throw new ProjektZugriffVerweigertException(
                "Zugriff verweigert: Benutzer ist nicht der Projektmanager dieses Projekts");
        }
    }

    private void validiereName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Projektname darf nicht leer sein");
        }
    }
}
