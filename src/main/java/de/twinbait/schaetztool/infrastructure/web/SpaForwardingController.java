package de.twinbait.schaetztool.infrastructure.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * SPA-Forwarding-Controller für das Angular-Frontend.
 * <p>
 * Leitet alle GET-Anfragen, die nicht auf API-Endpunkte oder statische Ressourcen
 * (Dateien mit Endung) zeigen, auf {@code index.html} weiter.
 * Dies ermöglicht Angular Client-Side-Routing: Wenn ein Benutzer z.B.
 * {@code /projekte/123} direkt aufruft oder die Seite neu lädt,
 * liefert Spring Boot die Angular-App aus, die dann das Routing clientseitig übernimmt.
 * <p>
 * Das Regex-Pattern {@code [-a-zA-Z0-9_]*} im letzten Pfadsegment stellt sicher,
 * dass nur Pfade ohne Punkt (keine Dateiendung) gematcht werden.
 * Statische Ressourcen (.js, .css, .ico) enthalten einen Punkt und werden
 * vom Standard-ResourceHandler bedient.
 */
@Controller
public class SpaForwardingController {

    /**
     * Fängt alle mehrstufigen Pfade ab, deren letztes Segment keinen Punkt enthält.
     * Beispiele: /projekte, /projekte/123, /login, /invite/abc-token
     * <p>
     * API-Routen werden durch die höhere Priorität der REST-Controller nicht abgefangen.
     */
    @GetMapping("/**/{path:[-a-zA-Z0-9_]*}")
    public String forward() {
        return "forward:/index.html";
    }
}
