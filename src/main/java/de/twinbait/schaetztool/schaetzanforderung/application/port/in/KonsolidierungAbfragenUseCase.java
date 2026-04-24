package de.twinbait.schaetztool.schaetzanforderung.application.port.in;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.SchaetzanforderungId;

public interface KonsolidierungAbfragenUseCase {
    KonsolidierungErgebnis konsolidierung(SchaetzanforderungId id, BenutzerId projektmanagerId);
}
