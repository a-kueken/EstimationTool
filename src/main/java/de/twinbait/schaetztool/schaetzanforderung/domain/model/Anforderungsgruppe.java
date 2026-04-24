package de.twinbait.schaetztool.schaetzanforderung.domain.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Entity innerhalb des Schaetzanforderung-Aggregates.
 * Repräsentiert eine logische Gruppierung von Anforderungen.
 */
public class Anforderungsgruppe {

    private final AnforderungsgruppeId id;
    private String bezeichnung;
    private String beschreibung;
    private int reihenfolge;
    private final List<Anforderung> anforderungen;

    public Anforderungsgruppe(String bezeichnung, String beschreibung, int reihenfolge) {
        validiereBezeichnung(bezeichnung);
        this.id = new AnforderungsgruppeId(UUID.randomUUID());
        this.bezeichnung = bezeichnung;
        this.beschreibung = beschreibung;
        this.reihenfolge = reihenfolge;
        this.anforderungen = new ArrayList<>();
    }

    /**
     * Rekonstruktions-Konstruktor für die Persistenz-Schicht.
     */
    public Anforderungsgruppe(AnforderungsgruppeId id, String bezeichnung, String beschreibung,
                              int reihenfolge, List<Anforderung> anforderungen) {
        this.id = id;
        this.bezeichnung = bezeichnung;
        this.beschreibung = beschreibung;
        this.reihenfolge = reihenfolge;
        this.anforderungen = new ArrayList<>(anforderungen);
    }

    public AnforderungsgruppeId getId() {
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

    public List<Anforderung> getAnforderungen() {
        return Collections.unmodifiableList(anforderungen);
    }

    public void bearbeiten(String bezeichnung, String beschreibung) {
        validiereBezeichnung(bezeichnung);
        this.bezeichnung = bezeichnung;
        this.beschreibung = beschreibung;
    }

    public void anforderungHinzufuegen(Anforderung anforderung) {
        anforderungen.add(anforderung);
    }

    public void anforderungEntfernen(AnforderungId anforderungId) {
        anforderungen.removeIf(a -> a.getId().equals(anforderungId));
    }

    public Personentage summeFinaleWerte() {
        return anforderungen.stream()
                .filter(a -> a.getFinalerWert() != null)
                .map(Anforderung::getFinalerWert)
                .reduce(Personentage.ZERO, Personentage::addieren);
    }

    private void validiereBezeichnung(String bezeichnung) {
        if (bezeichnung == null || bezeichnung.isBlank()) {
            throw new UngueltigeEingabeException("Gruppenbezeichnung darf nicht leer sein");
        }
    }
}
