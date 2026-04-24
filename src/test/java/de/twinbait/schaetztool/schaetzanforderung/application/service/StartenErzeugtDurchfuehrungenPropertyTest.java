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
import net.jqwik.api.*;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Property-Based Test: Starten erzeugt exakt eine Schätzdurchführung pro Schätzer.
 * <p>
 * <b>Property 8: Starten erzeugt exakt eine Schätzdurchführung pro Schätzer</b> —
 * N Emails → N Durchführungen mit eindeutigen Tokens.
 * <p>
 * <b>Validates: Requirements 4.3</b>
 */
@Epic("Schaetzanforderung Application")
@Feature("Schätzprozess")
class StartenErzeugtDurchfuehrungenPropertyTest {

    @Property(tries = 100)
    @Tag("Feature: schaetztool, Property 8: Starten erzeugt exakt eine Schätzdurchführung pro Schätzer")
    void nEmailsErzeugenNDurchfuehrungenMitEindeutigenTokens(@ForAll("uniqueEmailLists") List<EmailAdresse> emails) {
        // Arrange: mocked ports
        var schaetzanforderungPersistenzPort = Mockito.mock(SchaetzanforderungPersistenzPort.class);
        var schaetzdurchfuehrungPersistenzPort = Mockito.mock(SchaetzdurchfuehrungPersistenzPort.class);
        var emailVersandPort = Mockito.mock(EmailVersandPort.class);

        var listener = new SchaetzungGestartetEventListener(
                schaetzanforderungPersistenzPort,
                schaetzdurchfuehrungPersistenzPort,
                emailVersandPort
        );

        var schaetzanforderung = erstelleSchaetzanforderungMitAnforderungen();
        var event = new SchaetzungGestartetEvent(
                schaetzanforderung.getId(), emails, LocalDateTime.now());

        when(schaetzanforderungPersistenzPort.findeMitId(schaetzanforderung.getId()))
                .thenReturn(Optional.of(schaetzanforderung));

        // Act
        listener.handle(event);

        // Assert: exactly N Durchführungen saved
        var captor = ArgumentCaptor.forClass(Schaetzdurchfuehrung.class);
        verify(schaetzdurchfuehrungPersistenzPort, times(emails.size())).speichern(captor.capture());
        var gespeicherteDurchfuehrungen = captor.getAllValues();

        assertThat(gespeicherteDurchfuehrungen).hasSize(emails.size());

        // Assert: all tokens are unique
        var tokens = gespeicherteDurchfuehrungen.stream()
                .map(d -> d.getInviteLink().token().wert())
                .collect(Collectors.toSet());
        assertThat(tokens).hasSize(emails.size());

        // Assert: each email has exactly one Durchführung
        var gespeicherteEmails = gespeicherteDurchfuehrungen.stream()
                .map(Schaetzdurchfuehrung::getSchaetzerEmail)
                .toList();
        assertThat(gespeicherteEmails).containsExactlyInAnyOrderElementsOf(emails);
    }

    @Provide
    Arbitrary<List<EmailAdresse>> uniqueEmailLists() {
        return Arbitraries.integers().between(1, 20).flatMap(n ->
                Arbitraries.just(
                        IntStream.rangeClosed(1, n)
                                .mapToObj(i -> new EmailAdresse("schaetzer" + i + "@example.com"))
                                .toList()
                )
        );
    }

    private Schaetzanforderung erstelleSchaetzanforderungMitAnforderungen() {
        var projektId = new ProjektId(UUID.randomUUID());
        var benutzerId = new BenutzerId(UUID.randomUUID());
        var schaetzanforderung = new Schaetzanforderung(projektId, benutzerId, "Test-Schätzung");

        var gruppe = new Anforderungsgruppe("Gruppe 1", null, 1);
        schaetzanforderung.gruppeHinzufuegen(gruppe);
        schaetzanforderung.anforderungHinzufuegen(
                gruppe.getId(), new Anforderung("Anforderung 1", null, 1));

        return schaetzanforderung;
    }
}
