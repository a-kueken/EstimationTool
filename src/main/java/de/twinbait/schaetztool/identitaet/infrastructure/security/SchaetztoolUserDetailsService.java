package de.twinbait.schaetztool.identitaet.infrastructure.security;

import de.twinbait.schaetztool.identitaet.application.port.out.BenutzerPersistenzPort;
import de.twinbait.schaetztool.identitaet.domain.model.Benutzer;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.EmailAdresse;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Spring Security UserDetailsService-Implementierung.
 * Lädt Benutzer aus der Persistenz-Schicht für die Authentifizierung.
 */
@Service
public class SchaetztoolUserDetailsService implements UserDetailsService {

    private final BenutzerPersistenzPort benutzerPersistenzPort;

    public SchaetztoolUserDetailsService(BenutzerPersistenzPort benutzerPersistenzPort) {
        this.benutzerPersistenzPort = benutzerPersistenzPort;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        EmailAdresse emailAdresse;
        try {
            emailAdresse = new EmailAdresse(email);
        } catch (IllegalArgumentException e) {
            throw new UsernameNotFoundException("Benutzer nicht gefunden: " + email);
        }

        Benutzer benutzer = benutzerPersistenzPort.findeMitEmail(emailAdresse)
                .orElseThrow(() -> new UsernameNotFoundException("Benutzer nicht gefunden: " + email));

        return new SchaetztoolUserDetails(
                benutzer.getId(),
                benutzer.getEmail().wert(),
                benutzer.getPasswortHash(),
                benutzer.getRolle()
        );
    }
}
