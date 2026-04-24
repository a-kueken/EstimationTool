package de.twinbait.schaetztool.projekt.presentation.api;

import tools.jackson.databind.ObjectMapper;
import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.identitaet.domain.model.Rolle;
import de.twinbait.schaetztool.identitaet.infrastructure.security.SchaetztoolUserDetails;
import de.twinbait.schaetztool.identitaet.infrastructure.security.SchaetztoolUserDetailsService;
import de.twinbait.schaetztool.identitaet.infrastructure.security.SecurityConfig;
import de.twinbait.schaetztool.projekt.application.port.in.*;
import de.twinbait.schaetztool.projekt.domain.model.ProjektId;
import de.twinbait.schaetztool.projekt.domain.model.ProjektNichtGefundenException;
import de.twinbait.schaetztool.projekt.domain.model.ProjektZugriffVerweigertException;
import de.twinbait.schaetztool.schaetzanforderung.presentation.api.GlobalExceptionHandler;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProjektController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
@Epic("Presentation API")
@Feature("Projektverwaltung")
@DisplayName("ProjektController API-Tests")
class ProjektControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProjektErstellenUseCase projektErstellenUseCase;
    @MockitoBean
    private ProjektBearbeitenUseCase projektBearbeitenUseCase;
    @MockitoBean
    private ProjektLoeschenUseCase projektLoeschenUseCase;
    @MockitoBean
    private ProjekteAbfragenUseCase projekteAbfragenUseCase;
    @MockitoBean
    private SchaetztoolUserDetailsService userDetailsService;

    private static final UUID BENUTZER_UUID = UUID.randomUUID();
    private static final BenutzerId BENUTZER_ID = new BenutzerId(BENUTZER_UUID);
    private static final SchaetztoolUserDetails PM_USER = new SchaetztoolUserDetails(
            BENUTZER_ID, "pm@test.de", "hash", Rolle.PROJEKTMANAGER);
    private static final SchaetztoolUserDetails SCHAETZER_USER = new SchaetztoolUserDetails(
            new BenutzerId(UUID.randomUUID()), "schaetzer@test.de", "hash", Rolle.SCHAETZER);

    // ── POST /api/projekte ───────────────────────────────────────────────

    @Nested
    @DisplayName("POST /api/projekte — Projekt erstellen")
    class ProjektErstellen {

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Erstellt ein Projekt und liefert 201 mit ID")
        void erstelltProjektErfolgreich() throws Exception {
            var projektId = new ProjektId(UUID.randomUUID());
            when(projektErstellenUseCase.erstellen(any())).thenReturn(projektId);

            var request = new ProjektErstellenRequest("Testprojekt", "Beschreibung", "Kunde A");

            mockMvc.perform(post("/api/projekte")
                            .with(user(PM_USER))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(projektId.wert().toString()));
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Liefert 401 ohne Authentifizierung")
        void ohneAuthentifizierung() throws Exception {
            var request = new ProjektErstellenRequest("Test", "Beschreibung", "Kunde");

            mockMvc.perform(post("/api/projekte")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Liefert 403 für Schätzer-Rolle")
        void falscheRolle() throws Exception {
            var request = new ProjektErstellenRequest("Test", "Beschreibung", "Kunde");

            mockMvc.perform(post("/api/projekte")
                            .with(user(SCHAETZER_USER))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isForbidden());
        }
    }

    // ── GET /api/projekte ────────────────────────────────────────────────

    @Nested
    @DisplayName("GET /api/projekte — Projekte auflisten")
    class ProjekteAuflisten {

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Listet eigene Projekte auf")
        void listetProjekteAuf() throws Exception {
            var uebersicht = new ProjektUebersicht(
                    new ProjektId(UUID.randomUUID()), "Projekt 1", "Beschreibung", "Kunde", LocalDateTime.now());
            when(projekteAbfragenUseCase.alleFuer(any())).thenReturn(List.of(uebersicht));

            mockMvc.perform(get("/api/projekte")
                            .with(user(PM_USER)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].name").value("Projekt 1"));
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Liefert 401 ohne Authentifizierung")
        void ohneAuthentifizierung() throws Exception {
            mockMvc.perform(get("/api/projekte"))
                    .andExpect(status().isUnauthorized());
        }
    }

    // ── PUT /api/projekte/{id} ───────────────────────────────────────────

    @Nested
    @DisplayName("PUT /api/projekte/{id} — Projekt bearbeiten")
    class ProjektBearbeiten {

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Bearbeitet ein Projekt erfolgreich")
        void bearbeitetProjektErfolgreich() throws Exception {
            var request = new ProjektBearbeitenRequest("Neuer Name", "Neue Beschreibung", "Neuer Kunde");

            mockMvc.perform(put("/api/projekte/{id}", UUID.randomUUID())
                            .with(user(PM_USER))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk());

            verify(projektBearbeitenUseCase).bearbeiten(any());
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Liefert 404 wenn Projekt nicht gefunden")
        void projektNichtGefunden() throws Exception {
            doThrow(new ProjektNichtGefundenException("Nicht gefunden"))
                    .when(projektBearbeitenUseCase).bearbeiten(any());

            var request = new ProjektBearbeitenRequest("Name", "Beschreibung", "Kunde");

            mockMvc.perform(put("/api/projekte/{id}", UUID.randomUUID())
                            .with(user(PM_USER))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.fehlerCode").value("PROJEKT_NICHT_GEFUNDEN"));
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Liefert 403 bei Zugriff auf fremdes Projekt")
        void zugriffVerweigert() throws Exception {
            doThrow(new ProjektZugriffVerweigertException("Zugriff verweigert"))
                    .when(projektBearbeitenUseCase).bearbeiten(any());

            var request = new ProjektBearbeitenRequest("Name", "Beschreibung", "Kunde");

            mockMvc.perform(put("/api/projekte/{id}", UUID.randomUUID())
                            .with(user(PM_USER))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.fehlerCode").value("PROJEKT_ZUGRIFF_VERWEIGERT"));
        }
    }

    // ── DELETE /api/projekte/{id} ────────────────────────────────────────

    @Nested
    @DisplayName("DELETE /api/projekte/{id} — Projekt löschen")
    class ProjektLoeschen {

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Löscht ein Projekt erfolgreich")
        void loeschtProjektErfolgreich() throws Exception {
            mockMvc.perform(delete("/api/projekte/{id}", UUID.randomUUID())
                            .with(user(PM_USER)))
                    .andExpect(status().isNoContent());

            verify(projektLoeschenUseCase).loeschen(any(), any());
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Liefert 404 wenn Projekt nicht gefunden")
        void projektNichtGefunden() throws Exception {
            doThrow(new ProjektNichtGefundenException("Nicht gefunden"))
                    .when(projektLoeschenUseCase).loeschen(any(), any());

            mockMvc.perform(delete("/api/projekte/{id}", UUID.randomUUID())
                            .with(user(PM_USER)))
                    .andExpect(status().isNotFound());
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Liefert 401 ohne Authentifizierung")
        void ohneAuthentifizierung() throws Exception {
            mockMvc.perform(delete("/api/projekte/{id}", UUID.randomUUID()))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Liefert 403 für Schätzer-Rolle")
        void falscheRolle() throws Exception {
            mockMvc.perform(delete("/api/projekte/{id}", UUID.randomUUID())
                            .with(user(SCHAETZER_USER)))
                    .andExpect(status().isForbidden());
        }
    }
}
