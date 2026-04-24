package de.twinbait.schaetztool.identitaet.infrastructure.security;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.projekt.application.port.out.ProjektPersistenzPort;
import de.twinbait.schaetztool.projekt.domain.model.Projekt;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzanforderungPersistenzPort;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzdurchfuehrungPersistenzPort;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.*;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import net.jqwik.api.Property;
import net.jqwik.api.Tag;
import net.jqwik.spring.JqwikSpringSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Bug Condition Exploration Property Test für Invite-Flow Session Loss.
 * <p>
 * <b>Validates: Requirements 1.1, 1.2, 1.3, 2.1, 2.2, 2.3</b>
 * <p>
 * Property 1: Bug Condition — Nach {@code GET /api/invite/{token}} mit gültigem Token
 * sollen nachfolgende Schreiboperationen (schaetzwerte, abschliessen, wiedereroeffnen)
 * in derselben Session mit HTTP 200 beantwortet werden.
 * <p>
 * <b>EXPECTED ON UNFIXED CODE</b>: Test FAILS — Schreiboperationen liefern 401 statt 200,
 * weil der Invite-Endpunkt keine Session/Authentication etabliert.
 */
@JqwikSpringSupport
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Epic("Security")
@Feature("Invite-Flow Session")
@Severity(SeverityLevel.CRITICAL)
class InviteFlowSessionBugConditionPropertyTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProjektPersistenzPort projektPersistenzPort;

    @Autowired
    private SchaetzanforderungPersistenzPort schaetzanforderungPersistenzPort;

    @Autowired
    private SchaetzdurchfuehrungPersistenzPort schaetzdurchfuehrungPersistenzPort;

    @Property(tries = 1)
    @DirtiesContext
    @Tag("Feature: schaetztool, Property 1: Bug Condition — Invite-Flow Schreiboperationen")
    void inviteFlowSchreiboperationenScheiternOhneSession() throws Exception {
        // Arrange: Projekt, Schätzanforderung mit Anforderungsgruppe/Anforderung erstellen
        BenutzerId pmId = new BenutzerId(UUID.randomUUID());
        Projekt projekt = new Projekt("Testprojekt", "Beschreibung", "Testkunde", pmId);
        projektPersistenzPort.speichern(projekt);

        Schaetzanforderung sa = new Schaetzanforderung(projekt.getId(), pmId, "Testschätzung");
        Anforderungsgruppe gruppe = new Anforderungsgruppe("Gruppe 1", "Beschreibung", 1);
        Anforderung anforderung = new Anforderung("Anforderung 1", "Beschreibung", 1);
        gruppe.anforderungHinzufuegen(anforderung);
        sa.gruppeHinzufuegen(gruppe);
        schaetzanforderungPersistenzPort.speichern(sa);

        // Schätzdurchführung mit gültigem InviteLink erstellen
        List<AnforderungId> anforderungIds = List.of(anforderung.getId());
        EmailAdresse schaetzerEmail = new EmailAdresse("schaetzer@example.com");
        Schaetzdurchfuehrung df = new Schaetzdurchfuehrung(sa.getId(), schaetzerEmail, anforderungIds);
        schaetzdurchfuehrungPersistenzPort.speichern(df);

        String token = df.getInviteLink().token().wert();
        UUID durchfuehrungId = df.getId().wert();
        UUID anforderungIdWert = anforderung.getId().wert();

        // Gemeinsame Session für alle Requests (simuliert Browser-Session)
        MockHttpSession session = new MockHttpSession();

        // Step 1: GET /api/invite/{token} — öffentlicher Endpunkt, erwartet 200
        mockMvc.perform(get("/api/invite/{token}", token).session(session))
                .andExpect(status().isOk());

        // Step 2: PUT /api/schaetzdurchfuehrungen/{id}/schaetzwerte — erwartet 200
        // BUG: Auf unfixiertem Code liefert dies 401, weil keine Session/Authentication existiert
        String schaetzwertJson = """
                {"anforderungId":"%s","wert":5.0,"kommentar":"Testschätzung"}
                """.formatted(anforderungIdWert);

        mockMvc.perform(put("/api/schaetzdurchfuehrungen/{id}/schaetzwerte", durchfuehrungId)
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(schaetzwertJson))
                .andExpect(status().isOk());

        // Step 3: POST /api/schaetzdurchfuehrungen/{id}/abschliessen — erwartet 200
        // BUG: Auf unfixiertem Code liefert dies 401
        mockMvc.perform(post("/api/schaetzdurchfuehrungen/{id}/abschliessen", durchfuehrungId)
                        .session(session))
                .andExpect(status().isOk());

        // Step 4: POST /api/schaetzdurchfuehrungen/{id}/wiedereroeffnen — erwartet 200
        // BUG: Auf unfixiertem Code liefert dies 401
        mockMvc.perform(post("/api/schaetzdurchfuehrungen/{id}/wiedereroeffnen", durchfuehrungId)
                        .session(session))
                .andExpect(status().isOk());
    }
}
