package de.twinbait.schaetztool.schaetzanforderung.domain.model;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import net.jqwik.api.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Property-Based Tests für Schätzdurchführung-Statusübergänge.
 * <p>
 * <b>Property 7: Schätzdurchführung-Statusübergänge sind gültig</b> —
 * Nur erlaubte Übergänge: OFFEN → IN_BEARBEITUNG → ABGESCHLOSSEN ↔ IN_BEARBEITUNG,
 * ABGESCHLOSSEN → ARCHIVIERT, IN_BEARBEITUNG → ABGESCHLOSSEN (forced).
 * ARCHIVIERT akzeptiert keine Änderungen.
 * <p>
 * <b>Validates: Requirements 6.2, 6.4, 9.1, 9.3</b>
 */
@Epic("Schaetzanforderung Domain")
@Feature("Statusübergänge")
class SchaetzdurchfuehrungStatusPropertyTest {

    private static final AnforderungId ANFORDERUNG_ID = new AnforderungId(UUID.randomUUID());

    private Schaetzdurchfuehrung erstelleDurchfuehrung() {
        return new Schaetzdurchfuehrung(
                new SchaetzanforderungId(UUID.randomUUID()),
                new EmailAdresse("schaetzer@example.com"),
                List.of(ANFORDERUNG_ID)
        );
    }

    // ── Gültige Übergänge ────────────────────────────────────────────────

    @Example
    @Tag("Feature: schaetztool, Property 7: Schaetzdurchfuehrung-Statusuebergaenge sind gueltig")
    void neueDurchfuehrungHatStatusOffen() {
        var sd = erstelleDurchfuehrung();
        assertThat(sd.getStatus()).isEqualTo(SchaetzdurchfuehrungStatus.OFFEN);
    }

    @Example
    @Tag("Feature: schaetztool, Property 7: Schaetzdurchfuehrung-Statusuebergaenge sind gueltig")
    void schaetzwertEintragenWechseltVonOffenZuInBearbeitung() {
        var sd = erstelleDurchfuehrung();

        sd.schaetzwertEintragen(ANFORDERUNG_ID, new Personentage(BigDecimal.TEN), null);

        assertThat(sd.getStatus()).isEqualTo(SchaetzdurchfuehrungStatus.IN_BEARBEITUNG);
    }

    @Example
    @Tag("Feature: schaetztool, Property 7: Schaetzdurchfuehrung-Statusuebergaenge sind gueltig")
    void abschliessenVonInBearbeitungIstErlaubt() {
        var sd = erstelleDurchfuehrung();
        sd.schaetzwertEintragen(ANFORDERUNG_ID, new Personentage(BigDecimal.TEN), null);

        sd.abschliessen();

        assertThat(sd.getStatus()).isEqualTo(SchaetzdurchfuehrungStatus.ABGESCHLOSSEN);
    }

    @Example
    @Tag("Feature: schaetztool, Property 7: Schaetzdurchfuehrung-Statusuebergaenge sind gueltig")
    void wiedereroeffnenVonAbgeschlossenIstErlaubt() {
        var sd = erstelleDurchfuehrung();
        sd.schaetzwertEintragen(ANFORDERUNG_ID, new Personentage(BigDecimal.TEN), null);
        sd.abschliessen();

        sd.wiedereroeffnen();

        assertThat(sd.getStatus()).isEqualTo(SchaetzdurchfuehrungStatus.IN_BEARBEITUNG);
    }

    @Example
    @Tag("Feature: schaetztool, Property 7: Schaetzdurchfuehrung-Statusuebergaenge sind gueltig")
    void archivierenVonAbgeschlossenIstErlaubt() {
        var sd = erstelleDurchfuehrung();
        sd.schaetzwertEintragen(ANFORDERUNG_ID, new Personentage(BigDecimal.TEN), null);
        sd.abschliessen();

        sd.archivieren();

        assertThat(sd.getStatus()).isEqualTo(SchaetzdurchfuehrungStatus.ARCHIVIERT);
    }

    @Example
    @Tag("Feature: schaetztool, Property 7: Schaetzdurchfuehrung-Statusuebergaenge sind gueltig")
    void forcedAbschliessenVonOffenIstErlaubt() {
        var sd = erstelleDurchfuehrung();

        sd.forcedAbschliessen();

        assertThat(sd.getStatus()).isEqualTo(SchaetzdurchfuehrungStatus.ABGESCHLOSSEN);
    }

    @Example
    @Tag("Feature: schaetztool, Property 7: Schaetzdurchfuehrung-Statusuebergaenge sind gueltig")
    void forcedAbschliessenVonInBearbeitungIstErlaubt() {
        var sd = erstelleDurchfuehrung();
        sd.schaetzwertEintragen(ANFORDERUNG_ID, new Personentage(BigDecimal.TEN), null);

        sd.forcedAbschliessen();

        assertThat(sd.getStatus()).isEqualTo(SchaetzdurchfuehrungStatus.ABGESCHLOSSEN);
    }

    // ── Ungültige Übergänge ──────────────────────────────────────────────

    @Example
    @Tag("Feature: schaetztool, Property 7: Schaetzdurchfuehrung-Statusuebergaenge sind gueltig")
    void abschliessenVonOffenWirdAbgelehnt() {
        var sd = erstelleDurchfuehrung();

        assertThatThrownBy(sd::abschliessen)
                .isInstanceOf(UngueltigerStatusuebergangException.class);
    }

    @Example
    @Tag("Feature: schaetztool, Property 7: Schaetzdurchfuehrung-Statusuebergaenge sind gueltig")
    void wiedereroeffnenVonOffenWirdAbgelehnt() {
        var sd = erstelleDurchfuehrung();

        assertThatThrownBy(sd::wiedereroeffnen)
                .isInstanceOf(UngueltigerStatusuebergangException.class);
    }

    @Example
    @Tag("Feature: schaetztool, Property 7: Schaetzdurchfuehrung-Statusuebergaenge sind gueltig")
    void wiedereroeffnenVonInBearbeitungWirdAbgelehnt() {
        var sd = erstelleDurchfuehrung();
        sd.schaetzwertEintragen(ANFORDERUNG_ID, new Personentage(BigDecimal.TEN), null);

        assertThatThrownBy(sd::wiedereroeffnen)
                .isInstanceOf(UngueltigerStatusuebergangException.class);
    }

    @Example
    @Tag("Feature: schaetztool, Property 7: Schaetzdurchfuehrung-Statusuebergaenge sind gueltig")
    void archivierenVonOffenWirdAbgelehnt() {
        var sd = erstelleDurchfuehrung();

        assertThatThrownBy(sd::archivieren)
                .isInstanceOf(UngueltigerStatusuebergangException.class);
    }

    @Example
    @Tag("Feature: schaetztool, Property 7: Schaetzdurchfuehrung-Statusuebergaenge sind gueltig")
    void archivierenVonInBearbeitungWirdAbgelehnt() {
        var sd = erstelleDurchfuehrung();
        sd.schaetzwertEintragen(ANFORDERUNG_ID, new Personentage(BigDecimal.TEN), null);

        assertThatThrownBy(sd::archivieren)
                .isInstanceOf(UngueltigerStatusuebergangException.class);
    }

    // ── ARCHIVIERT akzeptiert keine Änderungen ───────────────────────────

    @Example
    @Tag("Feature: schaetztool, Property 7: Schaetzdurchfuehrung-Statusuebergaenge sind gueltig")
    void archivierteDurchfuehrungLehntSchaetzwertEintragenAb() {
        var sd = erstelleDurchfuehrung();
        sd.schaetzwertEintragen(ANFORDERUNG_ID, new Personentage(BigDecimal.TEN), null);
        sd.abschliessen();
        sd.archivieren();

        assertThatThrownBy(() -> sd.schaetzwertEintragen(ANFORDERUNG_ID, new Personentage(BigDecimal.ONE), null))
                .isInstanceOf(SchaetzdurchfuehrungArchiviertException.class);
    }

    @Example
    @Tag("Feature: schaetztool, Property 7: Schaetzdurchfuehrung-Statusuebergaenge sind gueltig")
    void archivierteDurchfuehrungLehntAbschliessenAb() {
        var sd = erstelleDurchfuehrung();
        sd.schaetzwertEintragen(ANFORDERUNG_ID, new Personentage(BigDecimal.TEN), null);
        sd.abschliessen();
        sd.archivieren();

        assertThatThrownBy(sd::abschliessen)
                .isInstanceOf(SchaetzdurchfuehrungArchiviertException.class);
    }

    @Example
    @Tag("Feature: schaetztool, Property 7: Schaetzdurchfuehrung-Statusuebergaenge sind gueltig")
    void archivierteDurchfuehrungLehntWiedereroeffnenAb() {
        var sd = erstelleDurchfuehrung();
        sd.schaetzwertEintragen(ANFORDERUNG_ID, new Personentage(BigDecimal.TEN), null);
        sd.abschliessen();
        sd.archivieren();

        assertThatThrownBy(sd::wiedereroeffnen)
                .isInstanceOf(SchaetzdurchfuehrungArchiviertException.class);
    }

    @Example
    @Tag("Feature: schaetztool, Property 7: Schaetzdurchfuehrung-Statusuebergaenge sind gueltig")
    void archivierteDurchfuehrungLehntForcedAbschliessenAb() {
        var sd = erstelleDurchfuehrung();
        sd.schaetzwertEintragen(ANFORDERUNG_ID, new Personentage(BigDecimal.TEN), null);
        sd.abschliessen();
        sd.archivieren();

        assertThatThrownBy(sd::forcedAbschliessen)
                .isInstanceOf(SchaetzdurchfuehrungArchiviertException.class);
    }

    // ── Property-Test: Zufällige ungültige Übergänge ─────────────────────

    @Property(tries = 100)
    @Tag("Feature: schaetztool, Property 7: Schaetzdurchfuehrung-Statusuebergaenge sind gueltig")
    void ungueltigeUebergaengeWerdenAbgelehnt(
            @ForAll("ungueltigeDurchfuehrungUebergaenge") DurchfuehrungStatusUebergang uebergang
    ) {
        var sd = erstelleDurchfuehrung();
        bringeInStatus(sd, uebergang.von());

        assertThatThrownBy(() -> fuehreUebergangAus(sd, uebergang.nach()))
                .isInstanceOf(SchaetztoolDomainException.class);
    }

    @Provide
    Arbitrary<DurchfuehrungStatusUebergang> ungueltigeDurchfuehrungUebergaenge() {
        return Arbitraries.of(
                // Von OFFEN: nur schaetzwertEintragen (→ IN_BEARBEITUNG) und forcedAbschliessen erlaubt
                new DurchfuehrungStatusUebergang(SchaetzdurchfuehrungStatus.OFFEN, SchaetzdurchfuehrungStatus.ARCHIVIERT),
                // Von IN_BEARBEITUNG: nur abschliessen und forcedAbschliessen erlaubt
                new DurchfuehrungStatusUebergang(SchaetzdurchfuehrungStatus.IN_BEARBEITUNG, SchaetzdurchfuehrungStatus.OFFEN),
                new DurchfuehrungStatusUebergang(SchaetzdurchfuehrungStatus.IN_BEARBEITUNG, SchaetzdurchfuehrungStatus.ARCHIVIERT),
                // Von ARCHIVIERT: nichts erlaubt
                new DurchfuehrungStatusUebergang(SchaetzdurchfuehrungStatus.ARCHIVIERT, SchaetzdurchfuehrungStatus.OFFEN),
                new DurchfuehrungStatusUebergang(SchaetzdurchfuehrungStatus.ARCHIVIERT, SchaetzdurchfuehrungStatus.IN_BEARBEITUNG),
                new DurchfuehrungStatusUebergang(SchaetzdurchfuehrungStatus.ARCHIVIERT, SchaetzdurchfuehrungStatus.ABGESCHLOSSEN)
        );
    }

    private void bringeInStatus(Schaetzdurchfuehrung sd, SchaetzdurchfuehrungStatus zielStatus) {
        switch (zielStatus) {
            case OFFEN -> { /* bereits im Ausgangsstatus */ }
            case IN_BEARBEITUNG -> sd.schaetzwertEintragen(ANFORDERUNG_ID, new Personentage(BigDecimal.TEN), null);
            case ABGESCHLOSSEN -> {
                sd.schaetzwertEintragen(ANFORDERUNG_ID, new Personentage(BigDecimal.TEN), null);
                sd.abschliessen();
            }
            case ARCHIVIERT -> {
                sd.schaetzwertEintragen(ANFORDERUNG_ID, new Personentage(BigDecimal.TEN), null);
                sd.abschliessen();
                sd.archivieren();
            }
        }
    }

    private void fuehreUebergangAus(Schaetzdurchfuehrung sd, SchaetzdurchfuehrungStatus zielStatus) {
        switch (zielStatus) {
            case OFFEN -> throw new UngueltigerStatusuebergangException("Rückkehr zu OFFEN ist nicht erlaubt");
            case IN_BEARBEITUNG -> sd.wiedereroeffnen();
            case ABGESCHLOSSEN -> sd.abschliessen();
            case ARCHIVIERT -> sd.archivieren();
        }
    }

    record DurchfuehrungStatusUebergang(SchaetzdurchfuehrungStatus von, SchaetzdurchfuehrungStatus nach) {}
}
