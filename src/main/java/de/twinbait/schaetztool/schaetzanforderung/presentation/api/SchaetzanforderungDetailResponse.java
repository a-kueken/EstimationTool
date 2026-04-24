package de.twinbait.schaetztool.schaetzanforderung.presentation.api;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record SchaetzanforderungDetailResponse(
        UUID id,
        String bezeichnung,
        String status,
        String erstelltAm,
        List<GruppeResponse> gruppen,
        List<String> schaetzerEmails
) {
    public record GruppeResponse(
            UUID id,
            String bezeichnung,
            String beschreibung,
            int reihenfolge,
            List<AnforderungResponse> anforderungen
    ) {}

    public record AnforderungResponse(
            UUID id,
            String bezeichnung,
            String beschreibung,
            int reihenfolge,
            BigDecimal finalerWert
    ) {}
}
