package de.twinbait.schaetztool.schaetzanforderung.application.port.out;

import de.twinbait.schaetztool.projekt.domain.model.ProjektId;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.AnforderungId;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.AnforderungsgruppeId;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.Schaetzanforderung;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.SchaetzanforderungId;

import java.util.List;
import java.util.Optional;

/**
 * Output Port für die Persistenz von Schätzanforderungen.
 */
public interface SchaetzanforderungPersistenzPort {

    void speichern(Schaetzanforderung schaetzanforderung);

    Optional<Schaetzanforderung> findeMitId(SchaetzanforderungId id);

    List<Schaetzanforderung> findeAlleFuerProjekt(ProjektId projektId);

    void loeschen(SchaetzanforderungId id);

    void loescheAlleFuerProjekt(ProjektId projektId);

    Optional<Schaetzanforderung> findeMitAnforderungsgruppeId(AnforderungsgruppeId id);

    Optional<Schaetzanforderung> findeMitAnforderungId(AnforderungId id);
}
