package de.twinbait.schaetztool.schaetzanforderung.application.service;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.projekt.domain.model.ProjektId;
import de.twinbait.schaetztool.schaetzanforderung.application.port.in.SchaetzdurchfuehrungDetails;
import de.twinbait.schaetztool.schaetzanforderung.application.port.in.SchaetzwertEintragenCommand;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzanforderungPersistenzPort;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzdurchfuehrungPersistenzPort;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.*;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit-Tests für den SchaetzdurchfuehrungApplicationService.
 * Validates: Requirements 5.1-5.5, 6.1-6.5, 12.1-12.6
 */
@Epic("Schaetzanforderung Application")
@Feature("Schätzprozess")
@ExtendWith(MockitoExtension.class)
class SchaetzdurchfuehrungApplicationServiceTest {

    @Mock
    private SchaetzdurchfuehrungPersistenzPort schaetzdurchfuehrungPersistenzPort;

    @Mock
    private SchaetzanforderungPersistenzPort schaetzanforderungPersistenzPort;

    private SchaetzdurchfuehrungApplicationService service;

    private static final SchaetzanforderungId SA_ID = new SchaetzanforderungId(UUID.randomUUID());
    private static final AnforderungId ANFORDERUNG_ID = new AnforderungId(UUID.randomUUID());

    @BeforeEach
    void setUp() {
        service = new SchaetzdurchfuehrungApplicationService(
                schaetzdurchfuehrungPersistenzPort,
                schaetzanforderungPersistenzPort
        );
    }

    // ── Hilfsmethoden ────────────────────────────────────────────────────

    private Schaetzdurchfuehrung erstelleOffeneDurchfuehrung() {
        return new Schaetzdurchfuehrung(SA_ID,
                new EmailAdresse("schaetzer@test.de"),
                List.of(ANFORDERUNG_ID));
    }

    private Schaetzdurchfuehrung erstelleInBearbeitungDurchfuehrung() {
        var df = erstelleOffeneDurchfuehrung();
        df.schaetzwertEintragen(ANFORDERUNG_ID, new Personentage(BigDecimal.ONE), null);
        return df;
    }

    private Schaetzdurchfuehrung erstelleAbgeschlosseneDurchfuehrung() {
        var df = erstelleInBearbeitungDurchfuehrung();
        df.abschliessen();
        return df;
    }

    private Schaetzdurchfuehrung erstelleAbgelaufeneDurchfuehrung() {
        var abgelaufenerLink = new InviteLink(
                new InviteLinkToken(UUID.randomUUID().toString()),
                LocalDateTime.now().minusDays(8),
                InviteLink.STANDARD_GUELTIGKEIT
        );
        return new Schaetzdurchfuehrung(
                new SchaetzdurchfuehrungId(UUID.randomUUID()),
                SA_ID,
                new EmailAdresse("schaetzer@test.de"),
                abgelaufenerLink,
                SchaetzdurchfuehrungStatus.OFFEN,
                new LinkedHashMap<>(),
                List.of(ANFORDERUNG_ID)
        );
    }

    // ── Nested Test Classes ──────────────────────────────────────────────

    @Nested
    @DisplayName("SchaetzwertEintragen")
    class SchaetzwertEintragen {

        @Test
        @DisplayName("Lädt Durchführung, trägt Wert ein und speichert")
        void traegtWertEinUndSpeichert() {
            var df = erstelleOffeneDurchfuehrung();
            when(schaetzdurchfuehrungPersistenzPort.findeMitId(df.getId()))
                    .thenReturn(Optional.of(df));

            var command = new SchaetzwertEintragenCommand(
                    df.getId(), ANFORDERUNG_ID,
                    new Personentage(new BigDecimal("5.0")), "Kommentar");

            service.schaetzwertEintragen(command);

            verify(schaetzdurchfuehrungPersistenzPort).speichern(df);
            assertEquals(SchaetzdurchfuehrungStatus.IN_BEARBEITUNG, df.getStatus());
            assertEquals(new Personentage(new BigDecimal("5.0")),
                    df.getSchaetzpositionen().get(ANFORDERUNG_ID).wert());
        }

        @Test
        @DisplayName("Wirft SchaetzdurchfuehrungNichtGefundenException wenn nicht gefunden")
        void nichtGefunden() {
            var id = new SchaetzdurchfuehrungId(UUID.randomUUID());
            when(schaetzdurchfuehrungPersistenzPort.findeMitId(id))
                    .thenReturn(Optional.empty());

            var command = new SchaetzwertEintragenCommand(
                    id, ANFORDERUNG_ID,
                    new Personentage(BigDecimal.ONE), null);

            assertThrows(SchaetzdurchfuehrungNichtGefundenException.class,
                    () -> service.schaetzwertEintragen(command));
        }
    }

    @Nested
    @DisplayName("Abschliessen")
    class Abschliessen {

        @Test
        @DisplayName("Lädt, schließt ab und speichert")
        void schliesstAbUndSpeichert() {
            var df = erstelleInBearbeitungDurchfuehrung();
            when(schaetzdurchfuehrungPersistenzPort.findeMitId(df.getId()))
                    .thenReturn(Optional.of(df));
            when(schaetzdurchfuehrungPersistenzPort.findeAlleFuerSchaetzanforderung(SA_ID))
                    .thenReturn(List.of(df));
            when(schaetzanforderungPersistenzPort.findeMitId(SA_ID))
                    .thenReturn(Optional.of(erstelleSchaetzanforderungInSchaetzung()));

            service.abschliessen(df.getId());

            assertEquals(SchaetzdurchfuehrungStatus.ABGESCHLOSSEN, df.getStatus());
            verify(schaetzdurchfuehrungPersistenzPort).speichern(df);
        }

        @Test
        @DisplayName("Wirft UngueltigerStatusuebergangException wenn nicht IN_BEARBEITUNG")
        void nichtInBearbeitung() {
            var df = erstelleOffeneDurchfuehrung();
            when(schaetzdurchfuehrungPersistenzPort.findeMitId(df.getId()))
                    .thenReturn(Optional.of(df));

            assertThrows(UngueltigerStatusuebergangException.class,
                    () -> service.abschliessen(df.getId()));
        }

        @Test
        @DisplayName("Prüft ob alle Durchführungen abgeschlossen → automatischer Statuswechsel")
        void automatischerStatuswechselWennAlleAbgeschlossen() {
            var df1 = erstelleInBearbeitungDurchfuehrung();
            var df2 = erstelleAbgeschlosseneDurchfuehrung();

            when(schaetzdurchfuehrungPersistenzPort.findeMitId(df1.getId()))
                    .thenReturn(Optional.of(df1));

            // Nach Abschluss von df1 sind beide abgeschlossen
            when(schaetzdurchfuehrungPersistenzPort.findeAlleFuerSchaetzanforderung(SA_ID))
                    .thenReturn(List.of(df1, df2));

            var sa = erstelleSchaetzanforderungInSchaetzung();
            when(schaetzanforderungPersistenzPort.findeMitId(SA_ID))
                    .thenReturn(Optional.of(sa));

            service.abschliessen(df1.getId());

            assertEquals(SchaetzanforderungStatus.GESCHAETZT, sa.getStatus());
            verify(schaetzanforderungPersistenzPort).speichern(sa);
        }

        private Schaetzanforderung erstelleSchaetzanforderungInSchaetzung() {
            var sa = new Schaetzanforderung(new ProjektId(UUID.randomUUID()),
                    new BenutzerId(UUID.randomUUID()), "Test");
            var gruppe = new Anforderungsgruppe("G1", null, 1);
            sa.gruppeHinzufuegen(gruppe);
            sa.anforderungHinzufuegen(gruppe.getId(), new Anforderung("A1", null, 1));
            sa.schaetzerHinzufuegen(List.of(new EmailAdresse("schaetzer@test.de")));
            sa.starten();
            return sa;
        }
    }

    @Nested
    @DisplayName("Wiedereroeffnen")
    class Wiedereroeffnen {

        @Test
        @DisplayName("Lädt, eröffnet wieder und speichert")
        void wiedereroeffnetUndSpeichert() {
            var df = erstelleAbgeschlosseneDurchfuehrung();
            when(schaetzdurchfuehrungPersistenzPort.findeMitId(df.getId()))
                    .thenReturn(Optional.of(df));

            service.wiedereroeffnen(df.getId());

            assertEquals(SchaetzdurchfuehrungStatus.IN_BEARBEITUNG, df.getStatus());
            verify(schaetzdurchfuehrungPersistenzPort).speichern(df);
        }

        @Test
        @DisplayName("Wirft UngueltigerStatusuebergangException wenn nicht ABGESCHLOSSEN")
        void nichtAbgeschlossen() {
            var df = erstelleInBearbeitungDurchfuehrung();
            when(schaetzdurchfuehrungPersistenzPort.findeMitId(df.getId()))
                    .thenReturn(Optional.of(df));

            assertThrows(UngueltigerStatusuebergangException.class,
                    () -> service.wiedereroeffnen(df.getId()));
        }
    }

    @Nested
    @DisplayName("InviteTokenAbfrage")
    class InviteTokenAbfrage {

        @Test
        @DisplayName("Lädt Durchführung anhand des Tokens")
        void laedtMitToken() {
            var df = erstelleOffeneDurchfuehrung();
            var token = df.getInviteLink().token();
            when(schaetzdurchfuehrungPersistenzPort.findeMitToken(token))
                    .thenReturn(Optional.of(df));

            var sa = erstelleSchaetzanforderungFuerInvite();
            when(schaetzanforderungPersistenzPort.findeMitId(SA_ID))
                    .thenReturn(Optional.of(sa));

            var ergebnis = service.fuerInviteToken(token);

            assertNotNull(ergebnis);
            assertEquals(df.getId(), ergebnis.id());
            assertEquals(df.getSchaetzerEmail(), ergebnis.schaetzerEmail());
            assertEquals(df.getStatus(), ergebnis.status());
            assertEquals(sa.getBezeichnung(), ergebnis.schaetzanforderungBezeichnung());
        }

        private Schaetzanforderung erstelleSchaetzanforderungFuerInvite() {
            return new Schaetzanforderung(SA_ID,
                    new ProjektId(UUID.randomUUID()),
                    new BenutzerId(UUID.randomUUID()),
                    "Test-SA",
                    SchaetzanforderungStatus.IN_SCHAETZUNG,
                    LocalDateTime.now(),
                    List.of(),
                    List.of(new EmailAdresse("schaetzer@test.de")));
        }

        @Test
        @DisplayName("Wirft InviteLinkUngueltigException wenn Token nicht gefunden")
        void tokenNichtGefunden() {
            var token = new InviteLinkToken(UUID.randomUUID().toString());
            when(schaetzdurchfuehrungPersistenzPort.findeMitToken(token))
                    .thenReturn(Optional.empty());

            assertThrows(InviteLinkUngueltigException.class,
                    () -> service.fuerInviteToken(token));
        }

        @Test
        @DisplayName("Wirft InviteLinkAbgelaufenException wenn Link abgelaufen")
        void linkAbgelaufen() {
            var df = erstelleAbgelaufeneDurchfuehrung();
            var token = df.getInviteLink().token();
            when(schaetzdurchfuehrungPersistenzPort.findeMitToken(token))
                    .thenReturn(Optional.of(df));

            assertThrows(InviteLinkAbgelaufenException.class,
                    () -> service.fuerInviteToken(token));
        }
    }
}
