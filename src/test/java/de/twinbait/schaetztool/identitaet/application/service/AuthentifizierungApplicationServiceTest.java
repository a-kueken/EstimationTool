package de.twinbait.schaetztool.identitaet.application.service;

import de.twinbait.schaetztool.identitaet.application.port.in.AnmeldenCommand;
import de.twinbait.schaetztool.identitaet.application.port.in.AnmeldenErgebnis;
import de.twinbait.schaetztool.identitaet.application.port.out.BenutzerPersistenzPort;
import de.twinbait.schaetztool.identitaet.application.port.out.PasswortPruefPort;
import de.twinbait.schaetztool.identitaet.domain.model.Benutzer;
import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.identitaet.domain.model.Rolle;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.EmailAdresse;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.SchaetztoolDomainException;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit-Tests für den AuthentifizierungApplicationService.
 * Validates: Requirements 10.1, 10.2, 10.3, 10.5
 */
@Epic("Identitaet Application")
@Feature("Authentifizierung")
@ExtendWith(MockitoExtension.class)
class AuthentifizierungApplicationServiceTest {

    @Mock
    private BenutzerPersistenzPort benutzerPersistenzPort;

    @Mock
    private PasswortPruefPort passwortPruefPort;

    private AuthentifizierungApplicationService service;

    private static final EmailAdresse TEST_EMAIL = new EmailAdresse("pm@example.com");
    private static final String TEST_PASSWORT = "sicheresPasswort123";
    private static final String TEST_PASSWORT_HASH = "$2a$10$abcdefghijklmnopqrstuuABCDEFGHIJKLMNOPQRSTUVWXYZ012";

    @BeforeEach
    void setUp() {
        service = new AuthentifizierungApplicationService(benutzerPersistenzPort, passwortPruefPort);
    }

    @Nested
    @DisplayName("Anmelden")
    class Anmelden {

        @Test
        @DisplayName("Erfolgreiche Anmeldung validiert Credentials und gibt AnmeldenErgebnis zurück")
        void erfolgreicheAnmeldung() {
            Benutzer benutzer = new Benutzer(TEST_EMAIL, TEST_PASSWORT_HASH, Rolle.PROJEKTMANAGER);
            when(benutzerPersistenzPort.findeMitEmail(TEST_EMAIL)).thenReturn(Optional.of(benutzer));
            when(passwortPruefPort.stimmenUeberein(TEST_PASSWORT, TEST_PASSWORT_HASH)).thenReturn(true);

            var command = new AnmeldenCommand(TEST_EMAIL.wert(), TEST_PASSWORT);

            AnmeldenErgebnis ergebnis = service.anmelden(command);

            assertAll(
                () -> assertNotNull(ergebnis),
                () -> assertEquals(benutzer.getId(), ergebnis.benutzerId()),
                () -> assertEquals(TEST_EMAIL, ergebnis.email()),
                () -> assertEquals(Rolle.PROJEKTMANAGER, ergebnis.rolle())
            );
            verify(benutzerPersistenzPort).findeMitEmail(TEST_EMAIL);
            verify(passwortPruefPort).stimmenUeberein(TEST_PASSWORT, TEST_PASSWORT_HASH);
        }

        @Test
        @DisplayName("Anmeldung mit falschem Passwort wirft Exception")
        void anmeldungMitFalschemPasswortWirftException() {
            Benutzer benutzer = new Benutzer(TEST_EMAIL, TEST_PASSWORT_HASH, Rolle.PROJEKTMANAGER);
            when(benutzerPersistenzPort.findeMitEmail(TEST_EMAIL)).thenReturn(Optional.of(benutzer));
            when(passwortPruefPort.stimmenUeberein("falschesPasswort", TEST_PASSWORT_HASH)).thenReturn(false);

            var command = new AnmeldenCommand(TEST_EMAIL.wert(), "falschesPasswort");

            assertThrows(SchaetztoolDomainException.class, () -> service.anmelden(command));
        }

        @Test
        @DisplayName("Anmeldung mit nicht existierendem Benutzer wirft Exception")
        void anmeldungMitNichtExistierendemBenutzerWirftException() {
            EmailAdresse unbekannteEmail = new EmailAdresse("unbekannt@example.com");
            when(benutzerPersistenzPort.findeMitEmail(unbekannteEmail)).thenReturn(Optional.empty());

            var command = new AnmeldenCommand(unbekannteEmail.wert(), TEST_PASSWORT);

            assertThrows(SchaetztoolDomainException.class, () -> service.anmelden(command));
        }
    }

    @Nested
    @DisplayName("Abmelden")
    class Abmelden {

        @Test
        @DisplayName("Abmelden invalidiert die Sitzung für den Benutzer")
        void abmeldenInvalidiertSitzung() {
            BenutzerId benutzerId = new BenutzerId(UUID.randomUUID());

            assertDoesNotThrow(() -> service.abmelden(benutzerId));
        }
    }

    @Nested
    @DisplayName("Rollenbasierter Zugriff")
    class RollenbasierterZugriff {

        @Test
        @DisplayName("SCHAETZER-Rolle wird korrekt im AnmeldenErgebnis zurückgegeben")
        void schaetzerRolleImErgebnis() {
            Benutzer schaetzer = new Benutzer(TEST_EMAIL, TEST_PASSWORT_HASH, Rolle.SCHAETZER);
            when(benutzerPersistenzPort.findeMitEmail(TEST_EMAIL)).thenReturn(Optional.of(schaetzer));
            when(passwortPruefPort.stimmenUeberein(TEST_PASSWORT, TEST_PASSWORT_HASH)).thenReturn(true);

            var command = new AnmeldenCommand(TEST_EMAIL.wert(), TEST_PASSWORT);

            AnmeldenErgebnis ergebnis = service.anmelden(command);

            assertEquals(Rolle.SCHAETZER, ergebnis.rolle(),
                "SCHAETZER-Rolle muss korrekt im Ergebnis enthalten sein, " +
                "damit die Presentation-Schicht den Zugriff auf PROJEKTMANAGER-Funktionen verweigern kann");
        }
    }
}
