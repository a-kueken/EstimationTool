package de.twinbait.schaetztool.schaetzanforderung.application.port.in;

import de.twinbait.schaetztool.schaetzanforderung.domain.model.AnforderungId;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.Personentage;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.SchaetzdurchfuehrungId;

public record SchaetzwertEintragenCommand(SchaetzdurchfuehrungId id, AnforderungId anforderungId, Personentage wert, String kommentar) {
}
