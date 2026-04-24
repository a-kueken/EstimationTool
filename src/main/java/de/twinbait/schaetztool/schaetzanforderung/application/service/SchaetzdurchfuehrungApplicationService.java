package de.twinbait.schaetztool.schaetzanforderung.application.service;

import de.twinbait.schaetztool.schaetzanforderung.application.port.in.SchaetzdurchfuehrungAbfragenUseCase;
import de.twinbait.schaetztool.schaetzanforderung.application.port.in.SchaetzdurchfuehrungBearbeitenUseCase;
import de.twinbait.schaetztool.schaetzanforderung.application.port.in.SchaetzdurchfuehrungDetails;
import de.twinbait.schaetztool.schaetzanforderung.application.port.in.SchaetzwertEintragenCommand;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzanforderungPersistenzPort;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzdurchfuehrungPersistenzPort;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.*;

/**
 * Application Service für Schätzdurchführungen.
 * Orchestriert die Domänenlogik für Schätzwert-Eintragung, Abschluss,
 * Wiedereröffnung und Invite-Token-Abfrage.
 */
public class SchaetzdurchfuehrungApplicationService implements
        SchaetzdurchfuehrungBearbeitenUseCase,
        SchaetzdurchfuehrungAbfragenUseCase {

    private final SchaetzdurchfuehrungPersistenzPort schaetzdurchfuehrungPersistenzPort;
    private final SchaetzanforderungPersistenzPort schaetzanforderungPersistenzPort;

    public SchaetzdurchfuehrungApplicationService(
            SchaetzdurchfuehrungPersistenzPort schaetzdurchfuehrungPersistenzPort,
            SchaetzanforderungPersistenzPort schaetzanforderungPersistenzPort) {
        this.schaetzdurchfuehrungPersistenzPort = schaetzdurchfuehrungPersistenzPort;
        this.schaetzanforderungPersistenzPort = schaetzanforderungPersistenzPort;
    }

    @Override
    public void schaetzwertEintragen(SchaetzwertEintragenCommand command) {
        var df = ladeMitId(command.id());
        df.schaetzwertEintragen(command.anforderungId(), command.wert(), command.kommentar());
        schaetzdurchfuehrungPersistenzPort.speichern(df);
    }

    @Override
    public void abschliessen(SchaetzdurchfuehrungId id) {
        var df = ladeMitId(id);
        df.abschliessen();
        schaetzdurchfuehrungPersistenzPort.speichern(df);

        // Prüfe ob alle Durchführungen abgeschlossen → automatischer Statuswechsel
        var alleDurchfuehrungen = schaetzdurchfuehrungPersistenzPort
                .findeAlleFuerSchaetzanforderung(df.getSchaetzanforderungId());
        boolean alleAbgeschlossen = alleDurchfuehrungen.stream()
                .allMatch(d -> d.getStatus() == SchaetzdurchfuehrungStatus.ABGESCHLOSSEN);

        if (alleAbgeschlossen) {
            var sa = schaetzanforderungPersistenzPort.findeMitId(df.getSchaetzanforderungId())
                    .orElseThrow(() -> new SchaetzanforderungNichtGefundenException(
                            "Schätzanforderung nicht gefunden: " + df.getSchaetzanforderungId().wert()));
            if (sa.getStatus() == SchaetzanforderungStatus.IN_SCHAETZUNG) {
                sa.aufGeschaetztSetzen();
                schaetzanforderungPersistenzPort.speichern(sa);
            }
        }
    }

    @Override
    public void wiedereroeffnen(SchaetzdurchfuehrungId id) {
        var df = ladeMitId(id);
        df.wiedereroeffnen();
        schaetzdurchfuehrungPersistenzPort.speichern(df);
    }

    @Override
    public SchaetzdurchfuehrungDetails fuerInviteToken(InviteLinkToken token) {
        var df = schaetzdurchfuehrungPersistenzPort.findeMitToken(token)
                .orElseThrow(() -> new InviteLinkUngueltigException(
                        "Invite-Link ungültig: " + token.wert()));
        if (df.getInviteLink().istAbgelaufen()) {
            throw new InviteLinkAbgelaufenException(
                    "Invite-Link ist abgelaufen");
        }
        var sa = schaetzanforderungPersistenzPort.findeMitId(df.getSchaetzanforderungId())
                .orElseThrow(() -> new SchaetzanforderungNichtGefundenException(
                        "Schätzanforderung nicht gefunden: " + df.getSchaetzanforderungId().wert()));
        return new SchaetzdurchfuehrungDetails(
                df.getId(),
                df.getSchaetzerEmail(),
                df.getStatus(),
                sa.getBezeichnung(),
                sa.getStatus(),
                sa.getGruppen(),
                df.getSchaetzpositionen()
        );
    }

    private Schaetzdurchfuehrung ladeMitId(SchaetzdurchfuehrungId id) {
        return schaetzdurchfuehrungPersistenzPort.findeMitId(id)
                .orElseThrow(() -> new SchaetzdurchfuehrungNichtGefundenException(
                        "Schätzdurchführung nicht gefunden: " + id.wert()));
    }
}
