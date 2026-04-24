package de.twinbait.schaetztool.schaetzanforderung.application.port.out;

import de.twinbait.schaetztool.schaetzanforderung.domain.model.*;

import java.util.List;
import java.util.Optional;

/**
 * Output Port für die Persistenz von Schätzdurchführungen.
 */
public interface SchaetzdurchfuehrungPersistenzPort {

    void speichern(Schaetzdurchfuehrung durchfuehrung);

    Optional<Schaetzdurchfuehrung> findeMitId(SchaetzdurchfuehrungId id);

    Optional<Schaetzdurchfuehrung> findeMitToken(InviteLinkToken token);

    List<Schaetzdurchfuehrung> findeAlleFuerSchaetzanforderung(SchaetzanforderungId id);

    void loescheAlleFuerSchaetzanforderung(SchaetzanforderungId id);
}
