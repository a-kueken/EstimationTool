package de.twinbait.schaetztool.schaetzanforderung.presentation.api;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record KonsolidierungResponse(
        Map<UUID, AnforderungKonsolidierungResponse> anforderungen
) {
    public record AnforderungKonsolidierungResponse(
            String bezeichnung,
            List<SchaetzerWertResponse> schaetzerWerte,
            BigDecimal minimum,
            BigDecimal maximum,
            BigDecimal mittelwert
    ) {
    }

    public record SchaetzerWertResponse(
            String email,
            BigDecimal wert,
            String kommentar
    ) {
    }
}
