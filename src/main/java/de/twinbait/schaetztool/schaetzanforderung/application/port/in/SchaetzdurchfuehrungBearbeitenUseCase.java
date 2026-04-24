package de.twinbait.schaetztool.schaetzanforderung.application.port.in;

import de.twinbait.schaetztool.schaetzanforderung.domain.model.SchaetzdurchfuehrungId;

public interface SchaetzdurchfuehrungBearbeitenUseCase {
    void schaetzwertEintragen(SchaetzwertEintragenCommand command);
    void abschliessen(SchaetzdurchfuehrungId id);
    void wiedereroeffnen(SchaetzdurchfuehrungId id);
}
