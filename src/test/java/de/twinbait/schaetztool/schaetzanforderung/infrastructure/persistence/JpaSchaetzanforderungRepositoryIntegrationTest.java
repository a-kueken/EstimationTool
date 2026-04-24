package de.twinbait.schaetztool.schaetzanforderung.infrastructure.persistence;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.projekt.application.port.out.ProjektPersistenzPort;
import de.twinbait.schaetztool.projekt.domain.model.Projekt;
import de.twinbait.schaetztool.projekt.domain.model.ProjektId;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzanforderungPersistenzPort;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.*;
import io.qameta.allure.Epic;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integrationstests für JpaSchaetzanforderungRepository (SchaetzanforderungPersistenzPort).
 * Validates: Requirements 1.1-1.4, 2.1-2.4, 3.1-3.4
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
@Epic("Infrastructure Persistence")
@Severity(SeverityLevel.CRITICAL)
class JpaSchaetzanforderungRepositoryIntegrationTest {

    @Autowired
    private SchaetzanforderungPersistenzPort schaetzanforderungPersistenzPort;

    @Autowired
    private ProjektPersistenzPort projektPersistenzPort;

    private static final BenutzerId PM_ID = new BenutzerId(UUID.randomUUID());
    private ProjektId projektId;

    @BeforeEach
    void setUp() {
        Projekt projekt = new Projekt("Testprojekt", "Beschreibung", "Testkunde", PM_ID);
        projektId = projekt.getId();
        projektPersistenzPort.speichern(projekt);
    }

    // ── Hilfsmethoden ────────────────────────────────────────────────────

    private Schaetzanforderung erstelleSchaetzanforderung(String bezeichnung) {
        return new Schaetzanforderung(projektId, PM_ID, bezeichnung);
    }

    private Schaetzanforderung erstelleSchaetzanforderungMitStruktur() {
        Schaetzanforderung sa = erstelleSchaetzanforderung("SA mit Struktur");

        Anforderungsgruppe gruppe1 = new Anforderungsgruppe("Frontend", "UI-Arbeiten", 1);
        gruppe1.anforderungHinzufuegen(new Anforderung("Login-Seite", "Login implementieren", 1));
        gruppe1.anforderungHinzufuegen(new Anforderung("Dashboard", "Dashboard erstellen", 2));
        sa.gruppeHinzufuegen(gruppe1);

        Anforderungsgruppe gruppe2 = new Anforderungsgruppe("Backend", "API-Arbeiten", 2);
        gruppe2.anforderungHinzufuegen(new Anforderung("REST-API", "Endpunkte erstellen", 1));
        sa.gruppeHinzufuegen(gruppe2);

        return sa;
    }

    // ── Tests ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Speichern und Finden mit ID liefert gespeicherte Schätzanforderung")
    void speichern_undFindeMitId_liefertGespeicherteSchaetzanforderung() {
        Schaetzanforderung sa = erstelleSchaetzanforderung("Sprint 1 Schätzung");
        SchaetzanforderungId saId = sa.getId();

        schaetzanforderungPersistenzPort.speichern(sa);

        var gefunden = schaetzanforderungPersistenzPort.findeMitId(saId);
        assertThat(gefunden).isPresent();
        assertThat(gefunden.get().getBezeichnung()).isEqualTo("Sprint 1 Schätzung");
        assertThat(gefunden.get().getProjektId()).isEqualTo(projektId);
        assertThat(gefunden.get().getProjektmanagerId()).isEqualTo(PM_ID);
        assertThat(gefunden.get().getStatus()).isEqualTo(SchaetzanforderungStatus.NEU);
    }

    @Test
    @DisplayName("Speichern mit Anforderungsgruppen und Anforderungen")
    void speichern_mitAnforderungsgruppenUndAnforderungen() {
        Schaetzanforderung sa = erstelleSchaetzanforderungMitStruktur();
        SchaetzanforderungId saId = sa.getId();

        schaetzanforderungPersistenzPort.speichern(sa);

        var gefunden = schaetzanforderungPersistenzPort.findeMitId(saId);
        assertThat(gefunden).isPresent();
        assertThat(gefunden.get().getGruppen()).hasSize(2);

        var gruppe1 = gefunden.get().getGruppen().stream()
                .filter(g -> g.getBezeichnung().equals("Frontend"))
                .findFirst();
        assertThat(gruppe1).isPresent();
        assertThat(gruppe1.get().getAnforderungen()).hasSize(2);
        assertThat(gruppe1.get().getBeschreibung()).isEqualTo("UI-Arbeiten");

        var gruppe2 = gefunden.get().getGruppen().stream()
                .filter(g -> g.getBezeichnung().equals("Backend"))
                .findFirst();
        assertThat(gruppe2).isPresent();
        assertThat(gruppe2.get().getAnforderungen()).hasSize(1);
    }

    @Test
    @DisplayName("findeAlleFuerProjekt liefert nur zugehörige Schätzanforderungen")
    void findeAlleFuerProjekt_liefertNurZugehoerige() {
        // Zweites Projekt erstellen
        Projekt anderesProjekt = new Projekt("Anderes Projekt", "Beschreibung", "Kunde", PM_ID);
        ProjektId anderesProjektId = anderesProjekt.getId();
        projektPersistenzPort.speichern(anderesProjekt);

        schaetzanforderungPersistenzPort.speichern(
                new Schaetzanforderung(projektId, PM_ID, "SA Projekt 1"));
        schaetzanforderungPersistenzPort.speichern(
                new Schaetzanforderung(projektId, PM_ID, "SA Projekt 1 - zweite"));
        schaetzanforderungPersistenzPort.speichern(
                new Schaetzanforderung(anderesProjektId, PM_ID, "SA Projekt 2"));

        var ergebnisProjekt1 = schaetzanforderungPersistenzPort.findeAlleFuerProjekt(projektId);
        var ergebnisProjekt2 = schaetzanforderungPersistenzPort.findeAlleFuerProjekt(anderesProjektId);

        assertThat(ergebnisProjekt1).hasSize(2);
        assertThat(ergebnisProjekt1).allMatch(sa -> sa.getProjektId().equals(projektId));
        assertThat(ergebnisProjekt2).hasSize(1);
    }

    @Test
    @DisplayName("Löschen entfernt Schätzanforderung mit allen Kindern")
    void loeschen_entferntSchaetzanforderungMitAllenKindern() {
        Schaetzanforderung sa = erstelleSchaetzanforderungMitStruktur();
        SchaetzanforderungId saId = sa.getId();
        schaetzanforderungPersistenzPort.speichern(sa);

        schaetzanforderungPersistenzPort.loeschen(saId);

        assertThat(schaetzanforderungPersistenzPort.findeMitId(saId)).isEmpty();
    }

    @Test
    @DisplayName("loescheAlleFuerProjekt entfernt alle zugehörigen Schätzanforderungen")
    void loescheAlleFuerProjekt_entferntAlleZugehoerigen() {
        schaetzanforderungPersistenzPort.speichern(erstelleSchaetzanforderung("SA 1"));
        schaetzanforderungPersistenzPort.speichern(erstelleSchaetzanforderung("SA 2"));

        schaetzanforderungPersistenzPort.loescheAlleFuerProjekt(projektId);

        assertThat(schaetzanforderungPersistenzPort.findeAlleFuerProjekt(projektId)).isEmpty();
    }

    @Test
    @DisplayName("findeMitAnforderungsgruppeId liefert richtige Schätzanforderung")
    void findeMitAnforderungsgruppeId_liefertRichtigeSchaetzanforderung() {
        Schaetzanforderung sa = erstelleSchaetzanforderungMitStruktur();
        SchaetzanforderungId saId = sa.getId();
        AnforderungsgruppeId gruppeId = sa.getGruppen().get(0).getId();
        schaetzanforderungPersistenzPort.speichern(sa);

        var gefunden = schaetzanforderungPersistenzPort.findeMitAnforderungsgruppeId(gruppeId);

        assertThat(gefunden).isPresent();
        assertThat(gefunden.get().getId()).isEqualTo(saId);
    }

    @Test
    @DisplayName("findeMitAnforderungId liefert richtige Schätzanforderung")
    void findeMitAnforderungId_liefertRichtigeSchaetzanforderung() {
        Schaetzanforderung sa = erstelleSchaetzanforderungMitStruktur();
        SchaetzanforderungId saId = sa.getId();
        AnforderungId anforderungId = sa.getGruppen().get(0).getAnforderungen().get(0).getId();
        schaetzanforderungPersistenzPort.speichern(sa);

        var gefunden = schaetzanforderungPersistenzPort.findeMitAnforderungId(anforderungId);

        assertThat(gefunden).isPresent();
        assertThat(gefunden.get().getId()).isEqualTo(saId);
    }
}
