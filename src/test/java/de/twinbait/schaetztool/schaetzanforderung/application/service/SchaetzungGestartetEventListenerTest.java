package de.twinbait.schaetztool.schaetzanforderung.application.service;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.projekt.domain.model.ProjektId;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.EmailVersandPort;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzanforderungPersistenzPort;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzdurchfuehrungPersistenzPort;
import de.twinbait.schaetztool.schaetzanforderung.domain.event.SchaetzungGestartetEvent;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.*;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit-Tests für den SchaetzungGestartetEventListener.
 * Validates: Requirements 4.2, 4.3, 4.4
 */
@Epic("Schaetzanforderung Application")
@Feature("Domain Event Handling")
@ExtendWith(MockitoExtension.class)
class SchaetzungGestartetEventListenerTest {

    @Mock
    private SchaetzanforderungPersistenzPort schaetzanforderungPersistenzPort;

    @Mock
    private SchaetzdurchfuehrungPersistenzPort schaetzdurchfuehrungPersistenzPort;

    @Mock
    private EmailVersandPort emailVersandPort;

    @Captor
    private ArgumentCaptor<Schaetzdurchfuehrung> durchfuehrungCaptor;

    private SchaetzungGestartetEventListener listener;

    @BeforeEach
    void setUp() {
        listener = new SchaetzungGestartetEventListener(
                schaetzanforderungPersistenzPort,
                schaetzdurchfuehrungPersistenzPort,
                emailVersandPort
        );
    }

    @Test
    @DisplayName("Erstellt eine Schätzdurchführung pro Schätzer-Email")
    void erstelltDurchfuehrungProSchaetzer() {
        var schaetzanforderung = erstelleSchaetzanforderungMitAnforderungen();
        var emails = List.of(
                new EmailAdresse("a@test.de"),
                new EmailAdresse("b@test.de"),
                new EmailAdresse("c@test.de")
        );
        var event = new SchaetzungGestartetEvent(
                schaetzanforderung.getId(), emails, LocalDateTime.now());

        when(schaetzanforderungPersistenzPort.findeMitId(schaetzanforderung.getId()))
                .thenReturn(Optional.of(schaetzanforderung));

        listener.handle(event);

        verify(schaetzdurchfuehrungPersistenzPort, times(3)).speichern(durchfuehrungCaptor.capture());
        var erstellteDurchfuehrungen = durchfuehrungCaptor.getAllValues();
        assertEquals(3, erstellteDurchfuehrungen.size());

        var erstellteEmails = erstellteDurchfuehrungen.stream()
                .map(Schaetzdurchfuehrung::getSchaetzerEmail)
                .toList();
        assertTrue(erstellteEmails.contains(new EmailAdresse("a@test.de")));
        assertTrue(erstellteEmails.contains(new EmailAdresse("b@test.de")));
        assertTrue(erstellteEmails.contains(new EmailAdresse("c@test.de")));
    }

    @Test
    @DisplayName("Jede Schätzdurchführung hat einen eindeutigen Invite-Link-Token")
    void eindeutigeInviteLinkTokens() {
        var schaetzanforderung = erstelleSchaetzanforderungMitAnforderungen();
        var emails = List.of(
                new EmailAdresse("a@test.de"),
                new EmailAdresse("b@test.de")
        );
        var event = new SchaetzungGestartetEvent(
                schaetzanforderung.getId(), emails, LocalDateTime.now());

        when(schaetzanforderungPersistenzPort.findeMitId(schaetzanforderung.getId()))
                .thenReturn(Optional.of(schaetzanforderung));

        listener.handle(event);

        verify(schaetzdurchfuehrungPersistenzPort, times(2)).speichern(durchfuehrungCaptor.capture());
        var tokens = durchfuehrungCaptor.getAllValues().stream()
                .map(d -> d.getInviteLink().token().wert())
                .distinct()
                .toList();
        assertEquals(2, tokens.size(), "Jede Durchführung muss ein eindeutiges Token haben");
    }

    @Test
    @DisplayName("Versendet Invite-Link per E-Mail an jeden Schätzer")
    void versendetInviteLinks() {
        var schaetzanforderung = erstelleSchaetzanforderungMitAnforderungen();
        var emails = List.of(
                new EmailAdresse("a@test.de"),
                new EmailAdresse("b@test.de")
        );
        var event = new SchaetzungGestartetEvent(
                schaetzanforderung.getId(), emails, LocalDateTime.now());

        when(schaetzanforderungPersistenzPort.findeMitId(schaetzanforderung.getId()))
                .thenReturn(Optional.of(schaetzanforderung));

        listener.handle(event);

        verify(emailVersandPort, times(2)).inviteLinkVersenden(
                any(EmailAdresse.class), any(InviteLink.class), any(String.class));
    }

    @Test
    @DisplayName("Schätzdurchführungen referenzieren die korrekte Schätzanforderung")
    void korrekteSchaetzanforderungReferenz() {
        var schaetzanforderung = erstelleSchaetzanforderungMitAnforderungen();
        var emails = List.of(new EmailAdresse("a@test.de"));
        var event = new SchaetzungGestartetEvent(
                schaetzanforderung.getId(), emails, LocalDateTime.now());

        when(schaetzanforderungPersistenzPort.findeMitId(schaetzanforderung.getId()))
                .thenReturn(Optional.of(schaetzanforderung));

        listener.handle(event);

        verify(schaetzdurchfuehrungPersistenzPort).speichern(durchfuehrungCaptor.capture());
        var durchfuehrung = durchfuehrungCaptor.getValue();
        assertEquals(schaetzanforderung.getId(), durchfuehrung.getSchaetzanforderungId());
    }

    @Test
    @DisplayName("Schätzdurchführungen enthalten alle Anforderungs-IDs")
    void enthaeltAlleAnforderungIds() {
        var schaetzanforderung = erstelleSchaetzanforderungMitAnforderungen();
        var emails = List.of(new EmailAdresse("a@test.de"));
        var event = new SchaetzungGestartetEvent(
                schaetzanforderung.getId(), emails, LocalDateTime.now());

        when(schaetzanforderungPersistenzPort.findeMitId(schaetzanforderung.getId()))
                .thenReturn(Optional.of(schaetzanforderung));

        listener.handle(event);

        verify(schaetzdurchfuehrungPersistenzPort).speichern(durchfuehrungCaptor.capture());
        var durchfuehrung = durchfuehrungCaptor.getValue();
        var anforderungIds = schaetzanforderung.alleAnforderungen().stream()
                .map(Anforderung::getId)
                .toList();
        assertEquals(anforderungIds.size(), durchfuehrung.getAnforderungIds().size());
        assertTrue(durchfuehrung.getAnforderungIds().containsAll(anforderungIds));
    }

    // ── Hilfsmethoden ────────────────────────────────────────────────────

    private Schaetzanforderung erstelleSchaetzanforderungMitAnforderungen() {
        var projektId = new ProjektId(UUID.randomUUID());
        var benutzerId = new BenutzerId(UUID.randomUUID());
        var schaetzanforderung = new Schaetzanforderung(projektId, benutzerId, "Test-Schätzung");

        var gruppe = new Anforderungsgruppe("Gruppe 1", null, 1);
        schaetzanforderung.gruppeHinzufuegen(gruppe);
        schaetzanforderung.anforderungHinzufuegen(
                gruppe.getId(), new Anforderung("Anforderung 1", null, 1));
        schaetzanforderung.anforderungHinzufuegen(
                gruppe.getId(), new Anforderung("Anforderung 2", null, 2));

        return schaetzanforderung;
    }
}
