package de.twinbait.schaetztool.identitaet.presentation.api;

import tools.jackson.databind.ObjectMapper;
import de.twinbait.schaetztool.identitaet.application.port.in.AnmeldenErgebnis;
import de.twinbait.schaetztool.identitaet.application.port.in.AnmeldenUseCase;
import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.identitaet.domain.model.Rolle;
import de.twinbait.schaetztool.identitaet.domain.model.UngueltigeAnmeldedatenException;
import de.twinbait.schaetztool.identitaet.infrastructure.security.SchaetztoolUserDetailsService;
import de.twinbait.schaetztool.identitaet.infrastructure.security.SecurityConfig;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.EmailAdresse;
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
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
@Epic("Presentation API")
@Feature("Authentifizierung")
@DisplayName("AuthController API-Tests")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AnmeldenUseCase anmeldenUseCase;
    @MockitoBean
    private AuthenticationManager authenticationManager;
    @MockitoBean
    private SchaetztoolUserDetailsService userDetailsService;

    // ── POST /api/auth/anmelden ──────────────────────────────────────────

    @Nested
    @DisplayName("POST /api/auth/anmelden — Anmelden")
    class Anmelden {

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Meldet Benutzer erfolgreich an und liefert 200")
        void meldetAnErfolgreich() throws Exception {
            var benutzerId = new BenutzerId(UUID.randomUUID());
            var ergebnis = new AnmeldenErgebnis(benutzerId, new EmailAdresse("pm@test.de"), Rolle.PROJEKTMANAGER);
            when(anmeldenUseCase.anmelden(any())).thenReturn(ergebnis);

            Authentication mockAuth = new UsernamePasswordAuthenticationToken("pm@test.de", "passwort", List.of());
            when(authenticationManager.authenticate(any())).thenReturn(mockAuth);

            var request = new AnmeldenRequest("pm@test.de", "passwort");

            mockMvc.perform(post("/api/auth/anmelden")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.benutzerId").value(benutzerId.wert().toString()))
                    .andExpect(jsonPath("$.email").value("pm@test.de"))
                    .andExpect(jsonPath("$.rolle").value("PROJEKTMANAGER"));
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Liefert 401 bei ungültigen Anmeldedaten")
        void ungueltigeAnmeldedaten() throws Exception {
            when(anmeldenUseCase.anmelden(any()))
                    .thenThrow(new UngueltigeAnmeldedatenException("Ungültige Anmeldedaten"));

            var request = new AnmeldenRequest("wrong@test.de", "falsch");

            mockMvc.perform(post("/api/auth/anmelden")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.fehlerCode").value("UNGUELTIGE_ANMELDEDATEN"));
        }

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Anmelde-Endpunkt ist ohne Authentifizierung zugänglich")
        void ohneAuthentifizierungZugaenglich() throws Exception {
            var benutzerId = new BenutzerId(UUID.randomUUID());
            var ergebnis = new AnmeldenErgebnis(benutzerId, new EmailAdresse("pm@test.de"), Rolle.PROJEKTMANAGER);
            when(anmeldenUseCase.anmelden(any())).thenReturn(ergebnis);

            Authentication mockAuth = new UsernamePasswordAuthenticationToken("pm@test.de", "passwort", List.of());
            when(authenticationManager.authenticate(any())).thenReturn(mockAuth);

            var request = new AnmeldenRequest("pm@test.de", "passwort");

            mockMvc.perform(post("/api/auth/anmelden")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk());
        }
    }

    // ── POST /api/auth/abmelden ──────────────────────────────────────────

    @Nested
    @DisplayName("POST /api/auth/abmelden — Abmelden")
    class Abmelden {

        @Test
        @Severity(SeverityLevel.CRITICAL)
        @DisplayName("Abmelde-Endpunkt wird von Spring Security gehandhabt")
        void abmeldenWirdVonSecurityGehandhabt() throws Exception {
            // Spring Security handles /api/auth/abmelden via logout configuration
            // This should return 200 as configured in SecurityConfig
            mockMvc.perform(post("/api/auth/abmelden"))
                    .andExpect(status().isOk());
        }
    }
}
