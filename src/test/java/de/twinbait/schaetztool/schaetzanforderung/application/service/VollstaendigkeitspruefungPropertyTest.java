package de.twinbait.schaetztool.schaetzanforderung.application.service;

import de.twinbait.schaetztool.schaetzanforderung.domain.model.*;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import net.jqwik.api.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Property-Based Test: Vollständigkeitsprüfung der Schätzdurchführung.
 * <p>
 * <b>Property 16: Vollständigkeitsprüfung der Schätzdurchführung</b> —
 * {@code istVollstaendig()} genau dann true wenn K=N, Fortschritt K/N korrekt.
 * <p>
 * <b>Validates: Requirements 6.1, 7.4</b>
 */
@Epic("Schaetzanforderung Application")
@Feature("Schätzprozess")
class VollstaendigkeitspruefungPropertyTest {

    @Property(tries = 100)
    @Tag("Feature: schaetztool, Property 16: Vollständigkeitsprüfung der Schätzdurchführung")
    void istVollstaendigGenauDannWennAlleAnforderungenGeschaetzt(
            @ForAll("gesamtAnzahl") int n,
            @ForAll("geschaetzteAnzahl") int k
    ) {
        // Clamp k to [0, n]
        int tatsaechlichGeschaetzt = Math.min(k, n);

        // Arrange: N Anforderungs-IDs erzeugen
        var anforderungIds = IntStream.rangeClosed(1, n)
                .mapToObj(i -> new AnforderungId(UUID.randomUUID()))
                .toList();

        // Schaetzdurchfuehrung erstellen
        var durchfuehrung = new Schaetzdurchfuehrung(
                new SchaetzanforderungId(UUID.randomUUID()),
                new EmailAdresse("schaetzer@example.com"),
                anforderungIds
        );

        // K Schätzwerte eintragen
        for (int i = 0; i < tatsaechlichGeschaetzt; i++) {
            durchfuehrung.schaetzwertEintragen(
                    anforderungIds.get(i),
                    new Personentage(BigDecimal.ONE),
                    null
            );
        }

        // Assert: istVollstaendig(N) == (K == N)
        assertThat(durchfuehrung.istVollstaendig(n))
                .as("istVollstaendig(%d) sollte %s sein bei %d von %d geschätzten Anforderungen",
                        n, tatsaechlichGeschaetzt == n, tatsaechlichGeschaetzt, n)
                .isEqualTo(tatsaechlichGeschaetzt == n);

        // Assert: anzahlGeschaetzterAnforderungen() == K
        assertThat(durchfuehrung.anzahlGeschaetzterAnforderungen())
                .as("anzahlGeschaetzterAnforderungen() sollte %d sein", tatsaechlichGeschaetzt)
                .isEqualTo(tatsaechlichGeschaetzt);
    }

    @Provide
    Arbitrary<Integer> gesamtAnzahl() {
        return Arbitraries.integers().between(1, 10);
    }

    @Provide
    Arbitrary<Integer> geschaetzteAnzahl() {
        return Arbitraries.integers().between(0, 10);
    }
}
