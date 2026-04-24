package de.twinbait.schaetztool.projekt.application.port.in;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.projekt.domain.model.ProjektId;

public interface ProjektLoeschenUseCase {
    void loeschen(ProjektId projektId, BenutzerId projektmanagerId);
}
