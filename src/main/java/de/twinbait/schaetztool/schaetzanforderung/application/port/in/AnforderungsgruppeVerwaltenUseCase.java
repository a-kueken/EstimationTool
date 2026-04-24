package de.twinbait.schaetztool.schaetzanforderung.application.port.in;

import de.twinbait.schaetztool.schaetzanforderung.domain.model.AnforderungsgruppeId;

public interface AnforderungsgruppeVerwaltenUseCase {
    AnforderungsgruppeId gruppeErstellen(AnforderungsgruppeErstellenCommand command);
    void gruppeBearbeiten(AnforderungsgruppeBearbeitenCommand command);
    void gruppeLoeschen(AnforderungsgruppeId id);
}
