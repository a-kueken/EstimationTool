package de.twinbait.schaetztool.schaetzanforderung.application.port.in;

import de.twinbait.schaetztool.schaetzanforderung.domain.model.AnforderungId;

public interface AnforderungVerwaltenUseCase {
    AnforderungId anforderungErstellen(AnforderungErstellenCommand command);
    void anforderungBearbeiten(AnforderungBearbeitenCommand command);
    void anforderungLoeschen(AnforderungId id);
}
