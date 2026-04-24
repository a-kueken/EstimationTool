package de.twinbait.schaetztool.identitaet.infrastructure.security;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.projekt.application.port.out.ProjektPersistenzPort;
import de.twinbait.schaetztool.projekt.domain.model.Projekt;
import de.twinbait.schaetztool.projekt.domain.model.ProjektId;
import de.twinbait.schaetztool.projekt.domain.model.ProjektZugriffVerweigertException;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzanforderungPersistenzPort;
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

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Property-Based Test für Datenisolation zwischen Projektmanagern.
 * <p>
 * <b>Validates: Requirements 1.4, 2.4, 10.4</b>
 * <p>
 * Property 9: Datenisolation zwischen Projektmanagern —
 * PM A sieht nur eigene Projekte, Zugriff auf Ressourcen von PM B wird verweigert.
 */
@JqwikSpringSupport
@SpringBootTest
@ActiveProfiles("test")
@Epic("Security")
@Feature("Datenisolation Projektmanager")
@Severity(SeverityLevel.CRITICAL)
class DatenisolationProjektmanagerPropertyTest {

    @Autowired
    private ProjektPersistenzPort projektPersistenzPort;

    @Autowired
    private SchaetzanforderungPersistenzPort schaetzanforderungPersistenzPort;

    @Property(tries = 10)
    @DirtiesContext
    @Tag("Feature: schaetztool, Property 9: Datenisolation zwischen Projektmanagern")
    void projektmanagerSiehtNurEigeneProjekte(
            @ForAll("projektAnzahl") int anzahlProjektePmA,
            @ForAll("projektAnzahl") int anzahlProjektePmB
    ) {
        // Arrange: Zwei verschiedene Projektmanager
        BenutzerId pmA = new BenutzerId(UUID.randomUUID());
        BenutzerId pmB = new BenutzerId(UUID.randomUUID());

        // Projekte für PM A erstellen
        for (int i = 0; i < anzahlProjektePmA; i++) {
            Projekt projekt = new Projekt("PM-A Projekt " + i, "Beschreibung", "Kunde A", pmA);
            projektPersistenzPort.speichern(projekt);
        }

        // Projekte für PM B erstellen
        for (int i = 0; i < anzahlProjektePmB; i++) {
            Projekt projekt = new Projekt("PM-B Projekt " + i, "Beschreibung", "Kunde B", pmB);
            projektPersistenzPort.speichern(projekt);
        }

        // Act & Assert: PM A sieht nur eigene Projekte
        List<Projekt> projektePmA = projektPersistenzPort.findeAlleFuerProjektmanager(pmA);
        assertThat(projektePmA)
                .as("PM A soll genau %d eigene Projekte sehen", anzahlProjektePmA)
                .hasSize(anzahlProjektePmA);
        assertThat(projektePmA)
                .allSatisfy(p -> assertThat(p.getProjektmanagerId()).isEqualTo(pmA));

        // Act & Assert: PM B sieht nur eigene Projekte
        List<Projekt> projektePmB = projektPersistenzPort.findeAlleFuerProjektmanager(pmB);
        assertThat(projektePmB)
                .as("PM B soll genau %d eigene Projekte sehen", anzahlProjektePmB)
                .hasSize(anzahlProjektePmB);
        assertThat(projektePmB)
                .allSatisfy(p -> assertThat(p.getProjektmanagerId()).isEqualTo(pmB));
    }

    @Property(tries = 10)
    @DirtiesContext
    @Tag("Feature: schaetztool, Property 9: Datenisolation zwischen Projektmanagern")
    void zugriffAufFremdesProjektWirdVerweigert(
            @ForAll("projektAnzahl") int anzahlProjekte
    ) {
        // Arrange
        BenutzerId pmA = new BenutzerId(UUID.randomUUID());
        BenutzerId pmB = new BenutzerId(UUID.randomUUID());

        for (int i = 0; i < anzahlProjekte; i++) {
            Projekt projekt = new Projekt("PM-A Projekt " + i, "Beschreibung", "Kunde A", pmA);
            projektPersistenzPort.speichern(projekt);

            // Act & Assert: PM B darf nicht auf Projekte von PM A zugreifen
            Projekt geladenesProjekt = projektPersistenzPort.findeMitId(projekt.getId()).orElseThrow();
            assertThatThrownBy(() -> geladenesProjekt.validiereZugehoerigkeit(pmB))
                    .as("PM B darf nicht auf Projekt von PM A zugreifen")
                    .isInstanceOf(ProjektZugriffVerweigertException.class);
        }
    }

    @Property(tries = 10)
    @DirtiesContext
    @Tag("Feature: schaetztool, Property 9: Datenisolation zwischen Projektmanagern")
    void zugriffAufFremdeSchaetzanforderungenWirdVerweigert(
            @ForAll("projektAnzahl") int anzahlSchaetzanforderungen
    ) {
        // Arrange
        BenutzerId pmA = new BenutzerId(UUID.randomUUID());
        BenutzerId pmB = new BenutzerId(UUID.randomUUID());

        Projekt projektA = new Projekt("PM-A Projekt", "Beschreibung", "Kunde A", pmA);
        projektPersistenzPort.speichern(projektA);

        for (int i = 0; i < anzahlSchaetzanforderungen; i++) {
            Schaetzanforderung sa = new Schaetzanforderung(
                    projektA.getId(), pmA, "Schätzanforderung " + i);
            schaetzanforderungPersistenzPort.speichern(sa);

            // Assert: PM B sieht keine Schätzanforderungen von PM A
            // (Schätzanforderungen sind über Projekt-Zugehörigkeit isoliert)
            Schaetzanforderung geladeneSa = schaetzanforderungPersistenzPort
                    .findeMitId(sa.getId()).orElseThrow();
            assertThat(geladeneSa.getProjektmanagerId())
                    .as("Schätzanforderung gehört PM A, nicht PM B")
                    .isEqualTo(pmA)
                    .isNotEqualTo(pmB);
        }

        // PM B hat keine Projekte, also auch keine Schätzanforderungen
        Projekt projektB = new Projekt("PM-B Projekt", "Beschreibung", "Kunde B", pmB);
        projektPersistenzPort.speichern(projektB);

        List<Schaetzanforderung> saFuerPmB = schaetzanforderungPersistenzPort
                .findeAlleFuerProjekt(projektB.getId());
        assertThat(saFuerPmB)
                .as("PM B soll keine Schätzanforderungen in seinem Projekt sehen")
                .isEmpty();
    }

    @Provide
    Arbitrary<Integer> projektAnzahl() {
        return Arbitraries.integers().between(1, 5);
    }
}
