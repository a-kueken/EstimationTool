package de.twinbait.schaetztool.schaetzanforderung.infrastructure.persistence;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.projekt.application.port.out.ProjektPersistenzPort;
import de.twinbait.schaetztool.projekt.domain.model.Projekt;
import de.twinbait.schaetztool.projekt.domain.model.ProjektId;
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

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Property-Based Test für kaskadierendes Löschen auf Persistenz-Ebene.
 * <p>
 * <b>Validates: Requirements 1.3, 2.3, 3.4</b>
 * <p>
 * Property 11: Kaskadierendes Löschen bewahrt referentielle Integrität —
 * Nach dem Löschen eines Projekts existieren keine verwaisten Schätzanforderungen,
 * Anforderungsgruppen, Anforderungen oder Schätzdurchführungen mehr,
 * die auf dieses Projekt verweisen.
 */
@JqwikSpringSupport
@SpringBootTest
@ActiveProfiles("test")
@Epic("Infrastructure Persistence")
@Feature("Kaskadierendes Löschen")
@Severity(SeverityLevel.CRITICAL)
class KaskadierendesLoeschenPropertyTest {

    @Autowired
    private ProjektPersistenzPort projektPersistenzPort;

    @Autowired
    private SchaetzanforderungPersistenzPort schaetzanforderungPersistenzPort;

    @Autowired
    private SchaetzdurchfuehrungPersistenzPort schaetzdurchfuehrungPersistenzPort;

    @Property(tries = 10)
    @DirtiesContext
    @Tag("Feature: schaetztool, Property 11: Kaskadierendes Löschen bewahrt referentielle Integrität")
    void nachLoeschenEinesProjektsExistierenKeineVerwaistenEntitaeten(
            @ForAll("schaetzanforderungenAnzahl") int anzahlSchaetzanforderungen
    ) {
        // Arrange: Projekt mit zufälligem Projektmanager erstellen
        BenutzerId projektmanagerId = new BenutzerId(UUID.randomUUID());
        Projekt projekt = new Projekt("Testprojekt", "Beschreibung", "Testkunde", projektmanagerId);
        ProjektId projektId = projekt.getId();
        projektPersistenzPort.speichern(projekt);

        // Schätzanforderungen mit Gruppen, Anforderungen und Durchführungen erstellen
        List<SchaetzanforderungId> schaetzanforderungIds = new ArrayList<>();

        for (int i = 0; i < anzahlSchaetzanforderungen; i++) {
            Schaetzanforderung sa = new Schaetzanforderung(projektId, projektmanagerId,
                    "Schätzanforderung " + (i + 1));
            SchaetzanforderungId saId = sa.getId();
            schaetzanforderungIds.add(saId);

            // 1-3 Anforderungsgruppen pro Schätzanforderung
            int anzahlGruppen = 1 + (i % 3);
            List<AnforderungId> alleAnforderungIds = new ArrayList<>();

            for (int g = 0; g < anzahlGruppen; g++) {
                Anforderungsgruppe gruppe = new Anforderungsgruppe(
                        "Gruppe " + (g + 1), "Beschreibung Gruppe " + (g + 1), g + 1);

                // 1-5 Anforderungen pro Gruppe
                int anzahlAnforderungen = 1 + ((i + g) % 5);
                for (int a = 0; a < anzahlAnforderungen; a++) {
                    Anforderung anforderung = new Anforderung(
                            "Anforderung " + (a + 1), "Beschreibung " + (a + 1), a + 1);
                    gruppe.anforderungHinzufuegen(anforderung);
                    alleAnforderungIds.add(anforderung.getId());
                }
                sa.gruppeHinzufuegen(gruppe);
            }

            schaetzanforderungPersistenzPort.speichern(sa);

            // Schätzdurchführungen für einige Schätzanforderungen erstellen (jede zweite)
            if (i % 2 == 0) {
                EmailAdresse schaetzerEmail = new EmailAdresse("schaetzer" + i + "@example.com");
                Schaetzdurchfuehrung durchfuehrung = new Schaetzdurchfuehrung(
                        saId, schaetzerEmail, alleAnforderungIds);
                schaetzdurchfuehrungPersistenzPort.speichern(durchfuehrung);
            }
        }

        // Sicherstellen, dass Daten tatsächlich persistiert wurden
        assertThat(schaetzanforderungPersistenzPort.findeAlleFuerProjekt(projektId))
                .isNotEmpty();

        // Act: Kaskadierendes Löschen — erst Schätzanforderungen, dann Projekt
        // (entspricht dem Verhalten von ProjektApplicationService.loeschen())
        schaetzanforderungPersistenzPort.loescheAlleFuerProjekt(projektId);
        projektPersistenzPort.loeschen(projektId);

        // Assert: Keine verwaisten Schätzanforderungen
        List<Schaetzanforderung> verwaisteSa =
                schaetzanforderungPersistenzPort.findeAlleFuerProjekt(projektId);
        assertThat(verwaisteSa)
                .as("Nach Löschen des Projekts dürfen keine Schätzanforderungen mehr existieren")
                .isEmpty();

        // Assert: Keine verwaisten Schätzdurchführungen
        for (SchaetzanforderungId saId : schaetzanforderungIds) {
            List<Schaetzdurchfuehrung> verwaisteDf =
                    schaetzdurchfuehrungPersistenzPort.findeAlleFuerSchaetzanforderung(saId);
            assertThat(verwaisteDf)
                    .as("Nach Löschen des Projekts dürfen keine Schätzdurchführungen für "
                            + "Schätzanforderung %s mehr existieren", saId.wert())
                    .isEmpty();
        }

        // Assert: Projekt selbst ist gelöscht
        assertThat(projektPersistenzPort.findeMitId(projektId))
                .as("Das Projekt selbst muss gelöscht sein")
                .isEmpty();
    }

    @Provide
    Arbitrary<Integer> schaetzanforderungenAnzahl() {
        return Arbitraries.integers().between(1, 5);
    }
}
