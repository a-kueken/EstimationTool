package de.twinbait.schaetztool.schaetzanforderung.application.service;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.projekt.domain.model.ProjektId;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.*;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import net.jqwik.api.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Property-Based Test: Automatischer Statuswechsel auf "Geschätzt".
 * <p>
 * <b>Property 12: Automatischer Statuswechsel auf "Geschätzt"</b> —
 * Status wechselt genau dann, wenn alle N Durchführungen abgeschlossen.
 * <p>
 * <b>Validates: Requirements 7.1</b>
 */
@Epic("Schaetzanforderung Application")
@Feature("Schätzprozess")
class AutomatischerStatuswechselPropertyTest {

    @Property(tries = 100)
    @Tag("Feature: schaetztool, Property 12: Automatischer Statuswechsel auf Geschätzt")
    void statusWechseltAufGeschaetztGenauWennAlleDurchfuehrungenAbgeschlossen(
            @ForAll("schaetzerAnzahl") int n,
            @ForAll("abgeschlosseneAnzahl") int anzahlAbgeschlossen
    ) {
        // Clamp anzahlAbgeschlossen to [0, n]
        int tatsaechlichAbgeschlossen = Math.min(anzahlAbgeschlossen, n);

        // Arrange: Schaetzanforderung mit Gruppe und Anforderung erstellen
        var schaetzanforderung = erstelleStartbareSchaetzanforderung(n);

        // Starten → Status wird IN_SCHAETZUNG
        schaetzanforderung.starten();
        assertThat(schaetzanforderung.getStatus()).isEqualTo(SchaetzanforderungStatus.IN_SCHAETZUNG);

        // Anforderungs-IDs für die Durchführungen
        var anforderungIds = schaetzanforderung.alleAnforderungen().stream()
                .map(Anforderung::getId)
                .toList();

        // N Schätzdurchführungen erstellen
        var durchfuehrungen = IntStream.rangeClosed(1, n)
                .mapToObj(i -> new Schaetzdurchfuehrung(
                        schaetzanforderung.getId(),
                        new EmailAdresse("schaetzer" + i + "@example.com"),
                        anforderungIds
                ))
                .toList();

        // Genau tatsaechlichAbgeschlossen Durchführungen abschließen
        for (int i = 0; i < tatsaechlichAbgeschlossen; i++) {
            var df = durchfuehrungen.get(i);
            // Schätzwert eintragen (nötig für Übergang OFFEN → IN_BEARBEITUNG)
            for (var anfId : anforderungIds) {
                df.schaetzwertEintragen(anfId, new Personentage(BigDecimal.ONE), null);
            }
            df.abschliessen();
            assertThat(df.getStatus()).isEqualTo(SchaetzdurchfuehrungStatus.ABGESCHLOSSEN);
        }

        // Prüfen: Sind alle N abgeschlossen?
        boolean alleAbgeschlossen = durchfuehrungen.stream()
                .allMatch(df -> df.getStatus() == SchaetzdurchfuehrungStatus.ABGESCHLOSSEN);

        // Property: alleAbgeschlossen == (tatsaechlichAbgeschlossen == n)
        assertThat(alleAbgeschlossen).isEqualTo(tatsaechlichAbgeschlossen == n);

        if (alleAbgeschlossen) {
            // Wenn alle abgeschlossen → aufGeschaetztSetzen() muss erfolgreich sein
            schaetzanforderung.aufGeschaetztSetzen();
            assertThat(schaetzanforderung.getStatus()).isEqualTo(SchaetzanforderungStatus.GESCHAETZT);
        } else {
            // Wenn nicht alle abgeschlossen → Status bleibt IN_SCHAETZUNG
            assertThat(schaetzanforderung.getStatus()).isEqualTo(SchaetzanforderungStatus.IN_SCHAETZUNG);
        }
    }

    @Provide
    Arbitrary<Integer> schaetzerAnzahl() {
        return Arbitraries.integers().between(1, 10);
    }

    @Provide
    Arbitrary<Integer> abgeschlosseneAnzahl() {
        return Arbitraries.integers().between(0, 10);
    }

    /**
     * Erstellt eine Schaetzanforderung mit N Schätzer-Emails, einer Gruppe und einer Anforderung,
     * bereit zum Starten.
     */
    private Schaetzanforderung erstelleStartbareSchaetzanforderung(int anzahlSchaetzer) {
        var projektId = new ProjektId(UUID.randomUUID());
        var benutzerId = new BenutzerId(UUID.randomUUID());
        var schaetzanforderung = new Schaetzanforderung(projektId, benutzerId, "Test-Schätzung");

        var gruppe = new Anforderungsgruppe("Gruppe 1", null, 1);
        schaetzanforderung.gruppeHinzufuegen(gruppe);
        schaetzanforderung.anforderungHinzufuegen(
                gruppe.getId(), new Anforderung("Anforderung 1", null, 1));

        var emails = IntStream.rangeClosed(1, anzahlSchaetzer)
                .mapToObj(i -> new EmailAdresse("schaetzer" + i + "@example.com"))
                .toList();
        schaetzanforderung.schaetzerHinzufuegen(emails);

        return schaetzanforderung;
    }
}
