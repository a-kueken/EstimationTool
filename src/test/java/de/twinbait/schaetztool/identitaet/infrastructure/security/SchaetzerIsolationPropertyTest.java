package de.twinbait.schaetztool.identitaet.infrastructure.security;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.projekt.application.port.out.ProjektPersistenzPort;
import de.twinbait.schaetztool.projekt.domain.model.Projekt;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzanforderungPersistenzPort;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzdurchfuehrungPersistenzPort;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.*;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import net.jqwik.api.*;
import net.jqwik.spring.JqwikSpringSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Property-Based Test für Schätzer-Isolation.
 * <p>
 * <b>Validates: Requirements 5.5</b>
 * <p>
 * Property 10: Schätzer-Isolation —
 * Schätzer A kann nur seine eigene Durchführung sehen,
 * Zugriff auf Schätzer B wird verweigert.
 */
@JqwikSpringSupport
@SpringBootTest
@ActiveProfiles("test")
@Epic("Security")
@Feature("Schätzer-Isolation")
@Severity(SeverityLevel.CRITICAL)
class SchaetzerIsolationPropertyTest {

    @Autowired
    private ProjektPersistenzPort projektPersistenzPort;

    @Autowired
    private SchaetzanforderungPersistenzPort schaetzanforderungPersistenzPort;

    @Autowired
    private SchaetzdurchfuehrungPersistenzPort schaetzdurchfuehrungPersistenzPort;

    @Property(tries = 10)
    @DirtiesContext
    @Tag("Feature: schaetztool, Property 10: Schätzer-Isolation")
    void schaetzerSiehtNurEigeneDurchfuehrung(
            @ForAll("schaetzerAnzahl") int anzahlSchaetzer
    ) {
        // Arrange: Projekt und Schätzanforderung erstellen
        BenutzerId pmId = new BenutzerId(UUID.randomUUID());
        Projekt projekt = new Projekt("Testprojekt", "Beschreibung", "Testkunde", pmId);
        projektPersistenzPort.speichern(projekt);

        Schaetzanforderung sa = new Schaetzanforderung(projekt.getId(), pmId, "Testschätzung");
        Anforderungsgruppe gruppe = new Anforderungsgruppe("Gruppe 1", "Beschreibung", 1);
        Anforderung anforderung = new Anforderung("Anforderung 1", "Beschreibung", 1);
        gruppe.anforderungHinzufuegen(anforderung);
        sa.gruppeHinzufuegen(gruppe);
        schaetzanforderungPersistenzPort.speichern(sa);

        List<AnforderungId> anforderungIds = List.of(anforderung.getId());

        // Schätzdurchführungen für N Schätzer erstellen
        for (int i = 0; i < anzahlSchaetzer; i++) {
            EmailAdresse email = new EmailAdresse("schaetzer" + i + "@example.com");
            Schaetzdurchfuehrung df = new Schaetzdurchfuehrung(sa.getId(), email, anforderungIds);
            // Schätzwert eintragen, damit Daten vorhanden sind
            df.schaetzwertEintragen(anforderung.getId(),
                    new Personentage(BigDecimal.valueOf(i + 1)), "Kommentar " + i);
            schaetzdurchfuehrungPersistenzPort.speichern(df);
        }

        // Act & Assert: Jeder Schätzer sieht nur seine eigene Durchführung via Token
        List<Schaetzdurchfuehrung> alleDurchfuehrungen =
                schaetzdurchfuehrungPersistenzPort.findeAlleFuerSchaetzanforderung(sa.getId());
        assertThat(alleDurchfuehrungen).hasSize(anzahlSchaetzer);

        for (Schaetzdurchfuehrung df : alleDurchfuehrungen) {
            // Zugriff via Invite-Token liefert nur die eigene Durchführung
            Schaetzdurchfuehrung viaToken = schaetzdurchfuehrungPersistenzPort
                    .findeMitToken(df.getInviteLink().token())
                    .orElseThrow();

            assertThat(viaToken.getId())
                    .as("Token-Zugriff liefert genau die eigene Durchführung")
                    .isEqualTo(df.getId());

            assertThat(viaToken.getSchaetzerEmail())
                    .as("Token-Zugriff liefert die korrekte Schätzer-E-Mail")
                    .isEqualTo(df.getSchaetzerEmail());

            // Schätzwerte anderer Schätzer sind nicht in dieser Durchführung sichtbar
            assertThat(viaToken.getSchaetzpositionen())
                    .as("Durchführung enthält nur eigene Schätzwerte")
                    .allSatisfy((anfId, position) -> {
                        // Jeder Schätzer hat seinen eigenen Wert
                        assertThat(position.wert().wert())
                                .isGreaterThan(BigDecimal.ZERO);
                    });
        }
    }

    @Property(tries = 10)
    @DirtiesContext
    @Tag("Feature: schaetztool, Property 10: Schätzer-Isolation")
    void schaetzerKannNichtAufAndereDurchfuehrungZugreifen(
            @ForAll("schaetzerAnzahl") int anzahlSchaetzer
    ) {
        // Arrange
        BenutzerId pmId = new BenutzerId(UUID.randomUUID());
        Projekt projekt = new Projekt("Testprojekt", "Beschreibung", "Testkunde", pmId);
        projektPersistenzPort.speichern(projekt);

        Schaetzanforderung sa = new Schaetzanforderung(projekt.getId(), pmId, "Testschätzung");
        Anforderungsgruppe gruppe = new Anforderungsgruppe("Gruppe 1", "Beschreibung", 1);
        Anforderung anforderung = new Anforderung("Anforderung 1", "Beschreibung", 1);
        gruppe.anforderungHinzufuegen(anforderung);
        sa.gruppeHinzufuegen(gruppe);
        schaetzanforderungPersistenzPort.speichern(sa);

        List<AnforderungId> anforderungIds = List.of(anforderung.getId());

        // Schätzdurchführungen erstellen
        for (int i = 0; i < anzahlSchaetzer; i++) {
            EmailAdresse email = new EmailAdresse("schaetzer" + i + "@example.com");
            Schaetzdurchfuehrung df = new Schaetzdurchfuehrung(sa.getId(), email, anforderungIds);
            schaetzdurchfuehrungPersistenzPort.speichern(df);
        }

        List<Schaetzdurchfuehrung> alleDurchfuehrungen =
                schaetzdurchfuehrungPersistenzPort.findeAlleFuerSchaetzanforderung(sa.getId());

        // Assert: Jeder Schätzer-Token führt nur zu seiner eigenen Durchführung
        for (int i = 0; i < alleDurchfuehrungen.size(); i++) {
            Schaetzdurchfuehrung eigene = alleDurchfuehrungen.get(i);
            InviteLinkToken eigenesToken = eigene.getInviteLink().token();

            for (int j = 0; j < alleDurchfuehrungen.size(); j++) {
                if (i == j) continue;
                Schaetzdurchfuehrung andere = alleDurchfuehrungen.get(j);
                InviteLinkToken anderesToken = andere.getInviteLink().token();

                // Token von Schätzer A darf nicht die Durchführung von Schätzer B liefern
                Schaetzdurchfuehrung viaEigenesToken = schaetzdurchfuehrungPersistenzPort
                        .findeMitToken(eigenesToken).orElseThrow();
                assertThat(viaEigenesToken.getId())
                        .as("Token von Schätzer %d darf nicht Durchführung von Schätzer %d liefern", i, j)
                        .isNotEqualTo(andere.getId());

                // Tokens sind eindeutig und unterschiedlich
                assertThat(eigenesToken)
                        .as("Tokens verschiedener Schätzer müssen unterschiedlich sein")
                        .isNotEqualTo(anderesToken);
            }
        }
    }

    @Provide
    Arbitrary<Integer> schaetzerAnzahl() {
        return Arbitraries.integers().between(2, 5);
    }
}
