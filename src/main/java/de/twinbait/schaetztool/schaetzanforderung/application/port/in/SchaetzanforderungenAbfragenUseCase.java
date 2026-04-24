package de.twinbait.schaetztool.schaetzanforderung.application.port.in;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.projekt.domain.model.ProjektId;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.Schaetzanforderung;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.SchaetzanforderungId;

import java.util.List;

public interface SchaetzanforderungenAbfragenUseCase {
    List<Schaetzanforderung> alleFuerProjekt(ProjektId projektId, BenutzerId projektmanagerId);
    Schaetzanforderung findeMitId(SchaetzanforderungId id, BenutzerId projektmanagerId);
}
