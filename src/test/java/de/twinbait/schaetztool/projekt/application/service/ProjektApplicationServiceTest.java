package de.twinbait.schaetztool.projekt.application.service;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.projekt.application.port.in.ProjektBearbeitenCommand;
import de.twinbait.schaetztool.projekt.application.port.in.ProjektErstellenCommand;
import de.twinbait.schaetztool.projekt.application.port.in.ProjektUebersicht;
import de.twinbait.schaetztool.projekt.application.port.out.ProjektPersistenzPort;
import de.twinbait.schaetztool.projekt.domain.model.Projekt;
import de.twinbait.schaetztool.projekt.domain.model.ProjektId;
import de.twinbait.schaetztool.projekt.domain.model.ProjektNichtGefundenException;
import de.twinbait.schaetztool.projekt.domain.model.ProjektZugriffVerweigertException;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzanforderungPersistenzPort;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit-Tests für den ProjektApplicationService.
 * Validates: Requirements 1.1, 1.2, 1.3, 1.4
 */
@Epic("Projekt Application")
@Feature("Projektverwaltung")
@ExtendWith(MockitoExtension.class)
class ProjektApplicationServiceTest {

    @Mock
    private ProjektPersistenzPort projektPersistenzPort;

    @Mock
    private SchaetzanforderungPersistenzPort schaetzanforderungPersistenzPort;

    private ProjektApplicationService service;

    private static final BenutzerId PROJEKTMANAGER_ID = new BenutzerId(UUID.randomUUID());
    private static final BenutzerId FREMDER_PROJEKTMANAGER_ID = new BenutzerId(UUID.randomUUID());

    @BeforeEach
    void setUp() {
        service = new ProjektApplicationService(projektPersistenzPort, schaetzanforderungPersistenzPort);
    }

    @Nested
    @DisplayName("Projekt erstellen")
    class Erstellen {

        @Test
        @DisplayName("Erstellt ein Projekt und speichert es über ProjektPersistenzPort")
        void erstelltProjektUndSpeichert() {
            var command = new ProjektErstellenCommand("Webshop", "Online-Shop", "ACME GmbH", PROJEKTMANAGER_ID);

            ProjektId ergebnis = service.erstellen(command);

            assertNotNull(ergebnis, "Erstellen muss eine ProjektId zurückgeben");
            verify(projektPersistenzPort).speichern(any(Projekt.class));
        }
    }

    @Nested
    @DisplayName("Projekt bearbeiten")
    class Bearbeiten {

        @Test
        @DisplayName("Lädt Projekt, validiert Zugehörigkeit, bearbeitet und speichert")
        void bearbeitetProjektErfolgreich() {
            Projekt projekt = new Projekt("Alt", "Alte Beschreibung", "Alter Kunde", PROJEKTMANAGER_ID);
            ProjektId projektId = projekt.getId();
            when(projektPersistenzPort.findeMitId(projektId)).thenReturn(Optional.of(projekt));

            var command = new ProjektBearbeitenCommand(projektId, "Neu", "Neue Beschreibung", "Neuer Kunde", PROJEKTMANAGER_ID);

            service.bearbeiten(command);

            verify(projektPersistenzPort).findeMitId(projektId);
            verify(projektPersistenzPort).speichern(projekt);
            assertEquals("Neu", projekt.getName());
            assertEquals("Neue Beschreibung", projekt.getBeschreibung());
            assertEquals("Neuer Kunde", projekt.getKunde());
        }

        @Test
        @DisplayName("Wirft ProjektNichtGefundenException wenn Projekt nicht existiert")
        void bearbeitenProjektNichtGefunden() {
            ProjektId projektId = new ProjektId(UUID.randomUUID());
            when(projektPersistenzPort.findeMitId(projektId)).thenReturn(Optional.empty());

            var command = new ProjektBearbeitenCommand(projektId, "Neu", "Beschreibung", "Kunde", PROJEKTMANAGER_ID);

            assertThrows(ProjektNichtGefundenException.class, () -> service.bearbeiten(command));
        }

        @Test
        @DisplayName("Wirft ProjektZugriffVerweigertException bei fremdem Projektmanager")
        void bearbeitenFremderProjektmanager() {
            Projekt projekt = new Projekt("Projekt", "Beschreibung", "Kunde", PROJEKTMANAGER_ID);
            ProjektId projektId = projekt.getId();
            when(projektPersistenzPort.findeMitId(projektId)).thenReturn(Optional.of(projekt));

            var command = new ProjektBearbeitenCommand(projektId, "Neu", "Beschreibung", "Kunde", FREMDER_PROJEKTMANAGER_ID);

            assertThrows(ProjektZugriffVerweigertException.class, () -> service.bearbeiten(command));
        }
    }

    @Nested
    @DisplayName("Projekt löschen")
    class Loeschen {

        @Test
        @DisplayName("Löscht Projekt und alle zugehörigen Schätzanforderungen kaskadierend")
        void loeschtProjektMitKaskade() {
            Projekt projekt = new Projekt("Projekt", "Beschreibung", "Kunde", PROJEKTMANAGER_ID);
            ProjektId projektId = projekt.getId();
            when(projektPersistenzPort.findeMitId(projektId)).thenReturn(Optional.of(projekt));

            service.loeschen(projektId, PROJEKTMANAGER_ID);

            verify(projektPersistenzPort).findeMitId(projektId);
            verify(schaetzanforderungPersistenzPort).loescheAlleFuerProjekt(projektId);
            verify(projektPersistenzPort).loeschen(projektId);
        }

        @Test
        @DisplayName("Wirft ProjektNichtGefundenException wenn Projekt nicht existiert")
        void loeschenProjektNichtGefunden() {
            ProjektId projektId = new ProjektId(UUID.randomUUID());
            when(projektPersistenzPort.findeMitId(projektId)).thenReturn(Optional.empty());

            assertThrows(ProjektNichtGefundenException.class, () -> service.loeschen(projektId, PROJEKTMANAGER_ID));
        }

        @Test
        @DisplayName("Wirft ProjektZugriffVerweigertException bei fremdem Projektmanager")
        void loeschenFremderProjektmanager() {
            Projekt projekt = new Projekt("Projekt", "Beschreibung", "Kunde", PROJEKTMANAGER_ID);
            ProjektId projektId = projekt.getId();
            when(projektPersistenzPort.findeMitId(projektId)).thenReturn(Optional.of(projekt));

            assertThrows(ProjektZugriffVerweigertException.class,
                () -> service.loeschen(projektId, FREMDER_PROJEKTMANAGER_ID));
        }
    }

    @Nested
    @DisplayName("Projekte abfragen")
    class Abfragen {

        @Test
        @DisplayName("Gibt Liste von ProjektUebersicht für den Projektmanager zurück")
        void gibtProjektUebersichtZurueck() {
            Projekt projekt1 = new Projekt("Projekt A", "Beschreibung A", "Kunde A", PROJEKTMANAGER_ID);
            Projekt projekt2 = new Projekt("Projekt B", "Beschreibung B", "Kunde B", PROJEKTMANAGER_ID);
            when(projektPersistenzPort.findeAlleFuerProjektmanager(PROJEKTMANAGER_ID))
                .thenReturn(List.of(projekt1, projekt2));

            List<ProjektUebersicht> ergebnis = service.alleFuer(PROJEKTMANAGER_ID);

            assertNotNull(ergebnis);
            assertEquals(2, ergebnis.size());
            assertEquals("Projekt A", ergebnis.get(0).name());
            assertEquals("Projekt B", ergebnis.get(1).name());
            verify(projektPersistenzPort).findeAlleFuerProjektmanager(PROJEKTMANAGER_ID);
        }
    }
}
