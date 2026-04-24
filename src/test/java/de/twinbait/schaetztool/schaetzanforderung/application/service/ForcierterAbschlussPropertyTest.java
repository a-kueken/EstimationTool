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
 * Property-Based Test: Forcierter Abschluss schließt alle Durchführungen.
 * <p>
 * <b>Property 13: Forcierter Abschluss schließt alle Durchführungen</b> —
 * Manuelles Setzen auf GESCHAETZT schließt alle Durchführungen.
 * <p>
 * <b>Validates: Requirements 6.5, 7.2</b>
 */
@Epic("Schaetzanforderung Application")
@Feature("Schätzprozess")
class ForcierterAbschlussPropertyTest {

    @Property(tries = 100)
    @Tag("Feature: schaetztool, Property 13: Forcierter Abschluss schließt alle Durchführungen")
    void forcierterAbschlussSchliesstAlleDurchfuehrungen(
            @ForAll("schaetzerAnzahl") int n,
            @ForAll("statusVerteilung") List<Integer> statusCodes
    ) {
        // Arrange: Schaetzanforderung mit Gruppe und Anforderung erstellen
        var schaetzanforderung = erstelleStartbareSchaetzanforderung(n);

        // Starten → Status wird IN_SCHAETZUNG
        schaetzanforderung.starten();
        assertThat(schaetzanforderung.getStatus()).isEqualTo(SchaetzanforderungStatus.IN_SCHAETZUNG);

        // Anforderungs-IDs für die Durchführungen
        var anforderungIds = schaetzanforderung.alleAnforderungen().stream()
                .map(Anforderung::getId)
                .toList();

        // N Schätzdurchführungen erstellen mit zufälligen Ausgangsstatus
        var durchfuehrungen = new ArrayList<Schaetzdurchfuehrung>();
        for (int i = 0; i < n; i++) {
            var df = new Schaetzdurchfuehrung(
                    schaetzanforderung.getId(),
                    new EmailAdresse("schaetzer" + (i + 1) + "@example.com"),
                    anforderungIds
            );

            // Status zufällig setzen: 0=OFFEN, 1=IN_BEARBEITUNG, 2=ABGESCHLOSSEN
            int statusCode = statusCodes.get(i % statusCodes.size());
            switch (statusCode) {
                case 1 -> {
                    // IN_BEARBEITUNG: mindestens einen Wert eintragen
                    df.schaetzwertEintragen(anforderungIds.getFirst(),
                            new Personentage(BigDecimal.ONE), null);
                }
                case 2 -> {
                    // ABGESCHLOSSEN: Werte eintragen und abschließen
                    for (var anfId : anforderungIds) {
                        df.schaetzwertEintragen(anfId,
                                new Personentage(BigDecimal.ONE), null);
                    }
                    df.abschliessen();
                }
                default -> {
                    // OFFEN: nichts tun
                }
            }

            durchfuehrungen.add(df);
        }

        // Act: forcedAbschliessen() auf jeder Durchführung aufrufen
        for (var df : durchfuehrungen) {
            df.forcedAbschliessen();
        }

        // Schaetzanforderung auf GESCHAETZT setzen
        schaetzanforderung.aufGeschaetztSetzen();

        // Assert: Alle Durchführungen haben Status ABGESCHLOSSEN
        assertThat(durchfuehrungen)
                .allSatisfy(df ->
                        assertThat(df.getStatus()).isEqualTo(SchaetzdurchfuehrungStatus.ABGESCHLOSSEN));

        // Assert: Schaetzanforderung hat Status GESCHAETZT
        assertThat(schaetzanforderung.getStatus()).isEqualTo(SchaetzanforderungStatus.GESCHAETZT);
    }

    @Provide
    Arbitrary<Integer> schaetzerAnzahl() {
        return Arbitraries.integers().between(1, 10);
    }

    @Provide
    Arbitrary<List<Integer>> statusVerteilung() {
        // Liste von Status-Codes (0=OFFEN, 1=IN_BEARBEITUNG, 2=ABGESCHLOSSEN)
        return Arbitraries.integers().between(0, 2)
                .list().ofMinSize(1).ofMaxSize(10);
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
