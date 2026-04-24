package de.twinbait.schaetztool.schaetzanforderung.infrastructure.adapter;

import de.twinbait.schaetztool.schaetzanforderung.application.service.SchaetzungGestartetEventListener;
import de.twinbait.schaetztool.schaetzanforderung.domain.event.SchaetzanforderungAbgeschlossenEvent;
import de.twinbait.schaetztool.schaetzanforderung.domain.event.SchaetzungGestartetEvent;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzdurchfuehrungPersistenzPort;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.Schaetzdurchfuehrung;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Infrastructure-Adapter, der Spring-Events an die Application-Layer-Listener weiterleitet.
 * Framework-Annotationen (@EventListener) gehören in die Infrastructure-Schicht,
 * nicht in die Application-Schicht (Hexagonale Architektur).
 */
@Component
public class SpringEventListenerAdapter {

    private final SchaetzungGestartetEventListener schaetzungGestartetEventListener;
    private final SchaetzdurchfuehrungPersistenzPort schaetzdurchfuehrungPersistenzPort;

    public SpringEventListenerAdapter(
            SchaetzungGestartetEventListener schaetzungGestartetEventListener,
            SchaetzdurchfuehrungPersistenzPort schaetzdurchfuehrungPersistenzPort) {
        this.schaetzungGestartetEventListener = schaetzungGestartetEventListener;
        this.schaetzdurchfuehrungPersistenzPort = schaetzdurchfuehrungPersistenzPort;
    }

    @EventListener
    public void onSchaetzungGestartet(SchaetzungGestartetEvent event) {
        schaetzungGestartetEventListener.handle(event);
    }

    @EventListener
    public void onSchaetzanforderungAbgeschlossen(SchaetzanforderungAbgeschlossenEvent event) {
        var durchfuehrungen = schaetzdurchfuehrungPersistenzPort
                .findeAlleFuerSchaetzanforderung(event.schaetzanforderungId());
        for (var durchfuehrung : durchfuehrungen) {
            durchfuehrung.archivieren();
            schaetzdurchfuehrungPersistenzPort.speichern(durchfuehrung);
        }
    }
}
