package de.twinbait.schaetztool.schaetzanforderung.infrastructure.persistence;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.projekt.application.port.out.ProjektPersistenzPort;
import de.twinbait.schaetztool.projekt.domain.model.Projekt;
import de.twinbait.schaetztool.projekt.domain.model.ProjektId;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzanforderungPersistenzPort;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzdurchfuehrungPersistenzPort;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integrationstests für JpaSchaetzdurchfuehrungRepository (SchaetzdurchfuehrungPersistenzPort).
 * Validates: Requirements 2.1-2.4, 3.1-3.4
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
@Epic("Infrastructure Persistence")
@Severity(SeverityLevel.CRITICAL)
class JpaSchaetzdurchfuehrungRepositoryIntegrationTest {

    @Autowired
    private SchaetzdurchfuehrungPersistenzPort schaetzdurchfuehrungPersistenzPort;

    @Autowired
    private SchaetzanforderungPersistenzPort schaetzanforderungPersistenzPort;

    @Autowired
    private ProjektPersistenzPort projektPersistenzPort;

    private static final BenutzerId PM_ID = new BenutzerId(UUID.randomUUID());
    private SchaetzanforderungId schaetzanforderungId;
    private List<AnforderungId> anforderungIds;

    @BeforeEach
    void setUp() {
        Projekt projekt = new Projekt("Testprojekt", "Beschreibung", "Testkunde", PM_ID);
        projektPersistenzPort.speichern(projekt);

        Schaetzanforderung sa = new Schaetzanforderung(projekt.getId(), PM_ID, "Test-SA");
        Anforderungsgruppe gruppe = new Anforderungsgruppe("Gruppe 1", "Beschreibung", 1);
        Anforderung anf1 = new Anforderung("Anforderung 1", "Beschreibung 1", 1);
        Anforderung anf2 = new Anforderung("Anforderung 2", "Beschreibung 2", 2);
        gruppe.anforderungHinzufuegen(anf1);
        gruppe.anforderungHinzufuegen(anf2);
        sa.gruppeHinzufuegen(gruppe);
        schaetzanforderungPersistenzPort.speichern(sa);

        schaetzanforderungId = sa.getId();
        anforderungIds = List.of(anf1.getId(), anf2.getId());
    }

    // ── Hilfsmethoden ────────────────────────────────────────────────────

    private Schaetzdurchfuehrung erstelleDurchfuehrung(String email) {
        return new Schaetzdurchfuehrung(
                schaetzanforderungId,
                new EmailAdresse(email),
                anforderungIds
        );
    }

    // ── Tests ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Speichern und Finden mit ID liefert gespeicherte Durchführung")
    void speichern_undFindeMitId_liefertGespeicherteDurchfuehrung() {
        Schaetzdurchfuehrung df = erstelleDurchfuehrung("schaetzer@example.com");
        SchaetzdurchfuehrungId dfId = df.getId();

        schaetzdurchfuehrungPersistenzPort.speichern(df);

        var gefunden = schaetzdurchfuehrungPersistenzPort.findeMitId(dfId);
        assertThat(gefunden).isPresent();
        assertThat(gefunden.get().getSchaetzanforderungId()).isEqualTo(schaetzanforderungId);
        assertThat(gefunden.get().getSchaetzerEmail().wert()).isEqualTo("schaetzer@example.com");
        assertThat(gefunden.get().getStatus()).isEqualTo(SchaetzdurchfuehrungStatus.OFFEN);
        assertThat(gefunden.get().getInviteLink()).isNotNull();
        assertThat(gefunden.get().getInviteLink().token()).isNotNull();
    }

    @Test
    @DisplayName("Speichern mit Schätzpositionen")
    void speichern_mitSchaetzpositionen() {
        Schaetzdurchfuehrung df = erstelleDurchfuehrung("schaetzer@example.com");
        df.schaetzwertEintragen(anforderungIds.get(0), new Personentage(new BigDecimal("5.0")), "Aufwändig");
        df.schaetzwertEintragen(anforderungIds.get(1), new Personentage(new BigDecimal("3.5")), null);
        SchaetzdurchfuehrungId dfId = df.getId();

        schaetzdurchfuehrungPersistenzPort.speichern(df);

        var gefunden = schaetzdurchfuehrungPersistenzPort.findeMitId(dfId);
        assertThat(gefunden).isPresent();
        assertThat(gefunden.get().getSchaetzpositionen()).hasSize(2);
        assertThat(gefunden.get().getSchaetzpositionen().get(anforderungIds.get(0)).wert().wert())
                .isEqualByComparingTo(new BigDecimal("5.0"));
        assertThat(gefunden.get().getSchaetzpositionen().get(anforderungIds.get(0)).kommentar())
                .isEqualTo("Aufwändig");
        assertThat(gefunden.get().getSchaetzpositionen().get(anforderungIds.get(1)).kommentar())
                .isNull();
    }

    @Test
    @DisplayName("findeMitToken liefert richtige Durchführung")
    void findeMitToken_liefertRichtigeDurchfuehrung() {
        Schaetzdurchfuehrung df = erstelleDurchfuehrung("schaetzer@example.com");
        InviteLinkToken token = df.getInviteLink().token();
        schaetzdurchfuehrungPersistenzPort.speichern(df);

        var gefunden = schaetzdurchfuehrungPersistenzPort.findeMitToken(token);

        assertThat(gefunden).isPresent();
        assertThat(gefunden.get().getId()).isEqualTo(df.getId());
    }

    @Test
    @DisplayName("findeAlleFuerSchaetzanforderung liefert nur zugehörige Durchführungen")
    void findeAlleFuerSchaetzanforderung_liefertNurZugehoerige() {
        schaetzdurchfuehrungPersistenzPort.speichern(erstelleDurchfuehrung("schaetzer1@example.com"));
        schaetzdurchfuehrungPersistenzPort.speichern(erstelleDurchfuehrung("schaetzer2@example.com"));

        // Zweite Schätzanforderung mit eigener Durchführung
        Projekt projekt2 = new Projekt("Projekt 2", "Beschreibung", "Kunde", PM_ID);
        projektPersistenzPort.speichern(projekt2);
        Schaetzanforderung sa2 = new Schaetzanforderung(projekt2.getId(), PM_ID, "Andere SA");
        Anforderungsgruppe g2 = new Anforderungsgruppe("Gruppe", "Beschreibung", 1);
        Anforderung a2 = new Anforderung("Anforderung", "Beschreibung", 1);
        g2.anforderungHinzufuegen(a2);
        sa2.gruppeHinzufuegen(g2);
        schaetzanforderungPersistenzPort.speichern(sa2);
        schaetzdurchfuehrungPersistenzPort.speichern(
                new Schaetzdurchfuehrung(sa2.getId(), new EmailAdresse("andere@example.com"),
                        List.of(a2.getId())));

        var ergebnis = schaetzdurchfuehrungPersistenzPort.findeAlleFuerSchaetzanforderung(schaetzanforderungId);

        assertThat(ergebnis).hasSize(2);
        assertThat(ergebnis).allMatch(df -> df.getSchaetzanforderungId().equals(schaetzanforderungId));
    }

    @Test
    @DisplayName("loescheAlleFuerSchaetzanforderung entfernt alle zugehörigen Durchführungen")
    void loescheAlleFuerSchaetzanforderung_entferntAlleZugehoerigen() {
        schaetzdurchfuehrungPersistenzPort.speichern(erstelleDurchfuehrung("schaetzer1@example.com"));
        schaetzdurchfuehrungPersistenzPort.speichern(erstelleDurchfuehrung("schaetzer2@example.com"));

        schaetzdurchfuehrungPersistenzPort.loescheAlleFuerSchaetzanforderung(schaetzanforderungId);

        assertThat(schaetzdurchfuehrungPersistenzPort.findeAlleFuerSchaetzanforderung(schaetzanforderungId))
                .isEmpty();
    }
}
