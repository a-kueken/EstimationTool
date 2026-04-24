package de.twinbait.schaetztool.identitaet.infrastructure.security;

import de.twinbait.schaetztool.schaetzanforderung.application.port.in.SchaetzdurchfuehrungAbfragenUseCase;
import de.twinbait.schaetztool.schaetzanforderung.application.port.in.SchaetzdurchfuehrungDetails;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.InviteLinkToken;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.SchaetztoolDomainException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Security-Filter, der beim Aufruf von {@code GET /api/invite/{token}} den Token validiert
 * und bei Erfolg eine {@link InviteTokenAuthentication} im SecurityContext etabliert.
 * <p>
 * Dadurch wird eine Session erstellt, die nachfolgende Schreiboperationen
 * ({@code PUT .../schaetzwerte}, {@code POST .../abschliessen}, {@code POST .../wiedereroeffnen})
 * autorisiert, ohne dass der Schätzer sich einloggen muss.
 * <p>
 * Bei ungültigem oder abgelaufenem Token wird keine Authentication gesetzt —
 * der Request wird ohne Authentifizierung weitergeleitet, sodass der Controller
 * die entsprechende Fehlerbehandlung (400/410) übernimmt.
 */
@Component
public class InviteTokenAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(InviteTokenAuthenticationFilter.class);
    private static final Pattern INVITE_URL_PATTERN = Pattern.compile("^/api/invite/(.+)$");

    private final SchaetzdurchfuehrungAbfragenUseCase abfragenUseCase;

    public InviteTokenAuthenticationFilter(SchaetzdurchfuehrungAbfragenUseCase abfragenUseCase) {
        this.abfragenUseCase = abfragenUseCase;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String path = request.getRequestURI();
        Matcher matcher = INVITE_URL_PATTERN.matcher(path);

        if ("GET".equalsIgnoreCase(request.getMethod()) && matcher.matches()) {
            String token = matcher.group(1);
            try {
                SchaetzdurchfuehrungDetails details = abfragenUseCase.fuerInviteToken(new InviteLinkToken(token));

                var authentication = new InviteTokenAuthentication(
                        details.id(),
                        details.schaetzerEmail()
                );
                SecurityContextHolder.getContext().setAuthentication(authentication);

                // Session erstellen, damit nachfolgende Requests authentifiziert sind
                request.getSession(true);

                log.debug("Invite-Token-Authentifizierung erfolgreich für Schätzdurchführung {}",
                        details.id().wert());
            } catch (SchaetztoolDomainException ex) {
                // Ungültiger oder abgelaufener Token — keine Authentication setzen.
                // Der Controller übernimmt die Fehlerbehandlung (400/410).
                log.debug("Invite-Token-Validierung fehlgeschlagen: {}", ex.getMessage());
            }
        }

        filterChain.doFilter(request, response);
    }
}
