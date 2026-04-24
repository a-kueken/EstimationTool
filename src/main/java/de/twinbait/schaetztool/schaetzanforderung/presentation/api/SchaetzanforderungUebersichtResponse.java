package de.twinbait.schaetztool.schaetzanforderung.presentation.api;

import java.util.UUID;

public record SchaetzanforderungUebersichtResponse(UUID id, String bezeichnung, String status, String erstelltAm) {
}
