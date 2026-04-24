package de.twinbait.schaetztool.schaetzanforderung.domain.repository;

import de.twinbait.schaetztool.schaetzanforderung.domain.model.*;

import java.util.List;
import java.util.Optional;

/**
 * Repository-Interface für Schätzdurchführungen.
 */
public interface SchaetzdurchfuehrungRepository {

    void speichern(Schaetzdurchfuehrung durchfuehrung);

    Optional<Schaetzdurchfuehrung> findeMitId(SchaetzdurchfuehrungId id);

    Optional<Schaetzdurchfuehrung> findeMitToken(InviteLinkToken token);

    List<Schaetzdurchfuehrung> findeAlleFuerSchaetzanforderung(SchaetzanforderungId id);

    void loescheAlleFuerSchaetzanforderung(SchaetzanforderungId id);
}
