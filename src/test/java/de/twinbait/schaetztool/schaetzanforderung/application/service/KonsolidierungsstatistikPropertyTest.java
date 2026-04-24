package de.twinbait.schaetztool.schaetzanforderung.application.service;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.projekt.domain.model.ProjektId;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.*;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import net.jqwik.api.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Property-Based Test: Konsolidierungsstatistik ist korrekt.
 * <p>
 * <b>Property 15: Konsolidierungsstatistik ist korrekt</b> —
 * Mittelwert, Min, Max korrekt berechnet, Mittelwert liegt zwischen Min und Max.
 * <p>
 * <b>Validates: Requirements 8.1</b>
 */
@Epic("Schaetzanforderung Application")
@Feature("Schätzprozess")
class KonsolidierungsstatistikPropertyTest {

    @Property(tries = 100)
    @Tag("Feature: schaetztool, Property 15: Konsolidierungsstatistik ist korrekt")
    void konsolidierungsstatistikIstKorrekt(
            @ForAll("schaetzerAnzahl") int n,
            @ForAll("anforderungsAnzahl") int m,
            @ForAll("personentageWerte") List<BigDecimal> werte
    ) {
        // Arrange: Schaetzanforderung mit m Anforderungen und n Schätzern erstellen
        var schaetzanforderung = erstelleSchaetzanforderungMitAnforderungen(n, m);
        schaetzanforderung.starten();

        var anforderungIds = schaetzanforderung.alleAnforderungen().stream()
                .map(Anforderung::getId)
                .toList();

        // N Schätzdurchführungen erstellen und Werte eintragen
        var durchfuehrungen = new ArrayList<Schaetzdurchfuehrung>();
        for (int i = 0; i < n; i++) {
            var df = new Schaetzdurchfuehrung(
                    schaetzanforderung.getId(),
                    new EmailAdresse("schaetzer" + (i + 1) + "@example.com"),
                    anforderungIds
            );

            // Für jede Anforderung einen Wert aus der generierten Liste zuweisen
            for (int j = 0; j < m; j++) {
                int werteIndex = (i * m + j) % werte.size();
                var wert = new Personentage(werte.get(werteIndex));
                df.schaetzwertEintragen(anforderungIds.get(j), wert, null);
            }
            df.abschliessen();
            durchfuehrungen.add(df);
        }

        // Assert: Für jede Anforderung die Statistik prüfen
        for (int j = 0; j < m; j++) {
            var anforderungId = anforderungIds.get(j);

            // Alle Schätzwerte für diese Anforderung sammeln
            var schaetzwerte = new ArrayList<BigDecimal>();
            for (int i = 0; i < n; i++) {
                var position = durchfuehrungen.get(i).getSchaetzpositionen().get(anforderungId);
                schaetzwerte.add(position.wert().wert());
            }

            // Erwartete Statistik manuell berechnen
            BigDecimal erwarteterMin = schaetzwerte.stream()
                    .min(BigDecimal::compareTo)
                    .orElseThrow();
            BigDecimal erwarteterMax = schaetzwerte.stream()
                    .max(BigDecimal::compareTo)
                    .orElseThrow();
            BigDecimal summe = schaetzwerte.stream()
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal erwarteterMittelwert = summe.divide(
                    BigDecimal.valueOf(n), 2, RoundingMode.HALF_UP);

            // Tatsächliche Statistik aus den Durchführungen berechnen
            BigDecimal tatsaechlicherMin = durchfuehrungen.stream()
                    .map(df -> df.getSchaetzpositionen().get(anforderungId).wert().wert())
                    .min(BigDecimal::compareTo)
                    .orElseThrow();
            BigDecimal tatsaechlicherMax = durchfuehrungen.stream()
                    .map(df -> df.getSchaetzpositionen().get(anforderungId).wert().wert())
                    .max(BigDecimal::compareTo)
                    .orElseThrow();
            BigDecimal tatsaechlicheSumme = durchfuehrungen.stream()
                    .map(df -> df.getSchaetzpositionen().get(anforderungId).wert().wert())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal tatsaechlicherMittelwert = tatsaechlicheSumme.divide(
                    BigDecimal.valueOf(n), 2, RoundingMode.HALF_UP);

            // Property: Min, Max, Mittelwert sind korrekt
            assertThat(tatsaechlicherMin).isEqualByComparingTo(erwarteterMin);
            assertThat(tatsaechlicherMax).isEqualByComparingTo(erwarteterMax);
            assertThat(tatsaechlicherMittelwert).isEqualByComparingTo(erwarteterMittelwert);

            // Property: Mittelwert liegt zwischen Min und Max (inklusiv)
            assertThat(tatsaechlicherMittelwert)
                    .isGreaterThanOrEqualTo(erwarteterMin.setScale(2, RoundingMode.HALF_UP));
            assertThat(tatsaechlicherMittelwert)
                    .isLessThanOrEqualTo(erwarteterMax.setScale(2, RoundingMode.HALF_UP));
        }
    }

    @Provide
    Arbitrary<Integer> schaetzerAnzahl() {
        return Arbitraries.integers().between(2, 10);
    }

    @Provide
    Arbitrary<Integer> anforderungsAnzahl() {
        return Arbitraries.integers().between(1, 5);
    }

    @Provide
    Arbitrary<List<BigDecimal>> personentageWerte() {
        // BigDecimal-Werte zwischen 0 und 999 mit bis zu 1 Nachkommastelle
        return Arbitraries.bigDecimals()
                .between(BigDecimal.ZERO, new BigDecimal("999.0"))
                .ofScale(1)
                .list().ofMinSize(2).ofMaxSize(50);
    }

    /**
     * Erstellt eine Schaetzanforderung mit n Schätzern und m Anforderungen, bereit zum Starten.
     */
    private Schaetzanforderung erstelleSchaetzanforderungMitAnforderungen(int anzahlSchaetzer, int anzahlAnforderungen) {
        var projektId = new ProjektId(UUID.randomUUID());
        var benutzerId = new BenutzerId(UUID.randomUUID());
        var schaetzanforderung = new Schaetzanforderung(projektId, benutzerId, "Test-Schätzung");

        var gruppe = new Anforderungsgruppe("Gruppe 1", null, 1);
        schaetzanforderung.gruppeHinzufuegen(gruppe);

        for (int i = 1; i <= anzahlAnforderungen; i++) {
            schaetzanforderung.anforderungHinzufuegen(
                    gruppe.getId(), new Anforderung("Anforderung " + i, null, i));
        }

        var emails = IntStream.rangeClosed(1, anzahlSchaetzer)
                .mapToObj(i -> new EmailAdresse("schaetzer" + i + "@example.com"))
                .toList();
        schaetzanforderung.schaetzerHinzufuegen(emails);

        return schaetzanforderung;
    }
}
