package de.twinbait.schaetztool.schaetzanforderung.presentation.api;

public record SchaetzerStatusResponse(
        String email,
        String status,
        int geschaetzteAnforderungen,
        int gesamtAnforderungen
) {
}
