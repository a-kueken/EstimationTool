package de.twinbait.schaetztool.schaetzanforderung.application.port.in;

import de.twinbait.schaetztool.schaetzanforderung.domain.model.AnforderungId;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.EmailAdresse;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.Personentage;

import java.util.List;
import java.util.Map;

public record KonsolidierungErgebnis(
        Map<AnforderungId, AnforderungKonsolidierung> anforderungen
) {
    public record AnforderungKonsolidierung(
            String bezeichnung,
            List<SchaetzerWert> schaetzerWerte,
            Personentage minimum,
            Personentage maximum,
            Personentage mittelwert
    ) {
    }

    public record SchaetzerWert(
            EmailAdresse email,
            Personentage wert,
            String kommentar
    ) {
    }
}
