package de.twinbait.schaetztool.schaetzanforderung.domain.model;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.projekt.domain.model.ProjektId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import net.jqwik.api.Example;
import net.jqwik.api.Tag;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Property-Based Tests für Immutabilität nach Abschluss.
 * <p>
 * <b>Property 18: Immutabilität nach Abschluss</b> —
 * Abgeschlossene Schätzanforderungen und archivierte Schätzdurchführungen
 * lehnen alle Änderungen ab.
 * <p>
 * <b>Validates: Requirements 8.4, 9.1, 9.3</b>
 */
@Epic("Schaetzanforderung Domain")
@Feature("Immutabilität")
class ImmutabilitaetNachAbschlussPropertyTest {

    // ── Abgeschlossene Schaetzanforderung ────────────────────────────────

    private Schaetzanforderung erstelleAbgeschlosseneSchaetzanforderung() {
        var sa = new Schaetzanforderung(
                new ProjektId(UUID.randomUUID()),
                new BenutzerId(UUID.randomUUID()),
                "Test"
        );
        sa.schaetzerHinzufuegen(List.of(new EmailAdresse("schaetzer@example.com")));
        sa.gruppeHinzufuegen(new Anforderungsgruppe("Gruppe 1", null, 1));
        var gruppe = sa.getGruppen().getFirst();
        sa.anforderungHinzufuegen(gruppe.getId(), new Anforderung("Anforderung 1", null, 1));
        sa.starten();
        sa.aufGeschaetztSetzen();
        sa.abschliessen();
        return sa;
    }

    @Example
    @Tag("Feature: schaetztool, Property 18: Immutabilitaet nach Abschluss")
    void abgeschlosseneSchaetzanforderungLehntBearbeitenAb() {
        var sa = erstelleAbgeschlosseneSchaetzanforderung();

        assertThatThrownBy(() -> sa.bearbeiten("Neuer Name"))
                .isInstanceOf(SchaetzanforderungAbgeschlossenException.class);
    }

    @Example
    @Tag("Feature: schaetztool, Property 18: Immutabilitaet nach Abschluss")
    void abgeschlosseneSchaetzanforderungLehntGruppeHinzufuegenAb() {
        var sa = erstelleAbgeschlosseneSchaetzanforderung();

        assertThatThrownBy(() -> sa.gruppeHinzufuegen(new Anforderungsgruppe("Neue Gruppe", null, 2)))
                .isInstanceOf(SchaetzanforderungAbgeschlossenException.class);
    }

    @Example
    @Tag("Feature: schaetztool, Property 18: Immutabilitaet nach Abschluss")
    void abgeschlosseneSchaetzanforderungLehntGruppeEntfernenAb() {
        var sa = erstelleAbgeschlosseneSchaetzanforderung();
        var gruppeId = sa.getGruppen().getFirst().getId();

        assertThatThrownBy(() -> sa.gruppeEntfernen(gruppeId))
                .isInstanceOf(SchaetzanforderungAbgeschlossenException.class);
    }

    @Example
    @Tag("Feature: schaetztool, Property 18: Immutabilitaet nach Abschluss")
    void abgeschlosseneSchaetzanforderungLehntAnforderungHinzufuegenAb() {
        var sa = erstelleAbgeschlosseneSchaetzanforderung();
        var gruppeId = sa.getGruppen().getFirst().getId();

        assertThatThrownBy(() -> sa.anforderungHinzufuegen(gruppeId, new Anforderung("Neue Anf", null, 2)))
                .isInstanceOf(SchaetzanforderungAbgeschlossenException.class);
    }

    @Example
    @Tag("Feature: schaetztool, Property 18: Immutabilitaet nach Abschluss")
    void abgeschlosseneSchaetzanforderungLehntAnforderungEntfernenAb() {
        var sa = erstelleAbgeschlosseneSchaetzanforderung();
        var anforderungId = sa.alleAnforderungen().getFirst().getId();

        assertThatThrownBy(() -> sa.anforderungEntfernen(anforderungId))
                .isInstanceOf(SchaetzanforderungAbgeschlossenException.class);
    }

    @Example
    @Tag("Feature: schaetztool, Property 18: Immutabilitaet nach Abschluss")
    void abgeschlosseneSchaetzanforderungLehntSchaetzerHinzufuegenAb() {
        var sa = erstelleAbgeschlosseneSchaetzanforderung();

        assertThatThrownBy(() -> sa.schaetzerHinzufuegen(List.of(new EmailAdresse("neu@example.com"))))
                .isInstanceOf(SchaetzanforderungAbgeschlossenException.class);
    }

    @Example
    @Tag("Feature: schaetztool, Property 18: Immutabilitaet nach Abschluss")
    void abgeschlosseneSchaetzanforderungLehntStartenAb() {
        var sa = erstelleAbgeschlosseneSchaetzanforderung();

        assertThatThrownBy(sa::starten)
                .isInstanceOf(SchaetzanforderungAbgeschlossenException.class);
    }

    @Example
    @Tag("Feature: schaetztool, Property 18: Immutabilitaet nach Abschluss")
    void abgeschlosseneSchaetzanforderungLehntAufGeschaetztSetzenAb() {
        var sa = erstelleAbgeschlosseneSchaetzanforderung();

        assertThatThrownBy(sa::aufGeschaetztSetzen)
                .isInstanceOf(SchaetzanforderungAbgeschlossenException.class);
    }

    @Example
    @Tag("Feature: schaetztool, Property 18: Immutabilitaet nach Abschluss")
    void abgeschlosseneSchaetzanforderungLehntAbschliessenAb() {
        var sa = erstelleAbgeschlosseneSchaetzanforderung();

        assertThatThrownBy(sa::abschliessen)
                .isInstanceOf(SchaetzanforderungAbgeschlossenException.class);
    }

    @Example
    @Tag("Feature: schaetztool, Property 18: Immutabilitaet nach Abschluss")
    void abgeschlosseneSchaetzanforderungLehntFinaleWerteEintragenAb() {
        var sa = erstelleAbgeschlosseneSchaetzanforderung();
        var anforderungId = sa.alleAnforderungen().getFirst().getId();

        assertThatThrownBy(() -> sa.finaleWerteEintragen(
                Map.of(anforderungId, new Personentage(BigDecimal.TEN))))
                .isInstanceOf(SchaetzanforderungAbgeschlossenException.class);
    }

    // ── Archivierte Schaetzdurchfuehrung ─────────────────────────────────

    private Schaetzdurchfuehrung erstelleArchivierteDurchfuehrung() {
        var anforderungId = new AnforderungId(UUID.randomUUID());
        var sd = new Schaetzdurchfuehrung(
                new SchaetzanforderungId(UUID.randomUUID()),
                new EmailAdresse("schaetzer@example.com"),
                List.of(anforderungId)
        );
        sd.schaetzwertEintragen(anforderungId, new Personentage(BigDecimal.TEN), null);
        sd.abschliessen();
        sd.archivieren();
        return sd;
    }

    @Example
    @Tag("Feature: schaetztool, Property 18: Immutabilitaet nach Abschluss")
    void archivierteDurchfuehrungLehntSchaetzwertEintragenAb() {
        var sd = erstelleArchivierteDurchfuehrung();

        assertThatThrownBy(() -> sd.schaetzwertEintragen(
                new AnforderungId(UUID.randomUUID()), new Personentage(BigDecimal.ONE), null))
                .isInstanceOf(SchaetzdurchfuehrungArchiviertException.class);
    }

    @Example
    @Tag("Feature: schaetztool, Property 18: Immutabilitaet nach Abschluss")
    void archivierteDurchfuehrungLehntAbschliessenAb() {
        var sd = erstelleArchivierteDurchfuehrung();

        assertThatThrownBy(sd::abschliessen)
                .isInstanceOf(SchaetzdurchfuehrungArchiviertException.class);
    }

    @Example
    @Tag("Feature: schaetztool, Property 18: Immutabilitaet nach Abschluss")
    void archivierteDurchfuehrungLehntWiedereroeffnenAb() {
        var sd = erstelleArchivierteDurchfuehrung();

        assertThatThrownBy(sd::wiedereroeffnen)
                .isInstanceOf(SchaetzdurchfuehrungArchiviertException.class);
    }

    @Example
    @Tag("Feature: schaetztool, Property 18: Immutabilitaet nach Abschluss")
    void archivierteDurchfuehrungLehntForcedAbschliessenAb() {
        var sd = erstelleArchivierteDurchfuehrung();

        assertThatThrownBy(sd::forcedAbschliessen)
                .isInstanceOf(SchaetzdurchfuehrungArchiviertException.class);
    }

    @Example
    @Tag("Feature: schaetztool, Property 18: Immutabilitaet nach Abschluss")
    void archivierteDurchfuehrungLehntArchivierenAb() {
        var sd = erstelleArchivierteDurchfuehrung();

        assertThatThrownBy(sd::archivieren)
                .isInstanceOf(SchaetzdurchfuehrungArchiviertException.class);
    }
}
