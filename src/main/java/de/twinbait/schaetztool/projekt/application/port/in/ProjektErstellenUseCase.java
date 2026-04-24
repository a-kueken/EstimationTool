package de.twinbait.schaetztool.projekt.application.port.in;

import de.twinbait.schaetztool.projekt.domain.model.ProjektId;

public interface ProjektErstellenUseCase {
    ProjektId erstellen(ProjektErstellenCommand command);
}
