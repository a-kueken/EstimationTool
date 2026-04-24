package de.twinbait.schaetztool.identitaet.infrastructure.security;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.identitaet.domain.model.Rolle;
import de.twinbait.schaetztool.projekt.application.port.out.ProjektPersistenzPort;
import de.twinbait.schaetztool.projekt.domain.model.Projekt;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzanforderungPersistenzPort;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzdurchfuehrungPersistenzPort;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.*;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import net.jqwik.api.*;
import net.jqwik.spring.JqwikSpringSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Preservation Property Tests für Invite-Flow Session Loss Bugfix.
 * <p>
 * <b>Validates: Requirements 3.1, 3.2, 3.3, 3.4, 3.5, 3.6</b>
 * <p>
 * Property 2: Preservation — Bestehende Sicherheitsregeln unverändert.
 * Diese Tests verifizieren, dass das bestehende Sicherheitsverhalten VOR dem Fix korrekt ist
 * und nach dem Fix unverändert bleibt.
 * <p>
 * <b>EXPECTED ON UNFIXED CODE</b>: Alle Tests PASS — bestätigt Baseline-Verhalten.
 */
@JqwikSpringSupport
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Epic("Security")
@Feature("Invite-Flow Preservation")
@Severity(SeverityLevel.CRITICAL)
class InviteFlowPreservationPropertyTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProjektPersistenzPort projektPersistenzPort;

    @Autowired
    private SchaetzanforderungPersistenzPort schaetzanforderungPersistenzPort;

    @Autowired
    private SchaetzdurchfuehrungPersistenzPort schaetzdurchfuehrungPersistenzPort;

    // ── Helpers ──────────────────────────────────────────────────────────

    private static SchaetztoolUserDetails projektmanagerUser() {
        return new SchaetztoolUserDetails(
                new BenutzerId(UUID.randomUUID()),
                "pm@example.com",
                "hash",
                Rolle.PROJEKTMANAGER);
    }

    private static SchaetztoolUserDetails schaetzerUser() {
        return new SchaetztoolUserDetails(
                new BenutzerId(UUID.randomUUID()),
                "schaetzer@example.com",
                "hash",
                Rolle.SCHAETZER);
    }

    // ── Property 2a — Projektmanager-Session Preservation ───────────────

    /**
     * Property 2a: Für alle authentifizierten Projektmanager mit gültiger Session
     * liefern PUT/POST /api/schaetzdurchfuehrungen/** NICHT HTTP 401.
     * Die Security-Schicht lässt den Request durch — Geschäftslogik-Fehler (409, 404) sind erlaubt.
     * <p>
     * <b>Validates: Requirements 3.1</b>
     */
    @Property(tries = 3)
    @DirtiesContext
    @Tag("Feature: schaetztool, Property 2a: Projektmanager-Session Preservation")
    void authentifizierterProjektmanagerWirdNichtMit401Abgewiesen(
            @ForAll("schreibEndpunkt") String endpunkt
    ) throws Exception {
        UUID randomId = UUID.randomUUID();
        SchaetztoolUserDetails pmUser = projektmanagerUser();

        // Wir testen die Security-Schicht: authentifizierte Projektmanager dürfen
        // die Endpunkte aufrufen (kein 401). Geschäftslogik-Fehler (404, 409) sind OK.
        int statusCode;
        switch (endpunkt) {
            case "schaetzwerte" -> {
                String json = """
                        {"anforderungId":"%s","wert":5.0,"kommentar":"Test"}
                        """.formatted(UUID.randomUUID());
                statusCode = mockMvc.perform(put("/api/schaetzdurchfuehrungen/{id}/schaetzwerte", randomId)
                                .with(user(pmUser))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json))
                        .andReturn().getResponse().getStatus();
            }
            case "abschliessen" -> {
                statusCode = mockMvc.perform(post("/api/schaetzdurchfuehrungen/{id}/abschliessen", randomId)
                                .with(user(pmUser)))
                        .andReturn().getResponse().getStatus();
            }
            default /* wiedereroeffnen */ -> {
                statusCode = mockMvc.perform(post("/api/schaetzdurchfuehrungen/{id}/wiedereroeffnen", randomId)
                                .with(user(pmUser)))
                        .andReturn().getResponse().getStatus();
            }
        }

        // Security-Property: Authentifizierter Projektmanager wird NICHT mit 401 abgewiesen
        assert statusCode != 401 : "Authentifizierter Projektmanager erhielt 401 auf " + endpunkt
                + " — Security-Schicht blockiert fälschlicherweise den Zugriff";
        assert statusCode != 403 : "Authentifizierter Projektmanager erhielt 403 auf " + endpunkt
                + " — Rollenprüfung blockiert fälschlicherweise den Zugriff";
    }

    // ── Property 2b — Unautorisierter Zugriff Preservation ──────────────

    /**
     * Property 2b: Für alle Requests auf /api/schaetzdurchfuehrungen/** ohne Session
     * UND ohne Invite-Token liefert das System HTTP 401.
     * <p>
     * <b>Validates: Requirements 3.2</b>
     */
    @Property(tries = 3)
    @Tag("Feature: schaetztool, Property 2b: Unautorisierter Zugriff Preservation")
    void ohneSessionUndOhneTokenLiefert401(
            @ForAll("schreibEndpunkt") String endpunkt
    ) throws Exception {
        UUID randomId = UUID.randomUUID();

        switch (endpunkt) {
            case "schaetzwerte" -> {
                String json = """
                        {"anforderungId":"%s","wert":5.0,"kommentar":"Test"}
                        """.formatted(UUID.randomUUID());
                mockMvc.perform(put("/api/schaetzdurchfuehrungen/{id}/schaetzwerte", randomId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json))
                        .andExpect(status().isUnauthorized());
            }
            case "abschliessen" ->
                    mockMvc.perform(post("/api/schaetzdurchfuehrungen/{id}/abschliessen", randomId))
                            .andExpect(status().isUnauthorized());
            case "wiedereroeffnen" ->
                    mockMvc.perform(post("/api/schaetzdurchfuehrungen/{id}/wiedereroeffnen", randomId))
                            .andExpect(status().isUnauthorized());
        }
    }

    // ── Property 2c — Rollenbasierte Zugriffskontrolle Preservation ─────

    /**
     * Property 2c: Für alle Requests auf /api/projekte/** und /api/schaetzanforderungen/**
     * ohne PROJEKTMANAGER-Rolle liefert das System 401 (unauthentifiziert) oder 403 (falsche Rolle).
     * <p>
     * <b>Validates: Requirements 3.5</b>
     */
    @Property(tries = 3)
    @Tag("Feature: schaetztool, Property 2c: Rollenbasierte Zugriffskontrolle Preservation")
    void ohneRolleKeinZugriffAufProjektEndpunkte(
            @ForAll("geschuetzterEndpunkt") String endpunkt
    ) throws Exception {
        // Ohne Authentifizierung → 401
        mockMvc.perform(get(endpunkt))
                .andExpect(status().isUnauthorized());

        // Mit SCHAETZER-Rolle (nicht PROJEKTMANAGER) → 403
        mockMvc.perform(get(endpunkt)
                        .with(user(schaetzerUser())))
                .andExpect(status().isForbidden());
    }

    // ── Property 2d — Invite-Token-Validierung Preservation ─────────────

    /**
     * Property 2d: Für alle ungültigen/abgelaufenen Tokens liefert GET /api/invite/{token}
     * 400 (ungültig) bzw. 410 (abgelaufen).
     * <p>
     * <b>Validates: Requirements 3.3, 3.4</b>
     */
    @Property(tries = 3)
    @DirtiesContext
    @Tag("Feature: schaetztool, Property 2d: Invite-Token-Validierung Preservation")
    void ungueltigerTokenLiefertFehler(
            @ForAll("ungueltigerToken") String token
    ) throws Exception {
        // Ungültige Tokens (zufällige UUIDs, die keiner Durchführung zugeordnet sind)
        // sollten 400 liefern, da der Token nicht gefunden wird
        mockMvc.perform(get("/api/invite/{token}", token))
                .andExpect(status().isBadRequest());
    }

    /**
     * Property 2d (Ergänzung): Gültige Tokens liefern weiterhin 200.
     * <p>
     * <b>Validates: Requirements 3.3</b>
     */
    @Property(tries = 1)
    @DirtiesContext
    @Tag("Feature: schaetztool, Property 2d: Invite-Token-Validierung Preservation — gültiger Token")
    void gueltigerTokenLiefert200() throws Exception {
        // Arrange: Testdaten mit gültigem Token erstellen
        BenutzerId pmId = new BenutzerId(UUID.randomUUID());
        Projekt projekt = new Projekt("Testprojekt", "Beschreibung", "Testkunde", pmId);
        projektPersistenzPort.speichern(projekt);

        Schaetzanforderung sa = new Schaetzanforderung(projekt.getId(), pmId, "Testschätzung");
        Anforderungsgruppe gruppe = new Anforderungsgruppe("Gruppe 1", "Beschreibung", 1);
        Anforderung anforderung = new Anforderung("Anforderung 1", "Beschreibung", 1);
        gruppe.anforderungHinzufuegen(anforderung);
        sa.gruppeHinzufuegen(gruppe);
        schaetzanforderungPersistenzPort.speichern(sa);

        List<AnforderungId> anforderungIds = List.of(anforderung.getId());
        EmailAdresse email = new EmailAdresse("schaetzer@example.com");
        Schaetzdurchfuehrung df = new Schaetzdurchfuehrung(sa.getId(), email, anforderungIds);
        schaetzdurchfuehrungPersistenzPort.speichern(df);

        String token = df.getInviteLink().token().wert();

        mockMvc.perform(get("/api/invite/{token}", token))
                .andExpect(status().isOk());
    }

    // ── Property 2e — Auth-Interceptor Preservation (Frontend) ──────────

    /*
     * Property 2e: Auth-Interceptor Preservation (Frontend)
     *
     * Der Angular Auth-Interceptor leitet bei HTTP 401 aus Nicht-Invite-Kontexten
     * weiterhin auf /login um. Dies ist ein Frontend-Verhalten, das mit Angular TestBed
     * getestet werden müsste und nicht im Java-Backend-Testkontext verifizierbar ist.
     *
     * MANUELLE VERIFIKATION ERFORDERLICH:
     * - Öffne die Anwendung im Browser
     * - Navigiere zu einem geschützten Bereich ohne Anmeldung
     * - Verifiziere, dass der Browser auf /login umgeleitet wird
     * - Verifiziere, dass dies NICHT im Invite-Kontext (/invite/:token) passiert
     *
     * Validates: Requirements 3.6
     */

    // ── Providers ───────────────────────────────────────────────────────

    @Provide
    Arbitrary<String> schreibEndpunkt() {
        return Arbitraries.of("schaetzwerte", "abschliessen", "wiedereroeffnen");
    }

    @Provide
    Arbitrary<String> geschuetzterEndpunkt() {
        return Arbitraries.of(
                "/api/projekte",
                "/api/schaetzanforderungen"
        );
    }

    @Provide
    Arbitrary<String> ungueltigerToken() {
        return Arbitraries.create(() -> UUID.randomUUID().toString());
    }
}
