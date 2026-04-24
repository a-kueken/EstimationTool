package de.twinbait.schaetztool.projekt.presentation.api;

import java.util.UUID;

public record ProjektUebersichtResponse(UUID id, String name, String beschreibung, String kunde, String erstelltAm) {
}
