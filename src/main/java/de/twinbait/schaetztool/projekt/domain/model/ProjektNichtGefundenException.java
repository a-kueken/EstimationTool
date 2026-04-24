package de.twinbait.schaetztool.projekt.domain.model;

import de.twinbait.schaetztool.schaetzanforderung.domain.model.SchaetztoolDomainException;

public class ProjektNichtGefundenException extends SchaetztoolDomainException {

    public ProjektNichtGefundenException(String message) {
        super(message);
    }

    @Override
    public String getFehlerCode() {
        return "PROJEKT_NICHT_GEFUNDEN";
    }
}
