package de.twinbait.schaetztool.projekt.infrastructure;

import de.twinbait.schaetztool.projekt.application.port.out.ProjektPersistenzPort;
import de.twinbait.schaetztool.projekt.application.service.ProjektApplicationService;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzanforderungPersistenzPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring-Konfiguration für den Bounded Context Projekt.
 * Verdrahtet Application Services mit ihren Ports (Hexagonale Architektur).
 */
@Configuration
public class ProjektBeanConfig {

    @Bean
    public ProjektApplicationService projektApplicationService(
            ProjektPersistenzPort projektPersistenzPort,
            SchaetzanforderungPersistenzPort schaetzanforderungPersistenzPort) {
        return new ProjektApplicationService(projektPersistenzPort, schaetzanforderungPersistenzPort);
    }
}
