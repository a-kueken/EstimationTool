package de.twinbait.schaetztool.schaetzanforderung.domain.model;

import java.util.UUID;

/**
 * Entity innerhalb des Schaetzanforderung-Aggregates.
 * Repräsentiert eine einzelne zu schätzende Arbeitseinheit.
 */
public class Anforderung {

    private final AnforderungId id;
    private String bezeichnung;
    private String beschreibung;
    private int reihenfolge;
    private Personentage finalerWert;

    public Anforderung(String bezeichnung, String beschreibung, int reihenfolge) {
        validiereBezeichnung(bezeichnung);
        this.id = new AnforderungId(UUID.randomUUID());
        this.bezeichnung = bezeichnung;
        this.beschreibung = beschreibung;
        this.reihenfolge = reihenfolge;
        this.finalerWert = null;
    }

    /**
     * Rekonstruktions-Konstruktor für die Persistenz-Schicht.
     */
    public Anforderung(AnforderungId id, String bezeichnung, String beschreibung,
                       int reihenfolge, Personentage finalerWert) {
        this.id = id;
        this.bezeichnung = bezeichnung;
        this.beschreibung = beschreibung;
        this.reihenfolge = reihenfolge;
        this.finalerWert = finalerWert;
    }

    public AnforderungId getId() {
        return id;
    }

    public String getBezeichnung() {
        return bezeichnung;
    }

    public String getBeschreibung() {
        return beschreibung;
    }

    public int getReihenfolge() {
        return reihenfolge;
    }

    public Personentage getFinalerWert() {
        return finalerWert;
    }

    public void bearbeiten(String bezeichnung, String beschreibung) {
        validiereBezeichnung(bezeichnung);
        this.bezeichnung = bezeichnung;
        this.beschreibung = beschreibung;
    }

    public void finalenWertSetzen(Personentage wert) {
        this.finalerWert = wert;
    }

    private void validiereBezeichnung(String bezeichnung) {
        if (bezeichnung == null || bezeichnung.isBlank()) {
            throw new UngueltigeEingabeException("Anforderungsbezeichnung darf nicht leer sein");
        }
    }
}
