package de.twinbait.schaetztool.schaetzanforderung.application.port.in;

import de.twinbait.schaetztool.schaetzanforderung.domain.model.EmailAdresse;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.SchaetzdurchfuehrungStatus;

public record SchaetzerStatusInfo(
        EmailAdresse email,
        SchaetzdurchfuehrungStatus status,
        int geschaetzteAnforderungen,
        int gesamtAnforderungen
) {
}
