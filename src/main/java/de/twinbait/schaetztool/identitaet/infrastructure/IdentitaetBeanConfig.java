package de.twinbait.schaetztool.identitaet.infrastructure;

import de.twinbait.schaetztool.identitaet.application.port.out.BenutzerPersistenzPort;
import de.twinbait.schaetztool.identitaet.application.port.out.PasswortPruefPort;
import de.twinbait.schaetztool.identitaet.application.service.AuthentifizierungApplicationService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring-Konfiguration für den Bounded Context Identitaet.
 * Verdrahtet Application Services mit ihren Ports (Hexagonale Architektur).
 */
@Configuration
public class IdentitaetBeanConfig {

    @Bean
    public AuthentifizierungApplicationService authentifizierungApplicationService(
            BenutzerPersistenzPort benutzerPersistenzPort,
            PasswortPruefPort passwortPruefPort) {
        return new AuthentifizierungApplicationService(benutzerPersistenzPort, passwortPruefPort);
    }
}
