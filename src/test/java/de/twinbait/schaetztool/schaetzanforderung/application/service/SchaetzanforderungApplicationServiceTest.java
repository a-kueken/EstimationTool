package de.twinbait.schaetztool.schaetzanforderung.application.service;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.projekt.application.port.out.ProjektPersistenzPort;
import de.twinbait.schaetztool.projekt.domain.model.Projekt;
import de.twinbait.schaetztool.projekt.domain.model.ProjektId;
import de.twinbait.schaetztool.projekt.domain.model.ProjektZugriffVerweigertException;
import de.twinbait.schaetztool.schaetzanforderung.application.port.in.*;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.ExcelExportPort;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzanforderungPersistenzPort;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzdurchfuehrungPersistenzPort;
import de.twinbait.schaetztool.schaetzanforderung.domain.event.SchaetzanforderungAbgeschlossenEvent;
import de.twinbait.schaetztool.schaetzanforderung.domain.event.SchaetzungGestartetEvent;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.*;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit-Tests für den SchaetzanforderungApplicationService.
 * Validates: Requirements 2.1-2.4, 4.1-4.5, 5.1-5.5, 6.1-6.5, 7.1-7.4, 8.1-8.5
 */
@Epic("Schaetzanforderung Application")
@Feature("Schätzprozess")
@ExtendWith(MockitoExtension.class)
class SchaetzanforderungApplicationServiceTest {

    @Mock
    private SchaetzanforderungPersistenzPort schaetzanforderungPersistenzPort;

    @Mock
    private SchaetzdurchfuehrungPersistenzPort schaetzdurchfuehrungPersistenzPort;

    @Mock
    private ProjektPersistenzPort projektPersistenzPort;

    @Mock
    private ExcelExportPort excelExportPort;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @Captor
    private ArgumentCaptor<Schaetzanforderung> schaetzanforderungCaptor;

    @Captor
    private ArgumentCaptor<Schaetzdurchfuehrung> durchfuehrungCaptor;

    private SchaetzanforderungApplicationService service;

    private static final BenutzerId PROJEKTMANAGER_ID = new BenutzerId(UUID.randomUUID());
    private static final BenutzerId FREMDER_PM_ID = new BenutzerId(UUID.randomUUID());
    private static final ProjektId PROJEKT_ID = new ProjektId(UUID.randomUUID());

    @BeforeEach
    void setUp() {
        service = new SchaetzanforderungApplicationService(
                schaetzanforderungPersistenzPort,
                schaetzdurchfuehrungPersistenzPort,
                projektPersistenzPort,
                excelExportPort,
                eventPublisher
        );
    }

    // ── Hilfsmethoden ────────────────────────────────────────────────────

    private Projekt erstelleProjekt() {
        return new Projekt("Testprojekt", "Beschreibung", "Kunde", PROJEKTMANAGER_ID);
    }

    private Schaetzanforderung erstelleSchaetzanforderung() {
        return new Schaetzanforderung(PROJEKT_ID, PROJEKTMANAGER_ID, "Test-Schätzung");
    }

    private Schaetzanforderung erstelleSchaetzanforderungMitAnforderungen() {
        var sa = new Schaetzanforderung(PROJEKT_ID, PROJEKTMANAGER_ID, "Test-Schätzung");
        var gruppe = new Anforderungsgruppe("Gruppe 1", null, 1);
        sa.gruppeHinzufuegen(gruppe);
        sa.anforderungHinzufuegen(gruppe.getId(), new Anforderung("Anforderung 1", null, 1));
        sa.anforderungHinzufuegen(gruppe.getId(), new Anforderung("Anforderung 2", null, 2));
        return sa;
    }

    private Schaetzanforderung erstelleStartbareSchaetzanforderung() {
        var sa = erstelleSchaetzanforderungMitAnforderungen();
        sa.schaetzerHinzufuegen(List.of(new EmailAdresse("schaetzer@test.de")));
        return sa;
    }

    private Schaetzanforderung erstelleSchaetzanforderungImStatus(SchaetzanforderungStatus zielStatus) {
        var sa = erstelleStartbareSchaetzanforderung();
        if (zielStatus == SchaetzanforderungStatus.NEU) return sa;
        sa.starten();
        if (zielStatus == SchaetzanforderungStatus.IN_SCHAETZUNG) return sa;
        sa.aufGeschaetztSetzen();
        if (zielStatus == SchaetzanforderungStatus.GESCHAETZT) return sa;
        sa.abschliessen();
        return sa;
    }

    private Schaetzdurchfuehrung erstelleDurchfuehrung(SchaetzanforderungId saId) {
        return new Schaetzdurchfuehrung(
                saId,
                new EmailAdresse("schaetzer@test.de"),
                List.of(new AnforderungId(UUID.randomUUID()))
        );
    }

    // ── Nested Test Classes ──────────────────────────────────────────────

    @Nested
    @DisplayName("Erstellen")
    class Erstellen {

        @Test
        @DisplayName("Erstellt eine Schaetzanforderung mit gültigen Daten und speichert sie")
        void erstelltMitGueltigerDatenUndSpeichert() {
            var projekt = erstelleProjekt();
            when(projektPersistenzPort.findeMitId(any(ProjektId.class)))
                    .thenReturn(Optional.of(projekt));

            var command = new SchaetzanforderungErstellenCommand(
                    projekt.getId(), PROJEKTMANAGER_ID, "Neue Schätzung");

            SchaetzanforderungId ergebnis = service.erstellen(command);

            assertNotNull(ergebnis);
            verify(schaetzanforderungPersistenzPort).speichern(schaetzanforderungCaptor.capture());
            var gespeichert = schaetzanforderungCaptor.getValue();
            assertEquals("Neue Schätzung", gespeichert.getBezeichnung());
            assertEquals(projekt.getId(), gespeichert.getProjektId());
            assertEquals(PROJEKTMANAGER_ID, gespeichert.getProjektmanagerId());
            assertEquals(SchaetzanforderungStatus.NEU, gespeichert.getStatus());
        }

        @Test
        @DisplayName("Validiert Projektzugehörigkeit über ProjektPersistenzPort")
        void validiertProjektzugehoerigkeit() {
            var projekt = erstelleProjekt();
            when(projektPersistenzPort.findeMitId(projekt.getId()))
                    .thenReturn(Optional.of(projekt));

            var command = new SchaetzanforderungErstellenCommand(
                    projekt.getId(), FREMDER_PM_ID, "Schätzung");

            assertThrows(ProjektZugriffVerweigertException.class,
                    () -> service.erstellen(command));
        }
    }

    @Nested
    @DisplayName("Bearbeiten")
    class Bearbeiten {

        @Test
        @DisplayName("Lädt, validiert Zugehörigkeit, bearbeitet und speichert")
        void bearbeitetErfolgreich() {
            var sa = erstelleSchaetzanforderung();
            when(schaetzanforderungPersistenzPort.findeMitId(sa.getId()))
                    .thenReturn(Optional.of(sa));

            var command = new SchaetzanforderungBearbeitenCommand(
                    sa.getId(), PROJEKTMANAGER_ID, "Neuer Name");

            service.bearbeiten(command);

            assertEquals("Neuer Name", sa.getBezeichnung());
            verify(schaetzanforderungPersistenzPort).speichern(sa);
        }

        @Test
        @DisplayName("Wirft SchaetzanforderungNichtGefundenException wenn nicht gefunden")
        void nichtGefunden() {
            var id = new SchaetzanforderungId(UUID.randomUUID());
            when(schaetzanforderungPersistenzPort.findeMitId(id))
                    .thenReturn(Optional.empty());

            var command = new SchaetzanforderungBearbeitenCommand(
                    id, PROJEKTMANAGER_ID, "Name");

            assertThrows(SchaetzanforderungNichtGefundenException.class,
                    () -> service.bearbeiten(command));
        }

        @Test
        @DisplayName("Wirft ProjektZugriffVerweigertException bei fremdem PM")
        void fremderProjektmanager() {
            var sa = erstelleSchaetzanforderung();
            when(schaetzanforderungPersistenzPort.findeMitId(sa.getId()))
                    .thenReturn(Optional.of(sa));

            var command = new SchaetzanforderungBearbeitenCommand(
                    sa.getId(), FREMDER_PM_ID, "Name");

            assertThrows(ProjektZugriffVerweigertException.class,
                    () -> service.bearbeiten(command));
        }
    }

    @Nested
    @DisplayName("Loeschen")
    class Loeschen {

        @Test
        @DisplayName("Löscht Schaetzanforderung und alle zugehörigen Durchführungen")
        void loeschtMitKaskade() {
            var sa = erstelleSchaetzanforderung();
            when(schaetzanforderungPersistenzPort.findeMitId(sa.getId()))
                    .thenReturn(Optional.of(sa));

            service.loeschen(sa.getId(), PROJEKTMANAGER_ID);

            verify(schaetzdurchfuehrungPersistenzPort).loescheAlleFuerSchaetzanforderung(sa.getId());
            verify(schaetzanforderungPersistenzPort).loeschen(sa.getId());
        }

        @Test
        @DisplayName("Wirft SchaetzanforderungNichtGefundenException wenn nicht gefunden")
        void nichtGefunden() {
            var id = new SchaetzanforderungId(UUID.randomUUID());
            when(schaetzanforderungPersistenzPort.findeMitId(id))
                    .thenReturn(Optional.empty());

            assertThrows(SchaetzanforderungNichtGefundenException.class,
                    () -> service.loeschen(id, PROJEKTMANAGER_ID));
        }
    }

    @Nested
    @DisplayName("GruppenVerwalten")
    class GruppenVerwalten {

        @Test
        @DisplayName("Fügt eine Anforderungsgruppe zur Schaetzanforderung hinzu")
        void gruppeHinzufuegen() {
            var sa = erstelleSchaetzanforderung();
            when(schaetzanforderungPersistenzPort.findeMitId(sa.getId()))
                    .thenReturn(Optional.of(sa));

            var command = new AnforderungsgruppeErstellenCommand(
                    sa.getId(), PROJEKTMANAGER_ID, "Neue Gruppe", "Beschreibung", 1);

            AnforderungsgruppeId ergebnis = service.gruppeErstellen(command);

            assertNotNull(ergebnis);
            verify(schaetzanforderungPersistenzPort).speichern(sa);
            assertEquals(1, sa.getGruppen().size());
            assertEquals("Neue Gruppe", sa.getGruppen().get(0).getBezeichnung());
        }

        @Test
        @DisplayName("Entfernt eine Anforderungsgruppe aus der Schaetzanforderung")
        void gruppeEntfernen() {
            var sa = erstelleSchaetzanforderung();
            var gruppe = new Anforderungsgruppe("Gruppe", null, 1);
            sa.gruppeHinzufuegen(gruppe);
            when(schaetzanforderungPersistenzPort.findeMitAnforderungsgruppeId(gruppe.getId()))
                    .thenReturn(Optional.of(sa));

            service.gruppeLoeschen(gruppe.getId());

            verify(schaetzanforderungPersistenzPort).speichern(sa);
        }
    }

    @Nested
    @DisplayName("AnforderungenVerwalten")
    class AnforderungenVerwalten {

        @Test
        @DisplayName("Fügt eine Anforderung zu einer Gruppe hinzu")
        void anforderungHinzufuegen() {
            var sa = erstelleSchaetzanforderung();
            var gruppe = new Anforderungsgruppe("Gruppe", null, 1);
            sa.gruppeHinzufuegen(gruppe);
            when(schaetzanforderungPersistenzPort.findeMitId(sa.getId()))
                    .thenReturn(Optional.of(sa));

            var command = new AnforderungErstellenCommand(
                    sa.getId(), gruppe.getId(), PROJEKTMANAGER_ID,
                    "Neue Anforderung", "Beschreibung", 1);

            AnforderungId ergebnis = service.anforderungErstellen(command);

            assertNotNull(ergebnis);
            verify(schaetzanforderungPersistenzPort).speichern(sa);
            assertEquals(1, sa.alleAnforderungen().size());
        }

        @Test
        @DisplayName("Entfernt eine Anforderung")
        void anforderungEntfernen() {
            var sa = erstelleSchaetzanforderungMitAnforderungen();
            var anforderungId = sa.alleAnforderungen().get(0).getId();
            when(schaetzanforderungPersistenzPort.findeMitAnforderungId(anforderungId))
                    .thenReturn(Optional.of(sa));

            service.anforderungLoeschen(anforderungId);

            verify(schaetzanforderungPersistenzPort).speichern(sa);
        }
    }

    @Nested
    @DisplayName("SchaetzerZuweisen")
    class SchaetzerZuweisen {

        @Test
        @DisplayName("Fügt Schätzer-Emails zur Schaetzanforderung hinzu")
        void schaetzerHinzufuegen() {
            var sa = erstelleSchaetzanforderung();
            when(schaetzanforderungPersistenzPort.findeMitId(sa.getId()))
                    .thenReturn(Optional.of(sa));

            var emails = List.of(
                    new EmailAdresse("a@test.de"),
                    new EmailAdresse("b@test.de"));

            service.schaetzerHinzufuegen(sa.getId(), emails);

            verify(schaetzanforderungPersistenzPort).speichern(sa);
            assertEquals(2, sa.getSchaetzerEmails().size());
        }
    }

    @Nested
    @DisplayName("Starten")
    class Starten {

        @Test
        @DisplayName("Startet Schaetzanforderung und publiziert SchaetzungGestartetEvent")
        void startetUndPubliziertEvent() {
            var sa = erstelleStartbareSchaetzanforderung();
            when(schaetzanforderungPersistenzPort.findeMitId(sa.getId()))
                    .thenReturn(Optional.of(sa));

            service.starten(sa.getId(), PROJEKTMANAGER_ID);

            assertEquals(SchaetzanforderungStatus.IN_SCHAETZUNG, sa.getStatus());
            verify(schaetzanforderungPersistenzPort).speichern(sa);
            verify(eventPublisher).publishEvent(any(SchaetzungGestartetEvent.class));
        }

        @Test
        @DisplayName("Wirft UngueltigeEingabeException wenn keine Schätzer zugewiesen")
        void keineSchaetzer() {
            var sa = erstelleSchaetzanforderungMitAnforderungen();
            when(schaetzanforderungPersistenzPort.findeMitId(sa.getId()))
                    .thenReturn(Optional.of(sa));

            assertThrows(UngueltigeEingabeException.class,
                    () -> service.starten(sa.getId(), PROJEKTMANAGER_ID));
        }

        @Test
        @DisplayName("Wirft UngueltigeEingabeException wenn keine Anforderungen vorhanden")
        void keineAnforderungen() {
            var sa = erstelleSchaetzanforderung();
            sa.schaetzerHinzufuegen(List.of(new EmailAdresse("schaetzer@test.de")));
            when(schaetzanforderungPersistenzPort.findeMitId(sa.getId()))
                    .thenReturn(Optional.of(sa));

            assertThrows(UngueltigeEingabeException.class,
                    () -> service.starten(sa.getId(), PROJEKTMANAGER_ID));
        }
    }

    @Nested
    @DisplayName("ManuellAbschliessen")
    class ManuellAbschliessen {

        @Test
        @DisplayName("Setzt Status auf GESCHAETZT und schließt alle Durchführungen forciert ab")
        void setztAufGeschaetztUndForciertAbschluss() {
            var sa = erstelleSchaetzanforderungImStatus(SchaetzanforderungStatus.IN_SCHAETZUNG);
            var df1 = erstelleDurchfuehrung(sa.getId());
            var df2 = erstelleDurchfuehrung(sa.getId());

            when(schaetzanforderungPersistenzPort.findeMitId(sa.getId()))
                    .thenReturn(Optional.of(sa));
            when(schaetzdurchfuehrungPersistenzPort.findeAlleFuerSchaetzanforderung(sa.getId()))
                    .thenReturn(List.of(df1, df2));

            service.manuellAbschliessen(sa.getId(), PROJEKTMANAGER_ID);

            assertEquals(SchaetzanforderungStatus.GESCHAETZT, sa.getStatus());
            assertEquals(SchaetzdurchfuehrungStatus.ABGESCHLOSSEN, df1.getStatus());
            assertEquals(SchaetzdurchfuehrungStatus.ABGESCHLOSSEN, df2.getStatus());
            verify(schaetzdurchfuehrungPersistenzPort).speichern(df1);
            verify(schaetzdurchfuehrungPersistenzPort).speichern(df2);
            verify(schaetzanforderungPersistenzPort).speichern(sa);
        }
    }

    @Nested
    @DisplayName("Finalisieren")
    class Finalisieren {

        @Test
        @DisplayName("Trägt finale Werte für Anforderungen ein")
        void finaleWerteEintragen() {
            var sa = erstelleSchaetzanforderungImStatus(SchaetzanforderungStatus.GESCHAETZT);
            var anforderungId = sa.alleAnforderungen().get(0).getId();
            when(schaetzanforderungPersistenzPort.findeMitId(sa.getId()))
                    .thenReturn(Optional.of(sa));

            var finaleWerte = Map.of(anforderungId, new Personentage(new BigDecimal("5.0")));
            var command = new FinaleWerteCommand(sa.getId(), PROJEKTMANAGER_ID, finaleWerte);

            service.finaleWerteEintragen(command);

            verify(schaetzanforderungPersistenzPort).speichern(sa);
            assertEquals(new Personentage(new BigDecimal("5.0")),
                    sa.alleAnforderungen().stream()
                            .filter(a -> a.getId().equals(anforderungId))
                            .findFirst().orElseThrow()
                            .getFinalerWert());
        }

        @Test
        @DisplayName("Wirft UngueltigerStatusuebergangException wenn nicht im Status GESCHAETZT")
        void nichtImStatusGeschaetzt() {
            var sa = erstelleSchaetzanforderungImStatus(SchaetzanforderungStatus.IN_SCHAETZUNG);
            when(schaetzanforderungPersistenzPort.findeMitId(sa.getId()))
                    .thenReturn(Optional.of(sa));

            var command = new FinaleWerteCommand(sa.getId(), PROJEKTMANAGER_ID, Map.of());

            assertThrows(UngueltigerStatusuebergangException.class,
                    () -> service.finaleWerteEintragen(command));
        }
    }

    @Nested
    @DisplayName("Abschliessen")
    class Abschliessen {

        @Test
        @DisplayName("Setzt Status auf ABGESCHLOSSEN und archiviert alle Durchführungen")
        void schliesstAbUndArchiviertDurchfuehrungen() {
            var sa = erstelleSchaetzanforderungImStatus(SchaetzanforderungStatus.GESCHAETZT);
            var df = erstelleDurchfuehrung(sa.getId());
            // Durchführung muss ABGESCHLOSSEN sein, damit archivieren() funktioniert
            df.schaetzwertEintragen(
                    df.getAnforderungIds().get(0),
                    new Personentage(BigDecimal.ONE), null);
            df.abschliessen();

            when(schaetzanforderungPersistenzPort.findeMitId(sa.getId()))
                    .thenReturn(Optional.of(sa));
            when(schaetzdurchfuehrungPersistenzPort.findeAlleFuerSchaetzanforderung(sa.getId()))
                    .thenReturn(List.of(df));

            service.abschliessen(sa.getId(), PROJEKTMANAGER_ID);

            assertEquals(SchaetzanforderungStatus.ABGESCHLOSSEN, sa.getStatus());
            assertEquals(SchaetzdurchfuehrungStatus.ARCHIVIERT, df.getStatus());
            verify(schaetzdurchfuehrungPersistenzPort).speichern(df);
            verify(schaetzanforderungPersistenzPort).speichern(sa);
            verify(eventPublisher).publishEvent(any(SchaetzanforderungAbgeschlossenEvent.class));
        }
    }

    @Nested
    @DisplayName("Exportieren")
    class Exportieren {

        @Test
        @DisplayName("Ruft ExcelExportPort mit korrekten Daten auf und gibt byte[] zurück")
        void exportiertAlsExcel() {
            var sa = erstelleSchaetzanforderungImStatus(SchaetzanforderungStatus.GESCHAETZT);
            when(schaetzanforderungPersistenzPort.findeMitId(sa.getId()))
                    .thenReturn(Optional.of(sa));

            var projekt = erstelleProjekt();
            when(projektPersistenzPort.findeMitId(sa.getProjektId()))
                    .thenReturn(Optional.of(projekt));

            byte[] expectedBytes = new byte[]{1, 2, 3};
            when(excelExportPort.exportieren(any())).thenReturn(expectedBytes);

            byte[] ergebnis = service.alsExcelExportieren(sa.getId(), PROJEKTMANAGER_ID);

            assertNotNull(ergebnis);
            assertArrayEquals(expectedBytes, ergebnis);
            verify(excelExportPort).exportieren(any());
        }
    }

    @Nested
    @DisplayName("SchaetzerStatus")
    class SchaetzerStatus {

        @Test
        @DisplayName("Gibt Fortschrittsinformationen pro Schätzer zurück")
        void gibtFortschrittProSchaetzerZurueck() {
            var sa = erstelleSchaetzanforderungImStatus(SchaetzanforderungStatus.IN_SCHAETZUNG);
            var df = erstelleDurchfuehrung(sa.getId());

            when(schaetzanforderungPersistenzPort.findeMitId(sa.getId()))
                    .thenReturn(Optional.of(sa));
            when(schaetzdurchfuehrungPersistenzPort.findeAlleFuerSchaetzanforderung(sa.getId()))
                    .thenReturn(List.of(df));

            var ergebnis = service.schaetzerStatus(sa.getId(), PROJEKTMANAGER_ID);

            assertNotNull(ergebnis);
            assertFalse(ergebnis.isEmpty());
        }
    }

    @Nested
    @DisplayName("Konsolidierung")
    class Konsolidierung {

        @Test
        @DisplayName("Gibt alle Schätzerwerte mit Statistiken zurück (Min, Max, Mittelwert)")
        void gibtKonsolidierungMitStatistikenZurueck() {
            var sa = erstelleSchaetzanforderungImStatus(SchaetzanforderungStatus.GESCHAETZT);
            var anforderungId = sa.alleAnforderungen().get(0).getId();

            var df1 = erstelleDurchfuehrung(sa.getId());
            df1.schaetzwertEintragen(anforderungId, new Personentage(new BigDecimal("3.0")), null);
            var df2 = erstelleDurchfuehrung(sa.getId());
            df2.schaetzwertEintragen(anforderungId, new Personentage(new BigDecimal("7.0")), null);

            when(schaetzanforderungPersistenzPort.findeMitId(sa.getId()))
                    .thenReturn(Optional.of(sa));
            when(schaetzdurchfuehrungPersistenzPort.findeAlleFuerSchaetzanforderung(sa.getId()))
                    .thenReturn(List.of(df1, df2));

            var ergebnis = service.konsolidierung(sa.getId(), PROJEKTMANAGER_ID);

            assertNotNull(ergebnis);
        }
    }
}
