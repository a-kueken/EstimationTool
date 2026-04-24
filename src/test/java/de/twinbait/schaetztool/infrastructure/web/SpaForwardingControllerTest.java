package de.twinbait.schaetztool.infrastructure.web;

import de.twinbait.schaetztool.identitaet.infrastructure.security.SchaetztoolUserDetailsService;
import de.twinbait.schaetztool.identitaet.infrastructure.security.SecurityConfig;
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
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SpaForwardingController.class)
@Import(SecurityConfig.class)
@Epic("Integration")
@Feature("SPA-Routing")
@DisplayName("SpaForwardingController")
class SpaForwardingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SchaetztoolUserDetailsService userDetailsService;

    @Nested
    @DisplayName("SPA-Routen Weiterleitung")
    class SpaRoutenWeiterleitung {

        @Test
        @DisplayName("Einfacher Pfad wird weitergeleitet")
        @Severity(SeverityLevel.CRITICAL)
        void einfacherPfad() throws Exception {
            mockMvc.perform(get("/projekte"))
                    .andExpect(status().isOk())
                    .andExpect(forwardedUrl("/index.html"));
        }

        @Test
        @DisplayName("Verschachtelter Pfad wird weitergeleitet")
        @Severity(SeverityLevel.CRITICAL)
        void verschachtelterPfad() throws Exception {
            mockMvc.perform(get("/projekte/123"))
                    .andExpect(status().isOk())
                    .andExpect(forwardedUrl("/index.html"));
        }

        @Test
        @DisplayName("Tief verschachtelter Pfad wird weitergeleitet")
        void tiefVerschachtelterPfad() throws Exception {
            mockMvc.perform(get("/projekte/123/details"))
                    .andExpect(status().isOk())
                    .andExpect(forwardedUrl("/index.html"));
        }

        @Test
        @DisplayName("Login-Pfad wird weitergeleitet")
        void loginPfad() throws Exception {
            mockMvc.perform(get("/login"))
                    .andExpect(status().isOk())
                    .andExpect(forwardedUrl("/index.html"));
        }
    }

    @Nested
    @DisplayName("Statische Ressourcen nicht weitergeleitet")
    class StatischeRessourcen {

        @Test
        @DisplayName("JS-Datei wird nicht weitergeleitet")
        @Severity(SeverityLevel.CRITICAL)
        void javaScriptDatei() throws Exception {
            mockMvc.perform(get("/main.abc123.js"))
                    .andExpect(result -> {
                        var fwd = result.getResponse().getForwardedUrl();
                        assert fwd == null || !fwd.equals("/index.html")
                                : "JS-Datei sollte nicht auf index.html weitergeleitet werden";
                    });
        }

        @Test
        @DisplayName("CSS-Datei wird nicht weitergeleitet")
        void cssDatei() throws Exception {
            mockMvc.perform(get("/styles.abc123.css"))
                    .andExpect(result -> {
                        var fwd = result.getResponse().getForwardedUrl();
                        assert fwd == null || !fwd.equals("/index.html")
                                : "CSS-Datei sollte nicht auf index.html weitergeleitet werden";
                    });
        }

        @Test
        @DisplayName("Favicon wird nicht weitergeleitet")
        void favicon() throws Exception {
            mockMvc.perform(get("/favicon.ico"))
                    .andExpect(result -> {
                        var fwd = result.getResponse().getForwardedUrl();
                        assert fwd == null || !fwd.equals("/index.html")
                                : "Favicon sollte nicht auf index.html weitergeleitet werden";
                    });
        }
    }
}
