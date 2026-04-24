package de.twinbait.schaetztool.projekt.application.port.in;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;

public record ProjektErstellenCommand(String name, String beschreibung, String kunde, BenutzerId projektmanagerId) {
}
