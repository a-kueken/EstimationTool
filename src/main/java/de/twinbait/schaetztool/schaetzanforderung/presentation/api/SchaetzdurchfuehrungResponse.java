package de.twinbait.schaetztool.schaetzanforderung.presentation.api;

import de.twinbait.schaetztool.schaetzanforderung.application.port.in.SchaetzdurchfuehrungDetails;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.Anforderung;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.AnforderungId;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.Anforderungsgruppe;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.Schaetzposition;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record SchaetzdurchfuehrungResponse(
        UUID id,
        String schaetzerEmail,
        String status,
        String schaetzanforderungBezeichnung,
        String schaetzanforderungStatus,
        List<GruppeDto> gruppen,
        Map<String, SchaetzpositionDto> schaetzpositionen
) {

    public record GruppeDto(
            UUID id,
            String bezeichnung,
            String beschreibung,
            int reihenfolge,
            List<AnforderungDto> anforderungen
    ) {}

    public record AnforderungDto(
            UUID id,
            String bezeichnung,
            String beschreibung,
            int reihenfolge
    ) {}

    public record SchaetzpositionDto(
            BigDecimal wert,
            String kommentar
    ) {}

    public static SchaetzdurchfuehrungResponse from(SchaetzdurchfuehrungDetails details) {
        var gruppenDtos = details.gruppen().stream()
                .map(g -> new GruppeDto(
                        g.getId().wert(),
                        g.getBezeichnung(),
                        g.getBeschreibung(),
                        g.getReihenfolge(),
                        g.getAnforderungen().stream()
                                .map(a -> new AnforderungDto(
                                        a.getId().wert(),
                                        a.getBezeichnung(),
                                        a.getBeschreibung(),
                                        a.getReihenfolge()))
                                .toList()))
                .toList();

        var positionenDto = new LinkedHashMap<String, SchaetzpositionDto>();
        for (var entry : details.schaetzpositionen().entrySet()) {
            positionenDto.put(
                    entry.getKey().wert().toString(),
                    new SchaetzpositionDto(
                            entry.getValue().wert().wert(),
                            entry.getValue().kommentar()));
        }

        return new SchaetzdurchfuehrungResponse(
                details.id().wert(),
                details.schaetzerEmail().wert(),
                details.status().name(),
                details.schaetzanforderungBezeichnung(),
                details.schaetzanforderungStatus().name(),
                gruppenDtos,
                positionenDto);
    }
}
