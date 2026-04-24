package de.twinbait.schaetztool.schaetzanforderung.application.port.in;

import de.twinbait.schaetztool.schaetzanforderung.domain.model.SchaetzanforderungId;

public interface SchaetzanforderungErstellenUseCase {
    SchaetzanforderungId erstellen(SchaetzanforderungErstellenCommand command);
}
