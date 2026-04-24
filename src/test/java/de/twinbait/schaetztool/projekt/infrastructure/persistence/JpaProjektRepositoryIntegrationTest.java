package de.twinbait.schaetztool.projekt.infrastructure.persistence;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.projekt.application.port.out.ProjektPersistenzPort;
import de.twinbait.schaetztool.projekt.domain.model.Projekt;
import de.twinbait.schaetztool.projekt.domain.model.ProjektId;
import io.qameta.allure.Epic;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integrationstests für JpaProjektRepository (ProjektPersistenzPort).
 * Validates: Requirements 1.1, 1.2, 1.3, 1.4
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
@Epic("Infrastructure Persistence")
@Severity(SeverityLevel.CRITICAL)
class JpaProjektRepositoryIntegrationTest {

    @Autowired
    private ProjektPersistenzPort projektPersistenzPort;

    private static final BenutzerId PM_A = new BenutzerId(UUID.randomUUID());
    private static final BenutzerId PM_B = new BenutzerId(UUID.randomUUID());

    @Test
    @DisplayName("Speichern und Finden mit ID liefert gespeichertes Projekt")
    void speichern_undFindeMitId_liefertGespeichertesProjekt() {
        Projekt projekt = new Projekt("Webshop", "Online-Shop Relaunch", "ACME GmbH", PM_A);
        ProjektId projektId = projekt.getId();

        projektPersistenzPort.speichern(projekt);

        var gefunden = projektPersistenzPort.findeMitId(projektId);
        assertThat(gefunden).isPresent();
        assertThat(gefunden.get().getName()).isEqualTo("Webshop");
        assertThat(gefunden.get().getBeschreibung()).isEqualTo("Online-Shop Relaunch");
        assertThat(gefunden.get().getKunde()).isEqualTo("ACME GmbH");
        assertThat(gefunden.get().getProjektmanagerId()).isEqualTo(PM_A);
    }

    @Test
    @DisplayName("Speichern aktualisiert bestehendes Projekt")
    void speichern_aktualisiertBestehendesProjekt() {
        Projekt projekt = new Projekt("Alt", "Alte Beschreibung", "Alter Kunde", PM_A);
        ProjektId projektId = projekt.getId();
        projektPersistenzPort.speichern(projekt);

        projekt.bearbeiten("Neu", "Neue Beschreibung", "Neuer Kunde");
        projektPersistenzPort.speichern(projekt);

        var gefunden = projektPersistenzPort.findeMitId(projektId);
        assertThat(gefunden).isPresent();
        assertThat(gefunden.get().getName()).isEqualTo("Neu");
        assertThat(gefunden.get().getBeschreibung()).isEqualTo("Neue Beschreibung");
        assertThat(gefunden.get().getKunde()).isEqualTo("Neuer Kunde");
    }

    @Test
    @DisplayName("findeAlleFuerProjektmanager liefert nur eigene Projekte")
    void findeAlleFuerProjektmanager_liefertNurEigeneProjekte() {
        projektPersistenzPort.speichern(new Projekt("Projekt A1", "Beschreibung", "Kunde A", PM_A));
        projektPersistenzPort.speichern(new Projekt("Projekt A2", "Beschreibung", "Kunde A", PM_A));
        projektPersistenzPort.speichern(new Projekt("Projekt B1", "Beschreibung", "Kunde B", PM_B));

        var projektePmA = projektPersistenzPort.findeAlleFuerProjektmanager(PM_A);
        var projektePmB = projektPersistenzPort.findeAlleFuerProjektmanager(PM_B);

        assertThat(projektePmA).hasSize(2);
        assertThat(projektePmA).allMatch(p -> p.getProjektmanagerId().equals(PM_A));
        assertThat(projektePmB).hasSize(1);
        assertThat(projektePmB).allMatch(p -> p.getProjektmanagerId().equals(PM_B));
    }

    @Test
    @DisplayName("Löschen entfernt Projekt")
    void loeschen_entferntProjekt() {
        Projekt projekt = new Projekt("Zu löschen", "Beschreibung", "Kunde", PM_A);
        ProjektId projektId = projekt.getId();
        projektPersistenzPort.speichern(projekt);

        projektPersistenzPort.loeschen(projektId);

        assertThat(projektPersistenzPort.findeMitId(projektId)).isEmpty();
    }

    @Test
    @DisplayName("findeMitId liefert leer bei unbekannter ID")
    void findeMitId_liefertLeerBeiUnbekannterID() {
        ProjektId unbekannteId = new ProjektId(UUID.randomUUID());

        assertThat(projektPersistenzPort.findeMitId(unbekannteId)).isEmpty();
    }
}
