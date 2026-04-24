package de.twinbait.schaetztool.schaetzanforderung.domain.repository;

import de.twinbait.schaetztool.projekt.domain.model.ProjektId;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.Schaetzanforderung;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.SchaetzanforderungId;

import java.util.List;
import java.util.Optional;

/**
 * Repository-Interface für Schätzanforderungen.
 */
public interface SchaetzanforderungRepository {

    void speichern(Schaetzanforderung schaetzanforderung);

    Optional<Schaetzanforderung> findeMitId(SchaetzanforderungId id);

    List<Schaetzanforderung> findeAlleFuerProjekt(ProjektId projektId);

    void loeschen(SchaetzanforderungId id);

    void loescheAlleFuerProjekt(ProjektId projektId);
}
