package de.twinbait.schaetztool.schaetzanforderung.application.service;

import de.twinbait.schaetztool.schaetzanforderung.application.port.out.EmailVersandPort;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzanforderungPersistenzPort;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzdurchfuehrungPersistenzPort;
import de.twinbait.schaetztool.schaetzanforderung.domain.event.SchaetzungGestartetEvent;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.*;

/**
 * Event-Listener für das SchaetzungGestartetEvent.
 * Erstellt für jeden Schätzer eine Schätzdurchführung mit Invite-Link
 * und versendet die Invite-Links per E-Mail.
 */
public class SchaetzungGestartetEventListener {

    private final SchaetzanforderungPersistenzPort schaetzanforderungPersistenzPort;
    private final SchaetzdurchfuehrungPersistenzPort schaetzdurchfuehrungPersistenzPort;
    private final EmailVersandPort emailVersandPort;

    public SchaetzungGestartetEventListener(
            SchaetzanforderungPersistenzPort schaetzanforderungPersistenzPort,
            SchaetzdurchfuehrungPersistenzPort schaetzdurchfuehrungPersistenzPort,
            EmailVersandPort emailVersandPort) {
        this.schaetzanforderungPersistenzPort = schaetzanforderungPersistenzPort;
        this.schaetzdurchfuehrungPersistenzPort = schaetzdurchfuehrungPersistenzPort;
        this.emailVersandPort = emailVersandPort;
    }

    /**
     * Verarbeitet das SchaetzungGestartetEvent:
     * 1. Lädt die Schätzanforderung für die Anforderungs-IDs
     * 2. Erstellt pro Schätzer-Email eine Schätzdurchführung
     * 3. Versendet Invite-Links per E-Mail
     */
    public void handle(SchaetzungGestartetEvent event) {
        var schaetzanforderung = schaetzanforderungPersistenzPort
                .findeMitId(event.schaetzanforderungId())
                .orElseThrow(() -> new SchaetzanforderungNichtGefundenException(
                        "Schätzanforderung nicht gefunden: " + event.schaetzanforderungId().wert()));

        var anforderungIds = schaetzanforderung.alleAnforderungen().stream()
                .map(Anforderung::getId)
                .toList();

        for (var email : event.schaetzerEmails()) {
            var durchfuehrung = new Schaetzdurchfuehrung(
                    event.schaetzanforderungId(),
                    email,
                    anforderungIds
            );
            schaetzdurchfuehrungPersistenzPort.speichern(durchfuehrung);
            emailVersandPort.inviteLinkVersenden(
                    email,
                    durchfuehrung.getInviteLink(),
                    schaetzanforderung.getBezeichnung()
            );
        }
    }
}
