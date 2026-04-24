package de.twinbait.schaetztool.schaetzanforderung.application.service;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.projekt.application.port.out.ProjektPersistenzPort;
import de.twinbait.schaetztool.projekt.domain.model.ProjektId;
import de.twinbait.schaetztool.projekt.domain.model.ProjektNichtGefundenException;
import de.twinbait.schaetztool.projekt.domain.model.ProjektZugriffVerweigertException;
import de.twinbait.schaetztool.schaetzanforderung.application.port.in.*;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.ExcelExportPort;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzanforderungExportDaten;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzanforderungPersistenzPort;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzdurchfuehrungPersistenzPort;
import de.twinbait.schaetztool.schaetzanforderung.domain.event.SchaetzanforderungAbgeschlossenEvent;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.*;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Application Service für den Bounded Context Schätzanforderung.
 * Orchestriert die Domänenlogik für Schätzanforderungen, Anforderungsgruppen,
 * Anforderungen, Schätzer-Zuweisungen, Starten, Finalisieren und Export.
 */
public class SchaetzanforderungApplicationService implements
        SchaetzanforderungErstellenUseCase,
        SchaetzanforderungBearbeitenUseCase,
        SchaetzanforderungLoeschenUseCase,
        SchaetzanforderungenAbfragenUseCase,
        SchaetzungStartenUseCase,
        SchaetzungManuellAbschliessenUseCase,
        SchaetzungFinalisierenUseCase,
        SchaetzanforderungExportierenUseCase,
        AnforderungsgruppeVerwaltenUseCase,
        AnforderungVerwaltenUseCase,
        SchaetzerZuweisenUseCase,
        SchaetzerStatusAbfragenUseCase,
        KonsolidierungAbfragenUseCase {

    private final SchaetzanforderungPersistenzPort schaetzanforderungPersistenzPort;
    private final SchaetzdurchfuehrungPersistenzPort schaetzdurchfuehrungPersistenzPort;
    private final ProjektPersistenzPort projektPersistenzPort;
    private final ExcelExportPort excelExportPort;
    private final ApplicationEventPublisher eventPublisher;

    public SchaetzanforderungApplicationService(
            SchaetzanforderungPersistenzPort schaetzanforderungPersistenzPort,
            SchaetzdurchfuehrungPersistenzPort schaetzdurchfuehrungPersistenzPort,
            ProjektPersistenzPort projektPersistenzPort,
            ExcelExportPort excelExportPort,
            ApplicationEventPublisher eventPublisher) {
        this.schaetzanforderungPersistenzPort = schaetzanforderungPersistenzPort;
        this.schaetzdurchfuehrungPersistenzPort = schaetzdurchfuehrungPersistenzPort;
        this.projektPersistenzPort = projektPersistenzPort;
        this.excelExportPort = excelExportPort;
        this.eventPublisher = eventPublisher;
    }

    // ── Erstellen / Bearbeiten / Löschen ─────────────────────────────────

    @Override
    public SchaetzanforderungId erstellen(SchaetzanforderungErstellenCommand command) {
        var projekt = projektPersistenzPort.findeMitId(command.projektId())
                .orElseThrow(() -> new ProjektNichtGefundenException(
                        "Projekt nicht gefunden: " + command.projektId().wert()));
        projekt.validiereZugehoerigkeit(command.projektmanagerId());

        var sa = new Schaetzanforderung(command.projektId(), command.projektmanagerId(), command.bezeichnung());
        schaetzanforderungPersistenzPort.speichern(sa);
        return sa.getId();
    }

    @Override
    public void bearbeiten(SchaetzanforderungBearbeitenCommand command) {
        var sa = ladeMitId(command.id());
        validiereZugehoerigkeit(sa, command.projektmanagerId());
        sa.bearbeiten(command.bezeichnung());
        schaetzanforderungPersistenzPort.speichern(sa);
    }

    @Override
    public void loeschen(SchaetzanforderungId id, BenutzerId projektmanagerId) {
        var sa = ladeMitId(id);
        validiereZugehoerigkeit(sa, projektmanagerId);
        schaetzdurchfuehrungPersistenzPort.loescheAlleFuerSchaetzanforderung(id);
        schaetzanforderungPersistenzPort.loeschen(id);
    }

    @Override
    public Schaetzanforderung findeMitId(SchaetzanforderungId id, BenutzerId projektmanagerId) {
        var sa = ladeMitId(id);
        validiereZugehoerigkeit(sa, projektmanagerId);
        return sa;
    }

    @Override
    public List<Schaetzanforderung> alleFuerProjekt(ProjektId projektId, BenutzerId projektmanagerId) {
        var projekt = projektPersistenzPort.findeMitId(projektId)
                .orElseThrow(() -> new ProjektNichtGefundenException(
                        "Projekt nicht gefunden: " + projektId.wert()));
        projekt.validiereZugehoerigkeit(projektmanagerId);
        return schaetzanforderungPersistenzPort.findeAlleFuerProjekt(projektId);
    }

    // ── Anforderungsgruppen-Verwaltung ───────────────────────────────────

    @Override
    public AnforderungsgruppeId gruppeErstellen(AnforderungsgruppeErstellenCommand command) {
        var sa = ladeMitId(command.schaetzanforderungId());
        validiereZugehoerigkeit(sa, command.projektmanagerId());
        var gruppe = new Anforderungsgruppe(command.bezeichnung(), command.beschreibung(), command.reihenfolge());
        sa.gruppeHinzufuegen(gruppe);
        schaetzanforderungPersistenzPort.speichern(sa);
        return gruppe.getId();
    }

    @Override
    public void gruppeBearbeiten(AnforderungsgruppeBearbeitenCommand command) {
        var sa = ladeMitId(command.schaetzanforderungId());
        validiereZugehoerigkeit(sa, command.projektmanagerId());
        var gruppe = sa.getGruppen().stream()
                .filter(g -> g.getId().equals(command.id()))
                .findFirst()
                .orElseThrow(() -> new UngueltigeEingabeException(
                        "Anforderungsgruppe nicht gefunden: " + command.id().wert()));
        gruppe.bearbeiten(command.bezeichnung(), command.beschreibung());
        schaetzanforderungPersistenzPort.speichern(sa);
    }

    @Override
    public void gruppeLoeschen(AnforderungsgruppeId id) {
        var sa = schaetzanforderungPersistenzPort.findeMitAnforderungsgruppeId(id)
                .orElseThrow(() -> new SchaetzanforderungNichtGefundenException(
                        "Schätzanforderung mit Gruppe nicht gefunden: " + id.wert()));
        sa.gruppeEntfernen(id);
        schaetzanforderungPersistenzPort.speichern(sa);
    }

    // ── Anforderungs-Verwaltung ──────────────────────────────────────────

    @Override
    public AnforderungId anforderungErstellen(AnforderungErstellenCommand command) {
        var sa = ladeMitId(command.schaetzanforderungId());
        validiereZugehoerigkeit(sa, command.projektmanagerId());
        var anforderung = new Anforderung(command.bezeichnung(), command.beschreibung(), command.reihenfolge());
        sa.anforderungHinzufuegen(command.gruppeId(), anforderung);
        schaetzanforderungPersistenzPort.speichern(sa);
        return anforderung.getId();
    }

    @Override
    public void anforderungBearbeiten(AnforderungBearbeitenCommand command) {
        var sa = ladeMitId(command.schaetzanforderungId());
        validiereZugehoerigkeit(sa, command.projektmanagerId());
        var anforderung = sa.alleAnforderungen().stream()
                .filter(a -> a.getId().equals(command.id()))
                .findFirst()
                .orElseThrow(() -> new UngueltigeEingabeException(
                        "Anforderung nicht gefunden: " + command.id().wert()));
        anforderung.bearbeiten(command.bezeichnung(), command.beschreibung());
        schaetzanforderungPersistenzPort.speichern(sa);
    }

    @Override
    public void anforderungLoeschen(AnforderungId id) {
        var sa = schaetzanforderungPersistenzPort.findeMitAnforderungId(id)
                .orElseThrow(() -> new SchaetzanforderungNichtGefundenException(
                        "Schätzanforderung mit Anforderung nicht gefunden: " + id.wert()));
        sa.anforderungEntfernen(id);
        schaetzanforderungPersistenzPort.speichern(sa);
    }

    // ── Schätzer-Zuweisung ───────────────────────────────────────────────

    @Override
    public void schaetzerHinzufuegen(SchaetzanforderungId id, List<EmailAdresse> emails) {
        var sa = ladeMitId(id);
        sa.schaetzerHinzufuegen(emails);
        schaetzanforderungPersistenzPort.speichern(sa);
    }

    // ── Starten ──────────────────────────────────────────────────────────

    @Override
    public void starten(SchaetzanforderungId id, BenutzerId projektmanagerId) {
        var sa = ladeMitId(id);
        validiereZugehoerigkeit(sa, projektmanagerId);
        var event = sa.starten();
        schaetzanforderungPersistenzPort.speichern(sa);
        eventPublisher.publishEvent(event);
    }

    // ── Manuell Abschliessen ─────────────────────────────────────────────

    @Override
    public void manuellAbschliessen(SchaetzanforderungId id, BenutzerId projektmanagerId) {
        var sa = ladeMitId(id);
        validiereZugehoerigkeit(sa, projektmanagerId);

        var durchfuehrungen = schaetzdurchfuehrungPersistenzPort.findeAlleFuerSchaetzanforderung(id);
        for (var df : durchfuehrungen) {
            df.forcedAbschliessen();
            schaetzdurchfuehrungPersistenzPort.speichern(df);
        }

        sa.aufGeschaetztSetzen();
        schaetzanforderungPersistenzPort.speichern(sa);
    }

    // ── Finalisieren ─────────────────────────────────────────────────────

    @Override
    public void finaleWerteEintragen(FinaleWerteCommand command) {
        var sa = ladeMitId(command.id());
        validiereZugehoerigkeit(sa, command.projektmanagerId());
        sa.finaleWerteEintragen(command.finaleWerte());
        schaetzanforderungPersistenzPort.speichern(sa);
    }

    @Override
    public void abschliessen(SchaetzanforderungId id, BenutzerId projektmanagerId) {
        var sa = ladeMitId(id);
        validiereZugehoerigkeit(sa, projektmanagerId);
        sa.abschliessen();

        var durchfuehrungen = schaetzdurchfuehrungPersistenzPort.findeAlleFuerSchaetzanforderung(id);
        for (var df : durchfuehrungen) {
            df.archivieren();
            schaetzdurchfuehrungPersistenzPort.speichern(df);
        }

        schaetzanforderungPersistenzPort.speichern(sa);
        eventPublisher.publishEvent(new SchaetzanforderungAbgeschlossenEvent(id, LocalDateTime.now()));
    }

    // ── Export ────────────────────────────────────────────────────────────

    @Override
    public byte[] alsExcelExportieren(SchaetzanforderungId id, BenutzerId projektmanagerId) {
        var sa = ladeMitId(id);
        validiereZugehoerigkeit(sa, projektmanagerId);

        var projekt = projektPersistenzPort.findeMitId(sa.getProjektId())
                .orElseThrow(() -> new ProjektNichtGefundenException(
                        "Projekt nicht gefunden: " + sa.getProjektId().wert()));

        var gruppenExport = sa.getGruppen().stream()
                .map(gruppe -> new SchaetzanforderungExportDaten.GruppenExportDaten(
                        gruppe.getBezeichnung(),
                        gruppe.getAnforderungen().stream()
                                .map(anf -> new SchaetzanforderungExportDaten.AnforderungExportDaten(
                                        anf.getBezeichnung(),
                                        anf.getFinalerWert()))
                                .toList(),
                        gruppe.summeFinaleWerte()))
                .toList();

        var exportDaten = new SchaetzanforderungExportDaten(
                projekt.getName(),
                sa.getBezeichnung(),
                gruppenExport,
                sa.gesamtsummeFinaleWerte());

        return excelExportPort.exportieren(exportDaten);
    }

    // ── Schätzer-Status ──────────────────────────────────────────────────

    @Override
    public List<SchaetzerStatusInfo> schaetzerStatus(SchaetzanforderungId id, BenutzerId projektmanagerId) {
        var sa = ladeMitId(id);
        validiereZugehoerigkeit(sa, projektmanagerId);

        int gesamtAnforderungen = sa.alleAnforderungen().size();
        var durchfuehrungen = schaetzdurchfuehrungPersistenzPort.findeAlleFuerSchaetzanforderung(id);

        return durchfuehrungen.stream()
                .map(df -> new SchaetzerStatusInfo(
                        df.getSchaetzerEmail(),
                        df.getStatus(),
                        df.anzahlGeschaetzterAnforderungen(),
                        gesamtAnforderungen))
                .toList();
    }

    // ── Konsolidierung ───────────────────────────────────────────────────

    @Override
    public KonsolidierungErgebnis konsolidierung(SchaetzanforderungId id, BenutzerId projektmanagerId) {
        var sa = ladeMitId(id);
        validiereZugehoerigkeit(sa, projektmanagerId);

        var durchfuehrungen = schaetzdurchfuehrungPersistenzPort.findeAlleFuerSchaetzanforderung(id);
        var anforderungen = sa.alleAnforderungen();

        var ergebnis = new LinkedHashMap<AnforderungId, KonsolidierungErgebnis.AnforderungKonsolidierung>();

        for (var anforderung : anforderungen) {
            var schaetzerWerte = new ArrayList<KonsolidierungErgebnis.SchaetzerWert>();
            var werte = new ArrayList<BigDecimal>();

            for (var df : durchfuehrungen) {
                var position = df.getSchaetzpositionen().get(anforderung.getId());
                if (position != null) {
                    schaetzerWerte.add(new KonsolidierungErgebnis.SchaetzerWert(
                            df.getSchaetzerEmail(),
                            position.wert(),
                            position.kommentar()));
                    werte.add(position.wert().wert());
                }
            }

            Personentage minimum = Personentage.ZERO;
            Personentage maximum = Personentage.ZERO;
            Personentage mittelwert = Personentage.ZERO;

            if (!werte.isEmpty()) {
                BigDecimal min = werte.stream().min(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
                BigDecimal max = werte.stream().max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
                BigDecimal summe = werte.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal avg = summe.divide(BigDecimal.valueOf(werte.size()), 2, RoundingMode.HALF_UP);

                minimum = new Personentage(min);
                maximum = new Personentage(max);
                mittelwert = new Personentage(avg);
            }

            ergebnis.put(anforderung.getId(), new KonsolidierungErgebnis.AnforderungKonsolidierung(
                    anforderung.getBezeichnung(),
                    schaetzerWerte,
                    minimum,
                    maximum,
                    mittelwert));
        }

        return new KonsolidierungErgebnis(ergebnis);
    }

    // ── Hilfsmethoden ────────────────────────────────────────────────────

    private Schaetzanforderung ladeMitId(SchaetzanforderungId id) {
        return schaetzanforderungPersistenzPort.findeMitId(id)
                .orElseThrow(() -> new SchaetzanforderungNichtGefundenException(
                        "Schätzanforderung nicht gefunden: " + id.wert()));
    }

    private void validiereZugehoerigkeit(Schaetzanforderung sa, BenutzerId projektmanagerId) {
        if (!sa.getProjektmanagerId().equals(projektmanagerId)) {
            throw new ProjektZugriffVerweigertException("Zugriff verweigert");
        }
    }
}
