package de.twinbait.schaetztool.schaetzanforderung.domain.model;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.projekt.domain.model.ProjektId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import net.jqwik.api.*;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Property-Based Tests für Schätzanforderung-Statusübergänge.
 * <p>
 * <b>Property 6: Schätzanforderung-Statusübergänge sind gültig</b> —
 * Nur erlaubte Übergänge (NEU → IN_SCHAETZUNG → GESCHAETZT → ABGESCHLOSSEN),
 * ABGESCHLOSSEN akzeptiert keine Änderungen.
 * <p>
 * <b>Validates: Requirements 2.1, 4.2, 7.1, 7.2, 8.3, 8.4</b>
 */
@Epic("Schaetzanforderung Domain")
@Feature("Statusübergänge")
class SchaetzanforderungStatusPropertyTest {

    private Schaetzanforderung erstelleSchaetzanforderung() {
        return new Schaetzanforderung(
                new ProjektId(UUID.randomUUID()),
                new BenutzerId(UUID.randomUUID()),
                "Test-Schätzanforderung"
        );
    }

    @Example
    @Tag("Feature: schaetztool, Property 6: Schätzanforderung-Statusübergänge sind gültig")
    void neueSchaetzanforderungHatStatusNeu() {
        var sa = erstelleSchaetzanforderung();
        assertThat(sa.getStatus()).isEqualTo(SchaetzanforderungStatus.NEU);
    }

    @Example
    @Tag("Feature: schaetztool, Property 6: Schätzanforderung-Statusübergänge sind gültig")
    void startenWechseltVonNeuZuInSchaetzung() {
        var sa = erstelleSchaetzanforderung();
        sa.schaetzerHinzufuegen(List.of(new EmailAdresse("schaetzer@example.com")));
        sa.gruppeHinzufuegen(new Anforderungsgruppe("Gruppe 1", null, 1));
        var gruppe = sa.getGruppen().getFirst();
        sa.anforderungHinzufuegen(gruppe.getId(), new Anforderung("Anforderung 1", null, 1));

        sa.starten();

        assertThat(sa.getStatus()).isEqualTo(SchaetzanforderungStatus.IN_SCHAETZUNG);
    }

    @Example
    @Tag("Feature: schaetztool, Property 6: Schätzanforderung-Statusübergänge sind gültig")
    void aufGeschaetztSetzenWechseltVonInSchaetzungZuGeschaetzt() {
        var sa = erstelleSchaetzanforderung();
        sa.schaetzerHinzufuegen(List.of(new EmailAdresse("schaetzer@example.com")));
        sa.gruppeHinzufuegen(new Anforderungsgruppe("Gruppe 1", null, 1));
        var gruppe = sa.getGruppen().getFirst();
        sa.anforderungHinzufuegen(gruppe.getId(), new Anforderung("Anforderung 1", null, 1));
        sa.starten();

        sa.aufGeschaetztSetzen();

        assertThat(sa.getStatus()).isEqualTo(SchaetzanforderungStatus.GESCHAETZT);
    }

    @Example
    @Tag("Feature: schaetztool, Property 6: Schätzanforderung-Statusübergänge sind gültig")
    void abschliessenWechseltVonGeschaetztZuAbgeschlossen() {
        var sa = erstelleSchaetzanforderung();
        sa.schaetzerHinzufuegen(List.of(new EmailAdresse("schaetzer@example.com")));
        sa.gruppeHinzufuegen(new Anforderungsgruppe("Gruppe 1", null, 1));
        var gruppe = sa.getGruppen().getFirst();
        sa.anforderungHinzufuegen(gruppe.getId(), new Anforderung("Anforderung 1", null, 1));
        sa.starten();
        sa.aufGeschaetztSetzen();

        sa.abschliessen();

        assertThat(sa.getStatus()).isEqualTo(SchaetzanforderungStatus.ABGESCHLOSSEN);
    }

    // ── Ungültige Übergänge ──────────────────────────────────────────────

    @Example
    @Tag("Feature: schaetztool, Property 6: Schätzanforderung-Statusübergänge sind gültig")
    void aufGeschaetztSetzenVonNeuWirdAbgelehnt() {
        var sa = erstelleSchaetzanforderung();

        assertThatThrownBy(sa::aufGeschaetztSetzen)
                .isInstanceOf(UngueltigerStatusuebergangException.class);
    }

    @Example
    @Tag("Feature: schaetztool, Property 6: Schätzanforderung-Statusübergänge sind gültig")
    void abschliessenVonNeuWirdAbgelehnt() {
        var sa = erstelleSchaetzanforderung();

        assertThatThrownBy(sa::abschliessen)
                .isInstanceOf(UngueltigerStatusuebergangException.class);
    }

    @Example
    @Tag("Feature: schaetztool, Property 6: Schätzanforderung-Statusübergänge sind gültig")
    void abschliessenVonInSchaetzungWirdAbgelehnt() {
        var sa = erstelleSchaetzanforderung();
        sa.schaetzerHinzufuegen(List.of(new EmailAdresse("schaetzer@example.com")));
        sa.gruppeHinzufuegen(new Anforderungsgruppe("Gruppe 1", null, 1));
        var gruppe = sa.getGruppen().getFirst();
        sa.anforderungHinzufuegen(gruppe.getId(), new Anforderung("Anforderung 1", null, 1));
        sa.starten();

        assertThatThrownBy(sa::abschliessen)
                .isInstanceOf(UngueltigerStatusuebergangException.class);
    }

    @Example
    @Tag("Feature: schaetztool, Property 6: Schätzanforderung-Statusübergänge sind gültig")
    void startenVonInSchaetzungWirdAbgelehnt() {
        var sa = erstelleSchaetzanforderung();
        sa.schaetzerHinzufuegen(List.of(new EmailAdresse("schaetzer@example.com")));
        sa.gruppeHinzufuegen(new Anforderungsgruppe("Gruppe 1", null, 1));
        var gruppe = sa.getGruppen().getFirst();
        sa.anforderungHinzufuegen(gruppe.getId(), new Anforderung("Anforderung 1", null, 1));
        sa.starten();

        assertThatThrownBy(sa::starten)
                .isInstanceOf(UngueltigerStatusuebergangException.class);
    }

    // ── ABGESCHLOSSEN akzeptiert keine Änderungen ────────────────────────

    @Example
    @Tag("Feature: schaetztool, Property 6: Schätzanforderung-Statusübergänge sind gültig")
    void abgeschlosseneSchaetzanforderungLehntStartenAb() {
        var sa = erstelleSchaetzanforderung();
        sa.schaetzerHinzufuegen(List.of(new EmailAdresse("schaetzer@example.com")));
        sa.gruppeHinzufuegen(new Anforderungsgruppe("Gruppe 1", null, 1));
        var gruppe = sa.getGruppen().getFirst();
        sa.anforderungHinzufuegen(gruppe.getId(), new Anforderung("Anforderung 1", null, 1));
        sa.starten();
        sa.aufGeschaetztSetzen();
        sa.abschliessen();

        assertThatThrownBy(sa::starten)
                .isInstanceOf(SchaetzanforderungAbgeschlossenException.class);
    }

    @Example
    @Tag("Feature: schaetztool, Property 6: Schätzanforderung-Statusübergänge sind gültig")
    void abgeschlosseneSchaetzanforderungLehntAufGeschaetztSetzenAb() {
        var sa = erstelleSchaetzanforderung();
        sa.schaetzerHinzufuegen(List.of(new EmailAdresse("schaetzer@example.com")));
        sa.gruppeHinzufuegen(new Anforderungsgruppe("Gruppe 1", null, 1));
        var gruppe = sa.getGruppen().getFirst();
        sa.anforderungHinzufuegen(gruppe.getId(), new Anforderung("Anforderung 1", null, 1));
        sa.starten();
        sa.aufGeschaetztSetzen();
        sa.abschliessen();

        assertThatThrownBy(sa::aufGeschaetztSetzen)
                .isInstanceOf(SchaetzanforderungAbgeschlossenException.class);
    }

    @Example
    @Tag("Feature: schaetztool, Property 6: Schätzanforderung-Statusübergänge sind gültig")
    void abgeschlosseneSchaetzanforderungLehntAbschliessenAb() {
        var sa = erstelleSchaetzanforderung();
        sa.schaetzerHinzufuegen(List.of(new EmailAdresse("schaetzer@example.com")));
        sa.gruppeHinzufuegen(new Anforderungsgruppe("Gruppe 1", null, 1));
        var gruppe = sa.getGruppen().getFirst();
        sa.anforderungHinzufuegen(gruppe.getId(), new Anforderung("Anforderung 1", null, 1));
        sa.starten();
        sa.aufGeschaetztSetzen();
        sa.abschliessen();

        assertThatThrownBy(sa::abschliessen)
                .isInstanceOf(SchaetzanforderungAbgeschlossenException.class);
    }

    @Example
    @Tag("Feature: schaetztool, Property 6: Schätzanforderung-Statusübergänge sind gültig")
    void abgeschlosseneSchaetzanforderungLehntGruppeHinzufuegenAb() {
        var sa = erstelleSchaetzanforderung();
        sa.schaetzerHinzufuegen(List.of(new EmailAdresse("schaetzer@example.com")));
        sa.gruppeHinzufuegen(new Anforderungsgruppe("Gruppe 1", null, 1));
        var gruppe = sa.getGruppen().getFirst();
        sa.anforderungHinzufuegen(gruppe.getId(), new Anforderung("Anforderung 1", null, 1));
        sa.starten();
        sa.aufGeschaetztSetzen();
        sa.abschliessen();

        assertThatThrownBy(() -> sa.gruppeHinzufuegen(new Anforderungsgruppe("Neue Gruppe", null, 2)))
                .isInstanceOf(SchaetzanforderungAbgeschlossenException.class);
    }

    @Example
    @Tag("Feature: schaetztool, Property 6: Schätzanforderung-Statusübergänge sind gültig")
    void abgeschlosseneSchaetzanforderungLehntSchaetzerHinzufuegenAb() {
        var sa = erstelleSchaetzanforderung();
        sa.schaetzerHinzufuegen(List.of(new EmailAdresse("schaetzer@example.com")));
        sa.gruppeHinzufuegen(new Anforderungsgruppe("Gruppe 1", null, 1));
        var gruppe = sa.getGruppen().getFirst();
        sa.anforderungHinzufuegen(gruppe.getId(), new Anforderung("Anforderung 1", null, 1));
        sa.starten();
        sa.aufGeschaetztSetzen();
        sa.abschliessen();

        assertThatThrownBy(() -> sa.schaetzerHinzufuegen(List.of(new EmailAdresse("neu@example.com"))))
                .isInstanceOf(SchaetzanforderungAbgeschlossenException.class);
    }

    // ── Property-Test: Zufällige ungültige Übergänge ─────────────────────

    @Property(tries = 100)
    @Tag("Feature: schaetztool, Property 6: Schätzanforderung-Statusübergänge sind gültig")
    void ungueltigeUebergaengeWerdenAbgelehnt(
            @ForAll("ungueltigeUebergaenge") StatusUebergang uebergang
    ) {
        var sa = erstelleSchaetzanforderung();
        sa.schaetzerHinzufuegen(List.of(new EmailAdresse("schaetzer@example.com")));
        sa.gruppeHinzufuegen(new Anforderungsgruppe("Gruppe 1", null, 1));
        var gruppe = sa.getGruppen().getFirst();
        sa.anforderungHinzufuegen(gruppe.getId(), new Anforderung("Anforderung 1", null, 1));

        // Bringe die Schätzanforderung in den Ausgangsstatus
        bringeInStatus(sa, uebergang.von());

        // Versuche den ungültigen Übergang
        assertThatThrownBy(() -> fuehreUebergangAus(sa, uebergang.nach()))
                .isInstanceOf(SchaetztoolDomainException.class);
    }

    @Provide
    Arbitrary<StatusUebergang> ungueltigeUebergaenge() {
        return Arbitraries.of(
                // Von NEU: nur starten() ist erlaubt
                new StatusUebergang(SchaetzanforderungStatus.NEU, SchaetzanforderungStatus.GESCHAETZT),
                new StatusUebergang(SchaetzanforderungStatus.NEU, SchaetzanforderungStatus.ABGESCHLOSSEN),
                // Von IN_SCHAETZUNG: nur aufGeschaetztSetzen() ist erlaubt
                new StatusUebergang(SchaetzanforderungStatus.IN_SCHAETZUNG, SchaetzanforderungStatus.NEU),
                new StatusUebergang(SchaetzanforderungStatus.IN_SCHAETZUNG, SchaetzanforderungStatus.ABGESCHLOSSEN),
                // Von GESCHAETZT: nur abschliessen() ist erlaubt
                new StatusUebergang(SchaetzanforderungStatus.GESCHAETZT, SchaetzanforderungStatus.NEU),
                new StatusUebergang(SchaetzanforderungStatus.GESCHAETZT, SchaetzanforderungStatus.IN_SCHAETZUNG),
                // Von ABGESCHLOSSEN: nichts erlaubt
                new StatusUebergang(SchaetzanforderungStatus.ABGESCHLOSSEN, SchaetzanforderungStatus.NEU),
                new StatusUebergang(SchaetzanforderungStatus.ABGESCHLOSSEN, SchaetzanforderungStatus.IN_SCHAETZUNG),
                new StatusUebergang(SchaetzanforderungStatus.ABGESCHLOSSEN, SchaetzanforderungStatus.GESCHAETZT)
        );
    }

    private void bringeInStatus(Schaetzanforderung sa, SchaetzanforderungStatus zielStatus) {
        switch (zielStatus) {
            case NEU -> { /* bereits im Ausgangsstatus */ }
            case IN_SCHAETZUNG -> sa.starten();
            case GESCHAETZT -> {
                sa.starten();
                sa.aufGeschaetztSetzen();
            }
            case ABGESCHLOSSEN -> {
                sa.starten();
                sa.aufGeschaetztSetzen();
                sa.abschliessen();
            }
        }
    }

    private void fuehreUebergangAus(Schaetzanforderung sa, SchaetzanforderungStatus zielStatus) {
        switch (zielStatus) {
            case NEU -> throw new UngueltigerStatusuebergangException(
                    "Rückkehr zu NEU ist nicht erlaubt");
            case IN_SCHAETZUNG -> sa.starten();
            case GESCHAETZT -> sa.aufGeschaetztSetzen();
            case ABGESCHLOSSEN -> sa.abschliessen();
        }
    }

    record StatusUebergang(SchaetzanforderungStatus von, SchaetzanforderungStatus nach) {}
}
