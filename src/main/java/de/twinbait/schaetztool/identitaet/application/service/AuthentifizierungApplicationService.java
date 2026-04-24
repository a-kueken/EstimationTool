package de.twinbait.schaetztool.identitaet.application.service;

import de.twinbait.schaetztool.identitaet.application.port.in.AbmeldenUseCase;
import de.twinbait.schaetztool.identitaet.application.port.in.AnmeldenCommand;
import de.twinbait.schaetztool.identitaet.application.port.in.AnmeldenErgebnis;
import de.twinbait.schaetztool.identitaet.application.port.in.AnmeldenUseCase;
import de.twinbait.schaetztool.identitaet.application.port.out.BenutzerPersistenzPort;
import de.twinbait.schaetztool.identitaet.application.port.out.PasswortPruefPort;
import de.twinbait.schaetztool.identitaet.domain.model.Benutzer;
import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.identitaet.domain.model.UngueltigeAnmeldedatenException;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.EmailAdresse;

/**
 * Application Service für Authentifizierung (Anmelden/Abmelden).
 * Keine Spring-Annotationen — reine Application-Schicht (Hexagonale Architektur).
 */
public class AuthentifizierungApplicationService implements AnmeldenUseCase, AbmeldenUseCase {

    private final BenutzerPersistenzPort benutzerPersistenzPort;
    private final PasswortPruefPort passwortPruefPort;

    public AuthentifizierungApplicationService(BenutzerPersistenzPort benutzerPersistenzPort,
                                               PasswortPruefPort passwortPruefPort) {
        this.benutzerPersistenzPort = benutzerPersistenzPort;
        this.passwortPruefPort = passwortPruefPort;
    }

    @Override
    public AnmeldenErgebnis anmelden(AnmeldenCommand command) {
        EmailAdresse email = new EmailAdresse(command.email());

        Benutzer benutzer = benutzerPersistenzPort.findeMitEmail(email)
                .orElseThrow(() -> new UngueltigeAnmeldedatenException("Ungültige Anmeldedaten"));

        if (!passwortPruefPort.stimmenUeberein(command.passwort(), benutzer.getPasswortHash())) {
            throw new UngueltigeAnmeldedatenException("Ungültige Anmeldedaten");
        }

        return new AnmeldenErgebnis(benutzer.getId(), benutzer.getEmail(), benutzer.getRolle());
    }

    @Override
    public void abmelden(BenutzerId benutzerId) {
        // No-op: Session-Management wird von Spring Security in der Infrastructure-Schicht übernommen
    }
}
