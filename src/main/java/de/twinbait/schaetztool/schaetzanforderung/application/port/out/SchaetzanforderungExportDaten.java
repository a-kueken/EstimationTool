package de.twinbait.schaetztool.schaetzanforderung.application.port.out;

import de.twinbait.schaetztool.schaetzanforderung.domain.model.Personentage;

import java.util.List;

public record SchaetzanforderungExportDaten(
        String projektName,
        String schaetzanforderungBezeichnung,
        List<GruppenExportDaten> gruppen,
        Personentage gesamtsumme
) {
    public record GruppenExportDaten(
            String bezeichnung,
            List<AnforderungExportDaten> anforderungen,
            Personentage gruppensumme
    ) {
    }

    public record AnforderungExportDaten(
            String bezeichnung,
            Personentage finalerWert
    ) {
    }
}
