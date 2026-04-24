package de.twinbait.schaetztool.schaetzanforderung.presentation.api;

import tools.jackson.databind.ObjectMapper;
import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.identitaet.domain.model.Rolle;
import de.twinbait.schaetztool.identitaet.infrastructure.security.SchaetztoolUserDetails;
import de.twinbait.schaetztool.identitaet.infrastructure.security.SchaetztoolUserDetailsService;
import de.twinbait.schaetztool.identitaet.infrastructure.security.SecurityConfig;
import de.twinbait.schaetztool.projekt.domain.model.ProjektId;
import de.twinbait.schaetztool.projekt.domain.model.ProjektNichtGefundenException;
import de.twinbait.schaetztool.projekt.domain.model.ProjektZugriffVerweigertException;
import de.twinbait.schaetztool.schaetzanforderung.application.port.in.*;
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
import java.time.LocalDateTime;
import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SchaetzanforderungController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
@Epic("Presentation API")
@Feature("Schätzanforderungsverwaltung")
@DisplayName("SchaetzanforderungController API-Tests")
class SchaetzanforderungControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private SchaetzanforderungErstellenUseCase erstellenUseCase;
    @MockitoBean
    private SchaetzanforderungBearbeitenUseCase bearbeitenUseCase;
    @MockitoBean
    private SchaetzanforderungLoeschenUseCase loeschenUseCase;
    @MockitoBean
    private SchaetzanforderungenAbfragenUseCase abfragenUseCase;
    @MockitoBean
    private AnforderungsgruppeVerwaltenUseCase gruppeVerwaltenUseCase;
    @MockitoBean
    private AnforderungVerwaltenUseCase anforderungVerwaltenUseCase;
    @MockitoBean
    private SchaetzerZuweisenUseCase schaetzerZuweisenUseCase;
    @MockitoBean
    private SchaetzungStartenUseCase startenUseCase;
    @MockitoBean
    private SchaetzungManuellAbschliessenUseCase manuellAbschliessenUseCase;
    @MockitoBean
    private SchaetzungFinalisierenUseCase finalisierenUseCase;
    @MockitoBean
    private SchaetzanforderungExportierenUseCase exportierenUseCase;
    @MockitoBean
    private SchaetzerStatusAbfragenUseCase schaetzerStatusUseCase;
    @MockitoBean
    private KonsolidierungAbfragenUseCase konsolidierungUseCase;
    @MockitoBean
    private SchaetztoolUserDetailsService userDetailsService;

    private static final UUID BENUTZER_UUID = UUID.randomUUID();
    private static final BenutzerId BENUTZER_ID = new BenutzerId(BENUTZER_UUID);
    private static final SchaetztoolUserDetails PM_USER = new SchaetztoolUserDetails(
            BENUTZER_ID, "pm@test.de", "hash", Rolle.PROJEKTMANAGER);
    private static final SchaetztoolUserDetails SCHAETZER_USER = new SchaetztoolUserDetails(
            new BenutzerId(UUID.randomUUID()), "schaetzer@test.de", "hash", Rolle.SCHAETZER);

    // ── POST /api/projekte/{id}/schaetzanforderungen ─────────────────────

    @Nested
    @DisplayName("POST /api/projekte/{id}/schaetzanforderungen — Erstellen")
    class Erstellen {

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Erstellt eine Schätzanforderung und liefert 201")
        void erstelltErfolgreich() throws Exception {
            var saId = new SchaetzanforderungId(UUID.randomUUID());
            when(erstellenUseCase.erstellen(any())).thenReturn(saId);

            var request = new SchaetzanforderungErstellenRequest("Sprint 1 Schätzung");

            mockMvc.perform(post("/api/projekte/{id}/schaetzanforderungen", UUID.randomUUID())
                            .with(user(PM_USER))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(saId.wert().toString()));
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Liefert 404 wenn Projekt nicht gefunden")
        void projektNichtGefunden() throws Exception {
            when(erstellenUseCase.erstellen(any()))
                    .thenThrow(new ProjektNichtGefundenException("Nicht gefunden"));

            var request = new SchaetzanforderungErstellenRequest("Test");

            mockMvc.perform(post("/api/projekte/{id}/schaetzanforderungen", UUID.randomUUID())
                            .with(user(PM_USER))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound());
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Liefert 401 ohne Authentifizierung")
        void ohneAuthentifizierung() throws Exception {
            mockMvc.perform(post("/api/projekte/{id}/schaetzanforderungen", UUID.randomUUID())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"bezeichnung\":\"Test\"}"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Liefert 403 für Schätzer-Rolle")
        void falscheRolle() throws Exception {
            mockMvc.perform(post("/api/projekte/{id}/schaetzanforderungen", UUID.randomUUID())
                            .with(user(SCHAETZER_USER))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"bezeichnung\":\"Test\"}"))
                    .andExpect(status().isForbidden());
        }
    }

    // ── GET /api/projekte/{id}/schaetzanforderungen ──────────────────────

    @Nested
    @DisplayName("GET /api/projekte/{id}/schaetzanforderungen — Auflisten")
    class Auflisten {

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Listet Schätzanforderungen eines Projekts auf")
        void listetAuf() throws Exception {
            var projektId = new ProjektId(UUID.randomUUID());
            var sa = new Schaetzanforderung(projektId, BENUTZER_ID, "Sprint 1");
            when(abfragenUseCase.alleFuerProjekt(any(), any())).thenReturn(List.of(sa));

            mockMvc.perform(get("/api/projekte/{id}/schaetzanforderungen", projektId.wert())
                            .with(user(PM_USER)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].bezeichnung").value("Sprint 1"))
                    .andExpect(jsonPath("$[0].status").value("NEU"));
        }
    }

    // ── PUT /api/schaetzanforderungen/{id} ───────────────────────────────

    @Nested
    @DisplayName("PUT /api/schaetzanforderungen/{id} — Bearbeiten")
    class Bearbeiten {

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Bearbeitet eine Schätzanforderung erfolgreich")
        void bearbeitetErfolgreich() throws Exception {
            var request = new SchaetzanforderungBearbeitenRequest("Neuer Name");

            mockMvc.perform(put("/api/schaetzanforderungen/{id}", UUID.randomUUID())
                            .with(user(PM_USER))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk());

            verify(bearbeitenUseCase).bearbeiten(any());
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Liefert 409 bei abgeschlossener Schätzanforderung")
        void abgeschlossen() throws Exception {
            doThrow(new SchaetzanforderungAbgeschlossenException("Abgeschlossen"))
                    .when(bearbeitenUseCase).bearbeiten(any());

            var request = new SchaetzanforderungBearbeitenRequest("Name");

            mockMvc.perform(put("/api/schaetzanforderungen/{id}", UUID.randomUUID())
                            .with(user(PM_USER))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isConflict());
        }
    }

    // ── DELETE /api/schaetzanforderungen/{id} ────────────────────────────

    @Nested
    @DisplayName("DELETE /api/schaetzanforderungen/{id} — Löschen")
    class Loeschen {

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Löscht eine Schätzanforderung erfolgreich")
        void loeschtErfolgreich() throws Exception {
            mockMvc.perform(delete("/api/schaetzanforderungen/{id}", UUID.randomUUID())
                            .with(user(PM_USER)))
                    .andExpect(status().isNoContent());

            verify(loeschenUseCase).loeschen(any(), any());
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Liefert 404 wenn nicht gefunden")
        void nichtGefunden() throws Exception {
            doThrow(new SchaetzanforderungNichtGefundenException("Nicht gefunden"))
                    .when(loeschenUseCase).loeschen(any(), any());

            mockMvc.perform(delete("/api/schaetzanforderungen/{id}", UUID.randomUUID())
                            .with(user(PM_USER)))
                    .andExpect(status().isNotFound());
        }
    }

    // ── POST /api/schaetzanforderungen/{id}/gruppen ──────────────────────

    @Nested
    @DisplayName("POST /api/schaetzanforderungen/{id}/gruppen — Gruppe erstellen")
    class GruppeErstellen {

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Erstellt eine Anforderungsgruppe und liefert 201")
        void erstelltGruppeErfolgreich() throws Exception {
            var gruppeId = new AnforderungsgruppeId(UUID.randomUUID());
            when(gruppeVerwaltenUseCase.gruppeErstellen(any())).thenReturn(gruppeId);

            var request = new GruppeErstellenRequest("Backend", "Backend-Anforderungen", 1);

            mockMvc.perform(post("/api/schaetzanforderungen/{id}/gruppen", UUID.randomUUID())
                            .with(user(PM_USER))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(gruppeId.wert().toString()));
        }
    }

    // ── POST /api/schaetzanforderungen/{id}/gruppen/{gid}/anforderungen ──

    @Nested
    @DisplayName("POST .../gruppen/{gid}/anforderungen — Anforderung erstellen")
    class AnforderungErstellen {

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Erstellt eine Anforderung und liefert 201")
        void erstelltAnforderungErfolgreich() throws Exception {
            var anforderungId = new AnforderungId(UUID.randomUUID());
            when(anforderungVerwaltenUseCase.anforderungErstellen(any())).thenReturn(anforderungId);

            var request = new AnforderungErstellenRequest("Login-Seite", "Login implementieren", 1);

            mockMvc.perform(post("/api/schaetzanforderungen/{id}/gruppen/{gid}/anforderungen",
                            UUID.randomUUID(), UUID.randomUUID())
                            .with(user(PM_USER))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(anforderungId.wert().toString()));
        }
    }

    // ── POST /api/schaetzanforderungen/{id}/schaetzer ────────────────────

    @Nested
    @DisplayName("POST /api/schaetzanforderungen/{id}/schaetzer — Schätzer hinzufügen")
    class SchaetzerHinzufuegen {

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Fügt Schätzer hinzu und liefert 200")
        void fuegtSchaetzerHinzu() throws Exception {
            var request = new SchaetzerHinzufuegenRequest(List.of("a@test.de", "b@test.de"));

            mockMvc.perform(post("/api/schaetzanforderungen/{id}/schaetzer", UUID.randomUUID())
                            .with(user(PM_USER))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk());

            verify(schaetzerZuweisenUseCase).schaetzerHinzufuegen(any(), any());
        }
    }

    // ── POST /api/schaetzanforderungen/{id}/starten ──────────────────────

    @Nested
    @DisplayName("POST /api/schaetzanforderungen/{id}/starten — Schätzung starten")
    class Starten {

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Startet die Schätzung erfolgreich")
        void startetErfolgreich() throws Exception {
            mockMvc.perform(post("/api/schaetzanforderungen/{id}/starten", UUID.randomUUID())
                            .with(user(PM_USER)))
                    .andExpect(status().isOk());

            verify(startenUseCase).starten(any(), any());
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Liefert 409 bei ungültigem Statusübergang")
        void ungueltigerStatus() throws Exception {
            doThrow(new UngueltigerStatusuebergangException("Ungültiger Übergang"))
                    .when(startenUseCase).starten(any(), any());

            mockMvc.perform(post("/api/schaetzanforderungen/{id}/starten", UUID.randomUUID())
                            .with(user(PM_USER)))
                    .andExpect(status().isConflict());
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Liefert 400 bei fehlenden Voraussetzungen")
        void fehlendeVoraussetzungen() throws Exception {
            doThrow(new UngueltigeEingabeException("Mindestens ein Schätzer muss zugewiesen sein"))
                    .when(startenUseCase).starten(any(), any());

            mockMvc.perform(post("/api/schaetzanforderungen/{id}/starten", UUID.randomUUID())
                            .with(user(PM_USER)))
                    .andExpect(status().isBadRequest());
        }
    }

    // ── POST /api/schaetzanforderungen/{id}/manuell-abschliessen ─────────

    @Nested
    @DisplayName("POST .../manuell-abschliessen — Manuell auf Geschätzt setzen")
    class ManuellAbschliessen {

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Schließt manuell ab und liefert 200")
        void manuellAbschliessenErfolgreich() throws Exception {
            mockMvc.perform(post("/api/schaetzanforderungen/{id}/manuell-abschliessen", UUID.randomUUID())
                            .with(user(PM_USER)))
                    .andExpect(status().isOk());

            verify(manuellAbschliessenUseCase).manuellAbschliessen(any(), any());
        }
    }

    // ── POST /api/schaetzanforderungen/{id}/finalisieren ─────────────────

    @Nested
    @DisplayName("POST .../finalisieren — Finale Werte eintragen")
    class Finalisieren {

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Trägt finale Werte ein und liefert 200")
        void finalisiertErfolgreich() throws Exception {
            var finaleWerte = Map.of(UUID.randomUUID(), new BigDecimal("5.0"));
            var request = new FinalisierenRequest(finaleWerte);

            mockMvc.perform(post("/api/schaetzanforderungen/{id}/finalisieren", UUID.randomUUID())
                            .with(user(PM_USER))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk());

            verify(finalisierenUseCase).finaleWerteEintragen(any());
        }
    }

    // ── POST /api/schaetzanforderungen/{id}/abschliessen ─────────────────

    @Nested
    @DisplayName("POST .../abschliessen — Schätzanforderung abschließen")
    class Abschliessen {

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Schließt die Schätzanforderung ab und liefert 200")
        void schliesstAbErfolgreich() throws Exception {
            mockMvc.perform(post("/api/schaetzanforderungen/{id}/abschliessen", UUID.randomUUID())
                            .with(user(PM_USER)))
                    .andExpect(status().isOk());

            verify(finalisierenUseCase).abschliessen(any(), any());
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Liefert 409 bei ungültigem Statusübergang")
        void ungueltigerStatus() throws Exception {
            doThrow(new UngueltigerStatusuebergangException("Ungültiger Übergang"))
                    .when(finalisierenUseCase).abschliessen(any(), any());

            mockMvc.perform(post("/api/schaetzanforderungen/{id}/abschliessen", UUID.randomUUID())
                            .with(user(PM_USER)))
                    .andExpect(status().isConflict());
        }
    }

    // ── GET /api/schaetzanforderungen/{id}/export ────────────────────────

    @Nested
    @DisplayName("GET .../export — Excel-Export")
    class Export {

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Exportiert Excel-Datei und liefert 200")
        void exportiertErfolgreich() throws Exception {
            when(exportierenUseCase.alsExcelExportieren(any(), any()))
                    .thenReturn(new byte[]{1, 2, 3});

            mockMvc.perform(get("/api/schaetzanforderungen/{id}/export", UUID.randomUUID())
                            .with(user(PM_USER)))
                    .andExpect(status().isOk())
                    .andExpect(header().string("Content-Disposition", "attachment; filename=export.xlsx"));
        }
    }

    // ── GET /api/schaetzanforderungen/{id}/schaetzer-status ──────────────

    @Nested
    @DisplayName("GET .../schaetzer-status — Schätzer-Fortschritt")
    class SchaetzerStatus {

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Liefert Schätzer-Status und 200")
        void liefertStatusErfolgreich() throws Exception {
            var info = new SchaetzerStatusInfo(
                    new EmailAdresse("schaetzer@test.de"),
                    SchaetzdurchfuehrungStatus.IN_BEARBEITUNG, 3, 10);
            when(schaetzerStatusUseCase.schaetzerStatus(any(), any())).thenReturn(List.of(info));

            mockMvc.perform(get("/api/schaetzanforderungen/{id}/schaetzer-status", UUID.randomUUID())
                            .with(user(PM_USER)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].geschaetzteAnforderungen").value(3));
        }
    }

    // ── GET /api/schaetzanforderungen/{id}/konsolidierung ────────────────

    @Nested
    @DisplayName("GET .../konsolidierung — Konsolidierungsansicht")
    class Konsolidierung {

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Liefert Konsolidierungsergebnis und 200")
        void liefertKonsolidierungErfolgreich() throws Exception {
            var ergebnis = new KonsolidierungErgebnis(Map.of());
            when(konsolidierungUseCase.konsolidierung(any(), any())).thenReturn(ergebnis);

            mockMvc.perform(get("/api/schaetzanforderungen/{id}/konsolidierung", UUID.randomUUID())
                            .with(user(PM_USER)))
                    .andExpect(status().isOk());
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Liefert 403 bei Zugriff auf fremde Schätzanforderung")
        void zugriffVerweigert() throws Exception {
            when(konsolidierungUseCase.konsolidierung(any(), any()))
                    .thenThrow(new ProjektZugriffVerweigertException("Zugriff verweigert"));

            mockMvc.perform(get("/api/schaetzanforderungen/{id}/konsolidierung", UUID.randomUUID())
                            .with(user(PM_USER)))
                    .andExpect(status().isForbidden());
        }
    }

    // ── Security-Tests ───────────────────────────────────────────────────

    @Nested
    @DisplayName("Security — Authentifizierung und Autorisierung")
    class Security {

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Alle Endpunkte liefern 401 ohne Authentifizierung")
        void alleEndpunkteOhneAuth() throws Exception {
            mockMvc.perform(put("/api/schaetzanforderungen/{id}", UUID.randomUUID())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"bezeichnung\":\"Test\"}"))
                    .andExpect(status().isUnauthorized());

            mockMvc.perform(delete("/api/schaetzanforderungen/{id}", UUID.randomUUID()))
                    .andExpect(status().isUnauthorized());

            mockMvc.perform(post("/api/schaetzanforderungen/{id}/starten", UUID.randomUUID()))
                    .andExpect(status().isUnauthorized());

            mockMvc.perform(get("/api/schaetzanforderungen/{id}/export", UUID.randomUUID()))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Alle Endpunkte liefern 403 für Schätzer-Rolle")
        void alleEndpunkteFalscheRolle() throws Exception {
            mockMvc.perform(put("/api/schaetzanforderungen/{id}", UUID.randomUUID())
                            .with(user(SCHAETZER_USER))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"bezeichnung\":\"Test\"}"))
                    .andExpect(status().isForbidden());

            mockMvc.perform(delete("/api/schaetzanforderungen/{id}", UUID.randomUUID())
                            .with(user(SCHAETZER_USER)))
                    .andExpect(status().isForbidden());

            mockMvc.perform(post("/api/schaetzanforderungen/{id}/starten", UUID.randomUUID())
                            .with(user(SCHAETZER_USER)))
                    .andExpect(status().isForbidden());
        }
    }
}
