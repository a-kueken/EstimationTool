package de.twinbait.schaetztool.schaetzanforderung.application.port.in;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.SchaetzanforderungId;

public interface SchaetzanforderungLoeschenUseCase {
    void loeschen(SchaetzanforderungId id, BenutzerId projektmanagerId);
}
