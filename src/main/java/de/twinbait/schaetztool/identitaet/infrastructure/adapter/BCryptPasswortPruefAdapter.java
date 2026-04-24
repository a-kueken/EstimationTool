package de.twinbait.schaetztool.identitaet.infrastructure.adapter;

import de.twinbait.schaetztool.identitaet.application.port.out.PasswortPruefPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Adapter für Passwort-Überprüfung mittels BCrypt (Spring Security PasswordEncoder).
 */
@Component
public class BCryptPasswortPruefAdapter implements PasswortPruefPort {

    private final PasswordEncoder passwordEncoder;

    public BCryptPasswortPruefAdapter(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public boolean stimmenUeberein(String rohPasswort, String passwortHash) {
        return passwordEncoder.matches(rohPasswort, passwortHash);
    }
}
