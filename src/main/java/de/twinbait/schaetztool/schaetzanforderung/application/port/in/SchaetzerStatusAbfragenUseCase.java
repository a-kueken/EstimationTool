package de.twinbait.schaetztool.schaetzanforderung.application.port.in;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.SchaetzanforderungId;

import java.util.List;

public interface SchaetzerStatusAbfragenUseCase {
    List<SchaetzerStatusInfo> schaetzerStatus(SchaetzanforderungId id, BenutzerId projektmanagerId);
}
