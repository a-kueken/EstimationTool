package de.twinbait.schaetztool.schaetzanforderung.presentation.api;

import de.twinbait.schaetztool.projekt.domain.model.ProjektNichtGefundenException;
import de.twinbait.schaetztool.projekt.domain.model.ProjektZugriffVerweigertException;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.*;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Fehlerbehandlung")
@Feature("Basis-Fehlerbehandlung")
@DisplayName("GlobalExceptionHandler")
class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Nested
    @DisplayName("404 Not Found")
    class NotFound {

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("ProjektNichtGefundenException → 404")
        void projektNichtGefunden() {
            var ex = new ProjektNichtGefundenException("Projekt nicht gefunden");
            ResponseEntity<ErrorResponse> response = handler.handleNichtGefunden(ex);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
            assertErrorResponse(response.getBody(), "PROJEKT_NICHT_GEFUNDEN", "Projekt nicht gefunden");
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("SchaetzanforderungNichtGefundenException → 404")
        void schaetzanforderungNichtGefunden() {
            var ex = new SchaetzanforderungNichtGefundenException("Schätzanforderung nicht gefunden");
            ResponseEntity<ErrorResponse> response = handler.handleNichtGefunden(ex);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
            assertErrorResponse(response.getBody(), "SCHAETZANFORDERUNG_NICHT_GEFUNDEN", "Schätzanforderung nicht gefunden");
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("SchaetzdurchfuehrungNichtGefundenException → 404")
        void schaetzdurchfuehrungNichtGefunden() {
            var ex = new SchaetzdurchfuehrungNichtGefundenException("Schätzdurchführung nicht gefunden");
            ResponseEntity<ErrorResponse> response = handler.handleNichtGefunden(ex);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
            assertErrorResponse(response.getBody(), "SCHAETZDURCHFUEHRUNG_NICHT_GEFUNDEN", "Schätzdurchführung nicht gefunden");
        }
    }

    @Nested
    @DisplayName("403 Forbidden")
    class Forbidden {

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("ProjektZugriffVerweigertException → 403")
        void projektZugriffVerweigert() {
            var ex = new ProjektZugriffVerweigertException("Zugriff verweigert");
            ResponseEntity<ErrorResponse> response = handler.handleZugriffVerweigert(ex);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
            assertErrorResponse(response.getBody(), "PROJEKT_ZUGRIFF_VERWEIGERT", "Zugriff verweigert");
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("SchaetzdurchfuehrungZugriffVerweigertException → 403")
        void schaetzdurchfuehrungZugriffVerweigert() {
            var ex = new SchaetzdurchfuehrungZugriffVerweigertException("Zugriff verweigert");
            ResponseEntity<ErrorResponse> response = handler.handleZugriffVerweigert(ex);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
            assertErrorResponse(response.getBody(), "SCHAETZDURCHFUEHRUNG_ZUGRIFF_VERWEIGERT", "Zugriff verweigert");
        }
    }

    @Nested
    @DisplayName("409 Conflict")
    class Conflict {

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("UngueltigerStatusuebergangException → 409")
        void ungueltigerStatusuebergang() {
            var ex = new UngueltigerStatusuebergangException("Ungültiger Statusübergang");
            ResponseEntity<ErrorResponse> response = handler.handleKonflikt(ex);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
            assertErrorResponse(response.getBody(), "UNGUELTIGER_STATUSUEBERGANG", "Ungültiger Statusübergang");
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("SchaetzanforderungAbgeschlossenException → 409")
        void schaetzanforderungAbgeschlossen() {
            var ex = new SchaetzanforderungAbgeschlossenException("Schätzanforderung ist abgeschlossen");
            ResponseEntity<ErrorResponse> response = handler.handleKonflikt(ex);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
            assertErrorResponse(response.getBody(), "SCHAETZANFORDERUNG_ABGESCHLOSSEN", "Schätzanforderung ist abgeschlossen");
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("SchaetzdurchfuehrungArchiviertException → 409")
        void schaetzdurchfuehrungArchiviert() {
            var ex = new SchaetzdurchfuehrungArchiviertException("Schätzdurchführung ist archiviert");
            ResponseEntity<ErrorResponse> response = handler.handleKonflikt(ex);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
            assertErrorResponse(response.getBody(), "SCHAETZDURCHFUEHRUNG_ARCHIVIERT", "Schätzdurchführung ist archiviert");
        }
    }

    @Nested
    @DisplayName("410 Gone")
    class Gone {

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("InviteLinkAbgelaufenException → 410")
        void inviteLinkAbgelaufen() {
            var ex = new InviteLinkAbgelaufenException("Invite-Link ist abgelaufen");
            ResponseEntity<ErrorResponse> response = handler.handleAbgelaufen(ex);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.GONE);
            assertErrorResponse(response.getBody(), "INVITE_LINK_ABGELAUFEN", "Invite-Link ist abgelaufen");
        }
    }

    @Nested
    @DisplayName("400 Bad Request")
    class BadRequest {

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("UngueltigeEingabeException → 400")
        void ungueltigeEingabe() {
            var ex = new UngueltigeEingabeException("Projektname darf nicht leer sein");
            ResponseEntity<ErrorResponse> response = handler.handleUngueltigeEingabe(ex);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertErrorResponse(response.getBody(), "UNGUELTIGE_EINGABE", "Projektname darf nicht leer sein");
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("InviteLinkUngueltigException → 400")
        void inviteLinkUngueltig() {
            var ex = new InviteLinkUngueltigException("Invite-Link ist ungültig");
            ResponseEntity<ErrorResponse> response = handler.handleUngueltigeEingabe(ex);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertErrorResponse(response.getBody(), "INVITE_LINK_UNGUELTIG", "Invite-Link ist ungültig");
        }
    }

    @Nested
    @DisplayName("ErrorResponse Format")
    class ErrorResponseFormat {

        @Test
        @Severity(SeverityLevel.NORMAL)
        @DisplayName("ErrorResponse enthält zeitpunkt")
        void errorResponseEnthaeltZeitpunkt() {
            Instant vorher = Instant.now();
            var ex = new UngueltigeEingabeException("Test");
            ResponseEntity<ErrorResponse> response = handler.handleUngueltigeEingabe(ex);
            Instant nachher = Instant.now();

            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().zeitpunkt()).isNotNull();
            assertThat(response.getBody().zeitpunkt()).isBetween(vorher, nachher);
        }
    }

    private void assertErrorResponse(ErrorResponse body, String expectedFehlerCode, String expectedNachricht) {
        assertThat(body).isNotNull();
        assertThat(body.fehlerCode()).isEqualTo(expectedFehlerCode);
        assertThat(body.nachricht()).isEqualTo(expectedNachricht);
        assertThat(body.zeitpunkt()).isNotNull();
    }
}
