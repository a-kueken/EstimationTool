package de.twinbait.schaetztool.schaetzanforderung.presentation.api;

import tools.jackson.databind.ObjectMapper;
import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.identitaet.domain.model.Rolle;
import de.twinbait.schaetztool.identitaet.infrastructure.security.SchaetztoolUserDetails;
import de.twinbait.schaetztool.identitaet.infrastructure.security.SchaetztoolUserDetailsService;
import de.twinbait.schaetztool.identitaet.infrastructure.security.SecurityConfig;
import de.twinbait.schaetztool.schaetzanforderung.application.port.in.SchaetzdurchfuehrungAbfragenUseCase;
import de.twinbait.schaetztool.schaetzanforderung.application.port.in.SchaetzdurchfuehrungBearbeitenUseCase;
import de.twinbait.schaetztool.schaetzanforderung.application.port.in.SchaetzdurchfuehrungDetails;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.*;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SchaetzdurchfuehrungController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
@Epic("Presentation API")
@Feature("Schätzdurchführung")
@DisplayName("SchaetzdurchfuehrungController API-Tests")
class SchaetzdurchfuehrungControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private SchaetzdurchfuehrungAbfragenUseCase abfragenUseCase;
    @MockitoBean
    private SchaetzdurchfuehrungBearbeitenUseCase bearbeitenUseCase;
    @MockitoBean
    private SchaetztoolUserDetailsService userDetailsService;

    private static final SchaetztoolUserDetails AUTH_USER = new SchaetztoolUserDetails(
            new BenutzerId(UUID.randomUUID()), "user@test.de", "hash", Rolle.SCHAETZER);

    // ── GET /api/invite/{token} ──────────────────────────────────────────

    @Nested
    @DisplayName("GET /api/invite/{token} — Invite-Link-Zugang")
    class InviteLink {

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Liefert Schätzdurchführung für gültigen Token (öffentlich)")
        void gueltigerToken() throws Exception {
            var details = new SchaetzdurchfuehrungDetails(
                    new SchaetzdurchfuehrungId(UUID.randomUUID()),
                    new EmailAdresse("test@test.de"),
                    SchaetzdurchfuehrungStatus.OFFEN,
                    "Test-Schätzanforderung",
                    SchaetzanforderungStatus.IN_SCHAETZUNG,
                    List.of(),
                    java.util.Map.of());
            when(abfragenUseCase.fuerInviteToken(any())).thenReturn(details);

            mockMvc.perform(get("/api/invite/{token}", "valid-token-123"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.schaetzerEmail").value("test@test.de"))
                    .andExpect(jsonPath("$.status").value("OFFEN"));
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Liefert 400 bei ungültigem Token")
        void ungueltigerToken() throws Exception {
            when(abfragenUseCase.fuerInviteToken(any()))
                    .thenThrow(new InviteLinkUngueltigException("Ungültiger Token"));

            mockMvc.perform(get("/api/invite/{token}", "invalid-token"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.fehlerCode").value("INVITE_LINK_UNGUELTIG"));
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Liefert 410 bei abgelaufenem Token")
        void abgelaufenerToken() throws Exception {
            when(abfragenUseCase.fuerInviteToken(any()))
                    .thenThrow(new InviteLinkAbgelaufenException("Token abgelaufen"));

            mockMvc.perform(get("/api/invite/{token}", "expired-token"))
                    .andExpect(status().isGone())
                    .andExpect(jsonPath("$.fehlerCode").value("INVITE_LINK_ABGELAUFEN"));
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Invite-Link ist ohne Authentifizierung zugänglich")
        void ohneAuthentifizierungZugaenglich() throws Exception {
            var details = new SchaetzdurchfuehrungDetails(
                    new SchaetzdurchfuehrungId(UUID.randomUUID()),
                    new EmailAdresse("test@test.de"),
                    SchaetzdurchfuehrungStatus.OFFEN,
                    "Test-Schätzanforderung",
                    SchaetzanforderungStatus.IN_SCHAETZUNG,
                    List.of(),
                    java.util.Map.of());
            when(abfragenUseCase.fuerInviteToken(any())).thenReturn(details);

            mockMvc.perform(get("/api/invite/{token}", "some-token"))
                    .andExpect(status().isOk());
        }
    }

    // ── PUT /api/schaetzdurchfuehrungen/{id}/schaetzwerte ────────────────

    @Nested
    @DisplayName("PUT .../schaetzwerte — Schätzwert eintragen")
    class SchaetzwertEintragen {

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Trägt Schätzwert ein und liefert 200")
        void traegtWertEin() throws Exception {
            var request = new SchaetzwertRequest(UUID.randomUUID(), new BigDecimal("5.0"), "Kommentar");

            mockMvc.perform(put("/api/schaetzdurchfuehrungen/{id}/schaetzwerte", UUID.randomUUID())
                            .with(user(AUTH_USER))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk());

            verify(bearbeitenUseCase).schaetzwertEintragen(any());
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Liefert 409 bei archivierter Durchführung")
        void archiviert() throws Exception {
            doThrow(new SchaetzdurchfuehrungArchiviertException("Archiviert"))
                    .when(bearbeitenUseCase).schaetzwertEintragen(any());

            var request = new SchaetzwertRequest(UUID.randomUUID(), new BigDecimal("5.0"), null);

            mockMvc.perform(put("/api/schaetzdurchfuehrungen/{id}/schaetzwerte", UUID.randomUUID())
                            .with(user(AUTH_USER))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isConflict());
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Liefert 404 wenn Durchführung nicht gefunden")
        void nichtGefunden() throws Exception {
            doThrow(new SchaetzdurchfuehrungNichtGefundenException("Nicht gefunden"))
                    .when(bearbeitenUseCase).schaetzwertEintragen(any());

            var request = new SchaetzwertRequest(UUID.randomUUID(), new BigDecimal("5.0"), null);

            mockMvc.perform(put("/api/schaetzdurchfuehrungen/{id}/schaetzwerte", UUID.randomUUID())
                            .with(user(AUTH_USER))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound());
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Liefert 401 ohne Authentifizierung")
        void ohneAuthentifizierung() throws Exception {
            mockMvc.perform(put("/api/schaetzdurchfuehrungen/{id}/schaetzwerte", UUID.randomUUID())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"anforderungId\":\"" + UUID.randomUUID() + "\",\"wert\":5.0}"))
                    .andExpect(status().isUnauthorized());
        }
    }

    // ── POST /api/schaetzdurchfuehrungen/{id}/abschliessen ───────────────

    @Nested
    @DisplayName("POST .../abschliessen — Durchführung abschließen")
    class Abschliessen {

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Schließt Durchführung ab und liefert 200")
        void schliesstAbErfolgreich() throws Exception {
            mockMvc.perform(post("/api/schaetzdurchfuehrungen/{id}/abschliessen", UUID.randomUUID())
                            .with(user(AUTH_USER)))
                    .andExpect(status().isOk());

            verify(bearbeitenUseCase).abschliessen(any());
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Liefert 409 bei ungültigem Statusübergang")
        void ungueltigerStatus() throws Exception {
            doThrow(new UngueltigerStatusuebergangException("Ungültiger Übergang"))
                    .when(bearbeitenUseCase).abschliessen(any());

            mockMvc.perform(post("/api/schaetzdurchfuehrungen/{id}/abschliessen", UUID.randomUUID())
                            .with(user(AUTH_USER)))
                    .andExpect(status().isConflict());
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Liefert 401 ohne Authentifizierung")
        void ohneAuthentifizierung() throws Exception {
            mockMvc.perform(post("/api/schaetzdurchfuehrungen/{id}/abschliessen", UUID.randomUUID()))
                    .andExpect(status().isUnauthorized());
        }
    }

    // ── POST /api/schaetzdurchfuehrungen/{id}/wiedereroeffnen ────────────

    @Nested
    @DisplayName("POST .../wiedereroeffnen — Durchführung wiedereröffnen")
    class Wiedereroeffnen {

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Eröffnet Durchführung wieder und liefert 200")
        void wiedereroeffnetErfolgreich() throws Exception {
            mockMvc.perform(post("/api/schaetzdurchfuehrungen/{id}/wiedereroeffnen", UUID.randomUUID())
                            .with(user(AUTH_USER)))
                    .andExpect(status().isOk());

            verify(bearbeitenUseCase).wiedereroeffnen(any());
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Liefert 409 bei archivierter Durchführung")
        void archiviert() throws Exception {
            doThrow(new SchaetzdurchfuehrungArchiviertException("Archiviert"))
                    .when(bearbeitenUseCase).wiedereroeffnen(any());

            mockMvc.perform(post("/api/schaetzdurchfuehrungen/{id}/wiedereroeffnen", UUID.randomUUID())
                            .with(user(AUTH_USER)))
                    .andExpect(status().isConflict());
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Liefert 401 ohne Authentifizierung")
        void ohneAuthentifizierung() throws Exception {
            mockMvc.perform(post("/api/schaetzdurchfuehrungen/{id}/wiedereroeffnen", UUID.randomUUID()))
                    .andExpect(status().isUnauthorized());
        }
    }
}
