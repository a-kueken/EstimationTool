package de.twinbait.schaetztool.schaetzanforderung.domain.model;

public class SchaetzanforderungNichtGefundenException extends SchaetztoolDomainException {

    public SchaetzanforderungNichtGefundenException(String message) {
        super(message);
    }

    @Override
    public String getFehlerCode() {
        return "SCHAETZANFORDERUNG_NICHT_GEFUNDEN";
    }
}
