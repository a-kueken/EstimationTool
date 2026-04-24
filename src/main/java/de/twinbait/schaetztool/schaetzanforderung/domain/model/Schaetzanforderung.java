package de.twinbait.schaetztool.schaetzanforderung.domain.model;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.projekt.domain.model.ProjektId;
import de.twinbait.schaetztool.schaetzanforderung.domain.event.SchaetzungGestartetEvent;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Aggregate Root für Schätzanforderungen.
 * Verwaltet den gesamten Lebenszyklus einer Schätzanforderung inkl.
 * Anforderungsgruppen, Anforderungen und Schätzer-Zuweisungen.
 */
public class Schaetzanforderung {

    private final SchaetzanforderungId id;
    private final ProjektId projektId;
    private final BenutzerId projektmanagerId;
    private String bezeichnung;
    private SchaetzanforderungStatus status;
    private final LocalDateTime erstelltAm;
    private final List<Anforderungsgruppe> gruppen;
    private final List<EmailAdresse> schaetzerEmails;

    public Schaetzanforderung(ProjektId projektId, BenutzerId projektmanagerId, String bezeichnung) {
        validiereBezeichnung(bezeichnung);
        this.id = new SchaetzanforderungId(UUID.randomUUID());
        this.projektId = projektId;
        this.projektmanagerId = projektmanagerId;
        this.bezeichnung = bezeichnung;
        this.status = SchaetzanforderungStatus.NEU;
        this.erstelltAm = LocalDateTime.now();
        this.gruppen = new ArrayList<>();
        this.schaetzerEmails = new ArrayList<>();
    }

    /**
     * Rekonstruktions-Konstruktor für die Persistenz-Schicht.
     */
    public Schaetzanforderung(SchaetzanforderungId id, ProjektId projektId,
                              BenutzerId projektmanagerId, String bezeichnung,
                              SchaetzanforderungStatus status, LocalDateTime erstelltAm,
                              List<Anforderungsgruppe> gruppen,
                              List<EmailAdresse> schaetzerEmails) {
        this.id = id;
        this.projektId = projektId;
        this.projektmanagerId = projektmanagerId;
        this.bezeichnung = bezeichnung;
        this.status = status;
        this.erstelltAm = erstelltAm;
        this.gruppen = new ArrayList<>(gruppen);
        this.schaetzerEmails = new ArrayList<>(schaetzerEmails);
    }

    // ── Getter ───────────────────────────────────────────────────────────

    public SchaetzanforderungId getId() {
        return id;
    }

    public ProjektId getProjektId() {
        return projektId;
    }

    public BenutzerId getProjektmanagerId() {
        return projektmanagerId;
    }

    public String getBezeichnung() {
        return bezeichnung;
    }

    public SchaetzanforderungStatus getStatus() {
        return status;
    }

    public LocalDateTime getErstelltAm() {
        return erstelltAm;
    }

    public List<Anforderungsgruppe> getGruppen() {
        return Collections.unmodifiableList(gruppen);
    }

    public List<EmailAdresse> getSchaetzerEmails() {
        return Collections.unmodifiableList(schaetzerEmails);
    }

    // ── Bearbeitung ──────────────────────────────────────────────────────

    public void bearbeiten(String bezeichnung) {
        pruefeNichtAbgeschlossen();
        validiereBezeichnung(bezeichnung);
        this.bezeichnung = bezeichnung;
    }

    // ── Anforderungsgruppen-Verwaltung ───────────────────────────────────

    public void gruppeHinzufuegen(Anforderungsgruppe gruppe) {
        pruefeNichtAbgeschlossen();
        pruefeBearbeitbar();
        gruppen.add(gruppe);
    }

    public void gruppeEntfernen(AnforderungsgruppeId gruppeId) {
        pruefeNichtAbgeschlossen();
        pruefeBearbeitbar();
        gruppen.removeIf(g -> g.getId().equals(gruppeId));
    }

    // ── Anforderungs-Verwaltung ──────────────────────────────────────────

    public void anforderungHinzufuegen(AnforderungsgruppeId gruppeId, Anforderung anforderung) {
        pruefeNichtAbgeschlossen();
        pruefeBearbeitbar();
        var gruppe = findeGruppe(gruppeId);
        gruppe.anforderungHinzufuegen(anforderung);
    }

    public void anforderungEntfernen(AnforderungId anforderungId) {
        pruefeNichtAbgeschlossen();
        pruefeBearbeitbar();
        for (var gruppe : gruppen) {
            gruppe.anforderungEntfernen(anforderungId);
        }
    }

    // ── Schätzer-Verwaltung ──────────────────────────────────────────────

    public void schaetzerHinzufuegen(List<EmailAdresse> emails) {
        pruefeNichtAbgeschlossen();
        pruefeBearbeitbar();
        for (var email : emails) {
            if (!schaetzerEmails.contains(email)) {
                schaetzerEmails.add(email);
            }
        }
    }

    // ── Statusübergänge ──────────────────────────────────────────────────

    /**
     * Startet die Schätzung: NEU → IN_SCHAETZUNG.
     * Erfordert mindestens einen Schätzer und mindestens eine Anforderung.
     */
    public SchaetzungGestartetEvent starten() {
        pruefeNichtAbgeschlossen();
        if (status != SchaetzanforderungStatus.NEU) {
            throw new UngueltigerStatusuebergangException(
                    "Schätzung kann nur aus Status NEU gestartet werden, aktuell: " + status);
        }
        if (schaetzerEmails.isEmpty()) {
            throw new UngueltigeEingabeException(
                    "Mindestens ein Schätzer muss zugewiesen sein");
        }
        if (alleAnforderungen().isEmpty()) {
            throw new UngueltigeEingabeException(
                    "Mindestens eine Anforderung muss vorhanden sein");
        }
        this.status = SchaetzanforderungStatus.IN_SCHAETZUNG;
        return new SchaetzungGestartetEvent(id, List.copyOf(schaetzerEmails), LocalDateTime.now());
    }

    /**
     * Setzt den Status auf GESCHAETZT: IN_SCHAETZUNG → GESCHAETZT.
     */
    public void aufGeschaetztSetzen() {
        pruefeNichtAbgeschlossen();
        if (status != SchaetzanforderungStatus.IN_SCHAETZUNG) {
            throw new UngueltigerStatusuebergangException(
                    "Status kann nur von IN_SCHAETZUNG auf GESCHAETZT gesetzt werden, aktuell: " + status);
        }
        this.status = SchaetzanforderungStatus.GESCHAETZT;
    }

    /**
     * Schließt die Schätzanforderung ab: GESCHAETZT → ABGESCHLOSSEN.
     */
    public void abschliessen() {
        pruefeNichtAbgeschlossen();
        if (status != SchaetzanforderungStatus.GESCHAETZT) {
            throw new UngueltigerStatusuebergangException(
                    "Schätzanforderung kann nur aus Status GESCHAETZT abgeschlossen werden, aktuell: " + status);
        }
        this.status = SchaetzanforderungStatus.ABGESCHLOSSEN;
    }

    /**
     * Trägt finale Werte für Anforderungen ein (Konsolidierung).
     */
    public void finaleWerteEintragen(Map<AnforderungId, Personentage> finaleWerte) {
        pruefeNichtAbgeschlossen();
        if (status != SchaetzanforderungStatus.GESCHAETZT) {
            throw new UngueltigerStatusuebergangException(
                    "Finale Werte können nur im Status GESCHAETZT eingetragen werden, aktuell: " + status);
        }
        for (var eintrag : finaleWerte.entrySet()) {
            findeAnforderung(eintrag.getKey()).finalenWertSetzen(eintrag.getValue());
        }
    }

    // ── Abfragen ─────────────────────────────────────────────────────────

    /**
     * Liefert alle Anforderungen über alle Gruppen hinweg.
     */
    public List<Anforderung> alleAnforderungen() {
        return gruppen.stream()
                .flatMap(g -> g.getAnforderungen().stream())
                .toList();
    }

    /**
     * Berechnet die Gesamtsumme aller finalen Werte.
     */
    public Personentage gesamtsummeFinaleWerte() {
        return gruppen.stream()
                .map(Anforderungsgruppe::summeFinaleWerte)
                .reduce(Personentage.ZERO, Personentage::addieren);
    }

    /**
     * Berechnet die Summe der finalen Werte pro Anforderungsgruppe.
     */
    public Map<AnforderungsgruppeId, Personentage> gruppensummenFinaleWerte() {
        var summen = new LinkedHashMap<AnforderungsgruppeId, Personentage>();
        for (var gruppe : gruppen) {
            summen.put(gruppe.getId(), gruppe.summeFinaleWerte());
        }
        return Collections.unmodifiableMap(summen);
    }

    // ── Hilfsmethoden ────────────────────────────────────────────────────

    private void pruefeNichtAbgeschlossen() {
        if (status == SchaetzanforderungStatus.ABGESCHLOSSEN) {
            throw new SchaetzanforderungAbgeschlossenException(
                    "Schätzanforderung ist abgeschlossen und kann nicht mehr geändert werden");
        }
    }

    private void pruefeBearbeitbar() {
        if (status != SchaetzanforderungStatus.NEU) {
            throw new UngueltigerStatusuebergangException(
                    "Strukturänderungen sind nur im Status NEU erlaubt, aktuell: " + status);
        }
    }

    private Anforderungsgruppe findeGruppe(AnforderungsgruppeId gruppeId) {
        return gruppen.stream()
                .filter(g -> g.getId().equals(gruppeId))
                .findFirst()
                .orElseThrow(() -> new UngueltigeEingabeException(
                        "Anforderungsgruppe nicht gefunden: " + gruppeId.wert()));
    }

    private Anforderung findeAnforderung(AnforderungId anforderungId) {
        return alleAnforderungen().stream()
                .filter(a -> a.getId().equals(anforderungId))
                .findFirst()
                .orElseThrow(() -> new UngueltigeEingabeException(
                        "Anforderung nicht gefunden: " + anforderungId.wert()));
    }

    private void validiereBezeichnung(String bezeichnung) {
        if (bezeichnung == null || bezeichnung.isBlank()) {
            throw new UngueltigeEingabeException("Schätzanforderungsbezeichnung darf nicht leer sein");
        }
    }
}
