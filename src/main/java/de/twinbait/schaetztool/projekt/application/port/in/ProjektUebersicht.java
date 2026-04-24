package de.twinbait.schaetztool.projekt.application.port.in;

import de.twinbait.schaetztool.projekt.domain.model.ProjektId;

import java.time.LocalDateTime;

public record ProjektUebersicht(ProjektId id, String name, String beschreibung, String kunde, LocalDateTime erstelltAm) {
}
