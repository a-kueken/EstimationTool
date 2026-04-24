package de.twinbait.schaetztool.projekt.domain.model;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit-Tests für das Projekt-Domain-Modell.
 * Validates: Requirements 1.1, 1.2, 1.4
 */
@Epic("Projekt Domain")
@Feature("Projektverwaltung")
class ProjektTest {

    private static final BenutzerId PROJEKTMANAGER_ID = new BenutzerId(UUID.randomUUID());

    @Nested
    @DisplayName("Projekt erstellen")
    class Erstellen {

        @Test
        @DisplayName("Projekt wird mit Name, Beschreibung, Kunde und ProjektmanagerId erstellt")
        void projektErstellenMitAllenFeldern() {
            Projekt projekt = new Projekt("Webshop", "Online-Shop für Kunden", "ACME GmbH", PROJEKTMANAGER_ID);

            assertAll(
                () -> assertNotNull(projekt.getId(), "ProjektId darf nicht null sein"),
                () -> assertEquals("Webshop", projekt.getName()),
                () -> assertEquals("Online-Shop für Kunden", projekt.getBeschreibung()),
                () -> assertEquals("ACME GmbH", projekt.getKunde()),
                () -> assertEquals(PROJEKTMANAGER_ID, projekt.getProjektmanagerId()),
                () -> assertNotNull(projekt.getErstelltAm(), "ErstelltAm darf nicht null sein")
            );
        }

        @Test
        @DisplayName("Projekt-Erstellung mit leerem Namen wirft Exception")
        void projektErstellenMitLeeremNamenWirftException() {
            assertThrows(IllegalArgumentException.class,
                () -> new Projekt("", "Beschreibung", "Kunde", PROJEKTMANAGER_ID));
        }

        @Test
        @DisplayName("Projekt-Erstellung mit null-Namen wirft Exception")
        void projektErstellenMitNullNamenWirftException() {
            assertThrows(IllegalArgumentException.class,
                () -> new Projekt(null, "Beschreibung", "Kunde", PROJEKTMANAGER_ID));
        }
    }

    @Nested
    @DisplayName("Projekt bearbeiten")
    class Bearbeiten {

        @Test
        @DisplayName("Bearbeiten aktualisiert Name, Beschreibung und Kunde")
        void bearbeitenAktualisiertFelder() {
            Projekt projekt = new Projekt("Alt", "Alte Beschreibung", "Alter Kunde", PROJEKTMANAGER_ID);

            projekt.bearbeiten("Neu", "Neue Beschreibung", "Neuer Kunde");

            assertAll(
                () -> assertEquals("Neu", projekt.getName()),
                () -> assertEquals("Neue Beschreibung", projekt.getBeschreibung()),
                () -> assertEquals("Neuer Kunde", projekt.getKunde())
            );
        }

        @Test
        @DisplayName("Bearbeiten mit leerem Namen wirft Exception")
        void bearbeitenMitLeeremNamenWirftException() {
            Projekt projekt = new Projekt("Projekt", "Beschreibung", "Kunde", PROJEKTMANAGER_ID);

            assertThrows(IllegalArgumentException.class,
                () -> projekt.bearbeiten("", "Beschreibung", "Kunde"));
        }

        @Test
        @DisplayName("Bearbeiten mit null-Namen wirft Exception")
        void bearbeitenMitNullNamenWirftException() {
            Projekt projekt = new Projekt("Projekt", "Beschreibung", "Kunde", PROJEKTMANAGER_ID);

            assertThrows(IllegalArgumentException.class,
                () -> projekt.bearbeiten(null, "Beschreibung", "Kunde"));
        }
    }

    @Nested
    @DisplayName("Zugehörigkeit validieren")
    class Zugehoerigkeit {

        @Test
        @DisplayName("validiereZugehoerigkeit wirft keine Exception bei korrektem Projektmanager")
        void validiereZugehoerigkeitMitKorrektemProjektmanager() {
            Projekt projekt = new Projekt("Projekt", "Beschreibung", "Kunde", PROJEKTMANAGER_ID);

            assertDoesNotThrow(() -> projekt.validiereZugehoerigkeit(PROJEKTMANAGER_ID));
        }

        @Test
        @DisplayName("validiereZugehoerigkeit wirft ProjektZugriffVerweigertException bei fremdem Projektmanager")
        void validiereZugehoerigkeitMitFremdemProjektmanager() {
            Projekt projekt = new Projekt("Projekt", "Beschreibung", "Kunde", PROJEKTMANAGER_ID);
            BenutzerId fremderProjektmanager = new BenutzerId(UUID.randomUUID());

            assertThrows(ProjektZugriffVerweigertException.class,
                () -> projekt.validiereZugehoerigkeit(fremderProjektmanager));
        }
    }
}
