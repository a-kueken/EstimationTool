package de.twinbait.schaetztool.identitaet.infrastructure.security;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.identitaet.domain.model.Rolle;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Spring Security UserDetails-Implementierung, die den Benutzer des Schätztools repräsentiert.
 * Hält die BenutzerId und Rolle für die Verwendung in Controllern bereit.
 */
public class SchaetztoolUserDetails implements UserDetails {

    private final BenutzerId benutzerId;
    private final String email;
    private final String passwortHash;
    private final Rolle rolle;

    public SchaetztoolUserDetails(BenutzerId benutzerId, String email,
                                  String passwortHash, Rolle rolle) {
        this.benutzerId = benutzerId;
        this.email = email;
        this.passwortHash = passwortHash;
        this.rolle = rolle;
    }

    public BenutzerId getBenutzerId() {
        return benutzerId;
    }

    public Rolle getRolle() {
        return rolle;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rolle.name()));
    }

    @Override
    public String getPassword() {
        return passwortHash;
    }

    @Override
    public String getUsername() {
        return email;
    }
}
