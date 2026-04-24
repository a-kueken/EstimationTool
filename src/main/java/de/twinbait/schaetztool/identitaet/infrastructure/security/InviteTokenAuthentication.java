package de.twinbait.schaetztool.identitaet.infrastructure.security;

import de.twinbait.schaetztool.schaetzanforderung.domain.model.EmailAdresse;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.SchaetzdurchfuehrungId;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

/**
 * Authentication-Token für Schätzer, die über einen Invite-Link auf eine Schätzdurchführung zugreifen.
 * <p>
 * Wird vom {@link InviteTokenAuthenticationFilter} nach erfolgreicher Token-Validierung erstellt
 * und im SecurityContext gespeichert, sodass nachfolgende Schreiboperationen
 * ({@code PUT .../schaetzwerte}, {@code POST .../abschliessen}, {@code POST .../wiedereroeffnen})
 * die {@code .authenticated()}-Prüfung in der SecurityConfig bestehen.
 */
public class InviteTokenAuthentication extends AbstractAuthenticationToken {

    private final SchaetzdurchfuehrungId schaetzdurchfuehrungId;
    private final EmailAdresse schaetzerEmail;

    public InviteTokenAuthentication(SchaetzdurchfuehrungId schaetzdurchfuehrungId,
                                     EmailAdresse schaetzerEmail) {
        super(List.of(new SimpleGrantedAuthority("ROLE_INVITE_SCHAETZER")));
        this.schaetzdurchfuehrungId = schaetzdurchfuehrungId;
        this.schaetzerEmail = schaetzerEmail;
        setAuthenticated(true);
    }

    @Override
    public Object getCredentials() {
        return null;
    }

    @Override
    public Object getPrincipal() {
        return schaetzerEmail.wert();
    }

    public SchaetzdurchfuehrungId getSchaetzdurchfuehrungId() {
        return schaetzdurchfuehrungId;
    }

    public EmailAdresse getSchaetzerEmail() {
        return schaetzerEmail;
    }
}
