package de.twinbait.schaetztool.projekt.application.port.in;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;

import java.util.List;

public interface ProjekteAbfragenUseCase {
    List<ProjektUebersicht> alleFuer(BenutzerId projektmanagerId);
}
