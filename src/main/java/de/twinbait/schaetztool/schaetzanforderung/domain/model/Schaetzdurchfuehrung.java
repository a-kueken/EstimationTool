package de.twinbait.schaetztool.schaetzanforderung.domain.model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Aggregate Root für Schätzdurchführungen.
 * Repräsentiert die individuelle Kopie einer Schätzanforderung für einen Schätzer.
 */
public class Schaetzdurchfuehrung {

    private final SchaetzdurchfuehrungId id;
    private final SchaetzanforderungId schaetzanforderungId;
    private final EmailAdresse schaetzerEmail;
    private final InviteLink inviteLink;
    private SchaetzdurchfuehrungStatus status;
    private final Map<AnforderungId, Schaetzposition> schaetzpositionen;
    private final List<AnforderungId> anforderungIds;

    /**
     * Erstellt eine neue Schätzdurchführung mit automatisch generiertem Invite-Link.
     */
    public Schaetzdurchfuehrung(SchaetzanforderungId schaetzanforderungId,
                                EmailAdresse schaetzerEmail,
                                List<AnforderungId> anforderungIds) {
        this.id = new SchaetzdurchfuehrungId(UUID.randomUUID());
        this.schaetzanforderungId = schaetzanforderungId;
        this.schaetzerEmail = schaetzerEmail;
        this.inviteLink = new InviteLink(
                new InviteLinkToken(UUID.randomUUID().toString()),
                LocalDateTime.now(),
                InviteLink.STANDARD_GUELTIGKEIT
        );
        this.status = SchaetzdurchfuehrungStatus.OFFEN;
        this.schaetzpositionen = new LinkedHashMap<>();
        this.anforderungIds = new ArrayList<>(anforderungIds);
    }

    /**
     * Rekonstruktions-Konstruktor für die Persistenz-Schicht.
     */
    public Schaetzdurchfuehrung(SchaetzdurchfuehrungId id,
                                SchaetzanforderungId schaetzanforderungId,
                                EmailAdresse schaetzerEmail,
                                InviteLink inviteLink,
                                SchaetzdurchfuehrungStatus status,
                                Map<AnforderungId, Schaetzposition> schaetzpositionen,
                                List<AnforderungId> anforderungIds) {
        this.id = id;
        this.schaetzanforderungId = schaetzanforderungId;
        this.schaetzerEmail = schaetzerEmail;
        this.inviteLink = inviteLink;
        this.status = status;
        this.schaetzpositionen = new LinkedHashMap<>(schaetzpositionen);
        this.anforderungIds = new ArrayList<>(anforderungIds);
    }

    // ── Getter ───────────────────────────────────────────────────────────

    public SchaetzdurchfuehrungId getId() {
        return id;
    }

    public SchaetzanforderungId getSchaetzanforderungId() {
        return schaetzanforderungId;
    }

    public EmailAdresse getSchaetzerEmail() {
        return schaetzerEmail;
    }

    public InviteLink getInviteLink() {
        return inviteLink;
    }

    public SchaetzdurchfuehrungStatus getStatus() {
        return status;
    }

    public Map<AnforderungId, Schaetzposition> getSchaetzpositionen() {
        return Collections.unmodifiableMap(schaetzpositionen);
    }

    public List<AnforderungId> getAnforderungIds() {
        return Collections.unmodifiableList(anforderungIds);
    }

    // ── Geschäftslogik ───────────────────────────────────────────────────

    /**
     * Trägt einen Schätzwert für eine Anforderung ein.
     * Setzt den Status auf IN_BEARBEITUNG wenn aktuell OFFEN.
     */
    public void schaetzwertEintragen(AnforderungId anforderungId, Personentage wert, String kommentar) {
        pruefeNichtArchiviert();
        if (status == SchaetzdurchfuehrungStatus.ABGESCHLOSSEN) {
            throw new UngueltigerStatusuebergangException(
                    "Schätzwerte können nicht in einer abgeschlossenen Durchführung eingetragen werden");
        }
        if (status == SchaetzdurchfuehrungStatus.OFFEN) {
            this.status = SchaetzdurchfuehrungStatus.IN_BEARBEITUNG;
        }
        schaetzpositionen.put(anforderungId, new Schaetzposition(wert, kommentar));
    }

    /**
     * Schließt die Schätzdurchführung ab: IN_BEARBEITUNG → ABGESCHLOSSEN.
     */
    public void abschliessen() {
        pruefeNichtArchiviert();
        if (status != SchaetzdurchfuehrungStatus.IN_BEARBEITUNG) {
            throw new UngueltigerStatusuebergangException(
                    "Durchführung kann nur aus Status IN_BEARBEITUNG abgeschlossen werden, aktuell: " + status);
        }
        this.status = SchaetzdurchfuehrungStatus.ABGESCHLOSSEN;
    }

    /**
     * Eröffnet eine abgeschlossene Durchführung wieder: ABGESCHLOSSEN → IN_BEARBEITUNG.
     */
    public void wiedereroeffnen() {
        pruefeNichtArchiviert();
        if (status != SchaetzdurchfuehrungStatus.ABGESCHLOSSEN) {
            throw new UngueltigerStatusuebergangException(
                    "Durchführung kann nur aus Status ABGESCHLOSSEN wiedereröffnet werden, aktuell: " + status);
        }
        this.status = SchaetzdurchfuehrungStatus.IN_BEARBEITUNG;
    }

    /**
     * Archiviert die Durchführung: ABGESCHLOSSEN → ARCHIVIERT.
     */
    public void archivieren() {
        pruefeNichtArchiviert();
        if (status != SchaetzdurchfuehrungStatus.ABGESCHLOSSEN) {
            throw new UngueltigerStatusuebergangException(
                    "Durchführung kann nur aus Status ABGESCHLOSSEN archiviert werden, aktuell: " + status);
        }
        this.status = SchaetzdurchfuehrungStatus.ARCHIVIERT;
    }

    /**
     * Erzwingt den Abschluss: OFFEN/IN_BEARBEITUNG → ABGESCHLOSSEN.
     */
    public void forcedAbschliessen() {
        pruefeNichtArchiviert();
        if (status == SchaetzdurchfuehrungStatus.ABGESCHLOSSEN) {
            return; // Bereits abgeschlossen, nichts zu tun
        }
        this.status = SchaetzdurchfuehrungStatus.ABGESCHLOSSEN;
    }

    // ── Abfragen ─────────────────────────────────────────────────────────

    /**
     * Berechnet die Gesamtsumme aller eingetragenen Schätzwerte.
     */
    public Personentage gesamtsumme() {
        return schaetzpositionen.values().stream()
                .map(Schaetzposition::wert)
                .reduce(Personentage.ZERO, Personentage::addieren);
    }

    /**
     * Berechnet die Summe der Schätzwerte pro Anforderungsgruppe.
     * Benötigt die zugehörige Schaetzanforderung für die Gruppenstruktur.
     */
    public Map<AnforderungsgruppeId, Personentage> gruppensummen(Schaetzanforderung anforderung) {
        var summen = new LinkedHashMap<AnforderungsgruppeId, Personentage>();
        for (var gruppe : anforderung.getGruppen()) {
            var gruppensumme = gruppe.getAnforderungen().stream()
                    .map(anf -> schaetzpositionen.getOrDefault(anf.getId(),
                            new Schaetzposition(Personentage.ZERO, null)))
                    .map(Schaetzposition::wert)
                    .reduce(Personentage.ZERO, Personentage::addieren);
            summen.put(gruppe.getId(), gruppensumme);
        }
        return Collections.unmodifiableMap(summen);
    }

    /**
     * Liefert die Anzahl der geschätzten Anforderungen.
     */
    public int anzahlGeschaetzterAnforderungen() {
        return schaetzpositionen.size();
    }

    /**
     * Prüft, ob alle Anforderungen geschätzt wurden.
     */
    public boolean istVollstaendig(int gesamtAnzahlAnforderungen) {
        return schaetzpositionen.size() == gesamtAnzahlAnforderungen;
    }

    // ── Hilfsmethoden ────────────────────────────────────────────────────

    private void pruefeNichtArchiviert() {
        if (status == SchaetzdurchfuehrungStatus.ARCHIVIERT) {
            throw new SchaetzdurchfuehrungArchiviertException(
                    "Schätzdurchführung ist archiviert und kann nicht mehr geändert werden");
        }
    }
}
