package de.twinbait.schaetztool.schaetzanforderung.application.port.in;

import de.twinbait.schaetztool.schaetzanforderung.domain.model.EmailAdresse;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.SchaetzanforderungId;

import java.util.List;

public interface SchaetzerZuweisenUseCase {
    void schaetzerHinzufuegen(SchaetzanforderungId id, List<EmailAdresse> emails);
}
