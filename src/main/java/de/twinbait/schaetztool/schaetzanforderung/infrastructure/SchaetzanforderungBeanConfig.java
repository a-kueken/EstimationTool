package de.twinbait.schaetztool.schaetzanforderung.infrastructure;

import de.twinbait.schaetztool.projekt.application.port.out.ProjektPersistenzPort;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.EmailVersandPort;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.ExcelExportPort;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzanforderungPersistenzPort;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzdurchfuehrungPersistenzPort;
import de.twinbait.schaetztool.schaetzanforderung.application.service.SchaetzanforderungApplicationService;
import de.twinbait.schaetztool.schaetzanforderung.application.service.SchaetzdurchfuehrungApplicationService;
import de.twinbait.schaetztool.schaetzanforderung.application.service.SchaetzungGestartetEventListener;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring-Konfiguration für den Bounded Context Schaetzanforderung.
 * Verdrahtet Application Services mit ihren Ports (Hexagonale Architektur).
 */
@Configuration
public class SchaetzanforderungBeanConfig {

    @Bean
    public SchaetzanforderungApplicationService schaetzanforderungApplicationService(
            SchaetzanforderungPersistenzPort schaetzanforderungPersistenzPort,
            SchaetzdurchfuehrungPersistenzPort schaetzdurchfuehrungPersistenzPort,
            ProjektPersistenzPort projektPersistenzPort,
            ExcelExportPort excelExportPort,
            ApplicationEventPublisher eventPublisher) {
        return new SchaetzanforderungApplicationService(
                schaetzanforderungPersistenzPort,
                schaetzdurchfuehrungPersistenzPort,
                projektPersistenzPort,
                excelExportPort,
                eventPublisher);
    }

    @Bean
    public SchaetzdurchfuehrungApplicationService schaetzdurchfuehrungApplicationService(
            SchaetzdurchfuehrungPersistenzPort schaetzdurchfuehrungPersistenzPort,
            SchaetzanforderungPersistenzPort schaetzanforderungPersistenzPort) {
        return new SchaetzdurchfuehrungApplicationService(
                schaetzdurchfuehrungPersistenzPort,
                schaetzanforderungPersistenzPort);
    }

    @Bean
    public SchaetzungGestartetEventListener schaetzungGestartetEventListener(
            SchaetzanforderungPersistenzPort schaetzanforderungPersistenzPort,
            SchaetzdurchfuehrungPersistenzPort schaetzdurchfuehrungPersistenzPort,
            EmailVersandPort emailVersandPort) {
        return new SchaetzungGestartetEventListener(
                schaetzanforderungPersistenzPort,
                schaetzdurchfuehrungPersistenzPort,
                emailVersandPort);
    }
}
