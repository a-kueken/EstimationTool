package de.twinbait.schaetztool.identitaet.domain.model;

import de.twinbait.schaetztool.schaetzanforderung.domain.model.EmailAdresse;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit-Tests für das Benutzer-Domain-Modell.
 * Validates: Requirements 10.1, 10.3
 */
@Epic("Identitaet Domain")
@Feature("Authentifizierung")
class BenutzerTest {

    private static final EmailAdresse GUELTIGE_EMAIL = new EmailAdresse("max@example.com");
    private static final String GUELTIGER_PASSWORT_HASH = "$2a$10$abcdefghijklmnopqrstuuABCDEFGHIJKLMNOPQRSTUVWXYZ012";

    @Nested
    @DisplayName("Benutzer erstellen")
    class Erstellen {

        @Test
        @DisplayName("Benutzer wird mit Email, PasswortHash, Rolle und ErstelltAm erstellt")
        void benutzerErstellenMitAllenFeldern() {
            Benutzer benutzer = new Benutzer(GUELTIGE_EMAIL, GUELTIGER_PASSWORT_HASH, Rolle.PROJEKTMANAGER);

            assertAll(
                () -> assertNotNull(benutzer.getId(), "BenutzerId darf nicht null sein"),
                () -> assertEquals(GUELTIGE_EMAIL, benutzer.getEmail()),
                () -> assertEquals(GUELTIGER_PASSWORT_HASH, benutzer.getPasswortHash()),
                () -> assertEquals(Rolle.PROJEKTMANAGER, benutzer.getRolle()),
                () -> assertNotNull(benutzer.getErstelltAm(), "ErstelltAm darf nicht null sein"),
                () -> assertTrue(benutzer.getErstelltAm().isBefore(LocalDateTime.now().plusSeconds(1)))
            );
        }

        @Test
        @DisplayName("Benutzer mit Rolle SCHAETZER wird korrekt erstellt")
        void benutzerErstellenMitRolleSchaetzer() {
            Benutzer benutzer = new Benutzer(GUELTIGE_EMAIL, GUELTIGER_PASSWORT_HASH, Rolle.SCHAETZER);

            assertEquals(Rolle.SCHAETZER, benutzer.getRolle());
        }
    }

    @Nested
    @DisplayName("Rollen-Validierung")
    class RollenValidierung {

        @Test
        @DisplayName("Rolle PROJEKTMANAGER ist gültig")
        void rolleProjektmanagerIstGueltig() {
            Benutzer benutzer = new Benutzer(GUELTIGE_EMAIL, GUELTIGER_PASSWORT_HASH, Rolle.PROJEKTMANAGER);

            assertEquals(Rolle.PROJEKTMANAGER, benutzer.getRolle());
        }

        @Test
        @DisplayName("Rolle SCHAETZER ist gültig")
        void rolleSchaetzerIstGueltig() {
            Benutzer benutzer = new Benutzer(GUELTIGE_EMAIL, GUELTIGER_PASSWORT_HASH, Rolle.SCHAETZER);

            assertEquals(Rolle.SCHAETZER, benutzer.getRolle());
        }

        @Test
        @DisplayName("Rolle-Enum enthält genau PROJEKTMANAGER und SCHAETZER")
        void rolleEnumEnthaeltErwarteteWerte() {
            Rolle[] rollen = Rolle.values();

            assertAll(
                () -> assertEquals(2, rollen.length),
                () -> assertNotNull(Rolle.valueOf("PROJEKTMANAGER")),
                () -> assertNotNull(Rolle.valueOf("SCHAETZER"))
            );
        }
    }

    @Nested
    @DisplayName("Ungültige Eingaben")
    class UngueltigeEingaben {

        @Test
        @DisplayName("Benutzer-Erstellung mit null-Email wirft Exception")
        void benutzerErstellenMitNullEmailWirftException() {
            assertThrows(IllegalArgumentException.class,
                () -> new Benutzer(null, GUELTIGER_PASSWORT_HASH, Rolle.PROJEKTMANAGER));
        }

        @Test
        @DisplayName("Benutzer-Erstellung mit leerem PasswortHash wirft Exception")
        void benutzerErstellenMitLeeremPasswortHashWirftException() {
            assertThrows(IllegalArgumentException.class,
                () -> new Benutzer(GUELTIGE_EMAIL, "", Rolle.PROJEKTMANAGER));
        }

        @Test
        @DisplayName("Benutzer-Erstellung mit null PasswortHash wirft Exception")
        void benutzerErstellenMitNullPasswortHashWirftException() {
            assertThrows(IllegalArgumentException.class,
                () -> new Benutzer(GUELTIGE_EMAIL, null, Rolle.PROJEKTMANAGER));
        }

        @Test
        @DisplayName("Benutzer-Erstellung mit null Rolle wirft Exception")
        void benutzerErstellenMitNullRolleWirftException() {
            assertThrows(IllegalArgumentException.class,
                () -> new Benutzer(GUELTIGE_EMAIL, GUELTIGER_PASSWORT_HASH, null));
        }

        @Test
        @DisplayName("Benutzer-Erstellung mit Whitespace-only PasswortHash wirft Exception")
        void benutzerErstellenMitWhitespacePasswortHashWirftException() {
            assertThrows(IllegalArgumentException.class,
                () -> new Benutzer(GUELTIGE_EMAIL, "   ", Rolle.PROJEKTMANAGER));
        }
    }
}
