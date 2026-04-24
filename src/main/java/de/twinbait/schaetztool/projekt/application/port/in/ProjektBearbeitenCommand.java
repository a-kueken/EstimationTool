package de.twinbait.schaetztool.projekt.application.port.in;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.projekt.domain.model.ProjektId;

public record ProjektBearbeitenCommand(ProjektId projektId, String name, String beschreibung, String kunde, BenutzerId projektmanagerId) {
}
