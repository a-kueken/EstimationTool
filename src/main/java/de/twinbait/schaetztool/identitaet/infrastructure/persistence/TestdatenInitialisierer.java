package de.twinbait.schaetztool.identitaet.infrastructure.persistence;

import de.twinbait.schaetztool.identitaet.application.port.out.BenutzerPersistenzPort;
import de.twinbait.schaetztool.identitaet.domain.model.Benutzer;
import de.twinbait.schaetztool.identitaet.domain.model.Rolle;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.EmailAdresse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Legt beim Start einen Testbenutzer an, falls noch keiner existiert.
 * Nur im "dev"-Profil aktiv.
 */
@Component
@Profile("dev")
public class TestdatenInitialisierer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(TestdatenInitialisierer.class);

    private final BenutzerPersistenzPort benutzerPersistenzPort;
    private final PasswordEncoder passwordEncoder;

    public TestdatenInitialisierer(BenutzerPersistenzPort benutzerPersistenzPort,
                                   PasswordEncoder passwordEncoder) {
        this.benutzerPersistenzPort = benutzerPersistenzPort;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        var email = new EmailAdresse("pm@test.de");

        if (benutzerPersistenzPort.findeMitEmail(email).isPresent()) {
            log.info("Testbenutzer pm@test.de existiert bereits");
            return;
        }

        var benutzer = new Benutzer(email, passwordEncoder.encode("test1234"), Rolle.PROJEKTMANAGER);
        benutzerPersistenzPort.speichern(benutzer);
        log.info("Testbenutzer pm@test.de angelegt (Passwort: test1234)");
    }
}
