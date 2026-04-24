package de.twinbait.schaetztool.schaetzanforderung.domain.model;

public class SchaetzdurchfuehrungNichtGefundenException extends SchaetztoolDomainException {

    public SchaetzdurchfuehrungNichtGefundenException(String message) {
        super(message);
    }

    @Override
    public String getFehlerCode() {
        return "SCHAETZDURCHFUEHRUNG_NICHT_GEFUNDEN";
    }
}
