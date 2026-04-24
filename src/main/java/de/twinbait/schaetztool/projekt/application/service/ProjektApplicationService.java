package de.twinbait.schaetztool.projekt.application.service;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.projekt.application.port.in.ProjektBearbeitenCommand;
import de.twinbait.schaetztool.projekt.application.port.in.ProjektBearbeitenUseCase;
import de.twinbait.schaetztool.projekt.application.port.in.ProjektErstellenCommand;
import de.twinbait.schaetztool.projekt.application.port.in.ProjektErstellenUseCase;
import de.twinbait.schaetztool.projekt.application.port.in.ProjektLoeschenUseCase;
import de.twinbait.schaetztool.projekt.application.port.in.ProjektUebersicht;
import de.twinbait.schaetztool.projekt.application.port.in.ProjekteAbfragenUseCase;
import de.twinbait.schaetztool.projekt.application.port.out.ProjektPersistenzPort;
import de.twinbait.schaetztool.projekt.domain.model.Projekt;
import de.twinbait.schaetztool.projekt.domain.model.ProjektId;
import de.twinbait.schaetztool.projekt.domain.model.ProjektNichtGefundenException;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzanforderungPersistenzPort;

import java.util.List;

public class ProjektApplicationService implements ProjektErstellenUseCase, ProjektBearbeitenUseCase,
        ProjektLoeschenUseCase, ProjekteAbfragenUseCase {

    private final ProjektPersistenzPort projektPersistenzPort;
    private final SchaetzanforderungPersistenzPort schaetzanforderungPersistenzPort;

    public ProjektApplicationService(ProjektPersistenzPort projektPersistenzPort,
                                     SchaetzanforderungPersistenzPort schaetzanforderungPersistenzPort) {
        this.projektPersistenzPort = projektPersistenzPort;
        this.schaetzanforderungPersistenzPort = schaetzanforderungPersistenzPort;
    }

    @Override
    public ProjektId erstellen(ProjektErstellenCommand command) {
        Projekt projekt = new Projekt(command.name(), command.beschreibung(), command.kunde(), command.projektmanagerId());
        projektPersistenzPort.speichern(projekt);
        return projekt.getId();
    }

    @Override
    public void bearbeiten(ProjektBearbeitenCommand command) {
        Projekt projekt = projektPersistenzPort.findeMitId(command.projektId())
                .orElseThrow(() -> new ProjektNichtGefundenException(
                        "Projekt mit ID " + command.projektId().wert() + " nicht gefunden"));
        projekt.validiereZugehoerigkeit(command.projektmanagerId());
        projekt.bearbeiten(command.name(), command.beschreibung(), command.kunde());
        projektPersistenzPort.speichern(projekt);
    }

    @Override
    public void loeschen(ProjektId projektId, BenutzerId projektmanagerId) {
        Projekt projekt = projektPersistenzPort.findeMitId(projektId)
                .orElseThrow(() -> new ProjektNichtGefundenException(
                        "Projekt mit ID " + projektId.wert() + " nicht gefunden"));
        projekt.validiereZugehoerigkeit(projektmanagerId);
        schaetzanforderungPersistenzPort.loescheAlleFuerProjekt(projektId);
        projektPersistenzPort.loeschen(projektId);
    }

    @Override
    public List<ProjektUebersicht> alleFuer(BenutzerId projektmanagerId) {
        return projektPersistenzPort.findeAlleFuerProjektmanager(projektmanagerId).stream()
                .map(projekt -> new ProjektUebersicht(
                        projekt.getId(),
                        projekt.getName(),
                        projekt.getBeschreibung(),
                        projekt.getKunde(),
                        projekt.getErstelltAm()))
                .toList();
    }
}
